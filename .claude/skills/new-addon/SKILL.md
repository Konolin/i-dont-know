---
name: new-addon
description: Scaffold a new addon module (addons/<name>) from the template, register it, and add its Koin module, Navigation 3 route, export/delete stubs and test stubs. Use when Cata types /new-addon.
argument-hint: "<addon-id in kebab-case> [spec number]"
disable-model-invocation: true
allowed-tools: Read, Glob, Grep, Edit, Bash(./scripts/scaffold-addon.sh *), Bash(./gradlew *)
---

# /new-addon

Create the addon: $ARGUMENTS

The copying is done by a deterministic script; your job is filling in the specifics.

1. Check `addons/_template/` exists. If it doesn't, stop and tell Cata: the template is extracted from the
   first "hello" addon built in spec 000 (addon platform), so that spec has to land first.
2. Validate the id: lowercase kebab-case, not already under `addons/`.
3. Run `./scripts/scaffold-addon.sh <addon-id>`. It copies the template, renames packages
   (`addons.template` → `addons.<idwithoutdashes>`), database file name, class names and the module path, and
   adds `include(":addons:<addon-id>")` to `settings.gradle.kts`.
4. Register the addon in `core/registry` (the static addon list) and add the module dependency in
   `composeApp`.
5. If a spec number was given, read the spec and fill in: display name and description string resources,
   required capabilities with rationale text, route keys for the screens the spec lists, and the entity
   fields from its data classification. Otherwise leave the template's TODOs.
6. Make sure `export()` and `deleteAllData()` cover every entity, and the test stubs name the spec's ACs.
7. Keep the template's layout (`ui/`, `domain/`, `data/`, `di/`, `navigation/`) and the naming from
   the `architecture` skill. Run `./scripts/check-architecture.sh`,
   `./gradlew :addons:<addon-id>:check` and `./gradlew :composeApp:assembleDebug`. Fix failures.
   Walk the `architecture` skill's checklist (registry, Koin, routes, export/delete, strings).
8. Summarise what was generated and which TODOs remain.
