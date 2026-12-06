#!/usr/bin/env bash
# PreToolUse (Edit|Write|MultiEdit|NotebookEdit): deny edits to secrets and CI gates,
# ask before touching dependency versions, build logic and the Claude setup itself.
set -uo pipefail
source "$(dirname "$0")/lib.sh"

input="$(cat)"
file="$(json_get "$input" tool_input.file_path)"
[ -z "$file" ] && file="$(json_get "$input" tool_input.notebook_path)"
[ -z "$file" ] && exit 0
rel="$(rel_path "$file")"
name="${rel##*/}"

decide() { # $1 = deny|ask, $2 = reason
  printf '{"hookSpecificOutput":{"hookEventName":"PreToolUse","permissionDecision":"%s","permissionDecisionReason":"%s"}}\n' "$1" "$2"
  exit 0
}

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
