# Prints Kotlin source with comments blanked, one output line per input line, so the check scripts
# don't fire on KDoc or comments that only name a forbidden API. String literals are kept.
# A line comment that silences or reviews a rule is kept (the scripts look for those markers).
{
  out = ""; n = length($0); i = 1; str = 0
  while (i <= n) {
    c = substr($0, i, 1); two = substr($0, i, 2); three = substr($0, i, 3)
    if (depth > 0) {
      if (two == "*/") { depth--; i += 2 } else if (two == "/*") { depth++; i += 2 } else i++
      continue
    }
    if (three == "\"\"\"" && !str) { raw = !raw; out = out three; i += 3; continue }
    if (raw) { out = out c; i++; continue }
    if (str && c == "\\") { out = out two; i += 2; continue }
    if (c == "\"") { if (substr($0, i - 1, 3) != "'\"'") str = !str; out = out c; i++; continue }
    if (!str && two == "//") {
      rest = substr($0, i)
      if (rest ~ /arch-ignore|smell-ok|input-safety-ignore|sql-reviewed:|i18n-ignore/) out = out rest
      break
    }
    if (!str && two == "/*") { depth = 1; i += 2; continue }
    out = out c; i++
  }
  print out
}
