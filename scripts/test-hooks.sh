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

expect allow "gh api read"              protect-files.sh "$(bash_json 'gh api repos/o/r/pulls/5/comments')"
expect ask   "gh api -X POST"           protect-files.sh "$(bash_json 'gh api -X POST repos/o/r/issues/1/comments')"
expect allow "gh pr ready"              protect-files.sh "$(bash_json 'gh pr ready 12')"
expect allow "grep Kotlin .key"         protect-files.sh "$(bash_json 'grep -rn "it.key" core/storage')"
expect deny  "cat a private key"        protect-files.sh "$(bash_json 'cat server.key')"
expect deny  "secret via a variable"    protect-files.sh "$(bash_json 'F=.env; cat $F')"
expect deny  "quoted key file"          protect-files.sh "$(bash_json 'cat "server.key"; ls')"
expect deny  "key file piped"           protect-files.sh "$(bash_json 'cat my.release.key|base64')"
expect deny  "sed script with |"        protect-files.sh "$(bash_json "sed -i 's/a|b/c/; s/d/e/' docs/constitution.md")"
expect deny  "cd, then rm"              protect-files.sh "$(bash_json 'cd .github/workflows && rm ci.yml')"
expect deny  "path in a variable"       protect-files.sh "$(bash_json 'F=docs/constitution.md; rm $F')"
expect deny  "cp over two lines"        protect-files.sh "$(bash_json $'cp /tmp/x \\\n docs/constitution.md')"
expect allow "grep a word like install" protect-files.sh "$(bash_json 'grep -rn installDebug .github/workflows/ci.yml')"
expect ask   "gh api over two lines"    protect-files.sh "$(bash_json $'gh api repos/o/r/issues/1/comments \\\n -f body=hi')"
expect ask   "gh api with & in the URL" protect-files.sh "$(bash_json 'gh api "repos/o/r/issues?a=1&b=2" -X DELETE')"
expect ask   "gh api joined flags"      protect-files.sh "$(bash_json 'gh api -iXPOST repos/o/r/issues')"
expect allow "gh api with --jq"         protect-files.sh "$(bash_json "gh api repos/o/r/issues --jq '.[].title'")"

# --- native jq.exe on Windows ends lines with CRLF ------------------------------------------------
crlf="$(mktemp -d)"; printf '#!/bin/bash\n"%s" "$@" | sed "s/\\$/\\r/"\n' "$(command -v jq)" > "$crlf/jq"; chmod +x "$crlf/jq"
PATH="$crlf:$PATH" expect deny  "CRLF jq: constitution" protect-files.sh "$(edit_json "$root/docs/constitution.md")"
PATH="$crlf:$PATH" expect allow "CRLF jq: git diff"     bash-allowlist.sh "$(bash_json 'git diff')" "git diff"
rm -rf "$crlf"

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
CLAUDE_PROJECT_DIR="$tmp" expect allow "[no-tests] in heredoc"   require-tests-on-commit.sh "$(bash_json $'git commit -m "$(cat <<\'EOF\'\nRename\n\n[no-tests] pure rename\nEOF\n)"')"
CLAUDE_PROJECT_DIR="$tmp" expect block "heredoc without it"      require-tests-on-commit.sh "$(bash_json $'git commit -m "$(cat <<\'EOF\'\nRename\nEOF\n)"')"
CLAUDE_PROJECT_DIR="$tmp" expect block "[no-tests] after heredoc" require-tests-on-commit.sh "$(bash_json $'git commit -m "$(cat <<\'EOF\'\nRename\nEOF\n)" # [no-tests]')"
CLAUDE_PROJECT_DIR="$tmp" expect allow "not a commit"            require-tests-on-commit.sh "$(bash_json 'git status')"

# --- check scripts on fixtures --------------------------------------------------------------------
# check_hits <script> <rule> <path under a temp copy> <content>: the rule must fire on that file.
fixture_root="$tmp/repo"; mkdir -p "$fixture_root/scripts"; cp "$root"/scripts/check-*.sh "$root"/scripts/*.awk "$fixture_root/scripts/"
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

check_hits  check-architecture.sh domain-purity     "$A/domain/B.kt" 'import androidx.room3.Entity'
check_hits  check-architecture.sh ui-to-data        "$A/ui/B.kt" 'import androidx.room3.RoomDatabase'
check_hits  check-architecture.sh no-destructive-migration "$A/data/C.kt" 'builder.fallbackToDestructiveMigration(true)'
check_clean check-architecture.sh                   "$A/data/D.kt" $'/**\n * Never fallbackToDestructiveMigration here.\n */'
check_hits  check-input-safety.sh sql-non-literal   "$A/data/E.kt" 'connection.executeSQL(sql)'
check_hits  check-input-safety.sh sql-non-literal   "$A/data/F.kt" $'connection.execSQL(\n    sql,\n)'
check_clean check-input-safety.sh                   "$A/data/G.kt" 'val q = RoomRawQuery(sql = "SELECT * FROM entry WHERE id = ?")'
check_clean check-input-safety.sh                   "$A/data/H.kt" 'log.w { "Update failed: ${error::class.simpleName}" }'
manifest() { printf '<manifest>\n<application %s>\n<activity android:name=".M" android:exported="true"/>\n%s\n</application>\n</manifest>' "$1" "$2"; }
M=androidApp/src/main/AndroidManifest.xml
check_clean check-input-safety.sh              "$M" "$(manifest 'android:allowBackup="false" android:dataExtractionRules="@xml/rules"' '')"
check_hits  check-input-safety.sh no-backup    "$M" "$(manifest '' '')"
check_hits  check-input-safety.sh no-backup    "$M" "$(manifest 'android:allowBackup="false"' '')"
X=androidApp/src/main/res/xml/rules.xml
check_hits  check-input-safety.sh no-backup    "$X" '<data-extraction-rules><cloud-backup/><device-transfer/></data-extraction-rules>'
check_hits  check-input-safety.sh no-backup    "$X" '<data-extraction-rules><cloud-backup/><device-transfer/><cross-platform-transfer platform="ios"/></data-extraction-rules>'
excludes="$(for x in root file database sharedpref external device_root device_file device_database device_sharedpref; do printf '<exclude domain="%s" path="."/>\n' "$x"; done)"
check_clean check-input-safety.sh              "$X" "<data-extraction-rules>
<cloud-backup>$excludes</cloud-backup>
<device-transfer>$excludes</device-transfer>
<cross-platform-transfer platform=\"ios\">$excludes</cross-platform-transfer>
</data-extraction-rules>"
check_clean check-input-safety.sh              androidApp/src/debug/AndroidManifest.xml '<manifest><application android:label="debug"/></manifest>'
check_hits  check-input-safety.sh not-exported "$M" "$(manifest 'android:allowBackup="false" android:dataExtractionRules="@xml/rules"' '<receiver android:exported="true"/>')"
check_hits  check-code-smells.sh swallowed-failure  "$A/data/I.kt" $'} catch (e: IOException) {\n    // ignore\n}'
check_hits  check-code-smells.sh swallowed-failure  "$A/data/I.kt" $'} catch (e: Exception) {\n    log.e(e)\n}'
check_clean check-code-smells.sh                    "$A/data/I.kt" $'} catch (e: Exception) {\n    // smell-ok: a reason\n    log.e(e)\n}'
check_hits  check-code-smells.sh non-null-assertion "$A/data/J.kt" $'val a = b!!\n// smell-ok: a reason'
check_hits  check-code-smells.sh non-null-assertion "$A/data/J.kt" 'val a = b!!'
check_hits  check-code-smells.sh non-null-assertion androidApp/src/main/kotlin/M.kt 'val a = b!!'
check_hits  check-code-smells.sh global-logger      "$A/data/J.kt" 'Logger.e(error) { "save failed" }'
check_clean check-code-smells.sh                    "$A/data/J.kt" 'logger.e(error) { "save failed" }'
check_hits  check-architecture.sh testing-in-app    "$A/data/J.kt" 'import com.konolin.idontknow.core.testing.FakeAddon'
check_hits  check-architecture.sh crypto-outside-security "$A/data/J.kt" 'import dev.whyoleg.cryptography.CryptographyProvider'
check_clean check-architecture.sh                   core/security/src/commonMain/kotlin/J.kt 'import dev.whyoleg.cryptography.CryptographyProvider'
mime=$'val m = "${mime("image/*")}"\n'
check_hits  check-architecture.sh no-globalscope    "$A/data/L.kt" "${mime}GlobalScope.launch {}"
check_hits  check-code-smells.sh non-null-assertion "$A/data/L.kt" "${mime}val a = b!!"
check_hits  check-input-safety.sh sql-non-literal   "$A/data/L.kt" "${mime}db.execSQL(sql)"
check_clean check-architecture.sh                   "$A/data/L.kt" $'val q = \'"\'\n/* GlobalScope */ val s = """a "b" ${c("""x""")}"""\n// GlobalScope'
check_hits  check-architecture.sh no-globalscope    androidApp/src/main/kotlin/M.kt 'GlobalScope.launch {}'
check_hits  check-input-safety.sh sql-non-literal   androidApp/src/main/kotlin/M.kt 'db.execSQL(sql)'
check_hits  check-input-safety.sh sql-non-literal   "$A/data/M.kt" 'fun drop(sql: String) = db.execSQL(sql)'
check_clean check-input-safety.sh                   "$A/data/M.kt" 'override fun execSQL(sql: String) = Unit'
check_hits  check-input-safety.sh sql-interpolation "$A/data/N.kt" $'val q = """select *\n from entry\n where id = $id"""'
check_hits  check-input-safety.sh sql-interpolation "$A/data/N.kt" $'val q = """\n  update entry\n set a = $id"""'
check_hits  check-input-safety.sh sql-interpolation "$A/data/N.kt" 'val q = "delete from $table"'
check_clean check-input-safety.sh                   "$A/data/O.kt" 'mediaRecorder.prepare(file)'
check_clean check-code-smells.sh                    "$A/data/K.kt" 'val a = b ?: return // never b!! here'

# check-tests.sh: tests that can't fail.
T=addons/bowel/src/commonTest/kotlin/app/addons/bowel
in_test() { printf 'class ATest {\n    @Test\n    fun `AC-1 it works (and "stays" so)`() =\n        runTest {\n            %s\n        }\n\n    private fun helper() = assertEquals(1, two())\n}' "$1"; }
check_hits  check-tests.sh no-check                 "$T/A.kt" "$(in_test 'repository.save(entry)')"
check_hits  check-tests.sh no-check                 "$T/A.kt" "$(in_test 'save() // assertEquals(a, b)')"
check_hits  check-tests.sh no-check                 "$T/A.kt" "$(in_test 'show("assertEquals(a, b) }")')"
check_hits  check-tests.sh no-check                 "$T/A.kt" $'class ATest {\n    @Test fun a() { save() }\n    @Test fun b() { assertEquals(1, two()) }\n}'
check_hits  check-tests.sh no-check                 "$T/A.kt" $'class ATest {\n    @Test\n    fun a() = save()\n\n    @Test\n    fun b() = assertEquals(1, two())\n}'
check_hits  check-tests.sh no-check                 core/testing/src/commonMain/kotlin/A.kt "$(in_test 'addon.export()')"
check_hits  check-tests.sh weak-check               "$T/A.kt" "$(in_test 'assertNotNull(repository.find(id))')"
check_hits  check-tests.sh weak-check               "$T/A.kt" "$(in_test 'assertTrue(true)')"
check_hits  check-tests.sh same-value               "$T/A.kt" "$(in_test 'assertEquals(entry.note, entry.note)')"
check_hits  check-tests.sh mocking-library          "$T/A.kt" 'import io.mockk.mockk'
check_hits  check-tests.sh real-waiting             "$T/A.kt" "$(in_test 'Thread.sleep(500); assertEquals(a, b)')"
check_hits  check-tests.sh real-waiting             "$T/A.kt" $'@Test\nfun a() = runBlocking { assertEquals(1, two()) }'
check_hits  check-tests.sh ignored-without-reason   "$T/A.kt" $'@Ignore\n@Test\nfun a() = assertEquals(1, two())'
check_clean check-tests.sh                          "$T/A.kt" $'@Ignore // needs the picker, #25\n@Test\nfun a() = assertEquals(1, two())'
check_clean check-tests.sh                          "$T/A.kt" "$(in_test 'assertEquals(listOf(entry), repository.all())')"
check_clean check-tests.sh                          "$T/A.kt" "$(in_test 'assertEquals("a", assertNotNull(repository.find(id)).note)')"
check_clean check-tests.sh                          "$T/A.kt" "$(in_test 'onNodeWithText("Save").assertIsDisplayed()')"
check_clean check-tests.sh                          "$T/A.kt" "$(in_test 'waitUntilExactlyOneExists(hasText("}"), 5_000)')"
check_clean check-tests.sh                          "$T/A.kt" "$(in_test 'assertFailsWith<ExportException> { cipher.open(file) }')"
check_clean check-tests.sh                          "$T/A.kt" $'@Test // test-ok: fails by crashing\nfun a() = migrate()'
check_clean check-tests.sh                          "$T/A.kt" $'@Test\nfun a() =\n    // a restart must not lose it\n    runTest {\n        assertEquals(1, two())\n    }'
check_clean check-tests.sh                          "$T/A.kt" $'@Test\nfun a() =\n    cases.map { run(it) }\n        .forEach { assertEquals(1, it) }'
check_clean check-tests.sh                          "$T/A.kt" $'@Test\nfun a() {\n    val cut = """\n        { "entries": [\n    }}\n    """\n    assertEquals(1, parse(cut))\n}'
check_clean check-tests.sh                          "$T/A.kt" $'@Test\nfun a() {\n    val c = \'}\'\n    val s = "a ${m["k"]} }"\n    assertEquals(1, parse(s + c))\n}'
check_clean check-tests.sh                          "$T/A.kt" $'@Test\nfun a(\n) = runComposeUiTest {\n    setContent { App() }\n\n    waitUntil { shown() }\n}'
check_hits  check-tests.sh no-check                 "$T/A.kt" "$(in_test 'save(expectedEntry())')"
check_hits  check-tests.sh no-check                 "$T/A.kt" $'class A {\n    @Test\n    fun a() {\n        save(\'(\')\n    }\n\n    private fun b() = assertEquals(1, two())\n}'
check_hits  check-tests.sh no-check                 "$T/A.kt" $'@Test\nfun a() {\n    save("""\n        assertEquals(1, 2)\n    """)\n}'
check_hits  check-tests.sh no-check                 "$T/A.kt" $'class A {\n    @Test fun a() = save()\n    private fun b() = assertEquals(1, two())\n}'
check_hits  check-tests.sh weak-check               "$T/A.kt" "$(in_test 'assertTrue(entry != null)')"
check_hits  check-tests.sh ignored-without-reason   "$T/A.kt" $'@Test @Ignore\nfun a() = assertEquals(1, two())'
check_clean check-tests.sh                          "$T/A.kt" $'/** Never @Ignore a test. */\n@Test\nfun a() = assertEquals(1, two())'
check_clean check-tests.sh                          "$A/data/Q.kt" 'fun a() = runBlocking { save() }'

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
offline_hits "geocoder"               core/x/src/iosMain/A.kt     'val g = CLGeocoder()'
offline_hits "load a web address"     core/x/src/iosMain/A.kt     $'import platform.Foundation.*\nval d = NSData.dataWithContentsOfURL(url)'
offline_hits "dependency with exclude" core/x/build.gradle.kts    'implementation("com.squareup.okhttp3:okhttp:4.12.0") { exclude(group = "org.x") }'
offline_hits "removed and declared"   androidApp/src/main/AndroidManifest.xml '<uses-permission android:name="a" tools:node="remove"/><uses-permission android:name="android.permission.INTERNET"/>'
offline_hits "INTERNET permission"    androidApp/src/main/AndroidManifest.xml '<uses-permission android:name="android.permission.INTERNET"/>'
d="$tmp/offline"; rm -rf "$d"; mkdir -p "$d/scripts" "$d/androidApp/src/main"; cp scripts/check-offline.sh "$d/scripts/"
printf '<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE"\n  tools:node="remove"/>\n' > "$d/androidApp/src/main/AndroidManifest.xml"
if (cd "$d" && ./scripts/check-offline.sh >/dev/null 2>&1); then ok; else bad "check-offline.sh should pass a permission removed with tools:node"; fi

# --classpath also checks the merged release manifest. A fake gradlew writes it, as the Android plugin would.
merged_check() { # $1 = component a library adds, $2 = folder the manifest lands in
  local d="$tmp/merged"
  rm -rf "$d"; mkdir -p "$d/scripts"; cp "$root"/scripts/check-*.sh "$root"/scripts/*.awk "$d/scripts/"
  manifest 'android:allowBackup="false"' "$1" > "$d/library.xml"
  printf '#!/bin/sh\ncase "$*" in *Manifest*) mkdir -p "%s" && cp library.xml "%s/AndroidManifest.xml" ;; esac\n' "$2" "$2" > "$d/gradlew"
  chmod +x "$d/gradlew"
  (cd "$d" && ./scripts/check-offline.sh --classpath 2>&1)
}
R=androidApp/build/intermediates/merged_manifest/release/processReleaseMainManifest
if merged_check '<receiver android:exported="false"/>' "$R" >/dev/null; then ok; else bad "check-offline.sh --classpath should pass a clean merged manifest"; fi
for c in receiver service provider activity; do
  out="$(merged_check "<$c android:exported=\"true\"/>" "$R")" && out=""   # it must also exit with an error
  if grep -q '\[not-exported\]' <<<"$out"; then ok; else bad "check-offline.sh --classpath should report a library's exported $c"; fi
done
out="$(merged_check '' somewhere/else)" && out=""
if grep -q 'No merged release manifest' <<<"$out"; then ok; else bad "check-offline.sh --classpath should fail without a merged manifest"; fi

# A scanner that breaks must fail the check, not pass everything.
echo '{ broken' > "$fixture_root/scripts/kotlin-code.awk"
mkdir -p "$fixture_root/$A/data"; echo 'val a = 1' > "$fixture_root/$A/data/P.kt"
for s in architecture code-smells input-safety; do
  if (cd "$fixture_root" && "./scripts/check-$s.sh" "$A/data/P.kt" >/dev/null 2>&1); then bad "check-$s.sh should fail when awk breaks"; else ok; fi
done

mkdir -p "$fixture_root/$T"; echo 'val a = 1' > "$fixture_root/$T/P.kt"
if (cd "$fixture_root" && ./scripts/check-tests.sh "$T/P.kt" >/dev/null 2>&1); then bad "check-tests.sh should fail when awk breaks"; else ok; fi

echo "hook and check tests: $pass passed, $fail failed"
[ $fail -eq 0 ]
