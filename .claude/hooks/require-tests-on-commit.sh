#!/usr/bin/env bash
# PreToolUse (Bash): deny commits that change production Kotlin
# (src/*Main/**) without touching any test source set (src/*Test/**).
# Escape hatch: put "[no-tests]" and a reason in the commit message (-m / --message).
set -uo pipefail
source "${0%/*}/lib.sh" || exit 2

require_json_parser
input="$(cat)"
cmd="$(json_or_block "$input" tool_input.command)" || exit 2
# Runs for every Bash call (so "git add … && git commit" is seen too); act only on commits.
# git's global options (-C dir, -c key=value, --no-pager, --git-dir=…) may come before "commit".
grep -Eq '(^|[;&|(\n][[:space:]]*)git([[:space:]]+(-[cC][[:space:]]+[^[:space:]]+|--[a-z-]+(=[^[:space:]]+)?))*[[:space:]]+commit([[:space:]]|$)' <<<"$cmd" || exit 0
# The escape hatch counts only inside the commit message, not in a shell comment or elsewhere.
# Three forms: -m "…", -m '…', and the heredoc Claude usually writes: -m "$(cat <<'EOF' … EOF)".
flat="${cmd//$'\n'/ }"
opt='[[:space:]](-[A-Za-z]*m|--message)(=|[[:space:]]+)'
grep -Eq -- "$opt(\"([^\"\\\\]|\\\\.)*|'[^']*|\"\\\$\(cat <<.*)\[no-tests\]" <<<"$flat" && exit 0

cd "${CLAUDE_PROJECT_DIR:-.}" || exit 0
staged="$(git diff --cached --name-only 2>/dev/null)"
# "git commit -a" (or -am) also commits tracked, unstaged changes, and "git add … && git commit"
# stages files only after this hook ran; count those changes too.
if grep -Eq '(^|[;&|[:space:]])git[[:space:]]+add([[:space:]]|$)' <<<"$cmd"; then
  staged="$staged"$'\n'"$(git diff --name-only 2>/dev/null)"$'\n'"$(git ls-files --others --exclude-standard 2>/dev/null)"
elif grep -Eq '(^|[[:space:]])(-[A-Za-z]*a[A-Za-z]*|--all)([[:space:]]|$)' <<<"${cmd%%-m*}"; then
  staged="$staged"$'\n'"$(git diff --name-only 2>/dev/null)"
fi

if grep -Eq '(^|/)src/[A-Za-z0-9]+Main/.*\.kt$' <<<"$staged" \
  && ! grep -Eq '(^|/)src/[A-Za-z0-9]+Test/' <<<"$staged"; then
  echo "Commit blocked: production code under src/*Main changed but no tests under src/*Test did." >&2
  echo "Add or update tests (the test-writer subagent can help), or commit with [no-tests] and a reason in the message." >&2
  exit 2
fi
exit 0
