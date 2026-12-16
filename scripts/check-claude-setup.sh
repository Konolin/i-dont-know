#!/usr/bin/env bash
# Checks the Claude Code setup files for the mistakes that make a skill, agent or hookify rule
# silently stop working: a missing or mismatched name, a description Claude can't use to pick it,
# a broken link to a sibling file, an agent preloading a skill that doesn't exist, an invalid regex.
# Rules come from the skill-creator and plugin-dev plugins' validators, cut down to what applies here.
#   ./scripts/check-claude-setup.sh     check .claude/skills, .claude/agents, .claude/hookify.*.local.md
# Output: one "path: [rule] message" per problem. Exit 1 if any. Warnings (prefixed "warn") don't fail.
set -uo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
cd "$root" || exit 2

fail=0
problem() { echo "$1: [$2] $3"; fail=1; }
warn() { echo "warn $1: [$2] $3"; }

# Prints the value of a one-line frontmatter key ($2) from file $1, quotes removed.
field() {
  awk -v key="$2" '
    NR == 1 && $0 != "---" { exit }
    NR > 1 && $0 == "---" { exit }
    NR > 1 && index($0, key ":") == 1 {
      v = substr($0, length(key) + 2); sub(/^[ \t]+/, "", v); gsub(/^["'\'']|["'\'']$/, "", v); print v; exit
    }' "$1"
}

has_frontmatter() { [ "$(head -n 1 "$1")" = "---" ] && [ "$(awk 'NR > 1 && $0 == "---" { print NR; exit }' "$1")" != "" ]; }

check_description() { # $1 file, $2 description
  local d="$2"
  if [ -z "$d" ]; then problem "$1" description "missing description: Claude picks skills and agents by it"; return; fi
  [ "${#d}" -gt 1024 ] && problem "$1" description "description is ${#d} characters; the limit is 1024"
  [[ "$d" == *"<"* || "$d" == *">"* ]] && problem "$1" description "angle brackets in the description break the listing"
  [ "${#d}" -lt 60 ] && warn "$1" description "short description: say what it does and when to use it"
  grep -qiE '(use (when|for|after|before|it)|run by|use at)' <<<"$d" \
    || warn "$1" description "description doesn't say when to use it (\"Use when ...\")"
}

# Skills
for f in .claude/skills/*/SKILL.md; do
  dir="$(basename "$(dirname "$f")")"
  if ! has_frontmatter "$f"; then problem "$f" frontmatter "no YAML frontmatter between --- lines"; continue; fi
  name="$(field "$f" name)"
  [ "$name" = "$dir" ] || problem "$f" name "name '$name' differs from its folder '$dir'"
  [[ "$name" =~ ^[a-z0-9]+(-[a-z0-9]+)*$ ]] || problem "$f" name "name must be kebab-case"
  check_description "$f" "$(field "$f" description)"
  lines="$(wc -l <"$f")"
  [ "$lines" -gt 200 ] && warn "$f" length "$lines lines: move detail that is needed only sometimes into a sibling file"
  # Relative links to sibling files, e.g. [template.md](template.md)
  while read -r link; do
    target="$(dirname "$f")/$link"
    [ -e "$target" ] || problem "$f" link "links to $link, which doesn't exist"
  done < <(grep -oE '\]\([^)#:]+\)' "$f" | sed -E 's/^\]\((.*)\)$/\1/' | grep -vE '^(https?|mailto):|^\$\{' )
  grep -qF "\`$name\`" CLAUDE.md || warn "$f" pointer "CLAUDE.md's Pointers section doesn't name \`$name\`"
done

# Agents
for f in .claude/agents/*.md; do
  base="$(basename "$f" .md)"
  if ! has_frontmatter "$f"; then problem "$f" frontmatter "no YAML frontmatter between --- lines"; continue; fi
  name="$(field "$f" name)"
  [ "$name" = "$base" ] || problem "$f" name "name '$name' differs from the file name '$base'"
  check_description "$f" "$(field "$f" description)"
  model="$(field "$f" model)"
  case "$model" in sonnet|haiku|opus|inherit) ;; "") warn "$f" model "no model: it inherits the session's" ;;
    *) problem "$f" model "unknown model '$model' (sonnet, haiku, opus or inherit)" ;; esac
  [ -n "$(field "$f" tools)" ] || warn "$f" tools "no tools list: the agent gets every tool"
  # Skills preloaded through the frontmatter `skills:` list must exist.
  while read -r s; do
    [ -f ".claude/skills/$s/SKILL.md" ] || problem "$f" skills "preloads skill '$s', which doesn't exist"
  done < <(awk 'NR > 1 && $0 == "---" { exit } /^skills:/ { on = 1; next } on && /^[ \t]+- / { sub(/^[ \t]+- /, ""); print; next } on { on = 0 }' "$f")
  grep -qF "\`$name\`" CLAUDE.md || warn "$f" pointer "CLAUDE.md's Pointers section doesn't name \`$name\`"
done

# Hookify rules (read by the hookify plugin from .claude/hookify.*.local.md)
for f in .claude/hookify.*.local.md; do
  [ -e "$f" ] || continue
  if ! has_frontmatter "$f"; then problem "$f" frontmatter "no YAML frontmatter between --- lines"; continue; fi
  [ -n "$(field "$f" name)" ] || problem "$f" name "missing name"
  case "$(field "$f" enabled)" in true|false) ;; *) problem "$f" enabled "enabled must be true or false" ;; esac
  case "$(field "$f" event)" in bash|file|stop|prompt|all) ;; *) problem "$f" event "event must be bash, file, stop, prompt or all" ;; esac
  case "$(field "$f" action)" in ""|warn|block) ;; *) problem "$f" action "action must be warn or block" ;; esac
  if command -v python3 >/dev/null 2>&1; then
    while IFS= read -r p; do
      python3 -c 'import re, sys; re.compile(sys.argv[1], re.IGNORECASE)' "$p" 2>/dev/null \
        || problem "$f" pattern "invalid regex: $p"
    done < <(awk 'NR > 1 && $0 == "---" { exit } /^[ \t-]*pattern:/ { sub(/^[ \t-]*pattern:[ \t]*/, ""); print }' "$f")
  fi
done

# Settings must stay valid JSON, or Claude Code ignores the whole file.
if command -v python3 >/dev/null 2>&1; then
  python3 -c 'import json, sys; json.load(open(sys.argv[1]))' .claude/settings.json 2>/dev/null \
    || problem .claude/settings.json json "not valid JSON"
elif command -v jq >/dev/null 2>&1; then
  jq empty .claude/settings.json 2>/dev/null || problem .claude/settings.json json "not valid JSON"
fi

exit "$fail"
