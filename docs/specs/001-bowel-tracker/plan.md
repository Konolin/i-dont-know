# 001 – Plan

Spec: [spec.md](spec.md)

## Context

Facts found before planning, each with its source.

- No Kotlin code exists yet (`find . -name "*.kt"` → 0 files). This plan builds on spec 000's modules:
  `core/addon-api` (`Addon` contract with `export()` returning plaintext JSON and `deleteAllData()`),
  `core/storage` (`AddonDatabaseHolder`, `ProtectedFiles`), `core/testing` (`AddonContractTests`), and
  `addons/_template` (000 plan; 000 tasks T2, T3, T6).
- New addons are created with `/new-addon`, which copies `addons/_template` (`.claude/skills/new-addon/SKILL.md`).
- Location: foreground one-shot only, through a new `core/location` service; Android `LocationManager`
  (`getCurrentLocation` on API 30+, `requestSingleUpdate` on API 29), `ACCESS_FINE_LOCATION` and
  `ACCESS_COARSE_LOCATION`; iOS Core Location "When In Use" with `requestLocation()`; no Play services
  (ADR-0018; `.claude/rules/core.md`, `.claude/rules/ios.md`; `check-offline.sh` forbids `com.google.android.gms`).
- Entities: `Uuid` id stored as text, UTC epoch-ms `createdAt`/`updatedAt` from an injected `Clock`, nullable
  `deletedAt`; tombstones keep only id and timestamps; DAO queries filter `deletedAt IS NULL`; schema JSON
  committed and frozen (ADR-0017; `kmp-conventions` → Storage).
- Dates and times use `kotlinx-datetime`, never `java.time` (`kmp-conventions` → Source sets); recorded as a library by ADR-0021 (000 T0).
- UI state holds values, not display strings; formatting happens in composables with string resources
  (`architecture` skill → Data shapes).
- User text is length-capped in the domain layer (`kmp-conventions` → Input safety).
- Spec 000 AC-26 lists an addon for export only if it has a record that is not deleted (`hasExportableData()`).
- Searches with no results: `grep -r "LocationManager\|CLLocationManager" .` outside `docs/` and `.claude/` → 0 matches.

## AC coverage

| AC | Plan section | Task |
| --- | --- | --- |
| AC-3, AC-14, AC-21, AC-45 | Storage (domain rules) | T3 |
| AC-1, AC-2, AC-4 to AC-11, AC-47 | Screens | T4 |
| AC-12, AC-13, AC-15 to AC-26 | Screens | T5 |
| AC-27 to AC-38, AC-44, AC-48 | Platform code | T6 |
| AC-39 to AC-43 | Export and delete | T7 |
| AC-46 | Screens | T7 |

## Modules touched

| Module | Change |
| --- | --- |
| `core/location` | New: `LocationProvider` and `LocationPermissionLauncher` interfaces, Android and iOS implementations |
| `composeApp` | Registers the Android permission launcher with the activity; manifest declares `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION` |
| `core/testing` | `FakeLocationProvider` |
| `addons/bowel-tracker` | New addon: `BowelTrackerAddon`, `di/`, `navigation/`, `ui/list`, `ui/detail`, `ui/form`, `domain/`, `data/` |
| `core/registry`, `composeApp` | Register the addon and add the module dependency |

## Addon contract changes

None. Uses the contract from spec 000 as is.

## Storage

`BowelTrackerDatabase` version 1, file `bowel-tracker.db` through `AddonDatabaseHolder`, one table `bowel_entry`
(`BowelEntryEntity`, `BowelEntryDao`):

| Column | Type | Notes |
| --- | --- | --- |
| `id` | TEXT primary key | `Uuid` |
| `occurredAt` | INTEGER, nullable | UTC epoch ms; null only in tombstones |
| `timeZoneId` | TEXT, nullable | IANA id at logging time |
| `ratingHalfStars` | INTEGER, nullable | 0–10 |
| `tag` | TEXT, nullable | `HOME`, `WORK`, `FRIENDS_HOME` |
| `latitude`, `longitude` | REAL, nullable | |
| `accuracyMeters` | REAL, nullable | |
| `description` | TEXT, nullable | ≤ 500 code points, checked in domain |
| `createdAt`, `updatedAt` | INTEGER | UTC epoch ms |
| `deletedAt` | INTEGER, nullable | tombstone marker |

Index on `(deletedAt, occurredAt DESC, createdAt DESC)` for the list query (AC-1). Schema JSON `schemas/.../1.json`
committed. No migration yet (version 1).

Domain model `BowelEntry` uses non-null fields; tombstones never leave `data`. A live row with a null content
column is treated as corrupt: the mapper skips it and logs only the type. Edits use `WHERE id = :id AND deletedAt IS NULL`
so a tombstone can't come back. `BowelEntryRepository` (domain) is implemented by `RoomBowelEntryRepository` (data);
expected failures are `BowelTrackerError` (`NotFound`, `StorageFailed`). `Rating` is a value class of half
stars (0–10). `TimeOfDay` and the list date label are computed in `domain` from `occurredAt` + `timeZoneId`
(AC-3, AC-45) and formatted in `ui` (AC-47).

## Export and delete

- `export()`: all non-deleted rows as JSON `{ "formatVersion": 1, "entries": [ … ] }` with the fields in AC-42.
- `export()` serializes `BowelExportV1` / `BowelEntryExportV1` DTOs in `data/export/`.
- `deleteAllData()`: `AddonDatabaseHolder.closeAndDelete()`; idempotent; the next use reopens an empty database
  (tested: delete all, then add an entry).
- Import is spec 002; nothing here reads export files.
- `hasExportableData()`: `SELECT EXISTS(... WHERE deletedAt IS NULL)`.
- Entry delete (AC-40): one `UPDATE` setting `deletedAt`, `updatedAt` and nulling every content column.

## Screens

| Screen | Classes | Route |
| --- | --- | --- |
| Entry list (start) | `EntryListScreen`, `EntryListContent`, `EntryListViewModel`, `EntryListUiState` | `EntryListRoute` |
| Detail | `EntryDetail…` | `EntryDetailRoute(id)` |
| Form | `EntryForm…`, `StarRatingInput` | `EntryFormRoute(id: String?)` (null = add) |

Labels and 48 dp targets go in with each screen; T7 checks them all (AC-46). Material 3 `DatePicker` and
`TimePicker` are experimental in Compose Multiplatform: T3 includes a short spike that shows both on Android and
in the iOS Maestro screenshot, before T5 builds on them.

## Platform code

`core/location`:

```kotlin
public interface LocationProvider {
    public suspend fun permissionState(): LocationPermissionState   // NotAsked, Granted(precise), Denied, Blocked
    public suspend fun requestPermission(): LocationPermissionState
    public suspend fun currentPosition(timeout: Duration): PositionResult // Position, Off, Unavailable
}
```

- `LocationPermissionLauncher` is the seam for the platform prompt: `composeApp` registers the Android
  implementation with the activity's result registry; iOS needs no launcher.
- Android: permission via the Activity Result API through `LocationPermissionLauncher`; "blocked" detected with
  `shouldShowRequestPermissionRationale` after a denial; `LocationManager.isLocationEnabled`; open settings with
  `Settings.ACTION_APPLICATION_DETAILS_SETTINGS`. The request is cancelled with a `CancellationSignal` when the
  coroutine is cancelled (AC-36).
- iOS: `CLLocationManager` with a Kotlin delegate; `authorizationStatus` maps to the states; `accuracyAuthorization`
  reduced = approximate (AC-31); `requestLocation()` once, `stopUpdatingLocation()` on cancel;
  `UIApplicationOpenSettingsURLString` for AC-33. `NSLocationWhenInUseUsageDescription` added to `iosApp/Info.plist`. Info.plist can't use Compose resources, so
  this is a platform-file exception to the string-resource rule: the text is copied by hand from
  `bowel_location_rationale` (the spec is the source) with a comment pointing to the key.
- The ViewModel never logs positions; Kermit logs only the result type (AC-38).

## Test strategy

- `commonTest`: domain rules (time of day at every boundary incl. 04:59/05:00 and midnight, DST gap time, unknown
  zone, description cap with emoji and paste, rating values), ViewModels for list, detail, form and location
  flows with `FakeLocationProvider` and a fixed `Clock` and `TimeZone`.
- `jvmTest`: Room DAO tests (sort order and tie-break, tombstone content cleared, `hasExportableData`), export JSON
  shape, `deleteAllData()` leaves no file.
- Compose UI tests for list, detail, form states and dialogs; string keys asserted, not English text.
- `core/location` Android logic tested on JVM where possible; iOS behaviour checked by a Maestro flow in `ios.yml`
  (`maestro/bowel-tracker/bowel_add_entry.yaml`) with location simulated.

## Risks

- Location permission flows differ a lot between Android 10, 12+ and iOS; only CI covers iOS (ADR-0003).
- Date and time pickers: Material 3 pickers in Compose Multiplatform are assumed available on both targets;
  confirmed by the spike in T3 before building around them.

## Decisions needing an ADR

None. ADR-0018 already covers `core/location`.

## Architect review notes

Review on 7 Dec 2026. Applied: `composeApp` wiring and manifest permissions in T1 with a
`LocationPermissionLauncher` seam; storage and domain split into T2 and T3; class, route and table names; Info.plist
exception; database reopen after `deleteAllData()` via `AddonDatabaseHolder`; import stated as spec 002;
capabilities empty in T2, location capability added in T6; kotlinx-datetime recorded by ADR-0021; picker spike
in T3; labels from the start; corrupt-row handling and tombstone-safe updates.
