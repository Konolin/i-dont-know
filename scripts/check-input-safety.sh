#!/usr/bin/env bash
# Fails on code that lets outside input change what the app does (see `kmp-conventions` → Input safety).
#   ./scripts/check-input-safety.sh                 check addons/, core/, composeApp/, androidApp/, iosApp/
#   ./scripts/check-input-safety.sh <file>...       check only these files (used by the format hook)
# Checks:
#   - SQL built from strings: interpolation ("... $x"), concatenation ("..." + x) or append("SELECT ...")
#     in SQL text, and execSQL/RoomRawQuery/SimpleSQLiteQuery called with a non-literal query.
#   - @RawQuery without a "// sql-reviewed: <why the args are bound>" comment on the same line.
#   - WebView / WKWebView (the app shows no web content).
#   - Ways in from other apps: deep links (<data android:scheme>), exported providers/receivers/services,
#     more than one exported activity, allowBackup not "false", iOS custom URL schemes.
#   - Android data extraction rules: referenced by the app manifest, which exclude every domain in all three transfer sections.
# Only production source sets are scanned for Kotlin; tests may build SQL freely.
# Output: one "path:line: [rule] message" per violation. Exit 1 if any.
# Silence one line with "input-safety-ignore: <reason>" in a comment on that line.
set -uo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
cd "$root" || exit 2
[ -f scripts/kotlin-code.awk ] || { echo "scripts/kotlin-code.awk is missing" >&2; exit 2; }

if [ $# -gt 0 ]; then
  files=("$@")
else
  mapfile -t files < <(find addons core composeApp androidApp iosApp \
    \( -name '*.kt' -o -name '*.swift' -o -name AndroidManifest.xml -o -name Info.plist -o -path '*/res/xml/*.xml' \) \
    -not -path '*/build/*' 2>/dev/null)
fi

fail=0
violation() { echo "$1:$2: [$3] $4"; fail=1; }

# Uppercase SQL words as they appear in query text. UI text is never hard-coded (string resources),
# so uppercase keywords inside a Kotlin string literal are almost always SQL.
SQL='(SELECT|INSERT|UPDATE|DELETE|REPLACE|CREATE|DROP|ALTER|PRAGMA|WHERE|FROM|VALUES|ORDER BY|GROUP BY|LIMIT|JOIN|SET)'

# Calls that take the SQL text itself: androidx.sqlite and Room 3 (prepare, usePrepared, execSQL, executeSQL,
# RoomRawQuery) and the old Android API. "prepare" only on a database receiver: MediaRecorder has one too.
QUERY_API='(^|[^A-Za-z_])(execSQL|executeSQL|(connection|conn|db|database|it)\\.prepare|usePrepared|rawQuery|RoomRawQuery|SimpleSQLiteQuery|compileStatement)'

check_kotlin() { # $1 = relative path
  local rel="$1"
  # awk tracks """raw strings""" across lines so multi-line queries are checked too.
  # Comments are blanked first (kotlin-code.awk), so KDoc may name a forbidden API.
  local code; code="$(awk -f scripts/kotlin-code.awk "$rel")" || return 2
  awk -v SQL="$SQL" -v QUERY_API="$QUERY_API" '
    # Uppercase keywords anywhere, or a literal that starts like a statement in any case ("select ...").
    function sqlish(s) { return s ~ ("(^|[^A-Za-z_])" SQL "([^A-Za-z_]|$)") || tolower(s) ~ /"[[:space:]]*(select[[:space:]].*[[:space:]]from|insert[[:space:]]+into|update[[:space:]]+[^[:space:]]+[[:space:]]+set|delete[[:space:]]+from|create[[:space:]]+(table|index)|drop[[:space:]]+table|alter[[:space:]]+table|pragma)[[:space:]]/ }
    function report(rule, msg) { printf "%d\t%s\t%s\n", NR, rule, msg }
    /input-safety-ignore/ { next }
    {
      line = $0
      sub(/^[[:space:]]*\/\/.*/, "", line)          # whole-line comments
      if (line == "") next
      nraw = gsub(/"""/, "\"\"\"", line)
      if (inraw || nraw > 0) {
        # Inside or starting a raw string: remember whether it holds SQL.
        if (sqlish(line) || tolower(line) ~ /^(.*""")?[[:space:]]*(select|insert[[:space:]]+into|update|delete[[:space:]]+from)([[:space:]]|$)/) rawsql = 1
        if (rawsql && line ~ /\$(\{|[A-Za-z_])/) report("sql-interpolation", "string template in SQL text. Bind it as a :param (@Query) or a ? argument instead.")
        if (nraw % 2 == 1) { inraw = !inraw; if (!inraw) rawsql = 0 }
        if (inraw) next
      }
      # One-line string literals that look like SQL.
      if (line ~ /"[^"]*"/) {
        tmp = line; lits = ""
        while (match(tmp, /"([^"\\]|\\.)*"/)) { lits = lits " " substr(tmp, RSTART, RLENGTH); tmp = substr(tmp, RSTART + RLENGTH) }
        if (sqlish(lits)) {
          if (lits ~ /\$(\{|[A-Za-z_])/) report("sql-interpolation", "string template in SQL text. Bind it as a :param (@Query) or a ? argument instead.")
          if (line ~ /"[[:space:]]*\+/ || line ~ /\+[[:space:]]*"/) report("sql-concatenation", "SQL text built with +. Use a constant query with bound arguments.")
          if (line ~ /(append|appendLine)\([[:space:]]*"/) report("sql-builder", "SQL text built with a StringBuilder. Use a constant query with bound arguments.")
        }
      }
      # Query APIs that take the SQL text itself: it must be a literal or a CONSTANT.
      # A call split after "(" is judged with its next line. Declarations ("fun execSQL(sql: String)") are not calls.
      call = line
      gsub(/(^|[^A-Za-z_])fun[[:space:]]+(execSQL|executeSQL|prepare|usePrepared|rawQuery|compileStatement)\(/, " decl(", call)
      if (open_call != "") { call = open_call call; open_call = "" }
      if (call ~ (QUERY_API "\\([[:space:]]*$")) open_call = call
      else {
        gsub(/\([[:space:]]*(sql|query)[[:space:]]*=[[:space:]]*/, "(", call)
        if (call ~ (QUERY_API "\\([[:space:]]*[a-z]") || call ~ (QUERY_API "\\([^)]*(\\+|\\$\\{|\\$[A-Za-z_])"))
          report("sql-non-literal", "query text comes from a variable. Pass a literal or a const val; put values in bind arguments.")
      }
      if (line ~ /@RawQuery/ && line !~ /sql-reviewed:/)
        report("raw-query", "@RawQuery needs \"// sql-reviewed: <why every value is bound>\" on this line. Prefer @Query.")
      if (line ~ /(android\.webkit\.WebView|platform\.WebKit|WKWebView)/)
        report("no-webview", "WebView. The app shows no web content; use Compose instead.")
    }
  ' <<<"$code" | while IFS=$'\t' read -r n rule msg; do echo "$rel:$n: [$rule] $msg"; done
}

check_manifest() { # $1 = relative path. Tags can span lines, so read each whole tag.
  local rel="$1" app=0
  [[ "$rel" == androidApp/src/main/* ]] && app=1   # only the app's main manifest decides about backup
  awk -v APP="$app" '
    BEGIN { RS = "<"; exported_activities = 0 }
    NR > 1 {
      tag = $0; line = start; start += gsub(/\n/, "\n", tag)
      if (tag ~ /input-safety-ignore/) next
      if (tag ~ /^!--/) { in_comment = (tag !~ /-->/); next }
      if (in_comment) { if (tag ~ /-->/) in_comment = 0; next }
      if (tag ~ /^data[[:space:]]/ && tag ~ /android:scheme/) printf "%d\tno-deep-links\ta deep link (<data android:scheme>) lets any app or web page open this screen with chosen input. Not allowed in v1.\n", line
      if (tag ~ /^(provider|receiver|service)[[:space:]]/ && tag ~ /android:exported="true"/) printf "%d\tnot-exported\tother apps can call this component. Set android:exported=\"false\".\n", line
      if (tag ~ /^activity(-alias)?[[:space:]]/ && tag ~ /android:exported="true"/ && ++exported_activities > 1) printf "%d\tnot-exported\tonly the launcher activity may be exported.\n", line
      if (APP && tag ~ /^application[[:space:]>]/ && tag !~ /android:allowBackup=/) printf "%d\tno-backup\tandroid:allowBackup is missing and defaults to true. Set it to false (ADR-0012).\n", line
      if (APP && tag ~ /^application[[:space:]>]/ && tag !~ /android:dataExtractionRules=/) printf "%d\tno-backup\tandroid:dataExtractionRules is missing. Without it, phone-to-phone transfer stays on (spec 000 AC-35).\n", line
      if (tag ~ /android:allowBackup="true"/) printf "%d\tno-backup\tallowBackup must be false (ADR-0012).\n", line
    }
    { if (NR == 1) start = 1 + gsub(/\n/, "\n", $0) }
  ' "$rel" | while IFS=$'\t' read -r n rule msg; do echo "$rel:$n: [$rule] $msg"; done
}

out=""
for f in "${files[@]}"; do
  rel="${f//\\//}"
  rel="${rel#"$root"/}"
  # Absolute paths in another form (/c/x vs C:/x, symlinks) would otherwise skip every path rule.
  case "$rel" in /*|[A-Za-z]:/*) rel="$(realpath --relative-to="$(realpath "$root")" "$(realpath "$f")" 2>/dev/null || echo "$rel")" ;; esac
  [ -f "$rel" ] || continue
  case "$rel" in
    */src/*Main/*.kt|*/src/main/*.kt)
      found="$(check_kotlin "$rel")" || { echo "could not scan $rel (awk failed)" >&2; exit 2; }
      out+="$found"$'\n' ;;
    *.swift)
      while IFS=: read -r n line; do
        case "$line" in *input-safety-ignore*) continue ;; esac
        out+="$rel:$n: [no-webview] WebView. The app shows no web content."$'\n'
      done < <(grep -nE '^[[:space:]]*import[[:space:]]+WebKit|WKWebView' "$rel") ;;
    */AndroidManifest.xml) out+="$(check_manifest "$rel")"$'\n' ;;
    */res/xml/*.xml)
      grep -q '<data-extraction-rules' "$rel" || continue
      while read -r section domain; do
        out+="$rel:1: [no-backup] <$section> doesn't exclude the domain \"$domain\", so that data can leave the phone (spec 000 AC-35)."$'\n'
      done < <(tr '\n' ' ' < "$rel" | awk '
        BEGIN { RS = "<"; nd = split("root file database sharedpref external device_root device_file device_database device_sharedpref", D, " ")
                ns = split("cloud-backup device-transfer cross-platform-transfer", S, " ") }
        /^!--/ { comment = 1 }
        comment { if (/-->/) comment = 0; next }
        /^(cloud-backup|device-transfer|cross-platform-transfer)[[:space:]>\/]/ { cur = $1; sub(/[>\/].*/, "", cur) }
        /^\/(cloud-backup|device-transfer|cross-platform-transfer)/ { cur = "" }
        cur != "" && /^exclude[[:space:]]/ && match($0, /domain="[^"]*"/) { seen[cur, substr($0, RSTART + 8, RLENGTH - 9)] = 1 }
        END { for (s = 1; s <= ns; s++) for (d = 1; d <= nd; d++) if (!((S[s], D[d]) in seen)) print S[s], D[d] }') ;;
    */Info.plist)
      while IFS=: read -r n line; do
        out+="$rel:$n: [no-deep-links] custom URL scheme lets any app or web page open the app with chosen input. Not allowed in v1."$'\n'
      done < <(grep -nE 'CFBundleURLTypes' "$rel") ;;
  esac
done

out="$(grep -v '^$' <<<"$out")"
if [ -n "$out" ]; then
  echo "$out"
  echo "Input safety rules: see .claude/skills/kmp-conventions/SKILL.md → Input safety (silence one line with input-safety-ignore: <reason>)."
  exit 1
fi
exit 0
