#!/usr/bin/env bash
# PreToolUse (Edit|Write|MultiEdit|NotebookEdit): deny edits to secrets and CI gates,
# ask before touching dependency versions, build logic and the Claude setup itself.
# PreToolUse (Bash): best-effort check that a shell command doesn't write to the files that are
# denied above (sed -i, redirects, tee, cp/mv/rm, git checkout/restore). Not a sandbox: it catches
# the obvious route around the Edit check, nothing more.
set -uo pipefail
source "$(dirname "$0")/lib.sh"

decide() { # $1 = deny|ask, $2 = reason
  printf '{"hookSpecificOutput":{"hookEventName":"PreToolUse","permissionDecision":"%s","permissionDecisionReason":"%s"}}\n' "$1" "$2"
  exit 0
}

input="$(cat)"

# --- Bash ---------------------------------------------------------------------------------------
cmd="$(json_get "$input" tool_input.command)"
if [ -n "$cmd" ]; then
  protected='(\.github/workflows/|gradle/wrapper/|docs/constitution\.md|\.(jks|keystore|p12|mobileprovision)\b|google-services\.json|GoogleService-Info\.plist|local\.properties|\.env\b)'
  # A redirect whose target is a protected path ("2>&1" alone doesn't count).
  redirect=">>?[[:space:]]*[\"']?[^[:space:]\"'&]*${protected}"
  # A writing command anywhere in a line that also names a protected path.
  writes='(^|[[:space:];&|(])(sed[^|;&]* -i|perl[^|;&]* -i|tee|cp|mv|rm|truncate|dd|install|ln)[[:space:]]|git[^|;&]* (checkout|restore|rm|mv)[[:space:]]'
  if grep -Eq -- "$redirect" <<<"$cmd" \
    || { grep -Eq -- "$writes" <<<"$cmd" && grep -Eq -- "$protected" <<<"$cmd"; }; then
    decide deny "This command looks like it writes to a protected file (workflows, Gradle wrapper, constitution, secrets). Those are changed by Cata only; describe the change instead."
  fi
  # Secrets and credentials are never read into the session, where injected text could get them sent out.
  # (Read(...) deny rules cover the Read tool; this covers cat/grep/cp/... in a shell.)
  secrets='(\.env\b|\.(jks|keystore|p12|pem|key|mobileprovision)\b|local\.properties|\.ssh/|\.aws/|\.gnupg/|\.netrc|\.git-credentials|\.config/gh/|\.claude/\.credentials|\.gradle/gradle\.properties)'
  if grep -Eq -- "$secrets" <<<"$cmd" && grep -Eq -- '(^|[[:space:];&|(])(cat|less|more|head|tail|grep|rg|awk|sed|base64|xxd|od|strings|cp|scp|curl|tar|zip)[[:space:]]' <<<"$cmd"; then
    decide deny "This command reads a secret or credential file. Claude never reads secrets; ask Cata if a value is needed."
  fi
  # Anything that can send data off the machine needs a human yes, so injected text can't exfiltrate.
  if grep -Eq -- '(^|[[:space:];&|(])(curl|wget|nc|ncat|netcat|socat|telnet|scp|sftp|rsync|ssh|ftp)[[:space:]]|/dev/tcp/' <<<"$cmd"; then
    decide ask "This command can send data over the network. Check the destination and what it sends."
  fi
  exit 0
fi

# --- Edit / Write -------------------------------------------------------------------------------
file="$(json_get "$input" tool_input.file_path)"
[ -z "$file" ] && file="$(json_get "$input" tool_input.notebook_path)"
[ -z "$file" ] && exit 0
rel="$(rel_path "$file")"
name="${rel##*/}"

case "$name" in
  *.jks|*.keystore|*.p12|*.mobileprovision|google-services.json|GoogleService-Info.plist|local.properties|.env|.env.*)
    decide deny "Protected file ($rel): secrets and signing material are never edited by Claude." ;;
esac
case "$rel" in
  gradle/wrapper/*|gradlew|gradlew.bat)
    decide deny "Protected file ($rel): update the Gradle wrapper with ./gradlew wrapper, by hand." ;;
  .github/workflows/*)
    decide deny "Protected file ($rel): CI gates are edited by Cata only. Describe the change instead." ;;
  docs/constitution.md)
    decide deny "Protected file ($rel): the constitution changes only by Cata, with an ADR." ;;
  gradle/libs.versions.toml)
    decide ask "Dependency versions change ($rel). New dependencies need an ADR (/adr) first." ;;
  build-logic/*)
    decide ask "Build logic change ($rel): this affects every module." ;;
  .claude/hooks/*|.claude/settings.json|scripts/check-offline.sh)
    decide ask "Change to a local gate ($rel): confirm this is intended." ;;
esac
exit 0
