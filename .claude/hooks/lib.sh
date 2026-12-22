#!/usr/bin/env bash
# Shared helpers for the hook scripts. Sourced, not executed.
# Needs jq (preferred) or python3 to read the hook's JSON input.

# require_json_parser: guard hooks call this first and block (exit 2) when no working parser exists,
# so a missing tool can't silently turn a deny into an allow. On Windows, "python3" can be the
# Microsoft Store stub, which exists but doesn't run Python; actually running it catches that.
require_json_parser() {
  command -v jq >/dev/null 2>&1 && return 0
  python3 -c 'import json' >/dev/null 2>&1 && return 0
  echo "Blocked: this guard hook can't read its input. Install jq (docs/claude-code-setup.md) and retry." >&2
  exit 2
}

# json_get <json> <dotted.path>  -> prints the value or an empty string; exit 1 if the JSON can't be parsed
json_get() {
  local json="$1" path="$2"
  if command -v jq >/dev/null 2>&1; then
    # A native jq.exe under Git Bash ends lines with CRLF, and the stray \r breaks every path match.
    local v
    v="$(jq -r ".${path} // empty" <<<"$json" 2>/dev/null)" || return 1
    v="${v//$'\r\n'/$'\n'}"
    printf '%s' "${v%$'\r'}"
  elif command -v python3 >/dev/null 2>&1; then
    python3 -c 'import json,sys
d=json.loads(sys.argv[1])
for k in sys.argv[2].split("."):
    d=d.get(k) if isinstance(d,dict) else None
print("" if d is None else (str(d).lower() if isinstance(d,bool) else d))' "$json" "$path" 2>/dev/null
  else
    echo "hook: install jq (or python3) so the Claude Code hooks can read their input" >&2
    return 1
  fi
}

# json_or_block <json> <path>: like json_get, but a guard hook blocks (exit 2) when the input can't be
# parsed, instead of reading it as "no command / no file" and allowing the action.
json_or_block() {
  local v
  if ! v="$(json_get "$1" "$2")"; then
    echo "Blocked: this guard hook couldn't parse its input, so it can't tell whether the action is safe." >&2
    exit 2
  fi
  printf '%s' "$v"
}

# Path relative to the project root, with forward slashes (works on Windows Git Bash too).
# Windows paths can come as C:\x, c:/x or /c/x, so the root prefix is compared case-insensitively
# in all three forms, and "./" and "dir/../" segments are folded so they can't dodge a pattern.
rel_path() {
  local p="${1//\\//}" root="${CLAUDE_PROJECT_DIR:-$PWD}"
  root="${root//\\//}"
  root="${root%/}"
  local candidates=("$root")
  if [[ "$root" =~ ^([A-Za-z]):(/.*)$ ]]; then
    candidates+=("/${BASH_REMATCH[1],,}${BASH_REMATCH[2]}")
  elif [[ "$root" =~ ^/([A-Za-z])(/.*)$ ]]; then
    candidates+=("${BASH_REMATCH[1]}:${BASH_REMATCH[2]}")
  fi
  local c lp="${p,,}"
  for c in "${candidates[@]}"; do
    if [[ "$lp" == "${c,,}/"* ]]; then p="${p:${#c}+1}"; break; fi
  done
  while [[ "$p" == ./* ]]; do p="${p#./}"; done
  p="${p//\/.\///}"
  while [[ "$p" =~ (^|/)([^/]+)/\.\./ ]] && [ "${BASH_REMATCH[2]}" != ".." ]; do
    p="${p/"${BASH_REMATCH[0]}"/${BASH_REMATCH[1]}}"
  done
  printf '%s' "$p"
}
