---
paths:
  - "core/**"
---
# Rules for core modules

- `core` is the API every addon builds on, so it is written for a reader: KDoc on every public
  declaration, explicit API mode, small interfaces named after what they do (`ReminderScheduler`, not
  `NotificationManager`), and a fake in `core/testing` for each that wraps a phone feature.
- `core/*` never depends on `addons/*`. `core/addon-api` contains interfaces and small value types only.
- A change to `core/addon-api` is a contract change: it needs a spec or ADR and touches every addon.
  Ask before making one.
- Each platform service (`media`, `notifications`, `security`, `storage`) is an interface in
  `commonMain` with Android/iOS implementations bound in Koin. `expect`/`actual` only for tiny primitives.
- `core/location` offers one-shot foreground position only, on an explicit user tap (ADR-0018). No background
  location, geofencing or Google Play services.
- `core/storage`: the shared Room database builder (bundled SQLite driver, app-private path, iOS complete
  data protection, excluded from iCloud / Android backup). Each addon owns its database; never add addon
  entities here. The one shared entity is `DeletedRecordEntity` (ADR-0023).
- `core/logging`: Kermit writing to the on-device log only. Log ids and states, never user content.
- `core/testing`: hand-written fakes for every phone feature, the shared contract suite and the flow test helper. Storage has no
  fake: tests use the real one on a temporary directory (DEC-0013).
