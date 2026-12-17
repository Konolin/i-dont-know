#!/usr/bin/env bash
# Tests for the Claude Code guard hooks and the check scripts. Each case feeds a hook the JSON
# Claude Code would send (or a check script a small fixture file) and asserts allow, ask or block.
# Includes the bypasses found in the 2026-12-16 audit, so they stay fixed.
#   ./scripts/test-hooks.sh        exit 1 if any case fails
# Needs jq (like the hooks). Runs in CI.
set -uo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
cd "$root" || exit 2
hooks="$root/.claude/hooks"
export CLAUDE_PROJECT_DIR="$root"

pass=0; fail=0
ok()  { pass=$((pass + 1)); }
bad() { fail=$((fail + 1)); echo "FAIL: $1"; }

# decision <hook> <json> [args...] -> allow | ask | deny (exit 0 with JSON) | block (exit 2)
decision() {
  local hook="$1" json="$2"; shift 2
  local out code
  out="$(printf '%s' "$json" | "$hooks/$hook" "$@" 2>/dev/null)"; code=$?
  if [ $code -eq 2 ]; then echo block; return; fi
  case "$out" in
    *'"permissionDecision":"deny"'*) echo deny ;;
    *'"permissionDecision":"ask"'*) echo ask ;;
    *) [ $code -eq 0 ] && echo allow || echo "error-$code" ;;
  esac
}
bash_json() { jq -cn --arg c "$1" '{tool_name:"Bash",tool_input:{command:$c}}'; }
edit_json() { jq -cn --arg f "$1" '{tool_name:"Edit",tool_input:{file_path:$f}}'; }

expect() { # expect <want> <label> <hook> <json> [args...]
  local want="$1" label="$2"; shift 2
  local got; got="$(decision "$@")"
  if [ "$got" = "$want" ]; then ok; else bad "$label: expected $want, got $got"; fi
}

# --- protect-files.sh: edits ----------------------------------------------------------------------
expect deny  "edit workflow"            protect-files.sh "$(edit_json "$root/.github/workflows/ci.yml")"
expect deny  "edit workflow via ../"    protect-files.sh "$(edit_json "$root/docs/../.github/workflows/ci.yml")"
expect deny  "edit constitution"        protect-files.sh "$(edit_json "$root/docs/constitution.md")"
expect deny  "edit keystore"            protect-files.sh "$(edit_json "$root/app/release.jks")"
expect ask   "edit settings.json"       protect-files.sh "$(edit_json "$root/.claude/settings.json")"
expect allow "edit a doc"               protect-files.sh "$(edit_json "$root/docs/decisions/register.md")"
expect block "unparseable input"        protect-files.sh '{"tool_input": '
# No jq and no python3 on PATH: the guard must block, not allow.
nopath="$(printf '%s' "$(edit_json "$root/.github/workflows/ci.yml")" | env PATH=/nonexistent "$BASH" "$hooks/protect-files.sh" >/dev/null 2>&1; echo $?)"
[ "$nopath" = 2 ] && ok || bad "protect-files.sh without jq/python3: expected exit 2, got $nopath"

# --- protect-files.sh: shell writes ---------------------------------------------------------------
expect deny  "redirect into workflow"   protect-files.sh "$(bash_json 'echo x > .github/workflows/ci.yml')"
expect deny  "sed -i workflow"          protect-files.sh "$(bash_json 'sed -i s/a/b/ .github/workflows/ci.yml')"
expect deny  "rm -fr workflows dir"     protect-files.sh "$(bash_json 'rm -fr .github/workflows')"
expect deny  "python -c write"          protect-files.sh "$(bash_json "python3 -c \"open('.github/workflows/ci.yml','w')\"")"
expect deny  "git apply patch"          protect-files.sh "$(bash_json 'git apply change.diff # .github/workflows/ci.yml')"
expect deny  "cat a keystore"           protect-files.sh "$(bash_json 'cat upload.jks')"
expect ask   "curl"                     protect-files.sh "$(bash_json 'curl https://example.com')"
expect ask   "gh issue comment"         protect-files.sh "$(bash_json 'gh issue comment 8 --body hi')"
expect ask   "gh api write"             protect-files.sh "$(bash_json 'gh api repos/o/r/issues -f title=x')"
expect allow "gh issue view"            protect-files.sh "$(bash_json 'gh issue view 8')"
expect allow "read a workflow"          protect-files.sh "$(bash_json 'cat .github/workflows/ci.yml')"
expect allow "git status"               protect-files.sh "$(bash_json 'git status')"

# --- bash-allowlist.sh ----------------------------------------------------------------------------
allow=("git diff" "git log" "git branch")
expect allow "allowed prefix"           bash-allowlist.sh "$(bash_json 'git diff main...HEAD')" "${allow[@]}"
expect block "other command"            bash-allowlist.sh "$(bash_json 'curl x')" "${allow[@]}"
expect block "chained"                  bash-allowlist.sh "$(bash_json 'git diff && curl x')" "${allow[@]}"
expect block "newline second command"   bash-allowlist.sh "$(bash_json $'git diff HEAD\ncurl x')" "${allow[@]}"
expect block "git diff --output"        bash-allowlist.sh "$(bash_json 'git diff --output=/tmp/x')" "${allow[@]}"
expect block "git branch -D"            bash-allowlist.sh "$(bash_json 'git branch -D main')" "${allow[@]}"
expect allow "git branch list"          bash-allowlist.sh "$(bash_json 'git branch --list')" "${allow[@]}"
expect block "unparseable input"        bash-allowlist.sh 'nope' "${allow[@]}"

# --- path-allowlist.sh ----------------------------------------------------------------------------
expect allow "test file"                path-allowlist.sh "$(edit_json "$root/core/storage/src/commonTest/A.kt")" '(^|/)src/[A-Za-z0-9]+Test/'
expect block "main file"                path-allowlist.sh "$(edit_json "$root/core/storage/src/commonMain/A.kt")" '(^|/)src/[A-Za-z0-9]+Test/'

# --- require-tests-on-commit.sh (needs a repo with a staged main-only change) ------------------------
tmp="$(mktemp -d)"; trap 'rm -rf "$tmp"' EXIT
(
  cd "$tmp" && git init -q && mkdir -p m/src/commonMain && echo 'fun a() = 1' > m/src/commonMain/A.kt \
    && git add . >/dev/null
)
CLAUDE_PROJECT_DIR="$tmp" expect block "commit without tests"    require-tests-on-commit.sh "$(bash_json 'git commit -m "add a"')"
CLAUDE_PROJECT_DIR="$tmp" expect block "git -c commit"           require-tests-on-commit.sh "$(bash_json 'git -c user.name=x commit -m "add a"')"
CLAUDE_PROJECT_DIR="$tmp" expect block "[no-tests] in a comment" require-tests-on-commit.sh "$(bash_json 'git commit -m "add a" # [no-tests]')"
CLAUDE_PROJECT_DIR="$tmp" expect allow "[no-tests] in message"   require-tests-on-commit.sh "$(bash_json 'git commit -m "[no-tests] generated file"')"
CLAUDE_PROJECT_DIR="$tmp" expect allow "not a commit"            require-tests-on-commit.sh "$(bash_json 'git status')"

# --- check scripts on fixtures --------------------------------------------------------------------
# check_hits <script> <rule> <path under a temp copy> <content>: the rule must fire on that file.
fixture_root="$tmp/repo"; mkdir -p "$fixture_root/scripts"; cp "$root"/scripts/check-*.sh "$fixture_root/scripts/"
check_hits() {
  local script="$1" rule="$2" path="$3" content="$4"
  mkdir -p "$fixture_root/$(dirname "$path")"; printf '%s\n' "$content" > "$fixture_root/$path"
  local out; out="$(cd "$fixture_root" && "./scripts/$script" "$path" 2>&1)"
  if grep -q "\[$rule\]" <<<"$out"; then ok; else bad "$script should report [$rule] for $path"; fi
  rm -f "$fixture_root/$path"
}
check_clean() {
  local script="$1" path="$2" content="$3"
  mkdir -p "$fixture_root/$(dirname "$path")"; printf '%s\n' "$content" > "$fixture_root/$path"
  if (cd "$fixture_root" && "./scripts/$script" "$path" >/dev/null 2>&1); then ok; else bad "$script should pass $path"; fi
  rm -f "$fixture_root/$path"
}
A=addons/bowel/src/commonMain/kotlin/app/addons/bowel
check_hits  check-architecture.sh addon-to-addon "$A/ui/X.kt" $'package app.addons.bowel.ui\nimport app.addons.meals.domain.Meal'
check_hits  check-architecture.sh addon-to-addon "$A/ui/Y.kt" $'package addons.bowel.ui\nimport addons.meals.domain.Meal'
check_hits  check-architecture.sh ui-to-data     "$A/ui/Z.kt" $'package app.addons.bowel.ui\nimport app.addons.bowel.data.EntryEntity'
check_clean check-architecture.sh                "$A/ui/W.kt" $'package app.addons.bowel.ui\nimport app.addons.bowel.domain.Entry'
check_hits  check-input-safety.sh sql-concatenation "$A/data/Q.kt" $'val q = "SELECT * FROM t WHERE id = \'" + id + "\'"'
check_hits  check-input-safety.sh sql-concatenation "$A/data/R.kt" $'val q = "select * from t where id = \'" + id + "\'"'
check_hits  check-input-safety.sh sql-non-literal   "$A/data/S.kt" $'db.execSQL(QUERY_PREFIX + id)'
check_clean check-input-safety.sh                   "$A/data/T.kt" $'@Query("SELECT * FROM entry WHERE id = :id")'

# check-offline.sh scans the whole tree, so give it its own copy with one offending file each time.
offline_hits() {
  local label="$1" path="$2" content="$3" d="$tmp/offline"
  rm -rf "$d"; mkdir -p "$d/scripts" "$d/$(dirname "$path")"; cp "$root/scripts/check-offline.sh" "$d/scripts/"
  printf '%s\n' "$content" > "$d/$path"
  if (cd "$d" && ./scripts/check-offline.sh >/dev/null 2>&1); then bad "check-offline.sh should fail: $label"; else ok; fi
}
offline_hits "ktor import"            core/x/src/commonMain/A.kt  'import io.ktor.client.HttpClient'
offline_hits "Foundation wildcard"    core/x/src/iosMain/A.kt     $'import platform.Foundation.*\nval s = NSURLSession.sharedSession'
offline_hits "fully qualified URL"    core/x/src/androidMain/A.kt 'val t = java.net.URL("https://x").readText()'
offline_hits "INTERNET permission"    composeApp/src/androidMain/AndroidManifest.xml '<uses-permission android:name="android.permission.INTERNET"/>'

echo "hook and check tests: $pass passed, $fail failed"
[ $fail -eq 0 ]
