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
rel_path() {
  local p="${1//\\//}" root="${CLAUDE_PROJECT_DIR//\\//}"
  p="${p#"$root"/}"
  printf '%s' "$p"
}
