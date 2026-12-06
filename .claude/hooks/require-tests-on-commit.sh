#!/usr/bin/env bash
# PreToolUse (Bash, if "Bash(git commit*)"): deny commits that change production Kotlin
# (src/*Main/**) without touching any test source set (src/*Test/**).
# Escape hatch: put "[no-tests]" and a reason in the commit message.
set -uo pipefail
source "$(dirname "$0")/lib.sh"

input="$(cat)"
cmd="$(json_get "$input" tool_input.command)"
case "$cmd" in *"[no-tests]"*) exit 0 ;; esac

cd "${CLAUDE_PROJECT_DIR:-.}" || exit 0
staged="$(git diff --cached --name-only 2>/dev/null)"
# "git commit -a" also commits tracked, unstaged changes.
case "$cmd" in *" -a"*|*"--all"*) staged="$staged"$'\n'"$(git diff --name-only 2>/dev/null)" ;; esac

if grep -Eq '(^|/)src/[A-Za-z0-9]+Main/.*\.kt$' <<<"$staged" \
  && ! grep -Eq '(^|/)src/[A-Za-z0-9]+Test/' <<<"$staged"; then
  echo "Commit blocked: production code under src/*Main changed but no tests under src/*Test did." >&2
  echo "Add or update tests (the test-writer subagent can help), or commit with [no-tests] and a reason in the message." >&2
  exit 2
fi
exit 0
