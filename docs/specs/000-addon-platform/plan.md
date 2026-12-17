# 000 – Plan

Spec: [spec.md](spec.md)

## Context

Facts found before planning, each with its source.

- The Gradle project does not exist yet: the repo holds only `CLAUDE.md`, `README.md`, `docs/`, `scripts/`
  and `.claude/` (`ls` at the repo root). `CLAUDE.md` "Status" says week 1 creates it from the JetBrains KMP wizard.
- Target modules: `composeApp`, `iosApp`, `core/addon-api`, `core/registry`, `core/<service>` (storage, media,
  notifications, security, logging, ui, testing), `addons/<name>`, `build-logic`, `gradle/libs.versions.toml`
  (`CLAUDE.md` "Module map").
- Contract items every addon provides: id, display name, icon, capabilities with rationale text, one Koin
  module, Navigation 3 route keys and entry providers, its own Room database, `export()`, `deleteAllData()`,
  tests, optional `shareable` off in v1 (`CLAUDE.md` "The addon contract"; ADR-0017).
- One Room database per addon, built with the `core/storage` factory; `core/storage` holds no addon entities
  (ADR-0004; `.claude/rules/core.md`).
- Settings (small key-values) use DataStore KMP behind a `core` interface (ADR-0014; `kmp-conventions` → Storage).
- Back stack is a `List<NavKey>` owned by the app; addons contribute entry providers (ADR-0006; `kmp-conventions` → Navigation 3).
- Export files are encrypted, versioned (`formatVersion`), and the user picks the destination (ADR-0012;
  `kmp-conventions` → Serialization, Input safety). Input safety requires authenticated encryption (AES-GCM tag)
  verified before parsing (`kmp-conventions` → Input safety).
- No crypto library is in the decided stack (`CLAUDE.md` "Stack"). Kotlin/Native can call CommonCrypto but
  AES-GCM on Apple platforms is public only through CryptoKit, a Swift API (Apple documentation; not callable
  from Kotlin directly). The library `dev.whyoleg.cryptography` offers CryptoKit, CommonCrypto and JDK providers
  ([providers page](https://whyoleg.github.io/cryptography-kotlin/getting-started/providers)).
- Android backup: `allowBackup=false` plus data extraction rules; iOS: complete file protection and excluded
  from iCloud backup (ADR-0007, ADR-0012; `.claude/rules/ios.md`).
- `scripts/check-offline.sh` scans manifests, Gradle files and imports for network access;
  `scripts/check-input-safety.sh` fails on `allowBackup=true`, deep links and exported components.
- `addons/_template` is extracted from the first trivial addon built in spec 000 and is what `/new-addon` copies
  (`docs/specs/README.md`; `.claude/skills/new-addon/SKILL.md` step 1).
- Searches with no results: `find . -name "*.kt"` → 0 files; `find . -name "*.gradle.kts"` → 0 files.

## AC coverage

| AC | Plan section | Task |
| --- | --- | --- |
| AC-1 to AC-10 | Shell screens | T4 |
| AC-11 to AC-22, AC-24 | Shell screens, Export and delete | T5 |
| AC-23 | Storage | T3 |
| AC-25 to AC-27, AC-38 to AC-41 | Shell screens, Export and delete | T9 |
| AC-28 to AC-33 | Export and delete, Platform code | T10 |
| AC-34, AC-35 | Platform code | T1 |
| AC-36 | Storage | T3 |
| AC-37 | Shell screens | T11 |
| AC-42, AC-43 | Export and delete | T7 |

## Modules touched

| Module | Change |
| --- | --- |
| `build-logic`, `gradle/libs.versions.toml`, `settings.gradle.kts` | New: convention plugins for KMP library, Compose, Room, detekt/ktlint/Kover; versions |
| `composeApp` | New: app entry (Android `MainActivity`, iOS `MainViewController`), Koin start, back stack, bottom bar, top bar, Home, Addons, Settings, Export screens |
| `iosApp` | New: thin Swift wrapper from the wizard |
| `core/addon-api` | New: `Addon` contract and value types |
| `core/registry` | New: `AddonRegistry` static list (empty in 000 except in tests) |
| `core/storage` | New: `ProtectedFiles`, `AddonDatabaseHolder` (Room factory), `AddedAddonsRepository` (DataStore), `UserFileSaver` |
| `core/security` | New: `ExportCipher` (passphrase-based encryption of export files) |
| `core/ui` | New: app theme, shared top bar and card components |
| `core/logging` | New: Kermit setup writing to the on-device log |
| `core/testing` | New: `FakeAddon`, fakes for every core interface, `AddonContractTests` (shared suite every addon runs) |
| `addons/_template` | New: minimal addon used by `/new-addon`; not registered in the release registry |

## Addon contract changes

This spec creates the contract (`core/addon-api`). Its shape is recorded in **ADR-0020 – Addon contract v1**
(task T0) before any code, as `docs/decisions/adr/README.md` requires for contract changes.

```kotlin
public interface Addon {
    public val id: AddonId                         // stable kebab-case id, e.g. "bowel-tracker"
    public val displayName: StringResource
    public val description: StringResource
    public val icon: DrawableResource
    public val capabilities: List<AddonCapability> // label (shown in the catalog, AC-12) + rationale (shown before a permission prompt)
    public val shareable: Boolean get() = false    // ADR-0017; v1 always false
    public val koinModule: Module
    public val startRoute: NavKey
    public fun EntryProviderBuilder<NavKey>.entries()
    public suspend fun hasExportableData(): Boolean // AC-26
    public suspend fun export(): ExportResult       // Success(plaintext versioned JSON bytes) | Failure(type); the shell encrypts
    public suspend fun deleteAllData(): DeleteResult // Deleted | Failure(type); idempotent (AC-20)
    public suspend fun importData(plaintext: ByteArray): ImportResult // spec 002; Imported(added, updated, skipped) | Failure(type)
}
```

- Dependencies of `core/addon-api`: Koin core (`Module`), Navigation 3 (`NavKey`, `EntryProviderBuilder`) and
  Compose resources (`StringResource`, `DrawableResource`). The `architecture` skill's table currently allows only
  stdlib, serialization and Compose runtime types; ADR-0020 justifies the additions and T0 updates that row.
- Loading: every registered addon's Koin module is loaded at app start, added or not, so a removed-with-keep
  addon can still answer `hasExportableData()` and `export()` (AC-26). Databases open lazily on first use, so an
  addon that is never added costs nothing.
- `export()` returns plaintext so that encryption lives in one place (`core/security`) and every addon gets the
  same file format (AC-42, AC-43). The bytes never touch disk unencrypted. Holding the whole export in memory is
  fine for text addons; photo addons will need streaming (noted in ADR-0020).
- `AddonContractTests` in `core/testing` is a shared suite each addon runs against itself: export round trip,
  export skips tombstones, `deleteAllData()` idempotent and leaves no file, use after delete reopens an empty database.

## Storage

- No addon tables in 000.
- `ProtectedFiles` (in `core/storage`): one helper that creates app-private directories and files with iOS
  `NSFileProtectionComplete` and `NSURLIsExcludedFromBackupKey`. Used for Room files, the DataStore file and
  `export-tmp/` (AC-36).
- `AddedAddonsRepository` (in `core/storage`) keeps the ordered list of added addon ids in DataStore under one
  key, as a serialized `List<String>` (AC-23). It stores raw ids only; `composeApp` filters them against
  `core/registry` when reading (AC-24), so `core/storage` doesn't depend on the registry, and a later app version
  that re-registers an id finds it again.
- `AddonDatabaseHolder<T : RoomDatabase>` (in `core/storage`): built from an addon id and a `RoomDatabase.Builder`
  factory; sets the bundled SQLite driver and the path `databases/<addon id>.db` through `ProtectedFiles`. Opens
  lazily, and `closeAndDelete()` closes the database, deletes its files and lets the next access reopen an empty
  one. Each addon's `deleteAllData()` calls it, so the sequence lives in one place.

## Export and delete

- Export flow (shell): pick addon → passphrase dialog → `addon.export()` → `ExportCipher.encrypt(bytes, passphrase)`
  → write to app-private `export-tmp/` with complete file protection → `UserFileSaver.save(file, name)`
  → delete temp file. Startup deletes `export-tmp/` contents (AC-33).
- File format (AC-43): a length-prefixed header JSON holding only `fileFormatVersion`, `addonId` and the KDF
  parameters (name, iterations, salt); after the header, the nonce and the AES-256-GCM ciphertext with its tag. The header is authenticated as associated data, so
  changing it fails decryption. Final algorithm and parameters are fixed by ADR-0019.
- Delete flow: `addon.deleteAllData()`; on success remove the id from `AddedAddonsRepository`; on failure keep it
  and show the error (AC-19 to AC-21).

## Shell screens

- `composeApp` owns `AppShell` (top bar, bottom bar, back stack), `HomeScreen`, `AddonsScreen` with
  `RemoveAddonDialog`, `SettingsScreen`, `ExportScreen` with `ExportPassphraseDialog`; each with
  `<Screen>ViewModel` and `<Screen>UiState` per the `architecture` skill.
- Route keys: `HomeRoute`, `AddonsRoute`, `SettingsRoute`, `ExportRoute`. Bottom bar items switch the root of the
  back stack; addon screens and `ExportRoute` push on top and hide the bar (AC-5, AC-6).
- Labels and 48 dp targets are added with each screen (T4 to T9); T11 checks them all with UI tests (AC-37).

## Platform code

| Interface (commonMain) | Android | iOS |
| --- | --- | --- |
| `UserFileSaver` | `ActivityResultContracts.CreateDocument` with the activity result registry | `UIDocumentPickerViewController(forExporting:)` presented from the root view controller |
| `ExportCipher` | per ADR-0019 | per ADR-0019 |
| `RoomDatabaseFactory` file protection | none needed (app-private, backup off in manifest) | `NSFileManager` attributes `NSFileProtectionComplete`, `NSURLIsExcludedFromBackupKey` |
| `ProtectedFiles` | app-private `filesDir`; nothing extra | file protection and backup-exclusion attributes |
| Manifest | `allowBackup="false"`, `dataExtractionRules` excluding everything, only the launcher activity exported | n/a |

## Test strategy

- `commonTest` unit tests: `AddedAddonsRepository` (order, restart, unknown ids), ViewModels for Home, Addons,
  Remove dialog, Export flow (passphrase rules, cancel, failure, cleanup) with `FakeAddon`, `FakeUserFileSaver`,
  `FakeExportCipher`.
- `ExportCipher` tests on JVM and iOS: round trip, wrong passphrase fails, tampered header fails, truncated file fails.
- Compose UI tests (`runComposeUiTest`) for AC-1 to AC-10 and the dialogs.
- Koin `verify()` test in `composeApp`.
- A unit test that parses the merged Android manifest is not possible in `commonTest`; AC-35 is checked by
  `check-input-safety.sh` (allowBackup) and a manifest assertion in an Android host test.
- `AddonContractTests` run against `addons/_template` from T6, so AC-18, AC-20 and AC-26 are tested on a real Room
  database, not only on `FakeAddon`.
- Compose UI tests come with Compose Multiplatform's `ui-test` artifact; Maestro already runs in `ios.yml` for any
  `maestro/*/*.yaml` (ADR-0003), so no workflow change is needed. Smoke flow `maestro/shell/shell_add_remove.yaml` in T11.

## Risks

- First Gradle setup on a new stack; CI may need several rounds. Keep T1 to the skeleton only.
- iOS save dialog and file protection can only be tested on CI (ADR-0003). Keep the Swift-facing code tiny.
- Crypto choice needs an ADR before T7 (below).

## Decisions needing an ADR

All written in T0, before T2:
- **ADR-0019 – Export file encryption.** Options: `dev.whyoleg.cryptography` (CryptoKit + JDK providers), or a
  Swift CryptoKit bridge in `iosApp` plus `javax.crypto` on Android. Check licence, maintenance, iOS provider and
  that neither touches the network. Fix KDF (PBKDF2-HMAC-SHA256 with at least 600,000 iterations per OWASP; Argon2id
  only if available on both), cipher (AES-256-GCM), header layout, and keeping the passphrase as a `CharArray`.
- **ADR-0020 – Addon contract v1.** The interface above, its Koin / Navigation 3 / Compose resources dependencies,
  result types, loading and removal semantics, and the in-memory export limit.
- **ADR-0021 – kotlinx-datetime and Compose `ui-test`.** Both are already assumed by `kmp-conventions` and
  `testing-kmp` but are not in the stack list in `CLAUDE.md`.
- ADR-0015 and ADR-0016 are still Proposed; Cata accepts or rejects them in T0, since the contract relies on ADR-0015.

## Architect review notes

Review on 7 Dec 2026. Applied: contract ADR before T2 (ADR-0020); contract dependencies, result types and
capability label vs rationale; every addon module loaded at start with lazy databases and `closeAndDelete()`;
`ProtectedFiles` for every stored file (AC-36); removed the unused `AppSettings` and the storage→registry
dependency; split the export work into T8 to T10; template and shared contract tests moved early (T6); dropped
the magic bytes so the header matches AC-43; real plan sections in the coverage table; T1 kept to the skeleton.
Not applied: "Maestro needs a workflow change". `ios.yml` already runs `maestro/*/*.yaml` (ADR-0003).
