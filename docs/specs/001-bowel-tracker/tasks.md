# 001 – Tasks

Spec: [spec.md](spec.md) · Plan: [plan.md](plan.md) · Feature issue: #22

- [ ] T1: Location service (#23) – covers no AC directly (used by T6)
  - Blocked by: 000 T8
  - Modules: `core/location`, `core/testing` (`FakeLocationProvider`), `androidApp` (permission launcher, manifest permissions)
  - Done when: interfaces and `LocationButton` with KDoc, Android and iOS implementations, fake; unit tests for state mapping, timeout
    and cancel, provider choice and a fix without accuracy; the location button library builds and shows on Android;
    `check-offline.sh` and `check-input-safety.sh` pass.
- [ ] T2: Bowel tracker addon and storage (#24) – covers AC-42, AC-43, AC-53 (and the data layer for T3 to T7)
  - Blocked by: 000 T5, 000 T6
  - Modules: `addons/bowel-tracker` (`/new-addon bowel-tracker 001`), `composeApp`, `maestro/bowel-tracker/`
  - Done when: entity, DAO, repository, schema JSON v1 committed; DAO tests (sort and tie-break, delete leaves only id and time,
    `exportable()`, `today()`, clock moved back); `export()` JSON matches the plan's sample; delete all, then add again works;
    `AddonContractTests` pass; the addon appears in the catalog with no capabilities yet; a Maestro flow that adds and
    removes it runs in `ios.yml` and on the Android emulator.
- [ ] T3: Domain rules and picker spike (#25) – covers AC-3, AC-14, AC-21, AC-45
  - Blocked by: T2
  - Modules: `addons/bowel-tracker` (`domain/`, a temporary debug screen that T5 removes)
  - Done when: tests at every time-of-day boundary, DST gap and overlap, unknown zone, description cap with emoji and paste;
    date and time pickers and the rating slider shown on Android and in an iOS Maestro screenshot.
- [ ] T4: Entry list and detail screens (#26) – covers AC-1, AC-2, AC-4 to AC-11, AC-47, AC-50, AC-51
  - Blocked by: T3
  - Modules: `addons/bowel-tracker` (`ui/list`, `ui/detail`)
  - Done when: UI and ViewModel tests for every AC listed, using seeded entries; labels and 48 dp targets in place.
- [ ] T5: Entry form, add and edit (#27) – covers AC-12, AC-13, AC-15 to AC-26, AC-49, AC-52
  - Blocked by: T4
  - Modules: `addons/bowel-tracker` (`ui/form`)
  - Done when: tests for every AC listed, including future time, unchanged time, save failure and the discard dialog;
    `AddEntryFlowTest` and `EditEntryFlowTest` (plan, Test strategy) pass.
- [ ] T7: Delete and accessibility check (#29) – covers AC-39 to AC-41, AC-46
  - Blocked by: T5, 000 T10
  - Modules: `addons/bowel-tracker`, `composeApp` (tests only), `maestro/bowel-tracker/`
  - Done when: delete tests pass, including failure; `DeleteEntryFlowTest` and `BowelTrackerFlowTest` pass; labels and 48 dp targets asserted on every screen; Maestro flows that
    add an entry and that open the export save dialog on iOS run in `ios.yml`; the add-entry flow also runs on the Android emulator.
- [ ] T6: Location in the entry form (#28) – covers AC-27 to AC-38, AC-44, AC-48
  - Blocked by: T1, T7
  - Modules: `addons/bowel-tracker`, `iosApp` (`Info.plist` usage string), `maestro/bowel-tracker/`
  - Done when: the location capability is declared; tests for granted, approximate, denied, blocked, off, timeout
    and cancel, app sent to the background; labels and 48 dp targets on the new controls; no position logged; `BowelTrackerFlowTest` also exports an
    entry with a location; the
    add-entry Maestro flow saves an entry with a simulated location in `ios.yml`; `/retro 001` run
    and its **Claude setup changes** in the PR.

T6 comes last: it depends on an alpha library, and the addon is useful without it.
