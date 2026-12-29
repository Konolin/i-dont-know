---
name: kmp-conventions
description: This project's Kotlin Multiplatform conventions (source sets, expect/actual vs interfaces, coroutines and Flow, Koin modules, Room KMP, Navigation 3, errors, serialization, Gradle). Use when writing or reviewing Kotlin code in commonMain, androidMain or iosMain, or Gradle build files.
---

# KMP conventions

Our decisions, not a tutorial. ADR numbers in brackets. Module layout, layers and naming are in the
`architecture` skill.

## Code people can read
The code is read by a developer new to the project, not only by Claude. Optimise for them.
- Comments explain *why*: a constraint, a spec rule (`// AC-4: reminders skip public holidays`), a
  platform quirk, a decision with its ADR.
- KDoc on every public declaration in `core/*` (it's the API addons build on) and on each `Addon`
  implementation. Inside an addon, KDoc only where the name isn't enough.
- `TODO(#123): reason` with an issue number; no bare TODOs or FIXMEs on `main`.
- Validate input at the edge and fail fast: split valid from invalid once, then the rest of the code
  only handles valid data. Check rules in the same order the spec lists its ACs, so a reviewer can read
  code and spec side by side.
- Explicit types on public functions and properties (`core/*` uses Kotlin explicit API mode). Inside
  functions, let inference work.
- No `!!` outside tests; handle the null or make the type non-null.
- Unrelated cleanup goes in its own PR.

## Source sets
- Logic, ViewModels, repositories and UI live in `commonMain`. `androidMain` / `iosMain` only implement
  platform interfaces.
- No JVM-only APIs in common code: use `kotlinx-datetime` (not `java.time`), `kotlinx-io`/Okio (not `java.io`),
  `kotlinx.atomicfu` or `Mutex` (not `synchronized`), `kotlin.uuid.Uuid` for ids.
- Prefer an interface in `commonMain` with Android/iOS implementations bound in Koin. Use `expect`/`actual`
  only for tiny primitives (e.g. a platform name, a file-protection flag).

## Dependency injection – Koin [ADR-0005]
- One Koin `module { }` per addon and per core service, exposed through the Addon contract.
- Constructor injection only; no `KoinComponent`/`get()` inside classes except at the composition root
  (`KoinComponent` outside `di/`, `composeApp` and `androidApp` is checked by `scripts/check-architecture.sh`).
- `Dispatchers` are injected (a `DispatcherProvider`), never hard-coded, so tests can use `StandardTestDispatcher`.
- Two bindings of the same type need a qualifier (`named(addon.id.value)`), and Koin starts with `allowOverride(false)`:
  otherwise the last addon silently replaces the first one's binding.
- A test in `composeApp`'s `jvmTest` verifies the whole graph (Koin `verify()` exists only on the JVM); keep it green.

## State, coroutines and Flow
- ViewModels expose one `StateFlow<UiState>` (immutable data class) and accept events through functions.
- Repositories expose `Flow` for observed data and `suspend` functions for one-shot operations.
- Use `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)` for UI state.
- No `GlobalScope` (checked by `scripts/check-architecture.sh`). Long work is scoped to the ViewModel or an injected application scope.

## Errors: no silent failures
- Expected failures are values: a sealed `<Name>Error` per addon, returned as `Result`-like sealed types.
- Exceptions only for programmer errors. Catch at the repository edge, log the error's class name only
  (never the `Throwable` or its message, which can quote user data), map to `<Name>Error`.
- Every failure ends somewhere the user or the log can see it. Why: the data is the user's only copy,
  and a write that fails quietly looks exactly like one that worked.
  - Catch the narrowest type you can name (`SQLiteException`, `IOException`), never bare
    `Exception`/`Throwable` except at one top-level boundary that logs and maps.
  - Around `AddonDatabaseHolder` use `answerStorageFailure` from `core/storage`: it logs a refusal of the database or the disk,
    turns it into your answer, and lets every other exception through.
  - No empty `catch`, and no `runCatching { }` around suspend calls: it also catches
    `CancellationException` and breaks coroutine cancellation. If you must catch broadly inside a
    coroutine, rethrow `CancellationException` first.
  - A Flow's `.catch { }` emits an error state the screen shows; it doesn't just log and complete.
  - No quiet fallback that hides lost data: not `?: emptyList()` after a failed read, not a default
    value after a failed parse. Fall back only where the spec says so, and test that path.
- `./scripts/check-code-smells.sh` flags broad, empty and `runCatching` catches as you edit (the format
  hook runs it); silence a deliberate one with `// smell-ok: <reason>`.

## Types that keep their rules
Make invalid states impossible to build, so the rules live in one place a reader can find.
- A value with a rule gets its own type: `@JvmInline value class Rating private constructor(val halfStars: Int)`
  with a `companion fun of(…): Rating?` (or a `<Name>Error`) that validates once at the edge. The
  rest of the code takes `Rating`, never a raw `Double`.
- Mutually exclusive states are a sealed interface (`Loading`, `Empty`, `Loaded(items)`, `Failed(error)`),
  not a data class with nullable fields and boolean flags that can contradict each other.
- `init { require(…) }` only for programmer errors, never for user input (that's a `<Name>Error`).

## Storage – Room KMP [ADR-0004]
- One Room database per addon: its own `@Database` class and file in the addon module, built with the
  `core/storage` factory (bundled SQLite driver, app-private path, file protection, backup exclusion).
  `core/storage` never references addon entities.
- A repository takes the `AddonDatabaseHolder` and calls `read(empty)`, `write` and `observe(empty)`; it never keeps the
  database or a DAO. Only `write` creates the file, so asking an unused addon leaves no trace.
- A ViewModel starts a save or delete with `withContext(NonCancellable)`: leaving the screen right after a tap must not undo it.
- Every persisted entity is sync-ready [ADR-0017], so imports merge safely now and sharing stays possible later:
  - `id`: `Uuid` stored as text, generated in the app. Never `autoGenerate = true` **(checked)**.
  - `createdAt` and `updatedAt`: UTC epoch milliseconds from `kotlin.time.Clock` (injected, so tests fix
    the time). On every user write set `updatedAt = max(now, previous updatedAt + 1 ms)`, so a
    phone clock set back can't make an edit look older than what it replaced. An import keeps the file's
    timestamps. Convert to local time only in the UI.
  - A user delete removes the row and, in the same transaction, inserts its `id` and `deletedAt` into the database's
    `deleted_record` table (`DeletedRecordEntity` in `core/storage`) [ADR-0023]. No `deletedAt` column on entities, so required
    columns stay non-null and queries need no filter. Exports leave `deleted_record` out; restoring a record removes its row.
    `deleteAllData()` still removes every row physically.
- Migrations: Room's own tooling is our Flyway; the exported schema JSON is the versioned history.
  - Each addon module applies the `idontknow.room` plugin, which exports the schema, and commits
    `schemas/<Database class with package>/<N>.json`. Never `exportSchema = false` **(checked)**.
  - Any entity change bumps the `@Database` version. A schema JSON merged to `main` is frozen: change it
    and existing installs fail Room's integrity check **(checked by `scripts/check-room-schemas.sh`)**.
  - Prefer `@AutoMigration(from, to)`; add an `AutoMigrationSpec` with `@RenameColumn`, `@DeleteColumn`,
    `@RenameTable` or `@DeleteTable` when Room can't infer the change. Write a manual
    `Migration(from, to)` (on `SQLiteConnection`) for splits, merges and data rewrites; keep its SQL as
    literal strings, since a constant that changes later would change an old migration.
  - Never `fallbackToDestructiveMigration*` **(checked)**: the data is the user's only copy. A missing
    migration should crash in tests, not wipe a phone.
  - New columns get a default (or are nullable) so old rows migrate; backfill in the migration if not.
  - Every version step has a migration test in `jvmTest` (see `testing-kmp`).
- Room 3 details that differ from Room 2 examples (compiled for all targets in 000 T1):
  - `Uuid` and `Instant` are stored through our own `@ColumnTypeConverter` functions in `core/storage` (text and
    epoch milliseconds), so a Room upgrade with built-in support can't change a column's type.
  - iOS needs `@ConstructedBy` with an `expect object … : RoomDatabaseConstructor<…>`, and the Room compiler is
    added per target (`kspAndroid`, `kspJvm`, `kspIosArm64`, `kspIosSimulatorArm64`). The `idontknow.room` plugin does that
    and sets `schemaDirectory`; add the runtime and driver libraries in the module.
  - Transactions: `db.withWriteTransaction { }`. Migrations and their test helper are `suspend`.
- Settings (small key-values) use DataStore KMP through a `core` settings interface, not Room. [ADR-0014]

## Navigation 3 [ADR-0006]
- The shell's ViewModel owns the back stack as a `List<NavKey>`. Route keys are data objects/classes defined in
  the addon that owns the screen. The stack isn't saved across process death, so keys needn't be `@Serializable`.
- Addons contribute entry providers through the Addon contract; no addon navigates into another addon's routes.

## Serialization
- `kotlinx.serialization` for export files. The shared `Json` sets `exceptionsWithDebugInfo = false`, because
  its error messages otherwise quote the input. Export formats are versioned (`formatVersion` field)
  and never change incompatibly without a migration.

## Input safety
Anything typed by the user, read from an imported file or handed over by the OS is untrusted input.
`./scripts/check-input-safety.sh` checks the parts marked **(checked)**; the edit hook runs it per file.
- **SQL: values are always bound, never pasted into the SQL text.** Use `@Query` with `:name` parameters
  (also for `LIKE`: bind `"%$term%"` as the value, not in the query) **(checked)**.
  - No string templates, `+` or `StringBuilder` in SQL text **(checked)**. Migration SQL is literal text.
  - `execSQL` / `RoomRawQuery` take a literal or a `const val`, with values as `?` bind arguments **(checked)**.
  - `@RawQuery` only when `@Query` can't express it (e.g. optional filters). Build the SQL only from
    constants chosen in code (column names from an enum, never from input), bind every value, and add
    `// sql-reviewed: <why>` on the annotation line **(checked)**. Sort order: map a domain enum to a fixed
    `ORDER BY` clause.
- **Importing an export file** (ADR-0012): the file may be tampered with or from someone else.
  Check the size limit before reading, verify the authenticated encryption (AES-GCM tag) before parsing,
  then check `formatVersion`. Decode into import DTOs (`ignoreUnknownKeys = false`), validate every field
  (ids parse as `Uuid`, timestamps in range, enums known, text length-capped) and write through the DAOs
  in one transaction; on any failure nothing is written and the user sees a generic error. Never use a
  path or file name from inside the file. Tests cover a wrong key, a truncated file and a wrong version.
- **No ways in from other apps in v1:** no deep links or custom URL schemes, only the launcher activity is
  exported, no exported providers/receivers/services **(checked)**. Navigation keys come from the app's
  own back stack, never from an `Intent`. Shared files arrive only through the system file picker.
- **No WebView / WKWebView** **(checked)**. Text the user typed is shown as plain `Text`, never parsed as
  markup or links.
- User text is length-capped in the domain layer before it reaches storage.

## UI
- Compose Multiplatform, Material 3. All strings in Compose resources (`Res.string.*`), English only for now. [ADR-0009]
- Images: Coil 3 loading local files only, no `coil-network-*` artifact. [ADR-0014]
- Camera: our own thin wrappers in `core/media` over CameraX and AVFoundation. [ADR-0014]
- Accessibility: content descriptions on icons, 48dp touch targets, support font scaling.

## Logging [ADR-0014]
- Kermit, writing to the on-device log only. Log ids, states and error class names; never a `Throwable`, its message, user content,
  health or financial values, or coordinates.

## Gradle
- Versions only in `gradle/libs.versions.toml`. Convention plugins in `build-logic` set targets
  (`android` minSdk 29, `iosArm64`, `iosSimulatorArm64`, and `jvm` for tests only, never shipped; iOS 17 is set in `iosApp`'s Xcode project), detekt, ktlint and Kover. Module scripts stay a few lines long.
- `core/*` modules turn on `explicitApi()`; detekt's `UndocumentedPublicClass` and
  `UndocumentedPublicFunction` run on `core/*` so the public API stays documented.
- No networking libraries, ever [ADR-0011]. New libraries need an ADR.
