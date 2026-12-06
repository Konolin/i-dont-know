#!/usr/bin/env bash
# Copy addons/_template into addons/<addon-id> and rename identifiers.
# Usage: ./scripts/scaffold-addon.sh <addon-id>     (addon-id: lowercase kebab-case, e.g. meal-tracker)
#
# The template is extracted from the first "hello" addon (spec 000). Placeholders used in the template:
#   addon-template   -> <addon-id>              (module path, addon id)
#   addontemplate    -> <addonid>               (package segment, e.g. addons.mealtracker)
#   AddonTemplate    -> <AddonId>               (class names, e.g. MealTrackerAddon)
#   addon_template   -> <addon_id>              (Room table prefix)
set -euo pipefail

id="${1:-}"
if ! [[ "$id" =~ ^[a-z][a-z0-9]*(-[a-z0-9]+)*$ ]]; then
  echo "usage: $0 <addon-id in lowercase kebab-case>" >&2; exit 1
fi
root="$(cd "$(dirname "$0")/.." && pwd)"
src="$root/addons/_template"
dst="$root/addons/$id"
[ -d "$src" ] || { echo "addons/_template does not exist yet (it comes from spec 000)." >&2; exit 1; }
[ -e "$dst" ] && { echo "addons/$id already exists." >&2; exit 1; }

pkg="${id//-/}"
snake="${id//-/_}"
pascal="$(sed -E 's/(^|-)([a-z])/\U\2/g' <<<"$id")"

cp -R "$src" "$dst"
rm -rf "$dst/build"

# Rename directories and files (deepest first), then file contents.
find "$dst" -depth -name '*addontemplate*' | while read -r p; do
  mv "$p" "$(dirname "$p")/$(basename "$p" | sed "s/addontemplate/$pkg/g")"; done
find "$dst" -depth -name '*AddonTemplate*' | while read -r p; do
  mv "$p" "$(dirname "$p")/$(basename "$p" | sed "s/AddonTemplate/$pascal/g")"; done
find "$dst" -type f \( -name '*.kt' -o -name '*.kts' -o -name '*.xml' -o -name '*.yaml' -o -name '*.md' -o -name '*.json' \) \
  -exec sed -i.bak -e "s/addon-template/$id/g" -e "s/addontemplate/$pkg/g" \
                   -e "s/AddonTemplate/$pascal/g" -e "s/addon_template/$snake/g" {} + 
find "$dst" -name '*.bak' -delete

settings="$root/settings.gradle.kts"
line="include(\":addons:$id\")"
grep -qF "$line" "$settings" || echo "$line" >> "$settings"

echo "Created addons/$id (package addons.$pkg, class prefix $pascal, table prefix ${snake}_)."
echo "Next: register ${pascal}Addon in core/registry and add the dependency in composeApp."
