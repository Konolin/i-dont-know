---
paths:
  - "core/**"
---
# Rules for core modules

- `core/*` never depends on `addons/*`. `core/addon-api` contains interfaces and small value types only.
- A change to `core/addon-api` is a contract change: it needs a spec or ADR and touches every addon.
  Ask before making one.
- Each platform service (`media`, `location`, `notifications`, `security`, `storage`) is an interface in
  `commonMain` with Android/iOS implementations bound in Koin. `expect`/`actual` only for tiny primitives.
- `core/location`: Android uses `LocationManager.GPS_PROVIDER` only; never Google Play services.
- `core/storage`: one Room database (bundled SQLite driver), files marked for iOS complete data protection,
  excluded from iCloud / Android backup.
- `core/logging`: Kermit writing to the on-device log only. Log ids and states, never user content.
- `core/testing`: hand-written fakes for every core service, used by addon tests.
