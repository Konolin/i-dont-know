#!/usr/bin/env bash
# Stop: if Kotlin files changed since the last green run, run the unit tests of the changed
# Gradle modules only. On failure, exit 2 so Claude keeps working on the fix.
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
  build="$d/build.gradle.kts"
  # TODO: revisit once the convention plugins exist; ideally each module exposes one "unitTest" task.
  if grep -q 'jvm(' "$build"; then task="$module:jvmTest"
  elif grep -Eq 'androidLibrary|kotlin\.multiplatform\.library' "$build"; then task="$module:testAndroidHostTest"
  else task="$module:testDebugUnitTest"; fi
  tasks+=("$task")
done
[ ${#tasks[@]} -eq 0 ] && exit 0
mapfile -t tasks < <(printf '%s\n' "${tasks[@]}" | sort -u)

if out="$(./gradlew --daemon --build-cache --quiet "${tasks[@]}" 2>&1)"; then
  echo "$fingerprint" > "$cache_dir/last-green"
  exit 0
fi
echo "Unit tests failed for: ${tasks[*]}. Fix them before finishing." >&2
echo "$out" | grep -E 'FAILED|Test.*>|Exception|Error|e: ' | head -40 >&2
exit 2
