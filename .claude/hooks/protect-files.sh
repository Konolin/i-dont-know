#!/usr/bin/env bash
# PreToolUse (Edit|Write|MultiEdit|NotebookEdit): deny edits to secrets and CI gates,
# ask before touching dependency versions, build logic and the Claude setup itself.
# PreToolUse (Bash): best-effort check that a shell command doesn't write to the files that are
# denied above (sed -i, redirects, tee, cp/mv/rm, git checkout/restore). Not a sandbox: it catches
# the obvious route around the Edit check, nothing more.
set -uo pipefail
source "${0%/*}/lib.sh" || exit 2

decide() { # $1 = deny|ask, $2 = reason
  printf '{"hookSpecificOutput":{"hookEventName":"PreToolUse","permissionDecision":"%s","permissionDecisionReason":"%s"}}\n' "$1" "$2"
  exit 0
}

require_json_parser
input="$(cat)"

# --- Bash ---------------------------------------------------------------------------------------
cmd="$(json_or_block "$input" tool_input.command)" || exit 2
if [ -n "$cmd" ]; then
  protected='(\.github/workflows([/[:space:]"'"'"']|$)|gradle/wrapper([/[:space:]"'"'"']|$)|docs/constitution\.md|\.(jks|keystore|p12|mobileprovision)\b|google-services\.json|GoogleService-Info\.plist|local\.properties|\.env\b)'
  # A redirect whose target is a protected path ("2>&1" alone doesn't count).
  redirect=">>?[[:space:]]*[\"']?[^[:space:]\"'&]*${protected}"
  # A writing command anywhere in a line that also names a protected path.
  # Interpreters with inline code (python -c, node -e, …) and patch tools can write anywhere, so they
  # count as writes when the line names a protected path.
  start='(^|[[:space:];&|(])'
  # Both patterns match anywhere in the command, not only in one simple command: "cd .github/workflows && rm ci.yml"
  # and "F=…; rm $F" count too. The price is that a harmless line can be denied; run its parts separately.
  writes="${start}(sed[^|;&]* -i|perl[^|;&]* -[a-z]*[ie]|tee|cp|mv|rm|truncate|dd|install|ln|patch|python3?[^|;&]* -c|node[^|;&]* -e|ruby[^|;&]* -e)[[:space:]]|git[^|;&]* (checkout|restore|rm|mv|apply|am)([[:space:]]|$)"
  if grep -Eq -- "$redirect" <<<"$cmd" \
    || { grep -Eq -- "$writes" <<<"$cmd" && grep -Eq -- "$protected" <<<"$cmd"; }; then
    decide deny "This command looks like it writes to a protected file (workflows, Gradle wrapper, constitution, secrets). Those are changed by Cata only; describe the change instead."
  fi
  # Secrets and credentials are never read into the session, where injected text could get them sent out.
  # (Read(...) deny rules cover the Read tool; this covers cat/grep/cp/... in a shell.)
  secrets='(\.env\b|\.(jks|keystore|p12|pem|mobileprovision)\b|[[:space:]/][A-Za-z0-9_~-]+\.key([[:space:]]|$)|local\.properties|\.ssh/|\.aws/|\.gnupg/|\.netrc|\.git-credentials|\.config/gh/|\.claude/\.credentials|\.gradle/gradle\.properties)'
  # ".key" is also a property in Kotlin ("grep it.key"), so for the search tools only a file argument counts.
  if { grep -Eq -- '\.key\b' <<<"$cmd" && grep -Eq -- "${start}(cat|less|more|head|tail|base64|xxd|od|strings|cp|scp|curl|tar|zip)[[:space:]]" <<<"$cmd"; } \
    || { grep -Eq -- "$secrets" <<<"$cmd" && grep -Eq -- "${start}(cat|less|more|head|tail|grep|rg|awk|sed|base64|xxd|od|strings|cp|scp|curl|tar|zip)[[:space:]]" <<<"$cmd"; }; then
    decide deny "This command reads a secret or credential file. Claude never reads secrets; ask Cata if a value is needed."
  fi
  # Anything that can send data off the machine needs a human yes, so injected text can't exfiltrate.
  if grep -Eq -- '(^|[[:space:];&|(])(curl|wget|nc|ncat|netcat|socat|telnet|scp|sftp|rsync|ssh|ftp)[[:space:]]|/dev/tcp/' <<<"$cmd"; then
    decide ask "This command can send data over the network. Check the destination and what it sends."
  fi
  # gh can publish text in this public repo (issue/PR comments, API writes). Reading is fine: "gh api <path>"
  # is a GET unless a method, a field or an input file is given. "gh pr ready" publishes nothing (CLAUDE.md
  # step 4 tells Claude to run it).
  if grep -Eq -- "${start}gh[[:space:]]+api[[:space:]](.*[[:space:]\"'])?(-[A-Za-z]*[XfF]|--(method|field|raw-field|input)|/?graphql)" <<<"${cmd//$'\n'/ }" \
    || grep -Eq -- '(^|[[:space:];&|(])gh[[:space:]]+(issue[[:space:]]+(create|comment|edit|close|reopen|delete|transfer)|pr[[:space:]]+(create|comment|edit|review|merge|close)|release|gist|secret|variable|repo[[:space:]]+(create|edit|delete))([[:space:]]|$)' <<<"$cmd"; then
    decide ask "This gh command can publish or change something on GitHub (public repo). Check what it sends."
  fi
  exit 0
fi

# --- Edit / Write -------------------------------------------------------------------------------
file="$(json_or_block "$input" tool_input.file_path)" || exit 2
[ -z "$file" ] && { file="$(json_or_block "$input" tool_input.notebook_path)" || exit 2; }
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
