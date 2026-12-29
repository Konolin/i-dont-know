#!/usr/bin/env bash
# Cheap boundary checks on Kotlin imports (ADR-0015). Fails on the rules in the `architecture` skill
# that a grep can see; Konsist tests (ADR-0016) cover the rest once the Gradle project exists.
#   ./scripts/check-architecture.sh                 check every .kt file under addons/, core/, composeApp/, androidApp/
#   ./scripts/check-architecture.sh <file.kt>...    check only these files (used by the format hook)
# Output: one "path:line: [rule] message" per violation. Exit 1 if any.
# Silence a single line with a trailing "// arch-ignore: <reason>".
set -uo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
cd "$root" || exit 2
[ -f scripts/kotlin-code.awk ] || { echo "scripts/kotlin-code.awk is missing" >&2; exit 2; }

if [ $# -gt 0 ]; then
  files=("$@")
else
  mapfile -t files < <(find addons core composeApp androidApp -name '*.kt' -not -path '*/build/*' 2>/dev/null)
fi

fail=0
violation() { echo "$1:$2: [$3] $4"; fail=1; }

for f in "${files[@]}"; do
  rel="${f//\\//}"
  rel="${rel#"$root"/}"
  # Absolute paths in another form (/c/x vs C:/x, symlinks) would otherwise skip every path rule.
  case "$rel" in /*|[A-Za-z]:/*) rel="$(realpath --relative-to="$(realpath "$root")" "$(realpath "$f")" 2>/dev/null || echo "$rel")" ;; esac
  [ -f "$rel" ] || continue
  case "$rel" in *.kt) ;; *) continue ;; esac

  # Only production source sets are layered; tests may reach across layers of their own module.
  main=0
  [[ "$rel" =~ /src/([A-Za-z0-9]+Main|main)/ ]] && main=1

  addon=""
  [[ "$rel" =~ ^addons/([^/]+)/ ]] && addon="${BASH_REMATCH[1]//-/}"
  [ "$addon" = "_template" ] && addon="addontemplate"   # see scripts/scaffold-addon.sh

  layer=""
  [[ "$rel" =~ /(domain|data|ui)/ ]] && layer="${BASH_REMATCH[1]}"

  while IFS=: read -r n line; do
    case "$line" in *"// arch-ignore"*) continue ;; esac
    [[ "$line" =~ ^[[:space:]]*import[[:space:]]+([^[:space:]]+) ]] || continue
    imp="${BASH_REMATCH[1]}"

    # 1. No addon depends on another addon; core never depends on addons.
    if [[ "$imp" =~ (^|\.)addons\.([a-z0-9_]+)\. ]]; then
      other="${BASH_REMATCH[2]}"
      if [ -n "$addon" ] && [ "$other" != "$addon" ]; then
        violation "$rel" "$n" addon-to-addon "addons/$addon imports addon '$other' ($imp). Move the shared part to core."
      elif [[ "$rel" == core/* ]]; then
        violation "$rel" "$n" core-to-addon "core imports an addon ($imp). Core must not know which addons exist."
      fi
    fi

    [ $main -eq 1 ] || continue

    # core/testing holds fakes and JUnit, which must not ship.
    if [[ "$rel" != core/testing/* ]] && [[ "$imp" == com.konolin.idontknow.core.testing.* ]]; then
      violation "$rel" "$n" testing-in-app "imports $imp. core/testing is only for test source sets."
    fi

    # Only core/security handles cryptography, so there is one place to review (ADR-0019).
    if [[ "$rel" != core/security/* ]] && [[ "$imp" =~ ^(dev\.whyoleg\.cryptography|javax\.crypto|java\.security)\. ]]; then
      violation "$rel" "$n" crypto-outside-security "imports $imp. Use ExportCipher from core/security."
    fi

    # 2. Common code stays platform-free.
    if [[ "$rel" == */src/commonMain/* ]] && [[ "$imp" =~ ^(java|javax|android|platform)\. ]]; then
      violation "$rel" "$n" platform-in-common "commonMain imports $imp. Put it behind a core interface or use kotlinx-* instead."
    fi

    # 3. Layers inside an addon: ui -> domain <- data.
    case "$layer" in
      domain)
        if [[ "$imp" =~ \.(ui|data|di)\. ]] || [[ "$imp" =~ ^(androidx\.room3?|androidx\.sqlite|androidx\.compose|org\.jetbrains\.compose|androidx\.lifecycle|org\.koin)\. ]]; then
          violation "$rel" "$n" domain-purity "domain imports $imp. Domain is plain Kotlin; depend on an interface instead."
        fi ;;
      data)
        if [[ "$imp" =~ \.ui\. ]] || [[ "$imp" =~ ^(androidx\.compose|org\.jetbrains\.compose)\. ]]; then
          violation "$rel" "$n" data-to-ui "data imports $imp. Storage must not know about screens."
        fi ;;
      ui)
        if [[ "$imp" =~ \.data\. ]] || [[ "$imp" =~ ^androidx\.(room3?|sqlite)\. ]] || [[ "$imp" =~ (Entity|Dao)$ ]]; then
          violation "$rel" "$n" ui-to-data "ui imports $imp. Screens use domain models; map entities in data."
        fi ;;
    esac
  done < <(grep -nE '^[[:space:]]*import[[:space:]]' "$rel" 2>/dev/null)

  [ $main -eq 1 ] || continue

  # 4. Code rules from kmp-conventions that a grep can see, on the code without its comments.
  code="$(awk -f scripts/kotlin-code.awk "$rel")" || { echo "could not scan $rel (awk failed)" >&2; exit 2; }
  while IFS=: read -r n line; do
    case "$line" in *"// arch-ignore"*) continue ;; esac
    violation "$rel" "$n" no-globalscope "GlobalScope. Scope work to the ViewModel or an injected application scope."
  done < <(grep -nE '\bGlobalScope\b' <<<"$code" | grep -vE '^[0-9]+:[[:space:]]*import')

  # 5. Sync-ready ids (ADR-0017): UUIDs generated in the app, never auto-increment keys.
  while IFS=: read -r n line; do
    case "$line" in *"// arch-ignore"*) continue ;; esac
    violation "$rel" "$n" uuid-primary-key "autoGenerate primary key. Use a Uuid id generated in the app (kmp-conventions → Storage)."
  done < <(grep -nE 'autoGenerate[[:space:]]*=[[:space:]]*true' <<<"$code")

  # 6. Migrations never throw user data away, and Room always exports the schema they are tested against.
  while IFS=: read -r n line; do
    case "$line" in *"// arch-ignore"*) continue ;; esac
    violation "$rel" "$n" no-destructive-migration "Destructive migration wipes the user's only copy of their data. Write a migration instead."
  done < <(grep -nE '\bfallbackToDestructiveMigration[A-Za-z]*\b' <<<"$code")
  while IFS=: read -r n line; do
    case "$line" in *"// arch-ignore"*) continue ;; esac
    violation "$rel" "$n" export-schema "exportSchema = false. Schema JSON is needed for AutoMigration and migration tests."
  done < <(grep -nE 'exportSchema[[:space:]]*=[[:space:]]*false' <<<"$code")

  case "$rel" in
    composeApp/*|androidApp/*|*/di/*) ;;
    *)
      while IFS=: read -r n line; do
        case "$line" in *"// arch-ignore"*) continue ;; esac
        violation "$rel" "$n" koin-service-locator "KoinComponent outside di/ or the app shell. Use constructor injection."
      done < <(grep -nE '\bKoinComponent\b' <<<"$code" | grep -vE '^[0-9]+:[[:space:]]*import') ;;
  esac
done

if [ $fail -ne 0 ]; then
  echo "Architecture rules: see .claude/skills/architecture/SKILL.md (silence one line with // arch-ignore: <reason>)."
fi
exit $fail
