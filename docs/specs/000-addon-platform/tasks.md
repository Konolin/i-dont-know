# 000 – Tasks

Spec: [spec.md](spec.md) · Plan: [plan.md](plan.md) · Feature issue: #9

iOS parts wait until release 1 is fully developed and are listed in [ios-later.md](../ios-later.md) (DEC-0014).

- [x] T0: ADRs before code (#10) – covers no AC (decision records)
  - Blocked by: none
  - Modules: `docs/decisions/adr`, `.claude/skills/architecture` (allowed dependencies of `core/addon-api`)
  - Done when: ADR-0019 (export encryption) and ADR-0020 (addon contract v1, including `roomColor`, `roomName`, `roomArt`, `quickAction` and `today()`) are written and Cata has accepted them. (ADR-0015, ADR-0016 and
    ADR-0022 are already accepted.)
- [x] T1: Gradle project skeleton (#11) – covers AC-34, AC-35
  - Blocked by: none
  - Modules: `build-logic`, `gradle/libs.versions.toml`, `androidApp`, `composeApp`, `iosApp`
  - Done when: the app builds on Android and in `ios.yml` and shows an empty screen; `./gradlew check`,
    `check-offline.sh` and `check-input-safety.sh` pass in CI; manifest has `allowBackup="false"` and data extraction rules
    (AC-35); versions and module split follow ADR-0022; every multiplatform module has a `jvm()` target used only for tests, and one sample
    Compose UI test and one Room test pass in `jvmTest`; a deliberate detekt violation in `commonMain` makes `check` fail
    (then removed); `compileTestKotlinIosSimulatorArm64` runs on Linux; `check-offline.sh --classpath` resolves the
    release configuration. Where the Room 3 or Navigation 3 snippets in the skills are wrong, this PR corrects them.
- [x] T2: Addon contract, logging and test fakes (#12) – covers no AC directly (foundation)
  - Blocked by: T0, T1
  - Modules: `core/addon-api`, `core/logging`, `core/testing` (`FakeAddon`, `AddonContractTests`), `composeApp` (Koin start)
  - Done when: the contract from ADR-0020 compiles with KDoc on every public declaration; `FakeAddon` can set every member, including
    `quickAction` and each `today()` result, and passes `AddonContractTests`, which cover `today()` (it creates no file);
    Koin starts with `allowOverride(false)`. The log's file writer comes in T3, under the protected directory.
- [x] T3: Storage core (#13) – covers AC-23 (AC-36 is iOS only and waits)
  - Blocked by: T2
  - Modules: `core/storage`, `core/logging` (file writer), `androidApp` (crash note in the log, ADR-0013), `core/testing`, `build-logic` (coverage floor), `composeApp` (prepares the protected directory at start)
  - Done when: `DeletedRecordEntity` and its DAO exist (ADR-0023); `AddedAddonsRepository` keeps order across restarts and tells a corrupt list from an
    unavailable one; `runFlowTest` in `core/testing` starts, stops and restarts real Koin modules and storage on a temporary directory (`testing-kmp` → Flow tests),
    with a test that data written before a restart is read after it; `koverVerify` fails under 60% of lines in `core/*` and `domain` packages; `ProtectedFiles` and `AddonDatabaseHolder`
    (lazy open, `exists()`, `read`/`write`/`observe`, `closeAndDelete()`, reopen, two holders side by side) tested on JVM.
- [x] T4: Shell navigation and Home (#14) – covers AC-1 to AC-10, AC-44, AC-48, AC-50 to AC-52
  - Blocked by: T2, T3, and `docs/design/direction.md` (agreed with Cata)
  - Modules: `composeApp`, `core/ui`, `androidApp` (app-switcher hiding)
  - Done when: UI tests for AC-1 to AC-10, AC-44, AC-51 and AC-52 pass with `FakeAddon`, with labels and 48 dp targets (the Today, Add and
    menu buttons are in place and get their content in T12 and T13); a test shows that the room and
    the screens of a `FakeAddon` with a given `roomColor` get that colour's `primary` and `primaryContainer` (AC-50; the shell applies it, so
    real addons need no test of their own); `StartFlowTest` (plan, Test strategy) and Koin `verify()` pass;
    app-switcher hiding checked by hand on an Android 13+ phone (below).
  - [ ] By hand (Cata), Android 13 or later: open the app, then open the list of recent apps. The app's card shows no content.
- [x] T5: Addons catalog, add and remove (#15) – covers AC-11 to AC-19, AC-21, AC-22, AC-24, AC-45
  - Blocked by: T4
  - Modules: `composeApp`
  - Done when: tests for every AC listed, including delete failure and retry; unknown ids skipped; `AddAddonFlowTest` and the refused
    `RemoveAddonFlowTest` pass.
- [x] T6: Addon template (#16) – covers AC-20 (runs the contract suite on a real database)
  - Blocked by: T5
  - Modules: `addons/_template`, `composeApp` (tests only)
  - Done when: the template compiles, has one screen that saves and lists a record, passes `AddonContractTests` on Room and its own
    flow test (save, restart, still listed); `RemoveAddonFlowTest` passes with it in `composeApp`; it is not in `registeredAddons`, and
    `/new-addon` can copy it.
- [x] T7: Export cipher (#17) – covers AC-42, AC-43
  - Blocked by: T2
  - Modules: `core/security`, `core/testing` (`FakeExportCipher`)
  - Done when: the file format in the plan is implemented; fixed test vector, round trip, wrong passphrase, tampered header and truncated file tests pass on JVM.
- [x] T8: User file saver (#18) – covers no AC directly (used by T10)
  - Blocked by: T3
  - Modules: `core/storage` (`UserFileSaver` + Android implementation), `androidApp` (activity result wiring), `core/testing`
  - Done when: the Android implementation compiles and the fake covers picked, cancelled and failed. No screen opens the
    dialog yet: T10 checks it by hand on an Android phone.
- [x] T9: Settings, export list and passphrase dialog (#19) – covers AC-25 to AC-27, AC-38 to AC-41
  - Blocked by: T5
  - Modules: `composeApp`
  - Done when: tests for every AC listed, including removed-with-keep addons and an `Unknown` one in the list;
    back from Export data shows Settings (AC-5, AC-6).
- [x] T10: Write, save and clean up the export (#20) – covers AC-28 to AC-33, AC-46, AC-47, AC-49
  - Blocked by: T6, T7, T8, T9
  - Modules: `composeApp`, `core/storage`
  - Done when: tests for save, cancel, `export()` failure, write failure, copy failure, a save dialog that returns after
    a process restart, too large, snackbar texts and cleanup at start; `ExportFlowTest` passes with the real cipher and the
    template addon; `lostSaves` is collected from the start of the app, not only on the export screen; checked by hand on a phone (below).
  - [ ] By hand (Cata), Android 10 or later. The app has nothing to export until its first addon, so with the first build of
    spec 001 that saves an entry:
    1. Settings, Export data, tap the addon, type a made-up passphrase, Export, save it as `a.export` in Downloads. "Export saved." appears.
       "Preparing export…" shows for less than about 3 seconds (ADR-0019).
    2. Add many entries and export again under another name, `b.export`, which is now the larger file. Delete the entries, add one, export
       and pick `b.export` as the place to replace. In the Files app `b.export` is as small as `a.export`: no end of the longer file is left.
    3. Start an export, and in the save dialog press back. No file is made and the app shows no message.
    4. Tap Export and press Home at once. Come back to the app: the save dialog opens then, or was already open.
    5. If you use a cloud drive app: save an export there too. The file in the drive isn't empty.
- [x] T12: Today and quick add (#42) – covers AC-53 to AC-56, AC-62 to AC-65, AC-6 (back closes quick add)
  - Blocked by: T5
  - Modules: `composeApp`, `core/ui`
  - Done when: tests with `FakeAddon` for every AC listed, including unknown status, a change of date and no quick action.
- [x] T13: Menu, rearranging, privacy and about (#43) – covers AC-57 to AC-61, AC-65 (menu), AC-6 (back closes the menu and rearranging)
  - Blocked by: T5, T9
  - Modules: `composeApp`, `core/storage` (`AddedAddonsRepository.move`)
  - Done when: tests for every AC listed, including a failed save while rearranging, an unregistered id in the stored list, and one, two and five rooms; `RearrangeFlowTest` passes.
- [x] T11: Accessibility check and shell smoke flow (#21) – covers AC-37
  - Blocked by: T6, T10, T12, T13
  - Modules: `composeApp`, `core/ui`, `maestro/shell/`
  - Done when: UI tests assert labels and 48 dp targets on every screen of this spec; a Maestro flow that
    opens the four tabs and the menu runs on the Android emulator (add and remove: 001 T2).
- [x] T14: Match the house to the mockup – covers AC-66, AC-67, and the look of AC-7, AC-9 and AC-51
  - Blocked by: T11
  - Modules: `composeApp`, `core/ui`, `core/addon-api` (`roomArt` keeps its own colours), `addons/_template`, `docs/design`
  - Done when: Home with five rooms, light and dark, was compared with `docs/design/home.png` side by side; tests for AC-66 and AC-67,
    the room widths, the furniture's colours and the free room's floor; readable with the text at twice its size.
