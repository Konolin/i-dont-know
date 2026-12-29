# 001 – Plan

Spec: [spec.md](spec.md)

## Context

Facts found before planning, each with its source.

- No Kotlin code exists yet (`find . -name "*.kt"` → 0 files). This plan builds on spec 000's modules:
  `core/addon-api` (`Addon`, `AddonNavigator`, and `AddonData` with `export()` returning plaintext JSON and `deleteAllData()`),
  `core/storage` (`AddonDatabaseHolder`, `ProtectedFiles`), `core/testing` (`AddonContractTests`), and
  `addons/_template` (000 plan; 000 tasks T2, T3, T6).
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
| AC-1, AC-2, AC-4 to AC-11, AC-47, AC-50, AC-51 | Screens | T4 |
| AC-12, AC-13, AC-15 to AC-26, AC-49, AC-52 | Screens | T5 |
| AC-39 to AC-41 | Export and delete | T7 |
| AC-46 | Screens | T7 |
| AC-27 to AC-38, AC-44, AC-48 | Platform code | T6 |

## Modules touched

| Module | Change |
| --- | --- |
| `core/location` | New: `LocationProvider` and `LocationPermissionLauncher` interfaces, and a `LocationButton(label, onResult)` composable (the system button on Android, a normal button with `label` on iOS), with Android and iOS implementations |
| `androidApp` | Registers the Android permission launcher with the activity; manifest declares the location permissions (ADR-0018) |
| `core/testing` | `FakeLocationProvider` |
| `addons/bowel-tracker` | New addon: `BowelTrackerAddon`, `di/`, `navigation/`, `ui/list`, `ui/detail`, `ui/form`, `domain/`, `data/` |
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
| `ratingHalfStars` | INTEGER | 0–10 |
| `tag` | TEXT, nullable | `HOME`, `WORK`, `FRIENDS_HOME` |
| `latitude`, `longitude` | REAL, nullable | |
| `accuracyMeters` | REAL, nullable | |
| `description` | TEXT | ≤ 500 code points, checked in domain |
| `createdAt`, `updatedAt` | INTEGER | UTC epoch ms |

and one table `deleted_record` (`DeletedRecordEntity` from `core/storage`): `id` TEXT primary key, `deletedAt` INTEGER.

No index: one person logs a few entries a day, the list loads them all, and adding one later is an easy migration.
Schema JSON `schemas/.../1.json` committed. No migration yet (version 1).

In the domain model `BowelEntry` only the tag and the location are optional, as in the table. A row with only part of a location,
or with a tag the app doesn't know, is a bug: reading it fails as `StorageFailed` (AC-50), because skipping it would also drop it from the backup
unnoticed. An edit is an `UPDATE … WHERE id = :id`; no matching row is `NotFound`, so an
edit can't bring a deleted entry back. `BowelEntryRepository` (domain) is implemented by `RoomBowelEntryRepository` (data);
expected failures are `BowelTrackerError` (`NotFound`, `StorageFailed`). `Rating` is a value class of half
stars (0–10). `TimeOfDay` and the list date label are computed in `domain` from `occurredAt` + `timeZoneId`
(AC-3, AC-45) and formatted in `ui` (AC-47).

## Export and delete

- `export()`: all rows as JSON (AC-42). Timestamps are epoch milliseconds, and every key is always there:

  ```json
  {"formatVersion":1,"entries":[{"id":"<uuid>","occurredAt":1796637600000,"timeZoneId":"Europe/Berlin",
   "ratingHalfStars":7,"tag":null,"latitude":null,"longitude":null,"accuracyMeters":null,"description":"",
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
| Entry list (start) | `EntryListScreen`, `EntryListContent`, `EntryListViewModel`, `EntryListUiState` | `EntryListRoute` |
| Detail | `EntryDetail…` | `EntryDetailRoute(id)` |
| Form | `EntryForm…`, `StarRatingInput` | `EntryFormRoute(id: String?)` (null = add) |

Labels and 48 dp targets go in with each screen; T7 checks them all (AC-46). `StarRatingInput` is one slider for
accessibility (`progressBarRangeInfo` and `setProgress`): ten separate half-star targets of 48 dp wouldn't fit a phone.
T3 shows the Material 3 `DatePicker` and `TimePicker` and a slider with these semantics on a temporary debug screen on
both platforms, before T5 builds on them.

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
  zone, description cap with emoji and paste, rating values), ViewModels for list, detail, form and location
  flows with `FakeLocationProvider` and a fixed `Clock` and `TimeZone`.
- `jvmTest`: Room DAO tests (sort order and tie-break, delete leaves only id and time, `updatedAt` when the clock moves back, `exportable()`), export JSON
  shape, `deleteAllData()` leaves no file.
- Flow tests (`jvmTest`, real Koin module, ViewModels and database file; location and the clock are faked):

| Flow test | Steps, ending in what is checked | ACs | Task |
| --- | --- | --- | --- |
| `AddEntryFlowTest` | add an entry, restart: the list shows its date, time of day, rating and tag, and its detail the time and description | AC-1 to AC-3, AC-7 to AC-9, AC-12, AC-22 | T5 |
| `AddEntryFlowTest`, refused | the database refuses the write: the form stays open with every value and the error; after a restart nothing was stored | AC-23 | T5 |
| `EditEntryFlowTest` | the phone's time zone changes, edit the description, restart: the change is there and the time still shows in the entry's own zone | AC-7, AC-24, AC-25 | T5 |
| `DeleteEntryFlowTest` | delete an entry, restart: it is gone from the list, and the file holds only its id and delete time | AC-40 | T7 |
| `DeleteEntryFlowTest`, refused | the database refuses the delete: the entry is unchanged after a restart | AC-41 | T7 |
| `BowelTrackerFlowTest`, in `composeApp` | in the real shell: add the addon, add an entry, export and decrypt: every field is there (no location until T6 adds one); remove with delete, add again: the list is empty | AC-42, AC-43 | T7, T6 |

- Compose UI tests for list, detail, form states and dialogs; string keys asserted, not English text.
- `core/location` Android logic tested on JVM where possible; iOS behaviour checked by a Maestro flow in `ios.yml`
  (`maestro/bowel-tracker/bowel_add_entry.yaml`) with location simulated.

## Risks

- Location permission flows differ a lot between Android 10, 12+ and iOS; only CI covers iOS (ADR-0003).
- Whether Compose on iOS turns the rating control's slider semantics into VoiceOver's swipe up and down isn't confirmed;
  T3 checks it. If not, add explicit custom actions.
- The Android location button library is an alpha. Location is the last task, so a delay there doesn't block the addon.

## Decisions needing an ADR

ADR-0018 covers `core/location` and the location button library. ADR-0023 covers the
`deleted_record` table.

## Architect review notes

Review on 7 Dec 2026. Applied: `composeApp` wiring and manifest permissions in T1 with a
`LocationPermissionLauncher` seam; storage and domain split into T2 and T3; class, route and table names; Info.plist
exception; database reopen after `deleteAllData()` via `AddonDatabaseHolder`; import stated as spec 002;
capabilities empty in T2, location capability added in T6; kotlinx-datetime recorded in an ADR; picker spike
in T3; labels from the start; corrupt-row handling and tombstone-safe updates.

Model review on 22 Dec 2026 ([report](../../decisions/reviews/2026-12.md)). Applied: Play's location button and provider
order; exact export JSON; `updatedAt` that never goes back; unreadable rows fail instead of vanishing; export and delete
all built in T2, where the contract tests need them; location moved to the end.
