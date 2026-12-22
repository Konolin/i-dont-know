---
name: testing-kmp
description: How tests are written in this project (kotlin.test, Turbine, runTest, hand-written fakes, Room migration tests, Compose UI tests, Roborazzi, Maestro). Use when writing, fixing or reviewing tests.
---

# Testing conventions [ADR-0010]

## Unit tests
- Framework: `kotlin.test` in `commonTest` (same tests run on JVM and iOS). No Kotest, no mocking library:
  Kotlin/Native can't mock, so use hand-written fakes from `core/testing`.
- Name tests after behaviour and the acceptance criterion: `` `AC-3 when the list is empty shows the empty state`() ``.
- Coroutines: `runTest { }` from `kotlinx-coroutines-test`, inject a `StandardTestDispatcher` via the
  `DispatcherProvider`; use `advanceUntilIdle()` / virtual time, never `delay` with real time.
- Flows: Turbine (`flow.test { assertEquals(x, awaitItem()) }`); finish with `cancelAndIgnoreRemainingEvents()`
  only when trailing emissions don't matter.
- Fakes: in-memory implementations of repositories and core services with a few helpers to set state
  and inspect calls. One fake per interface, shared across addons.
- Test data is generated and obviously fake ("Test meal 1"). Never real personal data.
- ACs are fixed: never reword an AC or weaken an assertion to get a test green. If the AC is wrong,
  change the spec in the same PR and say so.

## Coverage per AC
For each AC test the normal case, the `IF … THEN` failure case, and the boundaries that apply:
- empty, one, many; max length; duplicate entries
- time: time zone change, DST switch, midnight, device reboot (for reminders), a fixed `Clock` in tests
- money: rounding, zero and negative amounts
- user-facing text: assert the resource key, not the English string, so wording changes stay in the spec

## What every addon must test
- Domain logic for each AC.
- `export()` covers every record, from spec 002 on an export then import round-trip, and `deleteAllData()` leaving no rows or files.
- Room migrations for each schema version bump, in the addon's `jvmTest` with `room3-testing`'s (`androidx.room3.testing`)
  `MigrationTestHelper` (schema directory, a temp database file, `BundledSQLiteDriver()`, the database
  class): `createDatabase(N)`, insert rows with raw SQL as version N wrote them, then
  `runMigrationsAndValidate(N + 1)`, all inside `runTest` (these functions suspend in Room 3), and assert the rows survived with the right values. One more test
  opens the oldest schema and migrates through every step to the latest.
- The Koin graph verification test in `composeApp` covers the new module.

## Where tests run
- `./gradlew :module:jvmTest` locally and in `ci.yml`. Kover measures JVM
  coverage only, so keep logic in `commonMain`; minimum 60% line coverage on `core/*` and addon domain code.
- `iosSimulatorArm64Test` runs only in `ios.yml` on GitHub macOS runners. `compileTestKotlinIosSimulatorArm64`
  type-checks the same code on any machine: run it before pushing iOS code.

## UI tests
- Compose UI tests with `androidx.compose.ui.test.v2.runComposeUiTest { }` in `commonTest` for screen behaviour.
- Roborazzi screenshot tests (Android/JVM) for each screen state, once screenshots are set up.
- Maestro flows in `maestro/<addon-id>/*.yaml`, named `<addon>_<journey>.yaml`, for end-to-end smoke runs.
  `ios.yml` runs them on an iOS simulator; add `takeScreenshot` at key steps, since the uploaded screenshots
  are the only way to see the iOS UI without a Mac.
