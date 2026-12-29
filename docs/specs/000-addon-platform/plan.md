# 000 – Plan

Spec: [spec.md](spec.md)

## Context

Facts found before planning, each with its source.

- The Gradle project does not exist yet: the repo holds only `CLAUDE.md`, `README.md`, `docs/`, `scripts/`
  and `.claude/` (`ls` at the repo root). `CLAUDE.md` "Status" says task 000 T1 creates it.
- Target modules: `androidApp`, `iosApp`, `composeApp`, `core/addon-api`, `core/<service>` (storage, media,
  notifications, security, logging, ui, testing), `addons/<name>`, `build-logic`, `gradle/libs.versions.toml`
  (`CLAUDE.md` "Module map").
- Contract items every addon provides: id, display name, icon, capabilities with rationale text, one Koin
  module, Navigation 3 route keys and entry providers, its own Room database, `export()`, `deleteAllData()`,
  tests, optional `shareable` off in v1 (`CLAUDE.md` "Module map"; ADR-0017).
- One Room database per addon, built with the `core/storage` factory; `core/storage` holds no addon entities
  (ADR-0004; `.claude/rules/core.md`).
- Settings (small key-values) use DataStore KMP behind a `core` interface (ADR-0014; `kmp-conventions` → Storage).
- Back stack is a `List<NavKey>` owned by the app; addons contribute entry providers (ADR-0006; `kmp-conventions` → Navigation 3).
- Export files are encrypted, versioned (`formatVersion`), and the user picks the destination (ADR-0012;
  `kmp-conventions` → Serialization, Input safety). Input safety requires authenticated encryption (AES-GCM tag)
  verified before parsing (`kmp-conventions` → Input safety).
- No crypto library is in the decided stack (`CLAUDE.md` "Stack"). Kotlin/Native can call CommonCrypto but
  AES-GCM on Apple platforms is public only through CryptoKit, a Swift API (Apple documentation; not callable
  from Kotlin directly). The library `dev.whyoleg.cryptography` offers CryptoKit, CommonCrypto and JDK providers. On iOS
  it needs two of them: CryptoKit has AES-GCM but no PBKDF2, CommonCrypto the reverse; none has Argon2
  ([operations](https://whyoleg.github.io/cryptography-kotlin/primitives/operations/)).
- Android backup: `allowBackup=false` doesn't stop device-to-device transfer on some Android 12+ phones, and a missing
  section in the extraction rules leaves that mode on ([Android docs](https://developer.android.com/identity/data/autobackup)); iOS: complete file protection and excluded
  from iCloud backup (ADR-0007, ADR-0012; `.claude/rules/ios.md`).
- `scripts/check-offline.sh` scans manifests, Gradle files and imports for network access;
  `scripts/check-input-safety.sh` fails on `allowBackup=true`, deep links and exported components.
- `addons/_template` is extracted from the first trivial addon built in spec 000 and is what `/new-addon` copies
  (`docs/specs/README.md`; `.claude/skills/new-addon/SKILL.md` step 1).
- Searches with no results: `find . -name "*.kt"` → 0 files; `find . -name "*.gradle.kts"` → 0 files.

## AC coverage

| AC | Plan section | Task |
| --- | --- | --- |
| AC-1 to AC-10, AC-44, AC-48, AC-50 to AC-52 | Shell screens, Platform code | T4 |
| AC-53 to AC-56, AC-62 to AC-65 | Addon contract changes, Shell screens | T12 |
| AC-57 to AC-61 | Shell screens | T13 |
| AC-66, AC-67, and the look of AC-7, AC-9 and AC-51 | Shell screens | T14 |
| AC-11 to AC-19, AC-21, AC-22, AC-24, AC-45 | Shell screens, Export and delete | T5 |
| AC-20 | Addon contract, Storage | T6 |
| AC-23 | Storage | T3 |
| AC-25 to AC-27, AC-38 to AC-41 | Shell screens, Export and delete | T9 |
| AC-28 to AC-33, AC-46, AC-47, AC-49 | Export and delete, Platform code | T10 |
| AC-34, AC-35 | Platform code | T1 |
| AC-36 | Storage | after release 1 ([ios-later.md](../ios-later.md)) |
| AC-37 | Shell screens | T11 |
| AC-42, AC-43 | Export and delete | T7 |

## Modules touched

| Module | Change |
| --- | --- |
| `build-logic`, `gradle/libs.versions.toml`, `settings.gradle.kts` | New: convention plugins for KMP library, Compose, Room, detekt/ktlint/Kover; versions (ADR-0022) |
| `androidApp` | New: Android entry point: `MainActivity`, manifest, application id, activity-result wiring |
| `composeApp` | New: the shell as a KMP library: `MainViewController` for iOS, Koin start, `registeredAddons` (empty in 000 except in tests), back stack, bottom bar, top bar, Home, Addons, Settings, Export screens |
| `iosApp` | New: thin Swift wrapper from the wizard |
| `core/addon-api` | New: `Addon` contract and value types |
| `core/storage` | New: `ProtectedFiles`, `AddonDatabaseHolder` (Room factory), `AddedAddonsRepository` (DataStore), `UserFileSaver` |
| `core/security` | New: `ExportCipher` (passphrase-based encryption of export files) |
| `core/ui` | New: app theme, shared top bar and button, bundled Outfit font. The house is drawn in `composeApp`, because no addon needs it |
| `core/logging` | New: Kermit setup writing to the on-device log |
| `core/testing` | New: `FakeAddon`, fakes for the phone features, `AddonContractTests` (shared suite every addon runs), `runFlowTest` (starts and restarts real parts on a temporary directory; DEC-0013), `runAddonFlowTest` and `StoredAddonUnderTest` for one addon |
| `addons/_template` | New: minimal addon used by `/new-addon`; not in `registeredAddons` |

## Addon contract changes

This spec creates the contract (`core/addon-api`). Its shape is recorded in **ADR-0020 – Addon contract v1**
(task T0) before any code, as `docs/decisions/adr/README.md` requires for contract changes.

```kotlin
/** What the shell needs to show an addon. Has no dependencies, so it can exist before Koin starts. */
public interface Addon {
    public val id: AddonId                         // stable kebab-case id, e.g. "bowel-tracker"
    public val displayName: StringResource
    public val description: StringResource
    public val icon: DrawableResource
    public val roomName: StringResource            // e.g. "Bathroom" (AC-7)
    public val roomArt: DrawableResource           // the room's furniture, in its own colours (AC-7)
    public val quickAction: QuickAction? get() = null  // label + NavKey for quick add (AC-62, AC-63)
    public val roomColor: RoomColor                // one of the named colours in docs/design/direction.md (AC-50)
    public val capabilities: List<AddonCapability> // label (shown in the catalog, AC-12) + rationale (shown by the feature that asks)
    public val shareable: Boolean get() = false    // ADR-0017; v1 always false
    public val koinModule: Module                  // binds AddonData with named(id.value)
    public val startRoute: NavKey
    public fun EntryProviderScope<NavKey>.entries(navigator: AddonNavigator)
}

/** The only way an addon moves between its own screens. */
public interface AddonNavigator {
    public fun open(route: NavKey)
    public fun back()
}

/** The addon's data, built by Koin with constructor injection. The shell gets it with named(addon.id.value). */
public interface AddonData {
    public suspend fun exportable(): Exportable      // Yes | Nothing | Unknown (AC-26, AC-46)
    public suspend fun export(): ExportResult        // Success(plaintext versioned JSON bytes) | Failure(type); the shell encrypts
    public suspend fun deleteAllData(): DeleteResult // Deleted | Failure(type); idempotent (AC-20)
    public suspend fun today(): TodayStatus          // Done(latest: Instant) | NotYet | Unknown (AC-53 to AC-55)
}
```

The sketch compiled for JVM and iOS in a throwaway project on 2026-12-28 (ADR-0020). `core/addon-api` is the contract now
(T2). It adds `AddonDataFailure`, the two kinds of failure for the log: `STORAGE` and `ENCODING`.

- `RoomColor` is an enum of names only (`SLATE`, `TEAL`, `LILAC`, `AMBER`, `SAGE`, `CLAY`, `SKY`) in `core/addon-api`, so it
  stays free of UI types; `roomColor` has no default because every addon picks one; `core/ui` maps a name to colours.
- `today()` returns only whether and when, so Home and Today can't show a value (AC-53). "Today" is the device's local
  date. Like `exportable()`, it answers `NotYet` without opening a database that doesn't exist. The shell asks each added
  addon when Home or Today is shown and on return to the foreground; it needs no observed query.
- `quickAction.route` is one of the addon's own routes, pushed on top of the current screen (AC-63).
- `Addon` and `AddonData` are separate because the description must exist before Koin starts, while export and delete
  need the addon's repository, which Koin builds.
- `importData` is left out until spec 002 is planned; that plan adds it to `AddonData` and amends ADR-0020.
- Addon screens draw their own top bar with `core/ui`'s `AddonTopBar(title, onBack)`. The shell draws bars only on its
  own screens and hides the bottom bar (AC-5).
- Dependencies of `core/addon-api`: Koin core (`Module`), Navigation 3 (`NavKey`, `EntryProviderScope`) and
  Compose resources (`StringResource`, `DrawableResource`). ADR-0020 justifies them.
- Loading: every registered addon's Koin module is loaded at app start, added or not, so a removed-with-keep
  addon can still answer `exportable()` and `export()` (AC-26). Databases open lazily on first use, and
  `exportable()` returns `Nothing` without opening the database when its file doesn't exist, so an addon that was never
  added, or was erased, gets no file.
- `export()` returns plaintext so that encryption lives in one place (`core/security`) and every addon gets the
  same file format (AC-42, AC-43). The bytes never touch disk unencrypted. Holding the whole export in memory is
  fine for text addons; photo addons will need streaming (noted in ADR-0020).
- `remove_keep` tells the addon nothing. No addon in specs 000 to 002 schedules anything; the first one with reminders
  needs a hook to cancel them (noted in ADR-0020).
- `AddonContractTests` in `core/testing` is a shared suite each addon runs against itself: export covers every record,
  a deleted record is in neither the export nor `exportable()` and its id is in `deleted_record`, `exportable()` creates no file, `deleteAllData()` idempotent and leaves no file, and the
  same repository instance works after a delete, on an empty database, and `today()` creates no file.

## Storage

- No addon tables in 000. `core/storage` provides `DeletedRecordEntity` (table `deleted_record`: `id`, `deletedAt`) and its
  DAO, which every addon's database includes (ADR-0023).
- `ProtectedFiles` (in `core/storage`): prepares one app-private root directory at start, before anything is written,
  with iOS `NSFileProtectionComplete` and `NSURLIsExcludedFromBackupKey`. Room files, the DataStore file, the log and
  `export-tmp/` all live under it (AC-36). The flags sit on the directory, not on each file, because DataStore
  replaces its file on every write and SQLite creates `-wal` and `-shm` itself; new files inherit the protection.
- `core/logging` gets the log directory as a parameter from `composeApp`. It doesn't depend on `core/storage`, which logs
  through it.
- While an iPhone is locked, reads and writes under that directory fail and work again after unlock (ADR-0007). They
  are errors, never empty data: `AddedAddonsRepository` returns `Loaded`, `Corrupt` or `Unavailable` (AC-44).
- `AddedAddonsRepository` (in `core/storage`) keeps the ordered list of added addon ids in one DataStore file, a JSON
  array of texts (AC-23). Our own serializer reads damaged content as the value "damaged" instead of throwing, because DataStore would
  then refuse every later write too. It stores raw ids only; `composeApp` filters them against
  `registeredAddons` when reading (AC-24), so a later app version
  that re-registers an id finds it again.
- `AddonDatabaseHolder<T : RoomDatabase>` (in `core/storage`): built from an addon id and a `RoomDatabase.Builder`
  factory; sets the bundled SQLite driver and the path `databases/<addon id>.db` through `ProtectedFiles`. Opens
  lazily, and `closeAndDelete()` closes the database, deletes its files and lets the next write create an empty
  one. Each addon's `deleteAllData()` calls it, so the sequence lives in one place.
  - The holder is the only thing that keeps a database reference. Repositories take the holder, never a DAO or
    database (a cached one is closed after a delete), and call `holder.read(empty) { db -> … }` / `holder.write { db -> … }`.
    Observed queries go through `holder.observe(empty) { db -> flow }`, which restarts after a delete.
  - Only `write` creates the file. `read` and `observe` answer `empty` while there is none, so an addon that was never
    used, or a screen that is still listening after a delete, can't bring a file back.
  - `closeAndDelete()` waits for running calls, then removes the database file and every sibling with that name
    prefix (`-wal`, `-shm`, `.lck`). `exists()` says whether the file is there without creating it.
  - Holders are bound with `single(named("<addon id>"))`: Koin ignores type arguments, so two unnamed holders would
    replace each other and erasing one addon would delete another's database. Koin starts with `allowOverride(false)`,
    so a duplicate definition fails at startup, and a test loads all registered modules together.

## Export and delete

- Export flow (shell): pick addon → passphrase dialog → `AddonData.export()` → `ExportCipher.encrypt(bytes, passphrase)`
  → write to app-private `export-tmp/` with complete file protection → `UserFileSaver.save(file, name)`
  → delete temp file. Process start (not activity start: rotation recreates the
  activity while the picker is open) deletes `export-tmp/` contents (AC-33). `Exporter` (`composeApp`, `domain/`) runs it, one per
  app, so it goes on when its screen is gone; `ExportOutcomeSnackbar` tells how it ended above whatever screen is open.
- File format version 1 (AC-43), fixed here because a file must open years later; ADR-0019 records it:

  | Bytes | Content |
  | --- | --- |
  | 4 | header length, unsigned, big-endian, 1 to 1024 |
  | header length | header, UTF-8 JSON: `{"fileFormatVersion":1,"addonId":"…","kdf":{"name":"PBKDF2-HMAC-SHA256","iterations":600000,"salt":"<base64, 16 bytes>"}}` |
  | 12 | AES-GCM nonce |
  | rest | AES-256-GCM ciphertext, then its 16-byte tag |

  Salt and nonce are random per file. The header bytes exactly as written are the associated data, so changing them
  fails decryption. Import accepts 600,000 to 2,000,000 iterations, so a tampered file can't freeze the phone.
- Delete flow: `AddonData.deleteAllData()`; on success remove the id from `AddedAddonsRepository`; on failure keep it
  and show the error (AC-19 to AC-21).

## Shell screens

- `composeApp` owns `AppShell` (top bar, bottom bar, menu drawer, quick add sheet, back stack), `HomeScreen` (the
  house), `TodayScreen`, `AddonsScreen` with `RemoveAddonDialog`, `SettingsScreen`, `ExportScreen` with
  `PassphraseDialog`, `RearrangeScreen`, `PrivacyScreen`, `AboutScreen`; each with
  `<Screen>ViewModel` and `<Screen>UiState` per the `architecture` skill (screens that only show text need neither).
- An addon's screen is on the back stack as `AddonRoute(addon id, the addon's route)`. The shell looks the route up only in
  that addon and wraps the screen in its room colour (AC-50), so no addon can open another one's screens.
- `House` (`composeApp`, `domain/`) is the one place that turns the stored ids into rooms, for every shell screen. Trying again
  after a failed read reaches all of them. `DoneToday` asks the addons what was done today, for Home and Today, each time their
  screen is resumed (AC-53).
- `roomArt` is furniture in the fixed colours of `docs/design/direction.md`, which fit every room, light and dark. The shell draws it on
  the wooden floor of the room and makes it smaller where the room is narrow, never larger.
- The time comes from the `Clock` in Koin, which `startShell` takes as a parameter, so a test can set it (AC-66).
- The back stack is a list of keys in a shell ViewModel. It survives rotation and isn't restored after process death
  (out of scope in the spec), so route keys need no serializers.
- Route keys: `HomeRoute`, `TodayRoute`, `AddonsRoute`, `SettingsRoute`, `ExportRoute`, `RearrangeRoute`, `PrivacyRoute`,
  `AboutRoute`, `FontLicenceRoute`. The floor picked in the menu (AC-58) isn't part of `HomeRoute`: `ShellViewModel.floorToShow` holds
  it until Home has scrolled there, so the same floor can be picked twice. Bottom bar items switch the root of the back stack above Home, so back from a tab shows
  Home; every other screen is pushed on top and hides the bar (AC-5, AC-6). `RearrangeRoute` replaces whatever is above
  Home, so closing it always shows the new order (AC-59).
- The menu is Material's `ModalNavigationDrawer` around the back stack. Its content is only composed while it is open, because a
  closed drawer stays in the tree beside the screen, where a screen reader would find it.
- The house is a scrolling column of floor rows, two rooms each, with the roof above and the ground below, both drawn on a canvas; no custom layout. The
  room order is the stored list of added ids, so rearranging only rewrites that list (`AddedAddonsRepository.move`).
- Labels and 48 dp targets are added with each screen; `AllScreensTest` walks through all of them, also with the text at twice its
  size (AC-37). A new shell screen is added to it.

## Platform code

| Interface (commonMain) | Android | iOS |
| --- | --- | --- |
| `UserFileSaver` | `DialogFileSaver`, with `ActivityResultContracts.CreateDocument` registered in `MainActivity`. A place picked after Android had stopped the app arrives as `lostSaves` (AC-33); the stream is opened with mode `"wt"` (`"w"` may keep the tail of a longer old file) | `UIDocumentPickerViewController(forExporting:asCopy: true)` presented from the root view controller. The system copies the file, so the app sees only picked or cancelled |
| `ExportCipher` | per ADR-0019 | per ADR-0019 |
| `ProtectedFiles` | app-private `filesDir`; nothing extra | file protection and backup exclusion on the root directory |
| App-switcher hiding (AC-48) | `setRecentsScreenshotEnabled(false)` on Android 13+ | cover view on `sceneWillResignActive` |
| Manifest | `allowBackup="false"`, `dataExtractionRules` excluding every domain (`root`, `file`, `database`, `sharedpref`, `external` and the `device_*` ones) in `cloud-backup`, `device-transfer` and `cross-platform-transfer platform="ios"`, only the launcher activity exported | n/a |

## Test strategy

- Tests of the screens with their ViewModels, on the whole app (`jvmTest`): Home (floors, order, ticks), Today, quick add, rearranging, Addons,
  Remove dialog, Export flow (passphrase rules, cancel, failure, cleanup) with `FakeAddon` and `FakeSaveDialog`;
  `FakeExportCipher` only where encryption has to fail.
- `jvmTest`: `AddedAddonsRepository` on a real DataStore file (order, restart, unknown ids, corrupt file).
- Flow tests (`jvmTest`, real Koin modules, DataStore, database files and cipher; only the save dialog, the clock and other phone
  features are faked):

| Flow test | Steps, ending in what is checked | ACs | Task |
| --- | --- | --- | --- |
| `StartFlowTest` | the stored list is corrupt at start: Home says so, and an addon's database file written before is untouched | AC-44 | T4 |
| `AddAddonFlowTest` | add two addons, restart: both rooms are on Home in the order they were added | AC-7, AC-14, AC-23 | T5 |
| `RemoveAddonFlowTest` | with the template addon: save a record, remove and keep, add again: the record is back. Remove and delete: its database file is gone, and adding it again starts empty | AC-17 to AC-20 | T6 |
| `RemoveAddonFlowTest`, refused | with a `FakeAddon` whose delete fails, since no real file refuses on every system: after a restart the addon is still added | AC-21 | T5 |
| `ExportFlowTest` | save a record, export with a passphrase, decrypt the saved file: the record is in it, and no temporary file is left | AC-28 to AC-30, AC-42 | T10 |
| `ExportFlowTest`, interrupted | the save is cancelled, the copy fails, or the app stops with a temporary file left: after a restart no temporary file is there and the record is. The chosen file itself is checked by hand on a phone (T10) | AC-31 to AC-33 | T10 |
| `RearrangeFlowTest` | move a room, restart: the order is kept | AC-23, AC-59 | T13 |

- Device smoke: `maestro/shell/` on the Android emulator and in `ios.yml` (T11).
- `ExportCipher` tests on JVM and iOS: a fixed test vector (with a non-ASCII passphrase in both Unicode forms) that must
  give the same bytes on both, round trip, wrong passphrase fails, tampered header fails, truncated file fails.
- Compose UI tests (`runComposeUiTest`) for AC-1 to AC-10, AC-51 to AC-65 and the dialogs.
- Koin `verify()` test in `composeApp`'s `jvmTest` (it exists only on the JVM).
- Every multiplatform module (`composeApp`, `core/*`, `addons/*`) has a `jvm()` target used only for tests, so Room, Compose UI and migration tests run on Linux without an
  emulator or Robolectric. The Android save dialog is checked by hand on a phone (T10).
- AC-35 is checked by `check-input-safety.sh`: `allowBackup="false"` and `dataExtractionRules` are required, and the
  rules file must have all three sections.
- `AddonContractTests` run against `addons/_template` from T6, so AC-18, AC-20 and AC-26 are tested on a real Room
  database, not only on `FakeAddon`.
- Compose UI tests come with Compose Multiplatform's `ui-test` artifact; Maestro already runs in `ios.yml` for any
  `maestro/*/*.yaml` (ADR-0003); `android-smoke.yml` runs the same flows on an Android emulator (DEC-0013). Smoke flow `maestro/shell/shell_tabs.yaml` in T11 opens the four
  tabs and the menu; no addon is registered yet, so the add and remove flow comes with the first addon (001 T2).

## Risks

- First Gradle setup on a new stack; CI may need several rounds. Room 3, Navigation 3, DataStore, AGP and Compose were
  checked against their docs only, not compiled (ADR-0022). Keep T1 to the skeleton only.
- iOS save dialog and file protection can only be tested on CI (ADR-0003). Keep the Swift-facing code tiny.
- Crypto choice needs an ADR before T7 (below).

## Decisions needing an ADR

All written in T0, before T2:
- **ADR-0019 – Export file encryption.** Options: `dev.whyoleg.cryptography` (JDK provider, and on iOS the CryptoKit and
  CommonCrypto providers together), or a Swift CryptoKit bridge in `iosApp` plus `javax.crypto` on Android. Check
  licence, maintenance and that neither touches the network. Record the file format above, the passphrase as UTF-8
  after NFC normalisation, and the fixed test vector.
- **ADR-0020 – Addon contract v1.** The interfaces above, their Koin / Navigation 3 / Compose resources dependencies,
  result types, named holder bindings with overrides off, loading and removal semantics, the back stack that isn't
  saved, and the in-memory export limit.
ADR-0022 (project structure, test target, build tool versions and baseline libraries) is already written; T1 follows it.

## Architect review notes

Review on 7 Dec 2026. Applied: contract ADR before T2 (ADR-0020); contract dependencies, result types and
capability label vs rationale; every addon module loaded at start with lazy databases and `closeAndDelete()`;
`ProtectedFiles` for every stored file (AC-36); removed the unused `AppSettings` and the storage→registry
dependency; split the export work into T8 to T10; template and shared contract tests moved early (T6); dropped
the magic bytes so the header matches AC-43; real plan sections in the coverage table; T1 kept to the skeleton.
Not applied: "Maestro needs a workflow change". `ios.yml` already runs `maestro/*/*.yaml` (ADR-0003).

Model review on 22 Dec 2026 ([report](../../decisions/reviews/2026-12.md)). Applied: contract split so that it can be
implemented; named holders; no `core/registry`, since core can't import addons; `androidApp` module for AGP 9; `jvm()`
test target; one protected directory; fixed file format; safe overwrite and cleanup when saving; ACs for unreadable
state; task order.
