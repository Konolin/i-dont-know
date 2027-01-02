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
- Entities: `Uuid` id stored as text, UTC epoch-ms `createdAt`/`updatedAt` from an injected `Clock`, no `deletedAt`
  column; a deleted record leaves only its id and `deletedAt` in the `deleted_record` table (ADR-0023); schema JSON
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
| AC-42, AC-43, AC-53 | Export and delete (the whole schema and export file, also for what later tasks fill in) | T2 |
| AC-3, AC-14, AC-21, AC-45 | Storage (domain rules) | T3 |
| AC-59, AC-70, AC-71 | The duck (what it says and how it looks; the screens that show it come with T4, T5 and T8) | T19 |
| AC-1, AC-2, AC-7 to AC-11, AC-47, AC-51, AC-61 | Screens (the detail screen without the rows of AC-84) | T4 |
| AC-6, AC-12, AC-13, AC-15 to AC-26, AC-49, AC-52, AC-62, AC-70 to AC-72, AC-91 | Screens, The duck (AC-22 without the pay and the found screen; AC-19 with the built-in places) | T5 |
| AC-4, AC-5, AC-54 to AC-59 | Screens (AC-54 without the shelf, the mirror's button and the gear; T4 builds the list's part of AC-4 and AC-5) | T8 |
| AC-83 to AC-87, AC-89, AC-90 | Time sat and type (AC-84 without what it earned; the guess is always on until T12) | T11 |
| AC-19, AC-94 to AC-96, AC-99, AC-107, AC-108 | Settings and places (with the gear of AC-54) | T12 |
| AC-84, AC-88, AC-97, AC-98, AC-100, AC-101 | Pay (completes AC-22 and AC-25) | T18 |
| AC-102 to AC-105 | Stats (with the mirror's button of AC-54) | T13 |
| AC-106, AC-109 to AC-111 | Stats | T14 |
| AC-112, AC-113 | Stats | T15 |
| AC-73 | Trophies and ducks (the 18 drawings) | T16 |
| AC-64 to AC-68, AC-73, AC-74 | Trophies and ducks (completes AC-54; AC-74 without the names of ducks) | T9 |
| AC-79 | Trophies and ducks (the 24 drawings) | T17 |
| AC-50, AC-74 to AC-82 | Trophies and ducks (completes AC-22 and AC-74; every screen's task builds its own part of AC-50) | T10 |
| AC-39 to AC-41 | Export and delete | T7 |
| AC-46, AC-60, AC-69 | Screens | T7 (checks them; every screen's task builds its own part) |
| AC-27 to AC-38, AC-44, AC-48 | Platform code | T6 |

## Modules touched

| Module | Change |
| --- | --- |
| `core/location` | New: `LocationProvider` and `LocationPermissionLauncher` interfaces, and a `LocationButton(label, onAsk, onAnswered)` composable (the system button on Android, a normal button with `label` on iOS), with Android and iOS implementations |
| `androidApp` | Registers the Android permission launcher with the activity; manifest declares the location permissions (ADR-0018) |
| `core/testing` | `FakeLocationProvider`; `runAddonFlowTest`, `startAddon` and `StoredAddonUnderTest` take extra Koin modules, so a test can bind it (T1) |
| `addons/bowel-tracker` | New addon: `BowelTrackerAddon`, `di/`, `navigation/`, `ui/bathroom`, `ui/list`, `ui/detail`, `ui/form`, `ui/settings`, `ui/stats`, `ui/trophies`, `ui/ducks`, `ui/found`, `ui/drawing` (the roll, the ducks, the food, and `BathroomColors.kt`), `domain/`, `data/` |
| `.claude/rules/ui.md`, `ui-design` skill | Done with this plan: a room's drawing colours may stand as hex values in one file of its addon |
| `composeApp` | T1: `startShell` and `shellModules` take a `locationModule`, which `androidApp` fills with the Android provider and its permission launcher. T2: add to `registeredAddons` and add the module dependency |

## Addon contract changes

None. Uses the contract from spec 000 as is: `roomName` `bowel_room`, `roomColor` teal, `roomArt` the bath and toilet of
`docs/design/home.png`, moved closer together to fit 112 dp, `quickAction` = `bowel_add` opening
the form route (AC-52), and `today()` from the newest entry dated today in the device's time zone (AC-53).

## Storage

`BowelTrackerDatabase` version 1, file `bowel-tracker.db` through `AddonDatabaseHolder`. **T2 builds the whole schema**, also the columns that later tasks fill in, so there is no migration before the first release. Table `bowel_entry`
(`BowelEntryEntity`, `BowelEntryDao`):

| Column | Type | Notes |
| --- | --- | --- |
| `id` | TEXT primary key | `Uuid` |
| `occurredAt` | INTEGER | UTC epoch ms |
| `timeZoneId` | TEXT | IANA id at logging time |
| `ratingHalfPoints` | INTEGER | 0–10 |
| `kinds` | TEXT | codes in the order of AC-62 with a comma between them, such as `HARD,LONG`; empty for none |
| `stoolType` | INTEGER, nullable | 1–7 |
| `minutes` | INTEGER, nullable | 1–180 |
| `tag` | TEXT, nullable | `HOME`, `WORK`, `FRIENDS_HOME`; null when `placeId` is set |
| `placeId` | TEXT, nullable | id in `bowel_place`; null when `tag` is set |
| `payPerHourTenThousandths` | INTEGER, nullable | only with the tag `WORK` (AC-100); €20.1923 is 201923 |
| `payCurrency` | TEXT, nullable | ISO 4217 code; set exactly when the pay is |
| `latitude`, `longitude` | REAL, nullable | |
| `accuracyMeters` | REAL, nullable | |
| `description` | TEXT | ≤ 500 code points, checked in domain |
| `createdAt`, `updatedAt` | INTEGER | UTC epoch ms |

Table `bowel_place` (`BowelPlaceEntity`), the user's own places: `id` TEXT primary key, `name` TEXT (≤ 30 code points), `createdAt` and `updatedAt` INTEGER.
SQLite ignores the case of plain letters only, so whether two names are the same is decided in Kotlin (see below).

Table `bowel_settings` (`BowelSettingsEntity`), at most one row:

| Column | Type | Notes |
| --- | --- | --- |
| `id` | TEXT primary key | `Uuid`, kept for good |
| `duck` | TEXT, nullable | a code such as `NIGHT_OWL`; null until one is chosen |
| `payAmountHundredths` | INTEGER, nullable | as typed; null without pay |
| `payCurrency` | TEXT | ISO 4217 code, `EUR` to begin with |
| `payPeriod` | TEXT | `HOUR` or `MONTH` |
| `hoursPerDay` | INTEGER | 1–16, 8 to begin with |
| `guessMinutes` | INTEGER | 0 or 1, 1 to begin with |
| `createdAt`, `updatedAt` | INTEGER | UTC epoch ms |

The first change inserts the row and a later one updates only what changed, in one transaction; `id` and `createdAt` stay, and `updatedAt` is the later of now and
1 ms after the previous one, as in AC-25. Nothing deletes the row but `deleteAllData()`. It is a Room table and not DataStore, because it is exported, imported and
deleted together with the entries, in the same transaction and the same file.

Table `deleted_record` (`DeletedRecordEntity` from `core/storage`): `id` TEXT primary key, `deletedAt` INTEGER, for entries and places. `placeId` has no foreign key:
deleting a place clears it in the same transaction (AC-108).

`kinds` is one column and not a table of its own: the app always reads whole entries, and never searches by kind. The codes are `EASY`, `HARD`, `LONG`,
`QUICK`, `SPICY`, `EMERGENCY`, `FALSE_ALARM`, `ROUND_TWO`.

No index: one person logs a few entries a day, the list loads them all, and adding one later is an easy migration.
Schema JSON `schemas/.../1.json` committed. No migration yet (version 1).

In the domain model `BowelEntry` the place, the type, the minutes, the pay and the location are optional, as in the table. `Place` is sealed: `BuiltIn(tag)` or `Own(id, name)`. A row with only part of a location,
with both a tag and a place, with half a pay, or a pay without the tag `WORK`, with a rating, type, minutes, period or hours outside their range, with numbers that are no place on earth or no valid accuracy, or with a tag, a kind, a place, a currency or a duck the app doesn't know, is a bug: reading it fails as `StorageFailed` (AC-50), because skipping it would also drop it from the backup
unnoticed. An edit is an `UPDATE … WHERE id = :id`; no matching row is `NotFound`, so an
edit can't bring a deleted entry back. `BowelEntryRepository` (domain) is implemented by `RoomBowelEntryRepository` (data);
expected failures are `BowelTrackerError` (`NotFound`, `StorageFailed`, `NameTaken`, `TooManyPlaces`). `PlaceRepository` and `BowelSettingsRepository` are built the same way.

**One change, one transaction.** `AddonDatabaseHolder.write` can't be called from inside its own block, and `domain` knows no Room. So a rule that needs what is stored is a pure function in
`domain`, and the repository calls it inside its single write transaction: `RoomBowelEntryRepository` (`add` and `update`) reads the settings and the entry as it was, calls `payFor(previous, place, settings)` (AC-100)
and writes; `RoomPlaceRepository` reads all places, calls `checkName` with the names of the built-in places from the screen (AC-95) and writes. Deleting a place (AC-108) clears it from its entries, gives each the later of now and 1 ms after its own
`updatedAt`, deletes the row and adds the `deleted_record`. Its rollback test makes that last insert fail, after the entries were already changed.

**Reading together.** Entries are read with their places in one `LEFT JOIN` query, which Room runs again when either table changes. Two separate flows would for a moment pair old entries with new places and
show a loading error. `export()` reads all tables in one read transaction. `Rating` is a value class of half
points (0–10); `EntryKind` is an enum in the order of AC-62, and an entry holds a `Set` of them. T2 creates `BowelEntry`, `Place`, `Rating`, `EntryKind`, `StoolType`, `HourlyPay`, `Currency` and `Duck` with their codes, because the tables need them; T10 adds to `Duck` what unlocks it. `TimeOfDay` and the list date label are computed in `domain` from `occurredAt` + `timeZoneId`
(AC-3, AC-45) and formatted in `ui` (AC-47) by one formatter, `ui/DateTexts.kt` (T4), which takes the names of weekdays and months from the string resources.

## Export and delete

- `export()`: all rows as JSON (AC-42), entries in the order of AC-1 and places in the order they were added. `settings` is null when nothing was ever set. `formatVersion` stays 1,
  because no version of the app has written an export file yet. Timestamps are epoch milliseconds, and every key is always there:

  ```json
  {"formatVersion":1,
   "settings":{"id":"<uuid>","duck":"NIGHT_OWL","payAmountHundredths":350000,"payCurrency":"EUR","payPeriod":"MONTH","hoursPerDay":8,
    "guessMinutes":true,"createdAt":1796637600000,"updatedAt":1796637600000},
   "places":[{"id":"<uuid>","name":"Gym","createdAt":1796637600000,"updatedAt":1796637600000}],
   "entries":[{"id":"<uuid>","occurredAt":1796637600000,"timeZoneId":"Europe/Berlin","ratingHalfPoints":7,"kinds":["HARD","LONG"],
    "stoolType":3,"minutes":19,"tag":"WORK","placeId":null,"payPerHourTenThousandths":201923,"payCurrency":"EUR",
    "latitude":null,"longitude":null,"accuracyMeters":null,"description":"","createdAt":1796637600000,"updatedAt":1796637600000}]}
  ```

- The DTOs `BowelExportV1`, `BowelEntryExportV1`, `BowelPlaceExportV1` and `BowelSettingsExportV1` in `data/export/` have **no default values**: kotlinx.serialization
  leaves out properties equal to their default, and import rejects a file with a missing key.
- `deleteAllData()`: `AddonDatabaseHolder.closeAndDelete()`; idempotent; the next use reopens an empty database
  (tested: delete all, then add an entry).
- Import is spec 002; nothing here reads export files.
- `today()`: `NotYet` when the database file doesn't exist, else the latest entry time within today's local date.
- `exportable()`: `Nothing` when the database file doesn't exist, else whether `bowel_entry`, `bowel_place` or `bowel_settings` has a row.
- Entry delete (AC-40): one transaction that deletes the row and inserts its id into `deleted_record`.

## Screens

| Screen | Classes | Route |
| --- | --- | --- |
| The room (start, from T8 on) | `BathroomScreen`, `BathroomContent`, `BathroomViewModel`, `BathroomUiState` | `BathroomRoute` |
| Entry list (start until T8) | `EntryList…` | `EntryListRoute` |
| Detail | `EntryDetail…` | `EntryDetailRoute(id)` |
| Form | `EntryForm…`, `RollRatingInput`, `KindPicker`, `MinutesInput`, `StoolTypePopover`, `PlacePicker` | `EntryFormRoute(id: String?)` (null = add) |
| Settings of the addon | `BowelSettings…`, `PlaceDialog`, `CurrencyDialog` | `BowelSettingsRoute` |
| Stats | `Stats…` with `CalendarTab`, `CompanyTimeTab`, `TierListTab` | `StatsRoute` (the tab is state of the ViewModel) |
| Trophies | `Trophies…` | `TrophiesRoute` |
| Ducks | `Ducks…` | `DucksRoute` |
| Found (part of the form) | `FoundContent`, `NewDuckContent` | none: the form shows it after saving |

The start screen is called bathroom in code, because `Room…` already names what is built on the Room database.

**Drawing.** What never changes shape (toilet, shelf, mirror, towel, 18 trophies) is a vector drawable, with a dark version in `drawable-dark` where the table in
direction.md has one. A duck is a drawable for each of the 24, drawn without eyes unless it has its own; `DuckDrawing(duck, mood)` in `ui/drawing` puts the
eyes on top and mirrors it when it faces the wall. An outline is the same drawable with a single-colour `ColorFilter`, so nothing is drawn twice.
`PaperRoll(rating, …)` draws the roll on a `Canvas`, because it follows the rating and the finger. Colours that code needs are in one file,
`ui/drawing/BathroomColors.kt`, copied from direction.md, one object for light and one for dark, with `@file:Suppress("MagicNumber")` as `HouseColors.kt` in `core/ui` has it.
`.claude/rules/ui.md` allows hex values in that file only. Drawings have no label of their own; the control or text beside them does. The drawings are made from the
SVG files in `docs/design/bathroom/art/`; what has no file there (shelf, mirror, towel, holder, cabinet, bath) is in the HTML of its screen in `docs/design/bathroom/screens/`. In a duck's file the group `eyes` is left out of the drawable and drawn by mood. A vector drawable has no dashed
lines, so those become separate pieces.

**The rating control.** `RollRatingInput` is one slider for accessibility (`progressBarRangeInfo` and `setProgress`), plus the two buttons for
half a point. The drag starts on the roll or its paper and is consumed there, so the form doesn't scroll with it. The paper's length follows the
finger; the rating changes every 15 dp (AC-16).

T3 shows the Material 3 `DatePicker` and `TimePicker`, the dragged roll inside a scrolling form, and the slider semantics on a temporary debug screen
before T5 builds on them. Labels and 48 dp targets go in with each screen; T7 checks them all (AC-46).

**The time zone and dispatchers.** ViewModels and repositories get the clock, a `() -> TimeZone` and the dispatcher they need as constructor parameters, bound in the addon's module, so tests can fix them.

**Picking a date.** The Material date picker gives the start of the picked day in UTC; the date is read from it in UTC and joined with the time in the entry's zone (test: a zone west of UTC).

**The duck.** What it says is a value in `domain`, `DuckLine` (hello, ask, a rating, no kind, one kind, a pair, many, all), so the rules of
AC-59 and AC-71 are tested without a screen; `ui` turns it into a string resource. `kindLine(picked: List<EntryKind>)` takes the kinds in
the order they were picked. The form's ViewModel keeps that order; nothing stores it. A pair is the same in both orders.

**After saving.** `BathroomViewModel` stays alive under the form. It keeps the ids it first loaded in a field of the ViewModel, so they survive the entries' flow being stopped and
started again (a test stays on the form for more than 5 s); an entry with another id was added since,
and the one with the latest `createdAt` decides the duck's line (AC-59). So the form passes nothing back. The found screen (AC-74, AC-75) is a state of the
form's own screen and not a route: after it the form goes `back()` as always, which also works for quick add. If the entries can't be read right after saving,
it is skipped, because the entry is stored.

The form's state is sealed: editing, saving, found, done. Save does nothing unless it is editing; leaving the found screen by its button or by back is done; done calls
`back()` once. A duck chosen on the found screen (AC-75) is written with `NonCancellable`, so leaving at once doesn't lose it, and the screen stays when the write fails.

## Time sat, type, settings and pay

- `guessMinutes(kinds)` in `domain` holds the table of AC-86. The form's state has the minutes and whether the user changed them; only an unchanged one follows the kinds.
- Holding − or + repeats after 400 ms, every 80 ms. The queue is a row of that many duck drawings. The food drawings are the seven files `art/type_*.svg`.
- `StoolTypePopover` is a `Dialog` that fills the screen, because a dialog keeps screen readers and back inside it (AC-90). It draws the dimming itself, with a tap on it closing the popover. The box stands
  above the button: the button's position on the screen minus the position of the dialog's own root, as the two windows may start at different heights. Where that leaves no room it stands in the middle, and its
  rows scroll (AC-60). T3 tries this on the debug screen.
- The upper part of the form with the roll and the Save button are outside the scrolling part (AC-91). The paper is pulled there, so the pull and the scrolling don't fight.
- `HourlyPay(tenThousandths: Long, currency)` is what an entry stores. `BowelSettings.hourlyPay()` makes it: amount in hundredths × 100 for an hour; × 100 × 12 ÷ (260 × hours) for a month,
  halves up; no pay when that is 0. `payFor` holds the rules of AC-100 (Storage); the form shows its preview with the same function (AC-88).
- What was earned is counted exactly in `Long`: for each sitting tenThousandths × minutes, whose sixtieths and rest are summed separately and joined at the end, so that even the largest pay can't overflow in a
  lifetime of entries. A year at this pace divides by the days before it multiplies by 365. Rounding happens only for showing. Tested with the largest pay and 11,000 sittings.
- `Currency` is an enum with code, symbol, place of the symbol and decimals, the same on every phone: EUR €, USD $ and GBP £ before the number; RON "lei" behind it; and with their code behind the
  number AUD, BRL, CAD, CHF, CNY, CZK, DKK, HUF, INR, MDL, MXN, NOK, NZD, PLN, RSD, SEK, SGD, TRY, UAH, ZAR, and without decimals ISK, JPY and KRW. "Other" lists the last 23.
  A platform list would differ between phones, and a file from one phone has to be readable on another.
- The amount keeps the text the user typed while the field has the focus, and is stored at every change that is a valid amount.

## Stats

- `calculateStats(entries, places, today): Stats` and its parts are pure functions in `domain/stats` (`CalendarMonth`, `Totals`, `CompanyTime`, `TierList`). They run over the list that is loaded
  anyway, on the injected default dispatcher; nothing is stored (Data classification) and nothing new is asked of the database.
- Averages are compared as fractions of half points (sum and count), not as rounded numbers, so a place at exactly 4.5 is S.
- One `StatsViewModel` serves the three tabs. "Today" comes from the injected clock at every load, in the device's time zone; the dates of the pay rows (AC-109) are `createdAt` in that zone.
- The charts are small `Canvas` drawings of rolls and paper with their numbers as text, and need no chart library. Each card is read out as its title, its line and its numbers.
- The accountant, the waiter and the judge are drawings of their own (`art/staff_*.svg`); they are not part of the collection and can't be unlocked.

## Trophies and ducks

- `Trophy` is an enum in the order of AC-65 with its rarity. `foundTrophies(entries): Map<Trophy, BowelEntry>` in `domain` goes through the entries once in
  order of entry time (creation time when equal) and gives each found trophy the entry that completed it (AC-68). `trophyProgress(entries, trophy)` counts for AC-67.
- `Duck` is an enum in the order of the spec's table, each with its `Unlock` (`AtEntries(n)` or `WithTrophy(trophy)`). `unlockedDucks(entries)` uses `foundTrophies`.
- What an entry brought is what is found or unlocked with all entries and not without that entry (AC-74, AC-75).
- All of it runs over a list that is loaded anyway: 10 years of three entries a day are about 11,000 rows, one pass each.
- `ObserveShownDuckUseCase` in `domain` combines the chosen duck of the settings with the unlocked ones and answers Classic while the chosen one is locked (AC-81). The room, the form, the
  detail screen and the stats all use it. T19 creates it; until T10 it always answers Classic.
- The card with the picked trophy or duck is laid out below the scrolling grid. With large text it takes at most half of the screen and scrolls by itself (AC-60).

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
  `Settings.ACTION_APPLICATION_DETAILS_SETTINGS`. On 17+ a refusal of the system's button arrives only as
  `onAnswered(false)`: the form shows AC-32 there until an Android 17 phone has shown whether the button can ever be refused
  for good (AC-33); `LocationProvider` may then need one more call. The search is cancelled 700 ms after the screen stops, so
  that a turned phone keeps it.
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
  `kindLine` for 0 to 8 kinds, and that all 28 pairs have a line of their own;
  the guess for each kind and for halves; the pay for an hour and a month, its rounding, and every case of AC-100; every tier at its limit and just below; the stats with no entry, with one, with equal
  numbers, with several currencies, across a year's end and a change of the clocks), ViewModels for the room, list, detail, form, settings, stats, trophies, ducks and location
  flows with `FakeLocationProvider` and a fixed `Clock` and `TimeZone`.
- `jvmTest`: Room DAO tests (sort order and tie-break, delete leaves only id and time, `updatedAt` of entries and settings when the clock moves back, the settings keep one row, its id and its `createdAt`, `exportable()`), export JSON
  shape, `deleteAllData()` leaves no file.
- Flow tests (`jvmTest`, real Koin module, ViewModels and database file; location and the clock are faked):

| Flow test | Steps, ending in what is checked | ACs | Task |
| --- | --- | --- | --- |
| `AddEntryFlowTest` | add an entry with two kinds, restart: the list shows its date, time of day, rating, kinds and tag, and its detail the time and description; from T8 on it starts by pulling the paper in the room, which then shows the entry and the duck's line for the pair | AC-1 to AC-3, AC-7 to AC-9, AC-12, AC-22, AC-55 to AC-59, AC-61, AC-62 | T5, T8 |
| `AddEntryFlowTest`, refused | the database refuses the write: the form stays open with every value and the error; after a restart nothing was stored | AC-23 | T5 |
| `EditEntryFlowTest` | the phone's time zone changes, edit the description, restart: the change is there and the time still shows in the entry's own zone | AC-7, AC-24, AC-25 | T5 |
| `PlacesFlowTest` | add an entry with a new place, restart: the entry shows it; rename it in the settings: the entry shows the new name; delete it: the entry has no place and is otherwise unchanged | AC-19, AC-84, AC-94, AC-107, AC-108 | T12 |
| `PlacesFlowTest`, refused | the database refuses the last step of deleting a place: place and entries are unchanged after a restart | AC-108 | T12 |
| `PayFlowTest` | set €18 an hour, add an entry of 10 minutes at Work, set €20, add another, restart: the first still earned €3.00 and the second €3.33; move the first to Home and back to Work: it now counts with €20 | AC-22, AC-84, AC-88, AC-97 to AC-101 | T18 |
| `StatsFlowTest` | add entries at Work and at an own place with two pays, tap the mirror: the calendar has their days; company time has the total and both pays; after the third entry there the own place has a tier | AC-102 to AC-113 | T13, T14, T15 |
| `TrophiesFlowTest` | save an entry rated 0: the found screen names Rock bottom, and after a restart the cabinet shows it; change the rating to 3: it is gone | AC-64 to AC-68, AC-74 | T9 |
| `DucksFlowTest` | save an entry rated 5, tap the duck, choose King, restart: King is in the room; change the rating to 3: Classic is back; the tenth entry shows Regular | AC-75 to AC-81 | T10 |
| `DeleteEntryFlowTest` | delete an entry, restart: it is gone from the list, and the file holds only its id and delete time | AC-40 | T7 |
| `DeleteEntryFlowTest`, refused | the database refuses the delete: the entry is unchanged after a restart | AC-41 | T7 |
| `BowelTrackerFlowTest`, in `composeApp` | in the real shell: add the addon, set a pay, add an entry rated 5 at Work with every field and one at a new place, choose King, export and decrypt: every field, the place and the settings are there (no location until T6 adds one); Home, Today and the export screen show nothing of AC-69; remove with delete, add again: the list is empty | AC-42, AC-43, AC-69 | T7, T6 |

- Compose UI tests for list, detail, form states and dialogs; string keys asserted, not English text.
- `core/location` Android logic tested on JVM where possible; iOS behaviour checked by a Maestro flow in `ios.yml`
  (`maestro/bowel-tracker/bowel_add_entry.yaml`) with location simulated.

## Risks

- 24 ducks and 18 trophies are a lot of drawing. They are made from finished SVG files and compared with the picture as one sheet per task, not one by one.
- Pulling the roll up and down inside a form that also scrolls up and down may feel wrong. The two buttons always work; T3 tries the pull on a phone-sized
  screen first. If it fights the scrolling, only the paper's own end is dragged.
- On a small phone (360 × 640 dp) or with large text, the drawing and the eight kinds push Save below the fold. The form scrolls (AC-60); T5 looks at it
  at that size.
- The whole schema is fixed in T2, before the screens that use most of it. If a later task needs a change, it raises the version with a tested migration, as always: a schema file on `main` is never edited.
- Pay is the first financial data in the app. It never leaves the bowel tracker's database except in its export file, isn't logged, and isn't shown outside the addon (AC-69).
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

Review on 29 Dec 2026, of the bathroom before the stats were added. Applied: ACs that are built in steps are named with the task of each step; the form's state is sealed and goes back once; a chosen duck is
written even when the screen closes; `updatedAt` of the settings never goes back; the types with codes are made in T2; one use case for the shown duck; drawings split from behaviour (T16, T17); cards are
laid out below the scrolling part; the first loaded ids live in the ViewModel; hex colours in one file of the addon, with the rule changed; the flow test chooses King before it exports; why the settings are in Room.

Second review on 29 Dec 2026, with the stats, settings and pay. Applied: the Classic duck and its lines are a task of their own before the first screen (T19); rules that need stored data run inside one repository
transaction; entries and places are read in one query; Koin wiring of the location service in T1; the schema is never edited after it is on `main`; a placeholder screen in T2; the loading error on every tab of the
stats; exact sums that can't overflow; injected time zone and dispatchers; texts for months and weekdays; how the popover is placed; more unreadable rows.
