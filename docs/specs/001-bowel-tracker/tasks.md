# 001 – Tasks

Spec: [spec.md](spec.md) · Plan: [plan.md](plan.md) · Feature issue: #22

iOS parts wait until release 1 is fully developed and are listed in [ios-later.md](../ios-later.md) (DEC-0014).

- [ ] T1: Location service (#23) – covers no AC directly (used by T6)
  - Blocked by: 000 T8
  - Modules: `core/location`, `core/testing` (`FakeLocationProvider`), `androidApp` (permission launcher, manifest permissions)
  - Done when: interfaces and `LocationButton` with KDoc, Android implementation, fake; unit tests for state mapping, timeout
    and cancel, provider choice and a fix without accuracy; the location button library builds and shows on Android;
    `check-offline.sh` and `check-input-safety.sh` pass.
- [ ] T2: Bowel tracker addon and storage (#24) – covers AC-42, AC-43, AC-53 (and the data layer for T3 to T7)
  - Blocked by: 000 T5, 000 T6
  - Modules: `addons/bowel-tracker` (`/new-addon bowel-tracker 001`), `composeApp`, `maestro/bowel-tracker/`
  - Done when: entity, DAO, repository, schema JSON v1 committed; DAO tests (sort and tie-break, delete leaves only id and time,
    `exportable()`, `today()`, clock moved back, an unknown tag, kind or duck fails; the chosen duck is stored once); `export()` JSON matches the plan's sample; delete all, then add again works;
    `AddonContractTests` pass; the addon appears in the catalog with no capabilities yet; a Maestro flow that adds and
    removes it runs on the Android emulator.
- [ ] T3: Domain rules and picker spike (#25) – covers AC-3, AC-14, AC-21, AC-45
  - Blocked by: T2
  - Modules: `addons/bowel-tracker` (`domain/`, a temporary debug screen that T5 removes)
  - Done when: tests at every time-of-day boundary, DST gap and overlap, unknown zone, description cap with emoji and paste;
    date and time pickers, and a roll whose paper can be pulled inside a scrolling form, with slider semantics, shown on Android.
- [ ] T4: Entry list and detail screens (#26) – covers AC-1, AC-2, AC-7 to AC-11, AC-47, AC-51, AC-61 (and the list's part of AC-4, AC-5, AC-50)
  - Blocked by: T3
  - Modules: `addons/bowel-tracker` (`ui/list`, `ui/detail`, `ui/drawing`)
  - Done when: UI and ViewModel tests for every AC listed, using seeded entries; the list compared side by side with `bathroom.png`, light and
    dark; labels and 48 dp targets in place.
- [ ] T5: Entry form, add and edit (#27) – covers AC-6, AC-12, AC-13, AC-15 to AC-26, AC-49, AC-52, AC-62, AC-70 to AC-72
  - Blocked by: T4
  - Modules: `addons/bowel-tracker` (`ui/form`, `ui/drawing`, `domain/`)
  - Done when: tests for every AC listed, including future time, unchanged time, save failure, the discard dialog, and the duck's line for 0 to 8
    kinds and all 28 pairs; `AddEntryFlowTest` and `EditEntryFlowTest` (plan, Test strategy) pass; the form compared side by side with
    `bathroom.png`, at 360 × 640 dp and at 200% text size too.
- [ ] T8: The room (#73) – covers AC-4, AC-5, AC-54 to AC-59 (and its part of AC-50)
  - Blocked by: T5
  - Modules: `addons/bowel-tracker` (`ui/bathroom`, `ui/drawing`, `navigation/`)
  - Done when: the addon opens in the room with the Classic duck; tests for every AC listed, including a pull that is too short, no entries and loading failed;
    `AddEntryFlowTest` starts from the room; the screen compared side by side with `bathroom.png`, and its dark version shown to Cata. The
    shelf stays empty and the Trophies button comes with T9; tapping the duck comes with T10.
- [ ] T9: Trophies (#74) – covers AC-64 to AC-68, AC-73, AC-74 (and its part of AC-50)
  - Blocked by: T8
  - Modules: `addons/bowel-tracker` (`ui/trophies`, `ui/found`, `ui/bathroom`, `domain/`)
  - Done when: tests for each trophy with an entry that just meets its condition and one that just misses it; `TrophiesFlowTest` passes; the cabinet and
    all 18 drawings compared side by side with `bathroom.png` and `bathroom-collections.png`. The line about new ducks comes with T10.
- [ ] T10: Ducks (#75) – covers AC-50, AC-75 to AC-82
  - Blocked by: T9
  - Modules: `addons/bowel-tracker` (`ui/ducks`, `ui/found`, `ui/bathroom`, `ui/form`, `domain/`, `data/`)
  - Done when: tests for each duck's unlock, for the chosen duck being locked again and for a failed store; `DucksFlowTest` passes; all 24
    drawings, in all four moods, compared side by side with `bathroom-collections.png`.
- [ ] T7: Delete and accessibility check (#29) – covers AC-39 to AC-41, AC-46, AC-60, AC-69
  - Blocked by: T10, 000 T10
  - Modules: `addons/bowel-tracker`, `composeApp` (tests only), `maestro/bowel-tracker/`
  - Done when: delete tests pass, including failure; `DeleteEntryFlowTest` and `BowelTrackerFlowTest` pass; labels, 48 dp targets and 200% text
    size asserted on every screen; a Maestro flow that pulls the paper and adds an entry runs on the Android emulator.
- [ ] T6: Location in the entry form (#28) – covers AC-27 to AC-38, AC-44, AC-48
  - Blocked by: T1, T7
  - Modules: `addons/bowel-tracker`, `maestro/bowel-tracker/`
  - Done when: the location capability is declared; tests for granted, approximate, denied, blocked, off, timeout
    and cancel, app sent to the background; labels and 48 dp targets on the new controls; no position logged; `BowelTrackerFlowTest`
    also exports an entry with a location; the add-entry Maestro flow saves an entry with a simulated location on the Android emulator.

T6 comes last: it depends on an alpha library, and the addon is useful without it.

T8, T9 and T10 were added on 29 Dec 2026 with the bathroom, so the order is T2, T3, T4, T5, T8, T9, T10, T7, T6, with T1 at any time.
