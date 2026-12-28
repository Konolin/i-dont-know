---
paths:
  - "addons/**"
---
# Rules for addon modules

- Layout and naming follow the `architecture` skill: `ui/`, `domain/`, `data/`, `di/`, `navigation/`,
  with `ui → domain ← data`. `./scripts/check-architecture.sh` checks the imports.
- Depend only on `:core:addon-api` and the `:core:*` services you need. Never import from another addon;
  if two addons need the same thing, it belongs in a `core` module (propose it in the plan first).
- Expose exactly one `Addon` implementation, one Koin module and the addon's Navigation 3 route keys
  (defined in this module) and entry providers.
- Room: the addon has its own `@Database` class, entities and DAOs, and its own database file, built with
  the `core/storage` factory.
  Every schema change ships a migration and a migration test.
  Queries bind every value (`@Query` with `:name`); never build SQL from strings (`kmp-conventions` → Input safety).
- `import` of an export file verifies, then parses, then validates every field before one transactional write.
- Implement `export()` and `deleteAllData()` for every table and file the addon owns, with tests.
- Each user journey has a flow test from the screen to the database file (`testing-kmp` → Flow tests).
- Classify each stored field in the spec (normal / personal / health / financial / location).
  Health and financial fields never appear in logs, notifications text or file names.
- UI strings come from this module's Compose resources (`Res.string.*`).
- Photos go to app-private storage via `core/media`; never to the shared gallery unless the user exports.
