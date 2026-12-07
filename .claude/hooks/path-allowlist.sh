#!/usr/bin/env bash
# PreToolUse (Edit|Write|MultiEdit|NotebookEdit), used from subagent frontmatter: allow edits only
# to paths matching one of the extended regexes given as arguments (matched against the path
# relative to the project root).
#   path-allowlist.sh '(^|/)src/[A-Za-z0-9]+Test/' '^core/testing/' '^maestro/'
set -uo pipefail
source "$(dirname "$0")/lib.sh"

input="$(cat)"
file="$(json_get "$input" tool_input.file_path)"
[ -z "$file" ] && file="$(json_get "$input" tool_input.notebook_path)"
[ -z "$file" ] && exit 0
rel="$(rel_path "$file")"

for re in "$@"; do
  grep -Eq -- "$re" <<<"$rel" && exit 0
done

echo "Blocked: this agent may not edit $rel. Allowed paths (regex): $*" >&2
echo "Report the change you need instead; the main session decides." >&2
exit 2
