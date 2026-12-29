---
name: testing-kmp
description: How tests are written in this project - which level a test belongs to, flow tests from a tap to the database file, what may be faked, tests not to write, mutation testing, Room migration tests, Compose UI tests and Maestro. Use when planning, writing, fixing or reviewing tests.
---

# Testing conventions [DEC-0013, ADR-0010, ADR-0026]

A real test fails when the behaviour breaks and stays green when only the code's structure changes. Never write a
test to raise coverage.

## Levels

Test each behaviour once, at the lowest level that can catch its failure.

| Level | Proves | Real | Faked | Where |
| --- | --- | --- | --- | --- |
| Logic | rules and boundaries | domain code | clock | `commonTest`, many |
| Storage | sorting, transactions, migrations, export, delete | repository, Room, a database file | clock | `jvmTest`, several per table |
| Flow | a journey works, survives a restart, and keeps the user's data when a step fails | screens, ViewModels, Koin modules, repositories, database file | phone features, clock | `jvmTest`, `<Journey>FlowTest`, about 3 to 8 per addon |
| Whole app | registered addons can be added, opened, exported, removed | the shell with `registeredAddons` | phone features, clock | `composeApp` `jvmTest`, a handful |
| Device smoke | the installed app starts; permissions, manifest and files work | everything | nothing | `maestro/`, 1 or 2 per addon |

Screens with many states (location denied, blocked, off) also get UI tests of the screen with a fake phone feature.

## What may be faked

- **Only the edge of the phone:** location, camera, notifications, file picker, biometrics, clock, time zone. Those are
  the interfaces in `core`; each has one hand-written fake in `core/testing`. No mocking library **(checked)**.
- Everything this project wrote runs for real: Koin modules, ViewModels, repositories, Room, DataStore, JSON, the cipher.
- A ViewModel test may fake this project's own code (a repository, the cipher) only for a state that is hard to reach for
  real, such as a failed encryption. It never replaces the flow test of the journey.
- `FakeAddon` is for the shell's own states. It doesn't prove that a real addon works in the shell.

## Flow tests

Each user journey in the spec gets one, and so does each failure that could lose data. Use `runFlowTest` in
`core/testing` (`runAddonFlowTest` for one addon without the shell): each `launchApp { }` starts the real Koin modules on the same temporary directory, and ends like a stopped process.

- Act through the screen (tap, type), then check what the user sees **after a restart**. That proves the data was stored.
- To make storage fail, let SQLite refuse the write, no fake needed (`changeDatabase` between two launches):
  `CREATE TRIGGER refuse BEFORE INSERT ON entry BEGIN SELECT RAISE(ABORT, 'refused'); END`.
- ViewModels need a main dispatcher on the JVM. `runFlowTest` sets one; other tests of a ViewModel call
  `Dispatchers.setMain(UnconfinedTestDispatcher())` before and `resetMain()` after.
- Room works on real threads, so virtual time doesn't wait for it: use `waitUntilExactlyOneExists(hasText(…))`.
- To make a small file unreadable or unwritable, put a directory in its place (`AddedAddonsRepositoryTest`).
- `runFlowTest` closes every database before it deletes the directory; other storage tests call `ProtectedFiles.close()`,
  because Windows can't delete an open file.

## Prove that the test can fail

- Domain code: run `./gradlew :<module>:mutationTest`. It breaks the code on purpose and lists the breaks no test noticed.
  For each one in the lines you changed, add the missing case or say in the PR why it doesn't matter to the user. There is
  no pass mark: some breaks change nothing a user can see.
- Everything else: break the line the test is about, see the test fail for the right reason, and restore it. List what you
  broke in the PR's Verification section. Don't claim it without having run it.

## Tests not to write

`./scripts/check-tests.sh` fails on the ones marked **(checked)**; silence a deliberate line with `// test-ok: <reason>`.

- No check at all, or only `assertNotNull` or a constant **(checked)**. A helper that checks something starts with `assert`.
- The expected value computed with the code under test. Write the literal value the spec gives.
- Which internal functions were called, or in what order.
- Room, Compose or Koin themselves.
- The same behaviour again one level up.
- `Thread.sleep` or `runBlocking` **(checked)**, or `delay` on real time.
- `@Ignore` without `// <reason and issue>` **(checked)**.

## Writing them

- `kotlin.test`, no Kotest. Name tests after the criterion: `` `AC-3 when the list is empty shows the empty state`() ``.
- Coroutines: `runTest { }`, with a `StandardTestDispatcher` injected through the `DispatcherProvider`. Flows: Turbine
  (`flow.test { assertEquals(x, awaitItem()) }`); `cancelAndIgnoreRemainingEvents()` only when the rest doesn't matter.
- Test data is generated and obviously fake ("Test meal 1"). Never real personal data.
- ACs are fixed: never reword an AC or weaken an assertion to get a test green. If the AC is wrong, change the spec in the
  same PR and say so.
- For each AC cover the normal case, the `IF … THEN` failure and the boundaries that apply:
  - empty, one, many; max length; duplicate entries
  - time: time zone change, DST switch, midnight, device reboot (for reminders), a fixed `Clock`
  - money: rounding, zero and negative amounts
  - user-facing text: look it up with `getString(Res.string.…)`, never the English words, so wording stays in the spec

## What every addon must test

- Domain logic for each AC, and a flow test per journey.
- `AddonContractTests`, with `StoredAddonUnderTest` for the real files.
- `export()` covers every record, from spec 002 on an export then import round trip, and `deleteAllData()` leaving no rows or files.
- Room migrations for each schema version bump, in the addon's `jvmTest` with `room3-testing`'s (`androidx.room3.testing`)
  `MigrationTestHelper` (schema directory, a temp database file, `BundledSQLiteDriver()`, the database
  class): `createDatabase(N)`, insert rows with raw SQL as version N wrote them, then
  `runMigrationsAndValidate(N + 1)`, all inside `runTest` (these functions suspend in Room 3), and assert the rows survived with the right values. One more test
  opens the oldest schema and migrates through every step to the latest.
- The Koin graph verification test in `composeApp` covers the new module.

## Where tests run

- `./gradlew :<module>:jvmTest` locally and in `ci.yml`. Compose UI tests use `androidx.compose.ui.test.v2.runComposeUiTest { }`.
- Coverage (Kover, JVM only) is an alarm for untested code, never a goal: 60% of lines on `core/*` and addon domain code.
- iOS tests and flows are skipped until release 1 is fully developed (DEC-0014). `iosSimulatorArm64Test` runs only in `ios.yml` on GitHub macOS runners. `compileTestKotlinIosSimulatorArm64`
  type-checks the same code on any machine: run it before pushing iOS code.
- `android-smoke.yml` runs the Maestro flows on an Android emulator, `ios.yml` on an iOS simulator. Flows are `maestro/<addon-id>/<addon>_<journey>.yaml`. Add `takeScreenshot` at key steps: the uploaded
  screenshots are the only way to see the iOS UI without a Mac.
- Roborazzi screenshot tests (Android/JVM) for each screen state, once screenshots are set up.
