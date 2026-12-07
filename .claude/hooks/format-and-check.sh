#!/usr/bin/env bash
# PostToolUse (Edit|Write|MultiEdit): flag hard-coded UI text and architecture-rule violations in the
# edited Kotlin file, then ktlint-format it and report what is left.
# Type errors come from the kotlin-lsp plugin, so there is no Gradle compile here (budget < 2 s).
set -uo pipefail
source "$(dirname "$0")/lib.sh"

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
    hits="$(grep -nE '(\bText\(\s*"|\b(text|label|title|placeholder|contentDescription|supportingText)\s*=\s*")[^"$]*[A-Za-z]' "$file" \
      | grep -vE '//\s*i18n-ignore' | head -10)"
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
