#!/usr/bin/env bash
# PostToolUse (Edit|Write|MultiEdit): ktlint-format the edited Kotlin file and report what is left.
# Type errors come from the kotlin-lsp plugin, so there is no Gradle compile here (budget < 2 s).
set -uo pipefail
source "$(dirname "$0")/lib.sh"

input="$(cat)"
file="$(json_get "$input" tool_input.file_path)"
case "$file" in *.kt|*.kts) ;; *) exit 0 ;; esac
[ -f "$file" ] || exit 0

if ! command -v ktlint >/dev/null 2>&1; then
  # Not installed yet (see docs/claude-code-setup.md). CI still runs ktlint via Gradle.
  exit 0
fi

ktlint -F "$file" >/dev/null 2>&1 || true
if ! out="$(ktlint "$file" 2>&1)"; then
  echo "ktlint violations left in $(rel_path "$file") that auto-format could not fix:" >&2
  echo "$out" | head -40 >&2
  exit 2
fi
exit 0
