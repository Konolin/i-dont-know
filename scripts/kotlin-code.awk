# Prints Kotlin source with comments blanked, one output line per input line, so the check scripts
# don't fire on KDoc or comments that only name a forbidden API. String literals are kept.
# With -v blank=1 (check-tests.sh, which counts braces) the text inside strings, characters and `names` goes too, and a line
# that held only a comment becomes "//", so it doesn't look like an empty line.
# A line comment that silences or reviews a rule is kept (the scripts look for those markers).
# mode: "c" code, "s" string, "r" raw string. "${" inside a string opens code again, so the outer mode goes on a
# stack until its "}" ("${mime("image/*")}" must not start a comment).
BEGIN { mode = "c"; sp = 0; depth = 0 }
{
  out = ""; n = length($0); i = 1
  while (i <= n) {
    c = substr($0, i, 1); two = substr($0, i, 2); three = substr($0, i, 3)
    if (depth > 0) {
      if (two == "*/") { depth--; i += 2 } else if (two == "/*") { depth++; i += 2 } else i++
      continue
    }
    if (mode != "c") {
      if (two == "${") { stack[++sp] = mode; braces[sp] = 0; mode = "c"; out = out two; i += 2; continue }
      if (mode == "s" && c == "\\") { if (!blank) out = out two; i += 2; continue }
      if (mode == "s" && c == "\"") mode = "c"
      if (mode == "r" && three == "\"\"\"") {
        while (substr($0, i, 1) == "\"") { out = out "\""; i++ }   # a raw string may end in more than three quotes
        mode = "c"; continue
      }
      if (!blank || (mode == "c" && c == "\"")) out = out c
      i++; continue
    }
    if (c == "`" && match(substr($0, i), /^`[^`]*`/)) { out = out (blank ? "name" : substr($0, i, RLENGTH)); i += RLENGTH; continue }
    if (three == "\"\"\"") { mode = "r"; out = out three; i += 3; continue }
    if (c == "\"") { mode = "s"; out = out c; i++; continue }
    if (c == "'" && match(substr($0, i), /^'(\\[^']+|\\'|[^'\\])'/)) { out = out (blank ? "0" : substr($0, i, RLENGTH)); i += RLENGTH; continue }
    if (two == "//") {
      rest = substr($0, i)
      if (rest ~ /arch-ignore|smell-ok|test-ok:|input-safety-ignore|sql-reviewed:|i18n-ignore/) out = out rest
      break
    }
    if (two == "/*") { depth = 1; i += 2; continue }
    if (sp > 0 && c == "{") braces[sp]++
    if (sp > 0 && c == "}") { if (braces[sp] == 0) mode = stack[sp--]; else braces[sp]-- }
    out = out c; i++
  }
  if (mode == "s") mode = "c"   # a plain string never spans lines
  if (blank && out ~ /^[ \t]*$/ && $0 !~ /^[ \t]*$/) out = "//"
  print out
}
