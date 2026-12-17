#!/usr/bin/env bash
# PreToolUse (Edit|Write|MultiEdit|NotebookEdit), used from subagent frontmatter: allow edits only
# to paths matching one of the extended regexes given as arguments (matched against the path
# relative to the project root).
#   path-allowlist.sh '(^|/)src/[A-Za-z0-9]+Test/' '^core/testing/' '^maestro/'
set -uo pipefail
source "${0%/*}/lib.sh" || exit 2

require_json_parser
input="$(cat)"
file="$(json_or_block "$input" tool_input.file_path)" || exit 2
[ -z "$file" ] && { file="$(json_or_block "$input" tool_input.notebook_path)" || exit 2; }
[ -z "$file" ] && exit 0
rel="$(rel_path "$file")"

for re in "$@"; do
  grep -Eq -- "$re" <<<"$rel" && exit 0
done

echo "Blocked: this agent may not edit $rel. Allowed paths (regex): $*" >&2
echo "Report the change you need instead; the main session decides." >&2
exit 2
