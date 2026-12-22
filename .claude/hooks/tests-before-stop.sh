#!/usr/bin/env bash
# Stop: if Kotlin files changed since the last green run, run the unit tests of the changed
# Gradle modules only. On failure, block the stop so Claude keeps working on the fix.
set -uo pipefail
source "${0%/*}/lib.sh" || exit 2

input="$(cat)"
# Avoid loops: if this Stop was already caused by this hook, let Claude stop.
[ "$(json_get "$input" stop_hook_active)" = "true" ] && exit 0

cd "${CLAUDE_PROJECT_DIR:-.}" || exit 0
[ -x ./gradlew ] || exit 0   # no Gradle project yet

changed="$( { git diff --name-only HEAD 2>/dev/null; git ls-files --others --exclude-standard 2>/dev/null; } \
  | grep -E '\.(kt|kts)$' | sort -u)"
[ -z "$changed" ] && exit 0

cache_dir=".claude/.cache"; mkdir -p "$cache_dir"
fingerprint="$(git diff HEAD -- $changed 2>/dev/null | cksum)-$(cat $changed 2>/dev/null | cksum)"
[ "$(cat "$cache_dir/last-green" 2>/dev/null)" = "$fingerprint" ] && exit 0

# Map each changed file to its Gradle module (nearest dir with build.gradle.kts).
tasks=()
for f in $changed; do
  d="$(dirname "$f")"
  while [ "$d" != "." ] && [ ! -f "$d/build.gradle.kts" ]; do d="$(dirname "$d")"; done
  [ "$d" = "." ] && continue
  case "$d" in build-logic*) continue ;; esac
  module=":${d//\//:}"
  # Every module has a jvm() target for its tests, set by a convention plugin (ADR-0022), except the Android entry
  # point, which holds no logic.
  [ "$d" = androidApp ] && continue
  task="$module:jvmTest"
  tasks+=("$task")
done
[ ${#tasks[@]} -eq 0 ] && exit 0
mapfile -t tasks < <(printf '%s\n' "${tasks[@]}" | sort -u)

if out="$(./gradlew --daemon --build-cache --quiet "${tasks[@]}" 2>&1)"; then
  echo "$fingerprint" > "$cache_dir/last-green"
  exit 0
fi
detail="$(grep -E 'FAILED|Test.*>|Exception|Error|e: ' <<<"$out" | head -40)"
[ -n "$detail" ] || detail="$(tail -n 20 <<<"$out")"   # e.g. "Cannot locate tasks that match …"
# JSON, not exit 2: on Stop, Claude Code ignores exit 2 when stderr contains "No such file" (hooks reference,
# "Exit code output"), and a failing test can print that.
reason="Unit tests failed for: ${tasks[*]}. Fix them before finishing."$'\n'"$detail"
json="$(jq -cn --arg r "$reason" '{decision:"block",reason:$r}' 2>/dev/null)"
[ -n "$json" ] || json="$(python3 -c 'import json,sys; print(json.dumps({"decision":"block","reason":sys.argv[1]}))' "$reason" 2>/dev/null)"
[ -n "$json" ] || { echo "$reason" >&2; exit 2; }   # no working JSON tool
echo "$json"
exit 0
