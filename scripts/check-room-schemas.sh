#!/usr/bin/env bash
# Catches Room schema changes that would crash or wipe data on users' phones (kmp-conventions → Storage).
# Compares the working tree with a base ref (default: origin/main).
#   ./scripts/check-room-schemas.sh [base-ref]
# Fails when:
#   - an exported schema JSON that already exists on the base was edited. A released version's schema is
#     frozen: the entity changed without a version bump, so existing installs fail Room's integrity check.
#   - a schema JSON on the base was deleted. Migration tests need every old version.
# Warns when an addon's *Entity.kt or *Database.kt changed but none of its schema JSON did
# (fine for a comment-only change; otherwise build once so Room exports the new schema).
set -uo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
cd "$root" || exit 2

base="${1:-origin/main}"
if ! git rev-parse --verify --quiet "$base" >/dev/null; then
  echo "check-room-schemas: base '$base' not found; fetch it or pass a ref." >&2
  exit 2
fi
mb="$(git merge-base "$base" HEAD)"

fail=0
tab=$'\t'
# Committed and uncommitted changes, plus new untracked files, relative to the merge base.
changed="$( { git diff --name-status "$mb" -- addons core; \
              git ls-files --others --exclude-standard addons core | sed 's/^/A\t/'; } | sort -u)"

while IFS=$'\t' read -r status path _; do
  [[ "$path" =~ /schemas/.+/[0-9]+\.json$ ]] || continue
  [[ "$path" == addons/_template/* ]] && continue   # never installed on a phone, so it stays at version 1
  case "$status" in
    M*) echo "$path: [frozen-schema] schema of a released version changed. Bump the @Database version and add a migration instead."; fail=1 ;;
    R*) echo "$path: [schema-renamed] old schema JSON renamed. Keep every version under its own number; migration tests need them."; fail=1 ;;
    D*) echo "$path: [schema-deleted] old schema JSON removed. Keep every version; migration tests need them."; fail=1 ;;
  esac
done <<<"$changed"

# Addons whose entities or database class changed, but whose exported schemas did not.
for module in $(grep -oE 'addons/[^/]+' <<<"$changed" | sort -u); do
  if grep -qE "^[AM].*${tab}$module/src/.*(Entity|Database)\.kt$" <<<"$changed" \
     && ! grep -qE "${tab}$module/schemas/" <<<"$changed"; then
    echo "$module: [schema-not-exported] entity or database changed but no schema JSON changed. Build the module so Room exports it, bump the version, add a migration and test (warning)."
  fi
done

exit $fail
