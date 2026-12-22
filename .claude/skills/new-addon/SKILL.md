---
name: new-addon
description: Scaffold a new addon module under addons/ from the template, register it, and add its Koin module, Navigation 3 route, export/delete stubs and test stubs. Use when a task creates a new addon or Cata asks for one.
argument-hint: "<addon-id in kebab-case> [spec number]"
allowed-tools: Read, Glob, Grep, Edit, Bash(./scripts/scaffold-addon.sh *), Bash(./gradlew *)
---

# /new-addon

Create the addon: $ARGUMENTS

The copying is done by a deterministic script; your job is filling in the specifics.

1. Check `addons/_template/` exists. If it doesn't, stop and tell Cata: the template is extracted from the
   first "hello" addon built in spec 000 (addon platform), so that spec has to land first.
2. Validate the id: lowercase kebab-case, not already under `addons/`.
3. Run `./scripts/scaffold-addon.sh <addon-id>`. It copies the template, renames packages
   (`addontemplate` → `<idwithoutdashes>`), database file name, class names and the module path, and
   adds `include(":addons:<addon-id>")` to `settings.gradle.kts`.
4. Add the addon to `registeredAddons` in `composeApp` and add the module dependency there.
5. If a spec number was given, fill in display name, description and entity fields from the spec. Add
   capabilities and routes only if this task's entry in `tasks.md` covers them; later tasks add the rest.
6. Make sure `export()` and `deleteAllData()` cover every entity, and the test stubs name the spec's ACs.
7. Keep the template's layout (`ui/`, `domain/`, `data/`, `di/`, `navigation/`) and the naming from
   the `architecture` skill. Run `./scripts/check-architecture.sh`,
   `./gradlew :addons:<addon-id>:check` and `./gradlew :androidApp:assembleDebug`. Fix failures.
   Walk the `architecture` skill's checklist (addon list, Koin, routes, export/delete, strings).
8. Summarise what was generated and which TODOs remain.
