# 001 – Tasks

Spec: [spec.md](spec.md) · Plan: [plan.md](plan.md) · Feature issue: #22

- [ ] T1: Location service (#23) – covers no AC directly (used by T6)
  - Blocked by: 000 T2
  - Modules: `core/location`, `core/testing` (`FakeLocationProvider`), `composeApp` (permission launcher, manifest permissions)
  - Done when: interfaces with KDoc, Android and iOS implementations, fake; unit tests for state mapping, timeout
    and cancel; `check-offline.sh` and `check-input-safety.sh` pass.
- [ ] T2: Bowel tracker addon and storage (#24) – covers no AC directly (data layer for T3 to T7)
  - Blocked by: 000 T5, 000 T6
  - Modules: `addons/bowel-tracker` (`/new-addon bowel-tracker 001`), `core/registry`, `composeApp`
  - Done when: entity, DAO, repository, schema JSON v1 committed; DAO tests (sort and tie-break, tombstone clearing,
    `hasExportableData`); `AddonContractTests` pass; the addon appears in the catalog with no capabilities yet.
- [ ] T3: Domain rules and picker spike (#25) – covers AC-3, AC-14, AC-21, AC-45
  - Blocked by: T2
  - Modules: `addons/bowel-tracker` (`domain/`)
  - Done when: tests at every time-of-day boundary, DST gap, unknown zone, description cap with emoji and paste;
    date and time pickers shown on Android and in an iOS Maestro screenshot.
- [ ] T4: Entry list and detail screens (#26) – covers AC-1, AC-2, AC-4 to AC-11, AC-47
  - Blocked by: T3
  - Modules: `addons/bowel-tracker` (`ui/list`, `ui/detail`)
  - Done when: UI and ViewModel tests for every AC listed, using seeded entries; labels and 48 dp targets in place.
- [ ] T5: Entry form, add and edit (#27) – covers AC-12, AC-13, AC-15 to AC-26
  - Blocked by: T4
  - Modules: `addons/bowel-tracker` (`ui/form`)
  - Done when: tests for every AC listed, including future time, save failure and the discard dialog.
- [ ] T6: Location in the entry form (#28) – covers AC-27 to AC-38, AC-44, AC-48
  - Blocked by: T1, T5
  - Modules: `addons/bowel-tracker`, `iosApp` (`Info.plist` usage string)
  - Done when: the location capability is declared; tests for granted, approximate, denied, blocked, off, timeout
    and cancel; no position logged.
- [ ] T7: Delete, export, delete all and accessibility check (#29) – covers AC-39 to AC-43, AC-46
  - Blocked by: T6
  - Modules: `addons/bowel-tracker`, `maestro/bowel-tracker/`
  - Done when: tombstone, export JSON and `deleteAllData()` (then add again) tests pass; labels and 48 dp targets
    asserted on every screen; Maestro add-entry flow runs in `ios.yml`; `/retro 001` run and its **Claude setup changes** in the PR.
