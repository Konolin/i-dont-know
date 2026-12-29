#!/usr/bin/env bash
# Code smells in production Kotlin that compile and pass tests but break a project rule quietly
# (`kmp-conventions` → Errors, Source sets, Logging). Unlike check-architecture.sh these can have
# false positives, so a line can be silenced with a trailing "// smell-ok: <reason>".
# After a "{" ktlint moves such a comment to the next line, so there it counts too.
#   ./scripts/check-code-smells.sh                 check every .kt file under addons/, core/, composeApp/, androidApp/
#   ./scripts/check-code-smells.sh <file.kt>...    check only these files (used by the format hook)
# Output: one "path:line: [rule] message" per hit. Exit 1 if any.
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
hit() { echo "$1:$2: [$3] $4"; fail=1; }

# grep_rule <file> <rule> <message> <ERE>: report matching lines that aren't comments or silenced.
grep_rule() {
  local f="$1" rule="$2" msg="$3" re="$4" n line   # searches $code, the file without its comments
  while IFS=: read -r n line; do
    case "$line" in *"// smell-ok"*) continue ;; esac
    [[ "$line" =~ \{[[:space:]]*$ ]] && sed -n "$((n + 1))p" <<<"$code" | grep -qE '^[[:space:]]*// smell-ok' && continue
    hit "$f" "$n" "$rule" "$msg"
  done < <(grep -nE "$re" <<<"$code")
}

for f in "${files[@]}"; do
  rel="${f//\\//}"
  rel="${rel#"$root"/}"
  [ -f "$rel" ] || continue
  case "$rel" in *.kt) ;; *) continue ;; esac
  [[ "$rel" =~ /src/([A-Za-z0-9]+Main|main)/ ]] || continue   # tests may use !!, println, broad catches

  code="$(awk -f scripts/kotlin-code.awk "$rel")" || { echo "could not scan $rel (awk failed)" >&2; exit 2; }

  grep_rule "$rel" swallowed-failure \
    "broad catch or runCatching. Catch the narrowest type and map it to the addon's Error; runCatching also eats CancellationException." \
    'catch[[:space:]]*\([[:space:]]*[A-Za-z_]+[[:space:]]*:[[:space:]]*(Throwable|Exception)[[:space:]]*\)|\brunCatching[[:space:]]*\{'
  # Empty catch block, on one line or as "catch (…) {" followed by a line holding only "}". A catch that
  # holds only a comment counts as empty.
  while IFS=: read -r n _; do
    hit "$rel" "$n" swallowed-failure "empty catch. A failure must reach the user (an Error state) or the log."
  done < <(awk '
    /catch[[:space:]]*\(.*\)[[:space:]]*\{[[:space:]]*\}/ && !/smell-ok/ { print NR ":"; next }
    pending && /^[[:space:]]*\}/ { print pending ":"; pending = 0; next }
    pending && /^[[:space:]]*$/ { next }
    { pending = 0 }
    /catch[[:space:]]*\(.*\)[[:space:]]*\{[[:space:]]*$/ && !/smell-ok/ { pending = NR }' <<<"$code")
  grep_rule "$rel" swallowed-failure "empty Flow .catch. Emit an error state the screen shows." \
    '\.catch[[:space:]]*\{([[:space:]]*(_|[a-z][A-Za-z]*)[[:space:]]*->)?[[:space:]]*\}'

  grep_rule "$rel" non-null-assertion "!! in production code. Handle the null or make the type non-null where the value is created." \
    '[]A-Za-z0-9_)}]!!'
  grep_rule "$rel" console-logging "console output. Log through the injected Kermit logger: ids, states and error types, never user content." \
    '(^|[^A-Za-z0-9_.])(println|print)[[:space:]]*\(|\bLog\.[dviwe][[:space:]]*\(|\bNSLog[[:space:]]*\(|\.printStackTrace[[:space:]]*\('

  # Kermit's own Logger object writes to the system log, exception message included. The injected one doesn't (ADR-0013).
  [[ "$rel" == core/logging/* ]] || grep_rule "$rel" global-logger "Kermit's global Logger or platform writer. Use the injected Logger, which keeps exception messages out of the log." \
    '\bLogger\.(v|d|i|w|e|a|log|withTag|setLogWriters|addLogWriter|setMinSeverity)\b|\bplatformLogWriter\b'

  if [[ "$rel" =~ /src/commonMain/ ]]; then
    grep_rule "$rel" jvm-only-in-common "JVM-only API or hard-coded dispatcher in commonMain. Use kotlinx-datetime/Clock, kotlinx-io, Mutex, or the injected DispatcherProvider." \
      '\bjava\.(time|io|util)\.|\bsynchronized[[:space:]]*\(|System\.currentTimeMillis|\bDispatchers\.(IO|Default|Main)\b'
  fi
done

exit "$fail"
