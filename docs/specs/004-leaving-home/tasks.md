# 004 – Tasks

Spec: [spec.md](spec.md) · Plan: [plan.md](plan.md) · Feature issue: #101

Every task that builds a screen builds it [as drawn](../../design/hall/README.md), puts it next to its mockup in the pull request and lists every difference. iOS parts wait (DEC-0014) and go to [ios-later.md](../ios-later.md).

**Beside the bowel tracker.** No task here touches `addons/bowel-tracker`. T2 to T9 touch only this addon. T1 adds one line in `composeApp`. T10, T11, T13 and T15 touch `composeApp`, `androidApp` or `core/testing`, which 001 T1 and T6 also change: before starting one, check that no open 001 pull request touches the same files, and whoever merges second resolves the conflict.

It is built in three steps that each work alone: lists and checks (T1 to T9), reminders (T10 to T14), photos and clips (T15 to T17). Each task builds AC-108 to AC-110 and AC-126 and AC-127 for its own screens.

- [x] T1: Leaving home addon and storage (#102) – covers AC-8, AC-112, AC-114, AC-116, AC-117, AC-119, AC-121, and AC-120 for rows and the database
  - Blocked by: none
  - Modules: `addons/leaving-home` (`/new-addon leaving-home 004`), `composeApp` (one line in `registeredAddons`), `maestro/leaving-home/`
  - Done when: the whole schema v1 of the plan with its JSON committed, with every column of `leaving_check_item`; the ready-made things, rooms and starter lists, written on any first entry; export, delete, `today()` and `exportable()` tested; `AddonContractTests` pass; the start screen is a placeholder; a Maestro flow adds and removes the addon.
- [x] T2: Drawings and colours of the hall (#103) – covers no AC by itself
  - Blocked by: T1
  - Modules: `addons/leaving-home` (`composeResources`, `ui/drawing`)
  - Done when: item pictures, stamps and hall drawings made from `docs/design/hall/art/` and the screens' SVGs, light and dark, with a preview of all of them beside `all-stamps.png` in the pull request.
  - Left to the screens that use them: the 24 × 24 symbols, the temperature dial (T4) and the large clock of the reminder (T12). The
    pictures are the same in light and dark, and the dark ones (coffee machine, television, headphones) are hard to see on a
    dark surface, the dark picture tiles of direction.md included. T3 put light tiles behind the pictures in dark (direction.md), Claude's choice until Cata says otherwise.
- [x] T3: Lists and the collection (#104) – covers AC-9, AC-11 to AC-13, AC-15 to AC-21, and AC-121 for lists and things
  - Blocked by: T2
  - Modules: `addons/leaving-home`
  - Done when: a temporary picker of lists is the start screen; `ListFlowTest` builds a list and finds it after a restart; limits and failures tested; compared with `list` and `collection*`. The list's start button and take card come with T5; the collection's group Yours, with Make your own (AC-19), comes with T4.
- [x] T4: The item form and own things (#105) – covers AC-14, AC-22 to AC-34, the group Yours of AC-19, and AC-121 for own things
  - Blocked by: T3
  - Modules: `addons/leaving-home`
  - Done when: an own thing is added, edited and deleted in `ListFlowTest`; compared with `item-*`. AC-33 also covers the dialog that names a list and the room dialog.
- [x] T5: The check and what to take (#106) – covers AC-10, AC-35, AC-37 to AC-39, AC-41, AC-42, AC-44 to AC-52, the start button and take card of AC-9, and the "only today" part of AC-19 and AC-20
  - Blocked by: T4
  - Modules: `addons/leaving-home`
  - Done when: ticking, skipping, notes, windows and someone staying home tested; a half-done check comes back after a restart in `CheckFlowTest`; compared with `check`, `check-half`, `check-full`, `check-skipped`, `check-someone-home`, `item-sheet`, `take`. The sheet has no photo or clip yet, and AC-49's key is T6.
- [x] T6: Leaving and closed checks (#107) – covers AC-36, AC-40, AC-53 to AC-57, AC-59, AC-128, and the key of AC-49
  - Blocked by: T5
  - Modules: `addons/leaving-home`, `maestro/leaving-home/`
  - Done when: the key works by drag and by screen reader; `CheckFlowTest` finishes a check; a failed finish leaves it open; finishing keeps nothing of things removed from the list, their notes included (tested against the export), and no ticked state; compared with `check-all-ready` and `check-leave-unchecked`; a Maestro flow finishes a check. Leaving returns to the picker until T7.
- [x] T7: The stamp and the summary (#108) – covers AC-58, AC-61, AC-62, AC-65, AC-68, and AC-60 from Home and Today
  - Blocked by: T6
  - Modules: `addons/leaving-home`
  - Done when: stamp choice and result texts tested; compared with `stamp` and `summary`.
- [x] T8: The hall and earlier checks (#109) – covers AC-1 to AC-7, AC-63, AC-64, AC-66, AC-67, AC-113, and AC-60 from quick add
  - Blocked by: T7
  - Modules: `addons/leaving-home`
  - Done when: the hall replaces the picker; `CheckFlowTest` finds the check in the history after a restart; compared with `hall` and `history`. The clock shows no reminder yet, and the gear comes with T9.
- [x] T9: Settings and keeping old checks (#110) – covers AC-103 (history and stamp), AC-105 (deleted when the addon opens), AC-106 (checks), AC-121 for checks deleted by age, and the gear of AC-1
  - Blocked by: T8
  - Modules: `addons/leaving-home`
  - Done when: the history choice with its question before a shorter time deletes, and the stamp switch; deleting by age tested with a fixed clock; compared with `settings`.
- [ ] T10: `core/notifications` (#111) – covers no AC by itself
  - Blocked by: none
  - Modules: `core/notifications`, `core/testing`, `composeApp` (Koin module), `androidApp` (host, permission launcher)
  - Done when: interfaces with KDoc, `BackgroundAddon`, the host that `ShellApplication` implements so receivers reach Koin, Android alarms, notifications and receivers, the open activity (the fakes come with T12, the first test that uses them); `check-offline.sh` and `check-input-safety.sh` pass. The device smoke that sees a notification is T13's: before that nothing in the app shows one.
- [ ] T11: The shell calls background addons (#112) – covers AC-102, AC-115, AC-118 (the shell's side, and the addon's note)
  - Blocked by: T1, T10
  - Modules: `core/addon-api`, `composeApp`, `androidApp`, `addons/leaving-home`
  - Done when: tests with a fake background addon for add, remove, start, alarm, tap and an unknown id; the export dialog shows `leaving_export_note`; ADR-0020 amended, spec 000 AC-17 and AC-38 updated.
- [ ] T12: The reminder screen (#113) – covers AC-81 to AC-86, AC-96, AC-97, AC-104, AC-103 (reminders), AC-121 for reminders, and the reminders in AC-3 and AC-4 (the clock's tap and `leaving_set_time` too)
  - Blocked by: T9, T11
  - Modules: `addons/leaving-home`, `core/testing` (`FakeAlarms`, `FakeNotifications`)
  - Done when: time rules tested across DST, zones and midnight; a saved reminder is found after a restart; denied permissions tested; having seen the AC-97 explanation alone doesn't make the addon exportable (AC-119); compared with `reminder*`.
- [ ] T13: Alarms and the reminder's notification (#114) – covers AC-87 to AC-95, AC-98, AC-111, the daily deletion of AC-105, and AC-120 for alarms
  - Blocked by: T12, T6
  - Modules: `addons/leaving-home`, `core/testing` (extra Koin modules for addon flow tests, unless 001 T1 added them), `maestro/leaving-home/`
  - Done when: `ReminderFlowTest`: the alarm is set, and after it the notification shows once; each button tested; compared with `notification`; a Maestro flow sees a reminder arrive; store declarations of DEC-0010 updated; Cata tries it on a real phone.
- [ ] T14: The reminder to finish (#115) – covers AC-99 to AC-101, and its switch of AC-103
  - Blocked by: T13
  - Modules: `addons/leaving-home`
  - Done when: tested with fakes: once per check, not while the check is in front, gone when finished.
- [ ] T15: `core/media` (#116) – covers no AC by itself
  - Blocked by: none
  - Modules: `core/media`, `core/testing`, `composeApp` (Koin module), `androidApp`, `gradle/libs.versions.toml`
  - Done when: CameraX builds with our Compose version; a camera interface bound in Koin with a fake; photo without position, clip without sound and at most 10 s, checked on the emulator; `check-offline.sh --classpath` passes.
- [ ] T16: Taking photos and clips (#117) – covers AC-43, AC-69 to AC-75, AC-77
  - Blocked by: T5, T7, T15
  - Modules: `addons/leaving-home`, `core/storage`, `core/media` (Coil, clip player), `gradle/libs.versions.toml`
  - Done when: `ProofFlowTest`: a photo ticks the item and is there after a restart; denied, missing and failing camera tested; compared with `camera-photo` and `camera-clip`; the sheet and the summary show photo and clip. A photo or clip counts as a record, so a hidden thing that has only one is kept when the check ends.
- [ ] T17: Looking at proof and deleting it (#118) – covers AC-76, AC-78 to AC-80, AC-107, AC-103 (proof), AC-106 (proof), and AC-120 for files
  - Blocked by: T16, T9, T13
  - Modules: `addons/leaving-home`
  - Done when: deletion by days tested with a fixed clock and after a failed file delete; `ProofFlowTest` finds the photo gone after its days.
- [ ] T18: Accessibility and whole journeys (#119) – covers AC-126, AC-127, and a check of AC-108 to AC-110 on every screen
  - Blocked by: T14, T17
  - Modules: `addons/leaving-home`, `composeApp` (tests)
  - Done when: labels, 48 dp and 200% text asserted on every screen; a long list scrolls while a row is dragged (T3 moves a row only within what is on the screen); `DeleteFlowTest` passes.
- [ ] T19: Import (#120) – covers AC-122 to AC-125
  - Blocked by: T17 and spec 002's tasks
  - Modules: `addons/leaving-home`, `docs/specs/002-import-data`
  - Done when: export then import gives the same data; every rejection tested; spec 002 updated.
