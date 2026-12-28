#!/usr/bin/env bash
# Tests that can't fail, or that check something other than this app (DEC-0013, `testing-kmp` → Tests not to write).
# Reads test source sets (src/*Test/) and core/testing, which holds the shared suites. A line can be silenced with
# "// test-ok: <reason>" on the @Test or fun line, or on the reported line.
#   ./scripts/check-tests.sh                 check every test file under addons/, core/, composeApp/, androidApp/
#   ./scripts/check-tests.sh <file.kt>...    check only these files (used by the format hook)
# Rules: no-check (a @Test that checks nothing), weak-check (only "isn't null" or a constant), same-value (compares a
# value with itself), mocking-library, real-waiting (Thread.sleep, runBlocking), ignored-without-reason.
# A helper that checks something counts when its name starts with assert, verify or waitUntil. It reads text, so it misses
# an expected value that is computed or repeated in another form; review looks for those.
# Output: one "path:line: [rule] message" per hit. Exit 1 if any.
set -uo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
cd "$root" || exit 2
[ -f scripts/kotlin-code.awk ] || { echo "scripts/kotlin-code.awk is missing" >&2; exit 2; }

if [ $# -gt 0 ]; then
  files=("$@")
else
  mapfile -d '' -t files < <(find addons core composeApp androidApp -name '*.kt' -not -path '*/build/*' -print0 2>/dev/null)
fi

fail=0
hit() { echo "$1:$2: [$3] $4"; fail=1; }

grep_rule() {   # <file> <rule> <message> <ERE>; searches $code, the file without its comments
  local n line
  while IFS=: read -r n line; do
    case "$line" in *"// test-ok:"*) continue ;; esac
    hit "$1" "$n" "$2" "$3"
  done < <(grep -nE "$4" <<<"$code")
}

for f in "${files[@]}"; do
  rel="${f//\\//}"
  rel="${rel#"$root"/}"
  [ -f "$rel" ] || continue
  case "$rel" in *.kt) ;; *) continue ;; esac
  [[ "$rel" =~ /src/([A-Za-z0-9]+Test|test)/|(^|/)core/testing/ ]] || continue

  code="$(awk -f scripts/kotlin-code.awk "$rel")" || { echo "could not scan $rel (awk failed)" >&2; exit 2; }

  grep_rule "$rel" mocking-library "mocking library. Use the real class, or a hand-written fake for a phone feature." \
    '^[[:space:]]*import[[:space:]]+(io\.mockk|org\.mockito|dev\.mokkery|org\.kodein\.mock|io\.mockative)\.'
  grep_rule "$rel" real-waiting "real waiting makes tests slow and flaky. Use runTest with virtual time, or waitUntil… in a UI test." \
    '\bThread\.sleep[[:space:]]*\(|\brunBlocking\b[[:space:]]*[({<]'
  grep_rule "$rel" same-value "compares a value with itself, so it always passes." \
    '\b(assertEquals|assertSame|assertContentEquals)[[:space:]]*\([[:space:]]*([A-Za-z0-9_.]+)[[:space:]]*,[[:space:]]*\2[[:space:]]*[,)]'

  # kotlin.test's @Ignore takes no text, so the reason is a comment, which is read from the file itself.
  while IFS=: read -r n _; do
    sed -n "${n}p" "$rel" | grep -qE '//[[:space:]]*[^[:space:]]|@(Ignore|Disabled)\("[^"]+"\)' && continue
    hit "$rel" "$n" ignored-without-reason 'ignored test without a reason. Write "@Ignore // <reason and issue>".'
  done < <(grep -nE '(^|[[:space:]])@(Ignore|Disabled)([^A-Za-z]|$)' <<<"$code")

  # One @Test function at a time. A body in braces ends when they close; an expression body ("fun a() = …") ends at an
  # empty line, the next declaration or the end of the class.
  bare="$(awk -v blank=1 -f scripts/kotlin-code.awk "$rel")" || { echo "could not scan $rel (awk failed)" >&2; exit 2; }
  while IFS=: read -r n rule; do
    case "$rule" in
      no-check) hit "$rel" "$n" no-check "this test checks nothing, so it only fails on a crash. Assert what the user or the database should show." ;;
      weak-check) hit "$rel" "$n" weak-check "this test only checks that something isn't null, or a constant. Assert the expected value." ;;
      *) echo "could not scan $rel" >&2; exit 2 ;;
    esac
  done < <(awk '
    function report() {
      if (!silent && !strong) print start ":" (weak ? "weak-check" : "no-check")
      inside = 0; pending = 0
    }
    {
      marked = ($0 ~ /\/\/ test-ok:/); empty = ($0 ~ /^[ \t]*$/)
      line = $0; sub(/\/\/.*/, "", line)
      if (inside && depth == 0 && body == "=" && (empty ||
          line ~ /^[ \t]*(@|((public|private|protected|internal|override|suspend|inline|data|abstract) +)*(fun|val|var|class|object|interface) )/)) report()
      if (!inside && line ~ /(^|[^A-Za-z0-9_])@Test([^A-Za-z0-9_]|$)/) { pending = 1; silent = marked }
      if (pending && !inside && line ~ /(^|[^A-Za-z0-9_])fun[ \t]/) {
        inside = 1; start = NR; depth = 0; body = ""; strong = 0; weak = 0
        if (marked) silent = 1
        sub(/^.*[^A-Za-z0-9_]fun[ \t]+|^fun[ \t]+/, "", line)
      }
      if (!inside) next
      end = 0; n = length(line)
      for (i = 1; i <= n && !end; i++) {
        c = substr(line, i, 1)
        if (depth == 0 && body == "" && (c == "=" || c == "{")) body = c
        if (c == "{" || c == "(") depth++
        else if (c == "}" || c == ")") { depth--; if (depth < 0 || (depth == 0 && c == "}" && body == "{")) end = i }
      }
      if (end) line = substr(line, 1, end)
      if (gsub(/(^|[^A-Za-z0-9_])(assertNotNull[ \t]*[(<]|assertTrue[ \t]*\([ \t]*(true[ \t]*[,)]|[^()]*!= *null[ \t]*[,)])|assertFalse[ \t]*\([ \t]*false[ \t]*[,)])/, " ", line)) weak = 1
      if (line ~ /(^|[^A-Za-z0-9_])((assert|verify|waitUntil)([A-Z][A-Za-z0-9]*)?|expect|expectNoEvents|fail|awaitError|awaitComplete)[ \t]*[({<]/) strong = 1
      if (end) report()
    }
    END { if (inside) report() }' <<<"$bare")
done

exit "$fail"
