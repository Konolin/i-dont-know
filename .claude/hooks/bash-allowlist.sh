#!/usr/bin/env bash
# PreToolUse (Bash), used from subagent frontmatter: allow only commands that start with one of the
# prefixes given as arguments, and nothing chained, piped or redirected after them.
# Subagent `tools` can't hold patterns like Bash(git diff*), so this hook is what keeps read-only
# reviewers read-only.
#   bash-allowlist.sh "git diff" "git log" "./scripts/check-offline.sh"
set -uo pipefail
source "${0%/*}/lib.sh" || exit 2

require_json_parser
input="$(cat)"
cmd="$(json_or_block "$input" tool_input.command)" || exit 2
[ -z "$cmd" ] && exit 0
# Trim leading whitespace.
cmd="${cmd#"${cmd%%[![:space:]]*}"}"

# Command chaining, pipes, redirects, substitution and newlines (a second line is a second command)
# could run anything after an allowed prefix.
if [[ "$cmd" == *$'\n'* || "$cmd" == *$'\r'* ]] || grep -Eq '[;&|<>`]|\$\(' <<<"$cmd"; then
  echo "Blocked: this agent may only run single commands without ; && | > < \` or \$( )." >&2
  echo "Allowed: $*" >&2
  exit 2
fi

# Flags that turn a read command into a write: git diff/log --output, external diff drivers, and
# branch deletion or renaming.
if grep -Eq '(^|[[:space:]])--(output|ext-diff)(=|[[:space:]]|$)' <<<"$cmd" \
  || grep -Eq '^git[[:space:]]+branch[[:space:]]+(.*[[:space:]])?(-[a-zA-Z]*[dDmMcC][a-zA-Z]*|--(delete|move|copy|force|set-upstream-to|unset-upstream|edit-description))([[:space:]]|=|$)' <<<"$cmd"; then
  echo "Blocked: this agent is read-only; that flag writes files or changes branches." >&2
  exit 2
fi

for prefix in "$@"; do
  case "$cmd" in "$prefix"|"$prefix "*) exit 0 ;; esac
done

echo "Blocked: this agent may only run commands starting with: $*" >&2
exit 2
