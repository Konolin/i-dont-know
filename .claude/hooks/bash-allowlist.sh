#!/usr/bin/env bash
# PreToolUse (Bash), used from subagent frontmatter: allow only commands that start with one of the
# prefixes given as arguments, and nothing chained, piped or redirected after them.
# Subagent `tools` can't hold patterns like Bash(git diff*), so this hook is what keeps read-only
# reviewers read-only.
#   bash-allowlist.sh "git diff" "git log" "./scripts/check-offline.sh"
set -uo pipefail
source "$(dirname "$0")/lib.sh"

input="$(cat)"
cmd="$(json_get "$input" tool_input.command)"
[ -z "$cmd" ] && exit 0
# Trim leading whitespace.
cmd="${cmd#"${cmd%%[![:space:]]*}"}"

# Command chaining, pipes, redirects and substitution could run anything after an allowed prefix.
if grep -Eq '[;&|<>`]|\$\(' <<<"$cmd"; then
  echo "Blocked: this agent may only run single commands without ; && | > < \` or \$( )." >&2
  echo "Allowed: $*" >&2
  exit 2
fi

for prefix in "$@"; do
  case "$cmd" in "$prefix"|"$prefix "*) exit 0 ;; esac
done

echo "Blocked: this agent may only run commands starting with: $*" >&2
exit 2
