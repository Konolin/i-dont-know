# 001 – Plan

Spec: [spec.md](spec.md)

## Context

Facts found before planning, each with its source.

- This plan builds on spec 000's modules, all merged:
  `core/addon-api` (`Addon`, `AddonNavigator`, and `AddonData` with `export()` returning plaintext JSON and `deleteAllData()`),
  `core/storage` (`AddonDatabaseHolder`, `ProtectedFiles`), `core/testing` (`AddonContractTests`, `AddonFlowTest`), `core/ui` (`TopBar` with a
  subtitle, `AppButton`, `AppTheme`), and `addons/_template`.
- A screen's ViewModel lives as long as its route is on the back stack, also while another screen covers it
  (`rememberViewModelStoreNavEntryDecorator`, `composeApp/…/shell/AppShell.kt`). `AddonNavigator` has `open` and `back`, no results.
- The bathroom's drawing colours, light and dark, are in `docs/design/direction.md` → The bathroom.
- New addons are created with `/new-addon`, which copies `addons/_template` (`.claude/skills/new-addon/SKILL.md`).
- Location: foreground one-shot only, through a new `core/location` service; Android `LocationManager`
  (`getCurrentLocation` on API 30+, `requestSingleUpdate` on API 29), precise position through the system location
  button (`androidx.core.locationbutton`, an alpha that shows the normal prompt on Android 16 and lower); iOS Core Location "When In Use" with `requestLocation()`; no Play services
  (ADR-0018; `.claude/rules/core.md`, `.claude/rules/ios.md`; `check-offline.sh` forbids `com.google.android.gms`).
- Entities: `Uuid` id stored as text, UTC epoch-ms `createdAt`/`updatedAt` from an injected `Clock`, nullable
  `deletedAt`; a deleted record leaves only its id and `deletedAt` in the `deleted_record` table (ADR-0023); schema JSON
  committed and frozen (ADR-0017; `kmp-conventions` → Storage).
- Dates and times use `kotlinx-datetime`, never `java.time` (`kmp-conventions` → Source sets); accepted as a library in ADR-0022.
- UI state holds values, not display strings; formatting happens in composables with string resources
  (`architecture` skill → Data shapes).
- User text is length-capped in the domain layer (`kmp-conventions` → Input safety).
- Spec 000 AC-26 lists an addon for export only if it has a record (`exportable()`).
- Searches with no results: `grep -r "LocationManager\|CLLocationManager" .` outside `docs/` and `.claude/` → 0 matches.

## AC coverage

| AC | Plan section | Task |
| --- | --- | --- |
| AC-42, AC-43, AC-53 | Export and delete | T2 |
| AC-3, AC-14, AC-21, AC-45 | Storage (domain rules) | T3 |
| AC-1, AC-2, AC-7 to AC-11, AC-47, AC-51, AC-61 | Screens | T4 |
| AC-6, AC-12, AC-13, AC-15 to AC-26, AC-49, AC-52, AC-62, AC-70 to AC-72 | Screens, The duck | T5 |
| AC-4, AC-5, AC-54 to AC-59 | Screens (T4 builds the list's part of AC-4 and AC-5; the shelf of AC-54 stays empty until T9) | T8 |
| AC-64 to AC-68, AC-73, AC-74 | Trophies and ducks (the names of the ducks in AC-67 and AC-74 come with T10) | T9 |
| AC-50, AC-75 to AC-82 | Trophies and ducks (every screen's task builds its own part of AC-50) | T10 |
| AC-39 to AC-41 | Export and delete | T7 |
| AC-46, AC-60, AC-69 | Screens | T7 (checks them; every screen's task builds its own part) |
| AC-27 to AC-38, AC-44, AC-48 | Platform code | T6 |

## Modules touched

| Module | Change |
| --- | --- |
| `core/location` | New: `LocationProvider` and `LocationPermissionLauncher` interfaces, and a `LocationButton(label, onResult)` composable (the system button on Android, a normal button with `label` on iOS), with Android and iOS implementations |
| `androidApp` | Registers the Android permission launcher with the activity; manifest declares the location permissions (ADR-0018) |
| `core/testing` | `FakeLocationProvider` |
| `addons/bowel-tracker` | New addon: `BowelTrackerAddon`, `di/`, `navigation/`, `ui/bathroom`, `ui/list`, `ui/detail`, `ui/form`, `ui/trophies`, `ui/ducks`, `ui/found`, `ui/drawing` (the roll and the duck, used by several screens), `domain/`, `data/` |
| `composeApp` | Add to `registeredAddons` and add the module dependency |

## Addon contract changes

None. Uses the contract from spec 000 as is: `roomName` `bowel_room`, `roomColor` teal, `roomArt` the bath and toilet of
`docs/design/home.png`, moved closer together to fit 112 dp, `quickAction` = `bowel_add` opening
the form route (AC-52), and `today()` from the newest entry dated today in the device's time zone (AC-53).

## Storage

`BowelTrackerDatabase` version 1, file `bowel-tracker.db` through `AddonDatabaseHolder`, one table `bowel_entry`
(`BowelEntryEntity`, `BowelEntryDao`):

| Column | Type | Notes |
| --- | --- | --- |
| `id` | TEXT primary key | `Uuid` |
| `occurredAt` | INTEGER | UTC epoch ms |
| `timeZoneId` | TEXT | IANA id at logging time |
| `ratingHalfPoints` | INTEGER | 0–10 |
| `kinds` | TEXT | codes in the order of AC-62 with a comma between them, such as `HARD,LONG`; empty for none |
| `tag` | TEXT, nullable | `HOME`, `WORK`, `FRIENDS_HOME` |
| `latitude`, `longitude` | REAL, nullable | |
| `accuracyMeters` | REAL, nullable | |
| `description` | TEXT | ≤ 500 code points, checked in domain |
| `createdAt`, `updatedAt` | INTEGER | UTC epoch ms |

one table `chosen_duck` (`ChosenDuckEntity`) with at most one row: `id` TEXT primary key, `duck` TEXT (a code such as `NIGHT_OWL`), `createdAt` and `updatedAt`
INTEGER; and one table `deleted_record` (`DeletedRecordEntity` from `core/storage`): `id` TEXT primary key, `deletedAt` INTEGER. The first choice inserts the row
and a later one updates it, in one transaction; nothing deletes it but `deleteAllData()`.

`kinds` is one column and not a table of its own: the app always reads whole entries, and never searches by kind. The codes are `EASY`, `HARD`, `LONG`,
`QUICK`, `SPICY`, `EMERGENCY`, `FALSE_ALARM`, `ROUND_TWO`.

No index: one person logs a few entries a day, the list loads them all, and adding one later is an easy migration.
Schema JSON `schemas/.../1.json` committed. No migration yet (version 1).

In the domain model `BowelEntry` only the tag and the location are optional, as in the table. A row with only part of a location,
or with a tag, a kind or a duck the app doesn't know, is a bug: reading it fails as `StorageFailed` (AC-50), because skipping it would also drop it from the backup
unnoticed. An edit is an `UPDATE … WHERE id = :id`; no matching row is `NotFound`, so an
edit can't bring a deleted entry back. `BowelEntryRepository` (domain) is implemented by `RoomBowelEntryRepository` (data);
expected failures are `BowelTrackerError` (`NotFound`, `StorageFailed`). `Rating` is a value class of half
points (0–10); `EntryKind` is an enum in the order of AC-62, and an entry holds a `Set` of them. `TimeOfDay` and the list date label are computed in `domain` from `occurredAt` + `timeZoneId`
(AC-3, AC-45) and formatted in `ui` (AC-47).

## Export and delete

- `export()`: all rows as JSON (AC-42). `chosenDuck` is null when nothing was chosen. `formatVersion` stays 1 with `kinds` and `chosenDuck` in it, because no version of the app has written an export file yet. Timestamps are epoch milliseconds, and every key is always there:

  ```json
  {"formatVersion":1,"chosenDuck":{"id":"<uuid>","duck":"NIGHT_OWL","createdAt":1796637600000,"updatedAt":1796637600000},"entries":[{"id":"<uuid>","occurredAt":1796637600000,"timeZoneId":"Europe/Berlin",
   "ratingHalfPoints":7,"kinds":["HARD","LONG"],"tag":null,"latitude":null,"longitude":null,"accuracyMeters":null,"description":"",
   "createdAt":1796637600000,"updatedAt":1796637600000}]}
  ```

- The DTOs `BowelExportV1` / `BowelEntryExportV1` in `data/export/` have **no default values**: kotlinx.serialization
  leaves out properties equal to their default, and import rejects a file with a missing key.
- `deleteAllData()`: `AddonDatabaseHolder.closeAndDelete()`; idempotent; the next use reopens an empty database
  (tested: delete all, then add an entry).
- Import is spec 002; nothing here reads export files.
- `today()`: `NotYet` when the database file doesn't exist, else the latest entry time within today's local date.
- `exportable()`: `Nothing` when the database file doesn't exist, else `SELECT EXISTS(SELECT 1 FROM bowel_entry)`.
- Entry delete (AC-40): one transaction that deletes the row and inserts its id into `deleted_record`.

## Screens

| Screen | Classes | Route |
| --- | --- | --- |
| The room (start, from T8 on) | `BathroomScreen`, `BathroomContent`, `BathroomViewModel`, `BathroomUiState` | `BathroomRoute` |
| Entry list (start until T8) | `EntryList…` | `EntryListRoute` |
| Detail | `EntryDetail…` | `EntryDetailRoute(id)` |
| Form | `EntryForm…`, `RollRatingInput`, `KindPicker` | `EntryFormRoute(id: String?)` (null = add) |
| Trophies | `Trophies…` | `TrophiesRoute` |
| Ducks | `Ducks…` | `DucksRoute` |
| Found (part of the form) | `FoundContent`, `NewDuckContent` | none: the form shows it after saving |

The start screen is called bathroom in code, because `Room…` already names what is built on the Room database.

**Drawing.** What never changes shape (toilet, shelf, mirror, towel, 18 trophies) is a vector drawable, with a dark version in `drawable-dark` where the table in
direction.md has one. A duck is a drawable for each of the 24, drawn without eyes unless it has its own; `DuckDrawing(duck, mood)` in `ui/drawing` puts the
eyes on top and mirrors it when it faces the wall. An outline is the same drawable with a single-colour `ColorFilter`, so nothing is drawn twice.
`PaperRoll(rating, …)` draws the roll on a `Canvas`, because it follows the rating and the finger. Colours that code needs are in one file,
`BathroomColors.kt`, copied from direction.md. Drawings have no label of their own; the control or text beside them does. The drawings are made from the
SVG files in `docs/design/bathroom-art/`; in a duck's file the group `eyes` is left out of the drawable and drawn by mood. A vector drawable has no dashed
lines, so those become separate pieces.

**The rating control.** `RollRatingInput` is one slider for accessibility (`progressBarRangeInfo` and `setProgress`), plus the two buttons for
half a point. The drag starts on the roll or its paper and is consumed there, so the form doesn't scroll with it. The paper's length follows the
finger; the rating changes every 15 dp (AC-16).

T3 shows the Material 3 `DatePicker` and `TimePicker`, the dragged roll inside a scrolling form, and the slider semantics on a temporary debug screen
before T5 builds on them. Labels and 48 dp targets go in with each screen; T7 checks them all (AC-46).

**The duck.** What it says is a value in `domain`, `DuckLine` (hello, ask, a rating, no kind, one kind, a pair, many, all), so the rules of
AC-59 and AC-71 are tested without a screen; `ui` turns it into a string resource. `kindLine(picked: List<EntryKind>)` takes the kinds in
the order they were picked. The form's ViewModel keeps that order; nothing stores it. A pair is the same in both orders.

**After saving.** `BathroomViewModel` stays alive under the form. It remembers the ids it first loaded; an entry with another id was added since,
and the one with the latest `createdAt` decides the duck's line (AC-59). So the form passes nothing back. The found screen (AC-74, AC-75) is a state of the
form's own screen and not a route: after it the form goes `back()` as always, which also works for quick add. If the entries can't be read right after saving,
it is skipped, because the entry is stored.

## Trophies and ducks

- `Trophy` is an enum in the order of AC-65 with its rarity. `foundTrophies(entries): Map<Trophy, BowelEntry>` in `domain` goes through the entries once in
  order of entry time (creation time when equal) and gives each found trophy the entry that completed it (AC-68). `trophyProgress(entries, trophy)` counts for AC-67.
- `Duck` is an enum in the order of the spec's table, each with its `Unlock` (`AtEntries(n)` or `WithTrophy(trophy)`). `unlockedDucks(entries)` uses `foundTrophies`.
- What an entry brought is what is found or unlocked with all entries and not without that entry (AC-74, AC-75).
- All of it runs over a list that is loaded anyway: 10 years of three entries a day are about 11,000 rows, one pass each.
- `ChosenDuckRepository` (domain) is implemented by `RoomChosenDuckRepository` (data). `shownDuck(chosen, unlocked)` answers Classic while the chosen one is
  locked (AC-81).

## Platform code

`core/location`:

```kotlin
public interface LocationProvider {
    public suspend fun isLocationEnabled(): Boolean                 // checked first (AC-34); on iOS off the main thread
    public suspend fun permissionState(): LocationPermissionState   // Granted(precise), CanAsk, Blocked
    public suspend fun requestPermission(): LocationPermissionState
    public suspend fun currentPosition(timeout: Duration): PositionResult // Position (accuracy always valid), Unavailable
}
```

- `LocationPermissionLauncher` is the seam for the platform prompt: `androidApp` registers the Android
  implementation with the activity's result registry; iOS needs no launcher.
- Android: the system location button asks for the permission on Android 17+; below that, its library falls back to the
  normal prompt through `LocationPermissionLauncher`. Request whenever it isn't granted. "Blocked" means
  `shouldShowRequestPermissionRationale` is false both before and after a refusal. Dismissing the first prompt looks
  the same, so nothing is remembered: the next tap asks again. Open settings with
  `Settings.ACTION_APPLICATION_DETAILS_SETTINGS`.
- Android provider: `fused` when it exists (API 31+) and is enabled; otherwise `network` and `gps` together, first valid fix
  wins. GPS alone usually fails indoors. A fix without `hasAccuracy()` isn't valid (AC-35). On cancel (AC-36) use the
  `CancellationSignal` on API 30+, `removeUpdates(listener)` on API 29.
- iOS: `CLLocationManager` with a Kotlin delegate; `denied` also means location is off for the whole phone, so
  `locationServicesEnabled` is checked first; a negative accuracy is an invalid fix; `authorizationStatus` maps to the states; `accuracyAuthorization`
  reduced = approximate (AC-31); `requestLocation()` once, `stopUpdatingLocation()` on cancel;
  `UIApplicationOpenSettingsURLString` for AC-33. `NSLocationWhenInUseUsageDescription` added to `iosApp/Info.plist`. Info.plist can't use Compose resources, so
  this is a platform-file exception to the string-resource rule: the text is copied by hand from
  `bowel_location_rationale` (the spec is the source) with a comment pointing to the key.
- The ViewModel never logs positions; Kermit logs only the result type (AC-38).

## Test strategy

- `commonTest`: domain rules (time of day at every boundary incl. 04:59/05:00 and midnight, DST gap and overlap, unchanged time kept to the millisecond, unknown
  zone, description cap with emoji and paste, rating values; every trophy and duck with the entry that just meets its condition and one that just misses it, and entries added out of order;
  `kindLine` for 0 to 8 kinds, and that all 28 pairs have a line of their own), ViewModels for the room, list, detail, form, trophies, ducks and location
  flows with `FakeLocationProvider` and a fixed `Clock` and `TimeZone`.
- `jvmTest`: Room DAO tests (sort order and tie-break, delete leaves only id and time, `updatedAt` when the clock moves back, `exportable()`), export JSON
  shape, `deleteAllData()` leaves no file.
- Flow tests (`jvmTest`, real Koin module, ViewModels and database file; location and the clock are faked):

| Flow test | Steps, ending in what is checked | ACs | Task |
| --- | --- | --- | --- |
| `AddEntryFlowTest` | add an entry with two kinds, restart: the list shows its date, time of day, rating, kinds and tag, and its detail the time and description; from T8 on it starts by pulling the paper in the room, which then shows the entry and the duck's line for the pair | AC-1 to AC-3, AC-7 to AC-9, AC-12, AC-22, AC-55 to AC-59, AC-61, AC-62 | T5, T8 |
| `AddEntryFlowTest`, refused | the database refuses the write: the form stays open with every value and the error; after a restart nothing was stored | AC-23 | T5 |
| `EditEntryFlowTest` | the phone's time zone changes, edit the description, restart: the change is there and the time still shows in the entry's own zone | AC-7, AC-24, AC-25 | T5 |
| `TrophiesFlowTest` | save an entry rated 0: the found screen names Rock bottom, and after a restart the cabinet shows it; change the rating to 3: it is gone | AC-64 to AC-68, AC-74 | T9 |
| `DucksFlowTest` | save an entry rated 5, tap the duck, choose King, restart: King is in the room; change the rating to 3: Classic is back; the tenth entry shows Regular | AC-75 to AC-81 | T10 |
| `DeleteEntryFlowTest` | delete an entry, restart: it is gone from the list, and the file holds only its id and delete time | AC-40 | T7 |
| `DeleteEntryFlowTest`, refused | the database refuses the delete: the entry is unchanged after a restart | AC-41 | T7 |
| `BowelTrackerFlowTest`, in `composeApp` | in the real shell: add the addon, add an entry, export and decrypt: every field and the chosen duck are there (no location until T6 adds one); Home, Today and the export screen show no kind, line, trophy or duck; remove with delete, add again: the list is empty | AC-42, AC-43, AC-69 | T7, T6 |

- Compose UI tests for list, detail, form states and dialogs; string keys asserted, not English text.
- `core/location` Android logic tested on JVM where possible; iOS behaviour checked by a Maestro flow in `ios.yml`
  (`maestro/bowel-tracker/bowel_add_entry.yaml`) with location simulated.

## Risks

- 24 ducks and 18 trophies are a lot of drawing. They are made from finished SVG files and compared with the picture as one sheet per task, not one by one.
- Pulling the roll up and down inside a form that also scrolls up and down may feel wrong. The two buttons always work; T3 tries the pull on a phone-sized
  screen first. If it fights the scrolling, only the paper's own end is dragged.
- On a small phone (360 × 640 dp) or with large text, the drawing and the eight kinds push Save below the fold. The form scrolls (AC-60); T5 looks at it
  at that size.
- Location permission flows differ a lot between Android 10, 12+ and iOS; only CI covers iOS (ADR-0003).
- Whether Compose on iOS turns the rating control's slider semantics into VoiceOver's swipe up and down isn't confirmed;
  T3 checks it. If not, add explicit custom actions.
- The Android location button library is an alpha. Location is the last task, so a delay there doesn't block the addon.

## Decisions needing an ADR

ADR-0018 covers `core/location` and the location button library. ADR-0023 covers the
`deleted_record` table. The bathroom needs none: no new library, no change to the contract, and nothing that can't be changed later.

## Architect review notes

Review on 7 Dec 2026. Applied: `composeApp` wiring and manifest permissions in T1 with a
`LocationPermissionLauncher` seam; storage and domain split into T2 and T3; class, route and table names; Info.plist
exception; database reopen after `deleteAllData()` via `AddonDatabaseHolder`; import stated as spec 002;
capabilities empty in T2, location capability added in T6; kotlinx-datetime recorded in an ADR; picker spike
in T3; labels from the start; corrupt-row handling and tombstone-safe updates.

Model review on 22 Dec 2026 ([report](../../decisions/reviews/2026-12.md)). Applied: Play's location button and provider
order; exact export JSON; `updatedAt` that never goes back; unreadable rows fail instead of vanishing; export and delete
all built in T2, where the contract tests need them; location moved to the end.
