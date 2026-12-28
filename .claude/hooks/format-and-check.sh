#!/usr/bin/env bash
# PostToolUse (Edit|Write|MultiEdit): flag hard-coded UI text, architecture-rule violations, code smells and empty tests in the
# edited Kotlin file, then ktlint-format it and report what is left.
# Type errors come from the kotlin-lsp plugin, so there is no Gradle compile here (budget < 2 s).
set -uo pipefail
source "${0%/*}/lib.sh" || exit 2

input="$(cat)"
file="$(json_get "$input" tool_input.file_path)"
case "$file" in *.kt|*.kts) ;; *) exit 0 ;; esac
[ -f "$file" ] || exit 0
rel="$(rel_path "$file")"
status=0

# Hard-coded UI text in production Compose code: all UI text comes from string resources
# (ADR-0009). Catches Text("…"), and text/label/title/placeholder/contentDescription = "…".
case "$rel" in
  *src/*Main/*.kt)
    # Comments are blanked first. "label" counts only when it reads like UI text (capital or a space), since
    # animate*AsState(label = "alpha") is a debug name. A literal on the line after "Text(" counts too.
    hits="$(awk -f "${CLAUDE_PROJECT_DIR:-.}/scripts/kotlin-code.awk" "$file" 2>/dev/null | awk '
      /i18n-ignore/ { open = 0; next }
      { gsub(/\$\{[^}]*\}|\$[A-Za-z_][A-Za-z0-9_]*/, "") }   # a value alone is not text
      open && /^[[:space:]]*(text[[:space:]]*=[[:space:]]*)?"[^"]*[A-Za-z]/ { print NR ":" $0 }
      { open = /(^|[^A-Za-z0-9_])(Basic)?Text\([[:space:]]*$/ }
      /(^|[^A-Za-z0-9_])(Basic)?Text\([[:space:]]*"[^"]*[A-Za-z]/ ||
      /(^|[^A-Za-z0-9_])(text|title|placeholder|contentDescription|supportingText)[[:space:]]*=[[:space:]]*"[^"]*[A-Za-z]/ ||
      /(^|[^A-Za-z0-9_])label[[:space:]]*=[[:space:]]*"([^"]*[A-Z]|[^"]* )/ { print NR ":" $0 }' | head -10)"
    if [ -n "$hits" ]; then
      echo "Hard-coded UI text in $rel. Use Compose resources (stringResource(Res.string.…)) instead, or add '// i18n-ignore' with a reason:" >&2
      echo "$hits" >&2
      status=2
    fi ;;
esac

# Module and layer boundaries (ADR-0015): addon -> addon, core -> addon, ui -> data, platform imports
# in commonMain, GlobalScope, KoinComponent outside di/.
arch="${CLAUDE_PROJECT_DIR:-.}/scripts/check-architecture.sh"
if [ -x "$arch" ] && ! out="$("$arch" "$file" 2>&1)"; then
  echo "$out" >&2
  status=2
fi

# Input safety: string-built SQL, unreviewed @RawQuery, WebView (kmp-conventions → Input safety).
inputs="${CLAUDE_PROJECT_DIR:-.}/scripts/check-input-safety.sh"
if [ -x "$inputs" ] && ! out="$("$inputs" "$file" 2>&1)"; then
  echo "$out" >&2
  status=2
fi

# Code smells that compile but break a rule quietly: swallowed failures, !!, console logging,
# JVM-only APIs in commonMain (kmp-conventions → Errors, Source sets, Logging).
smells="${CLAUDE_PROJECT_DIR:-.}/scripts/check-code-smells.sh"
if [ -x "$smells" ] && ! out="$("$smells" "$file" 2>&1)"; then
  echo "$out" >&2
  echo "Fix these, or add '// smell-ok: <reason>' to a line that is deliberate." >&2
  status=2
fi

# Tests that can't fail, mocking libraries, real waiting (testing-kmp → Tests not to write).
tests="${CLAUDE_PROJECT_DIR:-.}/scripts/check-tests.sh"
if [ -x "$tests" ] && ! out="$("$tests" "$file" 2>&1)"; then
  echo "$out" >&2
  echo "Fix these, or add '// test-ok: <reason>' to a line that is deliberate." >&2
  status=2
fi

if ! command -v ktlint >/dev/null 2>&1; then
  # Not installed yet (see docs/claude-code-setup.md). CI still runs ktlint via Gradle.
  exit $status
fi

ktlint -F "$file" >/dev/null 2>&1 || true
if ! out="$(ktlint "$file" 2>&1)"; then
  echo "ktlint violations left in $rel that auto-format could not fix:" >&2
  echo "$out" | head -40 >&2
  status=2
fi
exit $status
