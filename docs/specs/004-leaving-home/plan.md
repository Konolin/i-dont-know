# 004 – Plan

Spec: [spec.md](spec.md) · Look: [approved mockups](../../design/hall/README.md)

## Context

Facts found before planning.

- The contract is `Addon` and `AddonData` with `export()`, `deleteAllData()`, `exportable()` and `today()`; it has no hook for start, add, remove, alarms or notifications (`core/addon-api/…/Addon.kt`, `AddonData.kt`; ADR-0020).
- Addons are listed in `registeredAddons` and their Koin modules are loaded at every start (`composeApp/…/ShellStart.kt`). `AddonNavigator` has only `open` and `back`.
- The shell keeps the back stack in `ShellViewModel`; a route of an addon is `AddonRoute(id, route)` (`shell/Routes.kt`).
- A database is opened and deleted only by `AddonDatabaseHolder`; `observe` answers `empty` until the file exists (`core/storage`). All files live under `ProtectedFiles.root`; there is no directory for an addon's own files yet.
- The platform pattern for something that needs the activity is `DialogFileSaver`: an interface in `core`, attached by `MainActivity` in `onStart` (`androidApp/…/MainActivity.kt`).
- The manifest has no permissions, one exported activity and no backup (`androidApp/src/main/AndroidManifest.xml`; `check-input-safety.sh` fails on an exported receiver or service).
- Flow tests run one addon with `runAddonFlowTest`; it takes no extra Koin modules (`core/testing/…/AddonFlowTest.kt`). Spec 001 T1 plans to add that.
- `core/media` and `core/notifications` don't exist. No CameraX or Coil entry is in `gradle/libs.versions.toml`.
- Import (spec 002) is not planned or built, so AC-122 to AC-125 wait for it.

## AC coverage

| AC | Plan section | Task |
| --- | --- | --- |
| AC-8, AC-112, AC-114, AC-116, AC-117, AC-119, AC-121 | Storage; Export and delete | T1 (AC-121 also in T3, T4, T9, T12 for what they delete) |
| AC-9, AC-11 to AC-13, AC-15 to AC-21 | Screens | T3 |
| AC-14, AC-22 to AC-34 | Screens | T4 |
| AC-10, AC-35, AC-37 to AC-39, AC-41, AC-42, AC-44 to AC-52 | Screens | T5 |
| AC-36, AC-40, AC-53 to AC-57, AC-59, AC-128 | Screens | T6 |
| AC-58, AC-61, AC-62, AC-65, AC-68 | Screens | T7 |
| AC-1 to AC-7, AC-60, AC-63, AC-64, AC-66, AC-67, AC-113 | Screens | T7, T8 (reminder parts of AC-3 and AC-4 in T12) |
| AC-105, AC-106 | Screens | T9 (daily alarm in T13, proof in T17) |
| AC-102, AC-115, AC-118 | Addon contract changes; Platform code | T11 (the addon's alarms in T13) |
| AC-81 to AC-86, AC-96, AC-97, AC-104 | Reminders | T12 |
| AC-87 to AC-95, AC-98, AC-111 | Reminders | T13 |
| AC-99 to AC-101 | Reminders | T14 |
| AC-43, AC-69 to AC-75, AC-77 | Proof | T16 |
| AC-76, AC-78 to AC-80, AC-103, AC-107, AC-120 | Proof; Export and delete | T17 |
| AC-108 to AC-110, AC-126, AC-127 | Test strategy (each screen's task builds its own part) | T18 checks |
| AC-122 to AC-125 | Export and delete | T19 |

## Modules touched

| Module | Change |
| --- | --- |
| `addons/leaving-home` | New, from the template: `domain/`, `data/`, `di/`, `navigation/`, `ui/` (`hall`, `list`, `collection`, `item`, `take`, `check`, `proof`, `summary`, `history`, `reminder`, `settings`, `drawing` with `LeavingColors.kt`) |
| `core/notifications` | New (ADR-0029, ADR-0031): interfaces, `BackgroundAddon`, Android alarms, notifications, receivers and the not-exported open activity |
| `core/media` | New (ADR-0030): camera composable, clip player, permission launcher, photo scaling |
| `core/addon-api` | `exportNote` (ADR-0031) |
| `core/storage` | A directory under `ProtectedFiles` for an addon's own files |
| `core/testing` | `FakeAlarms`, `FakeNotifications`, `FakeCamera`; extra Koin modules for addon flow tests |
| `composeApp` | Register the addon; call `BackgroundAddon`; open screens from a notification; export note |
| `androidApp` | Permission launchers, start of the shell's rescheduling, manifest permissions |

## Addon contract changes

`Addon.exportNote` (optional) and the optional `BackgroundAddon` in `core/notifications` (ADR-0031). Cata accepts them by merging this plan.

## Storage

`LeavingHomeDatabase` version 1, file `leaving-home.db`. **T1 builds the whole schema**, so nothing migrates before the first release. Ids are `Uuid`, times UTC epoch ms; codes, not names, for ready-made things, pictures, kinds, rooms and stamps.

| Table | Holds |
| --- | --- |
| `leaving_list` | name, or the code of a starter list; position, day it is silent |
| `leaving_item` | a thing on a list, or with no list a remembered setup: catalogue code or own id, check or take, name if changed, picture, kind, words, temperature, state, room, always a photo, only when nobody is home, only today, position |
| `leaving_own` | the user's own things |
| `leaving_reminder` | once or weekly, date or days, leaving time as clock minutes, minutes before, list, on, last date shown, time put off to |
| `leaving_check` | list id and name, time zone, started, finished, closed, stamp, summary put away, someone stays home, last change, nudged |
| `leaving_check_item` | the check, the id of the item on the list, its catalogue code or own id, check or take, position; tick with its time and the state it was ticked for, skip, note; the copy of name, picture, kind, words, temperature, state and room, filled when the check ends |
| `leaving_proof` | check item, photo or clip, file name, time taken |
| `leaving_settings` | one row with a fixed id |
| `deleted_record` | ADR-0023 |

The starter lists and their things have fixed ids and the `updatedAt` of AC-8, and are written on the first entry into the addon, from the hall, quick add or a notification. An open check keeps only what the user changed and reads the rest from the list, which gives AC-51.

## Export and delete

`export()` reads every exported table in one transaction into DTOs without default values, `formatVersion` 1. `deleteAllData()` cancels the addon's alarms and notifications, deletes its files, then `closeAndDelete()`; safe to call again. `exportable()` is `Nothing` without a file or with only the untouched starter lists; `today()` never creates the file.

## Platform code

- `core/notifications`: ADR-0029. A receiver starts the process and `ShellApplication` starts Koin as always. There is no global Koin, so the receiver asks a host interface of `core/notifications` that `ShellApplication` implements, which hands the call to the addon's `BackgroundAddon`. Permission asked from a screen through a launcher that `MainActivity` attaches.
- `core/media`: ADR-0030, the same launcher pattern for `CAMERA`, and a camera interface bound in Koin that draws the viewfinder, so a test can bind a fake.
- iOS: nothing but what keeps shared code compiling; listed in `ios-later.md` by each task.

## Reminders

`domain` works out the next leaving and reminder time from a reminder, a clock and a zone (pure functions, AC-94, AC-95). `reschedule` cancels and sets all alarms from the database, so every cause uses one path. Notification buttons and alarms write first and show after.

## Proof

The camera is a screen of the addon around `core/media`'s viewfinder. A file is written under a temporary name, renamed, then recorded; a file without a record is deleted when the addon opens (AC-80). A record is removed before its file. A daily alarm does AC-78 and AC-105.

## Test strategy

| Level | What |
| --- | --- |
| Logic | catalogue, windows, counting, stamp choice, reminder times across DST and zones, 12-hour closing, limits |
| Storage | every table's export and delete, `deleted_record`, rollback, `today()` and `exportable()` without a file |
| Screen states | camera denied, missing and failing; notifications off; load and save failures |

| Flow test | Ends in, after a restart | Task |
| --- | --- | --- |
| `ListFlowTest` | a list built from the collection and an own thing is as left | T3, T4 |
| `CheckFlowTest` | a half-done check comes back; a finished one is in the history | T5, T6, T8 |
| `ReminderFlowTest` | a saved reminder sets the right alarm; after the alarm the notification shows once | T13 |
| `ProofFlowTest` | a photo ticks the item and is gone after its days | T16, T17 |
| `DeleteFlowTest` | delete leaves no row, file or alarm | T18 |

Classes are named as in the `architecture` skill's table. Device smoke (Maestro): add the addon and finish a check (T6); save a reminder and see the notification (T13). Faked: clock, time zone, alarms, notifications, camera, permissions. Every screen is compared with its mockup in its pull request.

## Risks

- Phone makers stop alarms of unused apps: try on a real phone early (T13).
- The key drag near Android's back gesture at the screen's edge (T6).
- CameraX 1.7.0 with our Compose version is not yet built here; T15 starts with that.
- The bowel tracker changes `composeApp`, `androidApp` and `core/testing` in its T1 and T6. A task here that touches them checks for an open 001 pull request first.

## Decisions needing an ADR

ADR-0029 (alarms and notifications), ADR-0030 (camera and proof files), ADR-0031 (contract additions). All Proposed; merging this plan accepts them.
