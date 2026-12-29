---
name: new-addon
description: Scaffold a new addon module under addons/ from the template, register it, and add its Koin module, Navigation 3 route, export/delete stubs and test stubs. Use when a task creates a new addon or Cata asks for one.
argument-hint: "<addon-id in kebab-case> [spec number]"
allowed-tools: Read, Glob, Grep, Edit, Bash(./scripts/scaffold-addon.sh *), Bash(./gradlew *)
---

# /new-addon

Create the addon: $ARGUMENTS

The copying is done by a deterministic script; your job is filling in the specifics.

1. Validate the id: lowercase kebab-case, not already under `addons/`.
2. Run `./scripts/scaffold-addon.sh <addon-id>`. It copies the template, renames packages
   (`addontemplate` → `<idwithoutdashes>`), class names and the module path, and
   adds `include(":addons:<addon-id>")` to `settings.gradle.kts`.
3. Add the addon to `registeredAddons` in `composeApp` and add the module dependency there.
4. If a spec number was given, fill in display name, description, room name, room colour, icon, room art (furniture, `docs/design/direction.md` → The house) and entity fields from the spec. Add
   capabilities and routes only if this task's entry in `tasks.md` covers them; later tasks add the rest.
5. The template keeps short notes: one screen that saves, lists and deletes them. Replace the note with this addon's own record in
   `domain/`, `data/`, `ui/`, the strings and the tests, delete `schemas/` and build once so Room writes the new version 1.
6. Make sure `export()` and `deleteAllData()` cover every entity, and the test stubs name the spec's ACs. Keep the template's
   flow test and point it at this addon's first journey.
7. Keep the template's layout (`ui/`, `domain/`, `data/`, `di/`, `navigation/`) and the naming from
   the `architecture` skill. Run `./gradlew :addons:<addon-id>:ktlintFormat` (the new names sort differently), `./scripts/check-architecture.sh`,
   `./gradlew :addons:<addon-id>:check` and `./gradlew :androidApp:assembleDebug`. Fix failures.
   Walk the `architecture` skill's checklist (addon list, Koin, routes, export/delete, strings).
8. Summarise what was generated and which TODOs remain.
