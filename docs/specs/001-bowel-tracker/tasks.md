# 001 – Tasks

Spec: [spec.md](spec.md) · Plan: [plan.md](plan.md) · Feature issue: #22

Every task that builds a screen starts with the [approved mockups and decisions](../../design/bathroom/README.md): build it as drawn, put the built screen
next to its mockup in the pull request, and list every difference.

iOS parts wait until release 1 is fully developed and are listed in [ios-later.md](../ios-later.md) (DEC-0014).

- [x] T1: Location service (#23) – covers no AC directly (used by T6)
  - Blocked by: 000 T8
  - Modules: `core/location`, `core/testing` (`FakeLocationProvider`, extra Koin modules for the addon tests), `composeApp` (`startShell` takes the location module), `androidApp` (permission launcher, manifest permissions)
  - Done when: interfaces and `LocationButton` with KDoc, Android implementation, fake; unit tests for state mapping, timeout
    and cancel, provider choice and a fix without accuracy; the shell's graph test resolves `LocationProvider`, and an addon flow test can bind the fake; the location button library builds on Android;
    `check-offline.sh` and `check-input-safety.sh` pass.
- [x] T2: Bowel tracker addon and storage (#24) – covers AC-42, AC-43, AC-53 (and the data layer for all later tasks)
  - Blocked by: 000 T5, 000 T6
  - Modules: `addons/bowel-tracker` (`/new-addon bowel-tracker 001`), `composeApp`, `maestro/bowel-tracker/`
  - Done when: all four tables of the plan, DAOs, repositories, schema JSON v1 committed; DAO tests (sort and tie-break, delete leaves only id and time,
    `exportable()`, `today()`, clock moved back, an unknown tag, kind, currency or duck fails; the settings stay one row); `export()` JSON matches the plan's
    sample, with places and settings; delete all, then add again works; `AddonContractTests` pass; the addon appears in the catalog with no capabilities yet;
    the start route shows a placeholder until T4, and there is no quick action until T5;
    a Maestro flow that adds and removes it runs on the Android emulator.
- [x] T3: Domain rules and picker spike (#25) – covers AC-3, AC-14, AC-21, AC-45
  - Blocked by: T2
  - Modules: `addons/bowel-tracker` (`domain/`, a temporary debug screen that the placeholder opens and T5 removes)
  - Done when: tests at every time-of-day boundary, DST gap and overlap, unknown zone, description cap with emoji and paste;
    date and time pickers, and a roll whose paper can be pulled above a scrolling form, with slider semantics, and a popover above its button
    (plan, Time sat), shown on Android.
- [x] T19: The duck and what it says (#76) – covers AC-59, AC-70, AC-71 (its lines and moods; T4, T5 and T8 show them)
  - Blocked by: T3
  - Modules: `addons/bowel-tracker` (`ui/drawing`, `domain/`)
  - Done when: `DuckDrawing` draws the Classic duck in all moods, facing both ways, with its bubble; `DuckLine` and `kindLine` with their texts, tested for 0 to 8 kinds and all 28
    pairs; `ObserveShownDuckUseCase` answers Classic; the drawing compared side by side with `all-ducks.png` and the lines with `duck-lines.png`.
- [x] T4: Entry list and detail screens (#26) – covers AC-1, AC-2, AC-7 to AC-11, AC-47, AC-51, AC-61 (and the list's part of AC-4, AC-5, AC-50)
  - Blocked by: T19
  - Modules: `addons/bowel-tracker` (`ui/list`, `ui/detail`, `ui/drawing`)
  - Done when: UI and ViewModel tests for every AC listed, using seeded entries; both screens compared side by side with `entries` and `detail`, light and
    dark; labels and 48 dp targets in place. The rows for the minutes, the pay and what came out come with T11 and T18.
- [x] T5: Entry form, add and edit (#27) – covers AC-6, AC-12, AC-13, AC-15 to AC-26, AC-49, AC-52, AC-62, AC-70 to AC-72, AC-91
  - Blocked by: T4
  - Modules: `addons/bowel-tracker` (`ui/form`, `ui/drawing`, `domain/`)
  - Done when: tests for every AC listed, including future time, unchanged time, save failure, two quick taps on save, the discard dialog, and a line of
    the duck for each kind of change; `AddEntryFlowTest` and `EditEntryFlowTest` (plan, Test strategy) pass; the form compared side by side with
    `form-good`, `form-bad`, `form-kinds` and `ratings.png`, at 360 × 640 dp and at 200% text size too. The minutes and the type come with T11, "New place" with T12,
    the pay with T18, and what an entry brought with T9 and T10.
- [x] T8: The room (#73) – covers AC-4, AC-5, AC-54 to AC-59 (and its part of AC-50)
  - Blocked by: T5
  - Modules: `addons/bowel-tracker` (`ui/bathroom`, `ui/drawing`, `navigation/`)
  - Done when: the addon opens in the room with the Classic duck; tests for every AC listed, including a pull that is too short, no entries, loading failed, and
    more than 5 s on the form; `AddEntryFlowTest` starts from the room; the screen compared side by side with `room` and `room-after-saving`, and its dark version
    shown to Cata. The gear comes with T12, the mirror's button with T13, the shelf with T9 and tapping the duck with T10. So does the part of AC-59 where
    choosing another duck ends the line about a saved entry: until then there is only the Classic one.
- [x] T11: Time sat and what came out (#77) – covers AC-83 to AC-87, AC-89, AC-90
  - Blocked by: T8
  - Modules: `addons/bowel-tracker` (`ui/form`, `ui/detail`, `ui/drawing`, `domain/`)
  - Done when: tests for every AC listed, including the guess for every kind and for halves, a guess that is changed and one that is left alone, an edited entry without
    minutes, closing the popover beside it and with back; `SittingFlowTest` saves minutes and a type; the seven food drawings and the waiter are in the app; the form and the
    popover compared side by side with `form-full-at-work` and `form-what-came-out`, at 360 × 640 dp and at 200% text size too.
- [x] T12: Settings and own places (#78) – covers AC-19, AC-94 to AC-96, AC-99, AC-107, AC-108 (and the gear of AC-54)
  - Blocked by: T11
  - Modules: `addons/bowel-tracker` (`ui/settings`, `ui/form`, `ui/bathroom`, `domain/`, `data/`)
  - Done when: tests for every AC listed, including a name that differs only in capitals, 30 places, a failed store and a failed delete; `PlacesFlowTest` passes; the
    settings compared side by side with `settings-full`, without the pay. The two dialogs have no mockup: show them to Cata in the pull request.
- [x] T18: Pay and what a sitting earned (#79) – covers AC-84, AC-88, AC-97, AC-98, AC-100, AC-101
  - Blocked by: T12
  - Modules: `addons/bowel-tracker` (`ui/settings`, `ui/form`, `ui/detail`, `ui/drawing`, `domain/`)
  - Done when: tests for every AC listed, including a dot and a comma, switching hour and month, and every way an entry can come to or leave Work;
    `PayFlowTest` passes, with a raise that leaves the old entry as it was; no pay in a log; the accountant is in the app; settings, form and detail compared side by side with
    `settings-full`, `form-full-at-work` and `detail`. The list of currencies has no mockup: show it to Cata.
- [x] T13: Stats: calendar and numbers (#80) – covers AC-102 to AC-105 (and the mirror of AC-54, and its part of AC-50)
  - Blocked by: T18
  - Modules: `addons/bowel-tracker` (`ui/stats`, `ui/bathroom`, `ui/drawing`, `domain/stats/`)
  - Done when: the whole mirror opens the stats; tests for every AC listed, including no entries, loading failed, one entry, equal numbers, a month across a change of the clocks and
    an entry logged in another time zone; its part of `StatsFlowTest` passes; the tab compared side by side with `stats-calendar-full`, at 360 dp wide and at 200% text size too.
- [x] T14: Stats: company time (#81) – covers AC-106, AC-109 to AC-111 (and its part of AC-50)
  - Blocked by: T13
  - Modules: `addons/bowel-tracker` (`ui/stats`, `domain/stats/`)
  - Done when: tests for every AC listed, including loading failed, no pay, one pay, more than five, two currencies, entries that aren't counted, and 13 and 14 days;
    its part of `StatsFlowTest` passes; the tab compared side by side with `stats-company-time-full`.
- [x] T15: Stats: tier list (#82) – covers AC-112, AC-113 (and its part of AC-50)
  - Blocked by: T13
  - Modules: `addons/bowel-tracker` (`ui/stats`, `ui/drawing`, `domain/stats/`)
  - Done when: tests for every AC listed, including loading failed, each tier at its limit and just below, 2 and 3 entries, equal averages and a deleted place; its part of
    `StatsFlowTest` passes; the judge is in the app; the tab compared side by side with `stats-tier-list` and `stats-tier-list-not-ranked`.
- [x] T16: Drawings of the trophies (#83) – covers AC-73 (its drawings)
  - Blocked by: T8
  - Modules: `addons/bowel-tracker` (`composeResources/drawable`, `ui/drawing`)
  - Done when: all 18 are in the app, made from `docs/design/bathroom/art/`, also as an outline; one sheet of the built ones compared side by side with `all-trophies.png`.
- [x] T9: Trophies (#74) – covers AC-64 to AC-68, AC-73, AC-74 (and its part of AC-50)
  - Blocked by: T16
  - Modules: `addons/bowel-tracker` (`ui/trophies`, `ui/found`, `ui/form`, `ui/bathroom`, `domain/`)
  - Done when: tests for each trophy with an entry that just meets its condition and one that just misses it; `TrophiesFlowTest` passes; the room's shelf, the cabinet and
    the found screen compared side by side with `room`, `trophies`, `trophies-locked` and `found-trophy`. The line about new ducks (`bowel_found_ducks`) comes with T10.
- [x] T17: Drawings of the ducks (#84) – covers AC-79 (its drawings)
  - Blocked by: T8
  - Modules: `addons/bowel-tracker` (`composeResources/drawable`, `ui/drawing`)
  - Done when: the other 23 are in the app, made from `docs/design/bathroom/art/`, in all four moods and as an outline; one sheet of the built ones compared side by side with `all-ducks.png`.
- [x] T10: Ducks (#75) – covers AC-50, AC-74 to AC-82
  - Blocked by: T9, T17
  - Modules: `addons/bowel-tracker` (`ui/ducks`, `ui/found`, `ui/bathroom`, `ui/form`, `domain/`, `data/`)
  - Done when: tests for each duck's unlock, for the chosen duck being locked again, for a failed store and for leaving the found screen right after choosing;
    a duck chosen after saving an entry says its own hello line in the room, not the line about that entry (AC-59); `DucksFlowTest` passes; compared side by side with `ducks`, `ducks-locked`, `found-duck`, `found-trophy` and `room-another-duck`.
- [x] T7: Delete and accessibility check (#29) – covers AC-39 to AC-41, AC-46, AC-60, AC-69
  - Blocked by: T10, T14, T15, 000 T10
  - Modules: `addons/bowel-tracker`, `composeApp` (tests only), `maestro/bowel-tracker/`
  - Done when: delete tests pass, including failure; `DeleteEntryFlowTest` and `BowelTrackerFlowTest` pass; labels, 48 dp targets and 200% text
    size asserted on every screen; a Maestro flow that pulls the paper and adds an entry runs on the Android emulator.
- [ ] T6: Location in the entry form (#28) – covers AC-27 to AC-38, AC-44, AC-48
  - Blocked by: T1, T7
  - Modules: `addons/bowel-tracker`, `maestro/bowel-tracker/`
  - Done when: the location capability is declared; tests for granted, approximate, denied, blocked, off, timeout
    and cancel, app sent to the background; labels and 48 dp targets on the new controls; no position logged; `BowelTrackerFlowTest`
    also exports an entry with a location; the location button shows on Android and the add-entry Maestro flow saves an entry with
    a simulated location on the emulator; a refusal of the Android 17 button shows the right one of AC-32 and AC-33 (plan.md).
  - Open: all but the last point. It needs an Android 17 phone; until then a refusal there shows `bowel_location_denied`.

T6 comes last: it depends on an alpha library, and the addon is useful without it.

T8 to T19 were added on 29 Dec 2026 with the bathroom and its stats. The tasks above stand in the order they are built, with T1 at any time.
