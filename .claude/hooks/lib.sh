#!/usr/bin/env bash
# Shared helpers for the hook scripts. Sourced, not executed.
# Needs jq (preferred) or python3 to read the hook's JSON input.

# json_get <json> <dotted.path>  -> prints the value or an empty string
json_get() {
  local json="$1" path="$2"
  if command -v jq >/dev/null 2>&1; then
    jq -r ".${path} // empty" <<<"$json"
  elif command -v python3 >/dev/null 2>&1; then
    python3 -c 'import json,sys
d=json.loads(sys.argv[1])
for k in sys.argv[2].split("."):
    d=d.get(k) if isinstance(d,dict) else None
print("" if d is None else (str(d).lower() if isinstance(d,bool) else d))' "$json" "$path"
  else
    echo "hook: install jq (or python3) so the Claude Code hooks can read their input" >&2
    return 1
  fi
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
