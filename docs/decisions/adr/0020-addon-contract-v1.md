# 0020 – Addon contract v1

- Status: Accepted
- Date: 2026-12-28
- Decided by: Claude, at Cata's request; accepted by Cata 2026-12-28
- Model-sensitive: no
- Revisit when: spec 002 is planned (adds `importData`); the first addon with reminders or photos; a second addon needs
  something the contract can't express

## Context and problem

The shell shows, opens, exports and erases addons without knowing any of them (spec 000). Everything it needs must be in one
contract, `core/addon-api`. Changing it later means changing every addon.

## Options considered

1. **One interface with everything.** Simple, but an addon's data needs Koin, while its name and icon are needed before
   Koin starts.
2. **Two interfaces:** `Addon` describes it, `AddonData` handles its data and is built by Koin.
3. **No contract:** the shell imports each addon and handles it by hand. Least code for one addon, but every new one
   changes the shell.

## Decision

Option 2.

| `Addon` | For |
| --- | --- |
| `id`, `displayName`, `description`, `icon`, `capabilities` | catalog and Home |
| `roomColor`, `roomName`, `roomArt` | its room in the house. Since 2026-12-29 `roomArt` is drawn in its own colours, as in the approved mockup, not in the accent colour; no addon had art yet |
| `quickAction` (label and route, optional) | the Add button |
| `shareable` (always off in v1) | ADR-0017 |
| `koinModule`, `startRoute`, `entries(navigator)` | wiring and its screens |

| `AddonData` | Answers |
| --- | --- |
| `exportable()` | `Yes`, `Nothing` or `Unknown` |
| `export()` | `Success(plaintext JSON bytes)` or `Failure(type)` |
| `deleteAllData()` | `Deleted` or `Failure(type)`; safe to call again |
| `today()` | `Done(latest time)`, `NotYet` or `Unknown`; never a value |

An addon moves between its own screens only through `AddonNavigator` (`open`, `back`).

Rules that come with it:
- **Results, not exceptions.** Expected failures are values. `Failure` carries an error type for the log, never user content.
- **Loading:** every registered addon's Koin module is loaded at start, added or not, so a removed addon that kept its data can
  still be exported. Databases open on first use; `exportable()` and `today()` never create a file.
- **Koin names:** `AddonData` and database holders are bound with the addon id as name, and Koin starts with
  `allowOverride(false)`. Two unnamed ones would replace each other, and erasing one addon would delete another's data.
- **Removing** an addon and keeping its data tells the addon nothing. The first one with reminders needs a hook for it.
- **Back stack:** not saved when the system ends the app, so routes need no serializers.
- **Export in memory:** `export()` returns the whole export, and only the shell encrypts it (ADR-0019). Fine up to the 20 MB limit;
  photos will need streaming.
- **Dependencies of `core/addon-api`:** Koin core, Navigation 3 and Compose resources, for the types above, besides the Kotlin
  stdlib and Compose runtime. Nothing else without amending this record.

The code is `core/addon-api`, with KDoc. The [000 plan](../../specs/000-addon-platform/plan.md#addon-contract-changes) has
the sketch it started from.

## Consequences

- Good: a new addon is one module and one line in `registeredAddons`. One shared test suite, `AddonContractTests`, checks
  export, delete and `today()` for every addon. The plan's sketch compiled for JVM and iOS on 2026-12-28 with the versions in ADR-0022
  (Navigation 3 1.2.0, Koin 4.2.2, Compose 1.13.0).
- Bad / accepted trade-offs: the contract depends on three UI and wiring libraries, so replacing one touches every addon.
- Follow-ups: spec 002 adds `importData` by amending this record.

## Privacy impact

Every addon must support export and complete deletion. `today()` can only say that something was done and when.

## Amendment 2026-12-29 (spec 002 plan; accepted by Cata with its merge)

`AddonData` gets `importData(json)`, which answers `Imported(added, updated, skipped)`, `NewerVersion`, `InvalidContent` or
`StorageFailed`. The addon checks its own `formatVersion` and every field, then merges all of it in one transaction or
nothing (spec 002 AC-12 to AC-17). It is the one function of `AddonData` that may create the database. It has no default,
so every addon has to decide what a file with its id may do. The shell reads, decrypts and adds the addon. Details:
[002 plan](../../specs/002-import-data/plan.md#addon-contract-changes).
