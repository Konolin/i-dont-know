# 002 – Plan

Spec: [spec.md](spec.md)

## Context

Facts found before planning. `…/` is `src/commonMain/kotlin/com/konolin/idontknow/` of the module named before it.

- `AddonData` has `exportable()`, `export()`, `deleteAllData()` and `today()`, and its KDoc says no function may create a file
  (`core/addon-api/…/core/addonapi/AddonData.kt`). ADR-0020 leaves `importData` to this plan.
- `ExportCipher.decrypt(file, passphrase)` already answers `Success(addonId, json)`, `NotAnExport`, `WrongPassphrase` or `Failed`
  (`core/security/…/core/security/ExportCipher.kt`). The header checks of AC-6 and AC-27 are in `readExportFile` (`ExportFile.kt`),
  which is internal: nothing can ask whose file it is without a passphrase.
- `Passphrase.of` answers null under 15 characters (`core/security/…/core/security/Passphrase.kt`).
- `MAX_EXPORT_BYTES` is 20,000,000, and an export over it is refused (`composeApp/…/domain/Exporter.kt`).
- Saving goes through `DialogFileSaver`, which `MainActivity` attaches in `onStart`; the result contract is always registered, so
  Android can deliver a result after it stopped the app (`core/storage/…/core/storage/DialogFileSaver.kt`, `androidApp/…/MainActivity.kt`).
- `ExportOutcomeSnackbar` sits above `NavDisplay`, so it shows on every screen (`composeApp/…/shell/AppShell.kt`).
- `House.add` records a `HouseChange.Failure` that screens show; `AddedAddonsRepository.add` only answers `SaveResult`
  (`composeApp/…/domain/House.kt`, `core/storage`).
- The bowel tracker's export classes have no default values, and its schema v1 already holds entries, places, settings and
  `deleted_record` (`addons/bowel-tracker/…/data/export/BowelExportV1.kt`, `data/BowelTrackerDatabase.kt`).
- The value rules are in the addon's domain: `Rating.ofHalfPoints`, `Minutes.of`, `StoolType.ofNumber`, `EntryDescription.of`,
  `PlaceName.of` (which trims), `EntryLocation.of`, `PayAmount.ofHundredths`, `HoursPerDay.of`, and the enums `EntryKind`,
  `PlaceTag`, `Currency`, `PayPeriod`, `Duck`. The names of the built-in places are text of the app that only screens read
  (`domain/Place.kt`).
- `grep "importData\|OpenDocument" core composeApp addons androidApp → 0 matches`.
- `addons/leaving-home` isn't on `main` yet. Its import is task 004 T19 (#120).

Assumption, not checked: kotlinx.serialization reads a quoted number (`"3"`) as an `Int` also without lenient mode. See Risks.

## AC coverage

| AC | Plan section | Task |
| --- | --- | --- |
| AC-12 to AC-16, AC-20 to AC-24, AC-31 to AC-39, AC-46 to AC-52 | Addon contract changes; Bowel tracker | T2 (T1 builds the contract and the pattern) |
| AC-4 | Platform code | T3 |
| AC-1 to AC-3, AC-5 to AC-11, AC-17 to AC-19, AC-25 to AC-30, and the messages of AC-13, AC-14 and AC-31 | Platform code; Shell | T4 (T3 builds the reading of AC-5 and AC-26) |

## Modules touched

| Module | Change |
| --- | --- |
| `core/addon-api` | `importData` and `ImportResult` |
| `core/testing` | Import in `AddonContractTests` and `FakeAddonData`; `FakeOpenDialog`; `addonOf` in `FakeExportCipher` |
| `addons/_template`, `addons/bowel-tracker` | Import |
| `core/storage` | `DialogFilePicker`, next to `DialogFileSaver` |
| `core/security` | `ExportCipher.addonOf` |
| `composeApp` | `domain/Importer`, `importing/` (dialog, snackbar, ViewModel), the entry in Settings and in the menu |
| `androidApp` | `OpenDocument` in `MainActivity` |

## Addon contract changes

Approved by merging this plan; ADR-0020 is amended.

```kotlin
/** Merges [json], which may come from anyone, into the addon's data: all of it or nothing. May create the database. */
public suspend fun importData(json: ByteArray): ImportResult

public sealed interface ImportResult {
    public data class Imported(val added: Int, val updated: Int, val skipped: Int) : ImportResult
    public data object NewerVersion : ImportResult
    public data object InvalidContent : ImportResult
    public data object StorageFailed : ImportResult
}
```

The function has no default, so no addon can forget it. It is the one function of `AddonData` that may create the database, and
its KDoc says so. An addon that doesn't import yet (the bowel tracker between T1 and T2, leaving home until 004 T19) answers
`InvalidContent` and tells `AddonContractTests` so with `importsData = false`, which then expect exactly that. If leaving home
reaches `main` around the same time as T1, the pull request that merges second updates its branch first and adds that line.

## Storage

No schema change and no migration.

### Bowel tracker

`importData` has three steps, and only the last one writes.

1. **Version.** Decode only `formatVersion`, with unknown keys ignored: newer than 1 is `NewerVersion`; missing, below 1 or not
   a number is `InvalidContent`.
2. **Validate.** Decode into `BowelExportV1` (no unknown keys, no defaults, `exceptionsWithDebugInfo = false`), then check every
   field with the domain rules above and the ACs, into domain values. Where the domain has no rule yet, T2 adds one there: the
   highest pay for an hour (AC-50; `PayAmount`'s ceiling is private and `HourlyPay` only checks for more than 0). A place name
   that `PlaceName.of` would change is rejected, and ids are compared as parsed `Uuid`s (AC-23). Any failure is `InvalidContent`. The exception is never
   logged or passed on.
3. **Merge**, in one `withWriteTransaction`:
   - Places already on the phone, by id: the newer one wins. Names are compared after all renames, not one by one, so that the
     order in the file doesn't matter: all renames are taken, then any that leaves two places with one name is undone, until
     none does. An undone row stays as it was, `updatedAt` too, so that a later import tries again (AC-52).
   - New places, after the renames: one with the name of a phone place is not added, and its id is mapped to that place; the
     others are added, and their `deleted_record` row removed.
   - Entries: `placeId` goes through the mapping; then added (and the `deleted_record` row removed), updated if the file's
     `updatedAt` is later, or else skipped.
   - Settings: AC-48. "A pay" that the phone lacks means amount, currency, period and hours together. A row that only gets a
     missing duck or pay gets `updatedAt = nowAfter(previous)`. Replacing the row deletes the old one without a `deleted_record` row.

The names of the built-in places (AC-51) reach the data layer as a function bound in the addon's Koin module, which reads the
string resources. `bowel_tag_home`, `bowel_tag_work` and `bowel_tag_friends_home` aren't in `strings.xml` yet: T2 adds them,
worded as in spec 001, unless a 001 task did first. SQLite and file errors become `StorageFailed` through `answerStorageFailure`.

## Export and delete

Nothing new is stored. What is imported lands in tables that `export()` and `deleteAllData()` already cover.

## Platform code

`DialogFilePicker` in `core/storage`: `attach` and `detach` of an `OpenDialog`, as `DialogFileSaver` has; `open(): Boolean`; and
`onPicked(PickedSource?)`, whose non-null results come out of a flow. Nobody suspends waiting for the user, so a file picked
after Android had stopped the app is handled like any other: the passphrase dialog opens over Home. `read(source, maxBytes)`
answers the bytes, `TooLarge` or `Failed`; it reads at most `maxBytes + 1` and trusts no declared size.

Android: `ActivityResultContracts.OpenDocument` with `*/*`, registered in `MainActivity`; a `PickedDocument`-like class turns
every exception of the providing app into `IOException`. No permission, no manifest entry, no persisted access to the file.
iOS: nothing; `ios-later.md` already lists the document picker.

## Shell

`Importer` (`composeApp`, `domain/`), one per app like `Exporter`, holds the state: nothing, reading, asking (addon, file bytes),
working, or an outcome. It goes on when its screen is gone, and the bytes and the decrypted data are dropped when it ends.

read (capped) → `ExportCipher.addonOf(file)` (null is `import_not_an_export`) → is it registered (`import_unknown_addon`) →
dialog → `decrypt` → `AddonData.importData` → `AddedAddonsRepository.add` if not added → `import_done`.

`ImportHost` sits in `AppShell` beside `ExportOutcomeSnackbar` and draws the dialog and the snackbar, so both work from Settings,
from the menu and after a restart. `settings_import` and `menu_restore` only call `open()`.

Choices the spec leaves open:

- A passphrase under 15 characters can't open any export, so it shows `import_wrong_passphrase` without deriving a key.
- `DecryptResult.Failed`, and a phone with no file app, show `import_failed`.
- A second pick while one is being handled is ignored.

## Test strategy

| Level | What |
| --- | --- |
| Contract (`AddonContractTests`, every addon that imports) | export, delete all, import: the same export again; importing twice skips everything; a deleted record comes back without its `deleted_record` row; bytes that aren't JSON change nothing |
| Storage (bowel tracker) | each rejection of AC-21 to AC-23 and AC-31 to AC-51 with one broken field in an otherwise valid file, ending in an unchanged database; newer and older records; places by name, with renames that free each other's names; settings; a rollback forced by a trigger; edge entries round trip (AC-39) |
| Screen states | cancel, too large, read failure, not an export, unknown addon, short and wrong passphrase, working state, rotation |

| Flow test | Steps, ending in what is checked after a restart | ACs | Task |
| --- | --- | --- | --- |
| `ImportFlowTest` | export a record, remove the addon with its data, import the file: the addon is on Home and the record is there | AC-1, AC-8, AC-18, AC-19 | T4 |
| `ImportFlowTest`, twice | import the same file again: all skipped, one record | AC-20 | T4 |
| `ImportFlowTest`, refused | wrong passphrase, then a damaged file, then a failing write: the records are as before | AC-10, AC-14, AC-17 | T4 |

- Device smoke (Maestro, `maestro/shell/`): tap Import data, the system picker opens, back returns to Settings.
- By hand on Cata's phone, with the release checks of #122, once entries can be made (001 T5): export, delete the addon's data,
  import the file. Other file apps and cloud drives behave differently from the emulator.
- Faked: the system's picker (`FakeOpenDialog`). Encryption, storage and screens are real.

## Risks

- A quoted number or boolean may pass the decoder, against AC-31. T2 writes that test first; if it passes through, the check
  reads the JSON tree and compares the kind of every value before decoding.
- A file of 20 MB of JSON takes several times that in memory. T2 measures one such import on the JVM. A deeply nested value must
  end in `InvalidContent`, not in a crash, and is tested.
- The bowel tracker's build (001) changes the same addon. T2 touches `data/`, `domain/`, `di/` and three strings.

## Decisions needing an ADR

None new. ADR-0020 is amended with `importData`.

## Architect review notes

29 Dec 2026. Applied: the messages of AC-13, AC-14 and AC-31 are in the shell's task; the missing place strings; renames that
depend on their order; the missing pay ceiling rule; `FakeExportCipher`; how an addon without import passes the contract tests;
the hand test moved to the release checks; the first task split in two.

Left as the spec says: deleting a place takes it off its entries and counts them as changed, so importing an older file brings
the place back (AC-16) without putting it on them again (AC-15, newer wins).
