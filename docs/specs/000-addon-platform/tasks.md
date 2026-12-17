# 000 – Tasks

Spec: [spec.md](spec.md) · Plan: [plan.md](plan.md) · Feature issue: #9

- [ ] T0: ADRs before code (#10) – covers no AC (decision records)
  - Blocked by: none
  - Modules: `docs/decisions/adr`, `.claude/skills/architecture` (allowed dependencies of `core/addon-api`)
  - Done when: ADR-0019 (export encryption), ADR-0020 (addon contract v1) and ADR-0021 (kotlinx-datetime,
    Compose `ui-test`) are written and Cata has accepted them. (ADR-0015 and ADR-0016 were accepted on 2026-12-17.)
- [ ] T1: Gradle project skeleton (#11) – covers AC-34, AC-35
  - Blocked by: none
  - Modules: `build-logic`, `gradle/libs.versions.toml`, `composeApp`, `iosApp`
  - Done when: the app builds on Android and in `ios.yml` and shows an empty screen; `./gradlew check`,
    `check-offline.sh` and `check-input-safety.sh` pass in CI; manifest has `allowBackup="false"` and data extraction rules.
- [ ] T2: Addon contract, registry, logging and test fakes (#12) – covers no AC directly (foundation)
  - Blocked by: T0, T1
  - Modules: `core/addon-api`, `core/registry`, `core/logging`, `core/testing` (`FakeAddon`, `AddonContractTests`)
  - Done when: the contract from ADR-0020 compiles with KDoc on every public declaration; `FakeAddon` passes `AddonContractTests`.
- [ ] T3: Storage core (#13) – covers AC-23, AC-36
  - Blocked by: T1
  - Modules: `core/storage`, `core/testing`
  - Done when: `AddedAddonsRepository` keeps order across restarts; `ProtectedFiles` and `AddonDatabaseHolder`
    (lazy open, `closeAndDelete()`, reopen) tested on JVM, file protection and backup exclusion tested in `ios.yml`.
- [ ] T4: Shell navigation and Home (#14) – covers AC-1 to AC-10
  - Blocked by: T2, T3
  - Modules: `composeApp`, `core/ui`
  - Done when: UI tests for AC-1 to AC-10 pass with `FakeAddon`, with labels and 48 dp targets; Koin `verify()` passes.
- [ ] T5: Addons catalog, add and remove (#15) – covers AC-11 to AC-22, AC-24
  - Blocked by: T4
  - Modules: `composeApp`
  - Done when: tests for every AC listed, including delete failure and retry; unknown ids skipped.
- [ ] T6: Addon template (#16) – covers no AC directly (runs the contract suite on a real database)
  - Blocked by: T2, T3
  - Modules: `addons/_template`
  - Done when: the template compiles, passes `AddonContractTests` on Room, is not in the release registry, and
    `/new-addon` can copy it.
- [ ] T7: Export cipher (#17) – covers AC-42, AC-43
  - Blocked by: T0, T1
  - Modules: `core/security`, `core/testing` (`FakeExportCipher`)
  - Done when: round trip, wrong passphrase, tampered header and truncated file tests pass on JVM and iOS.
- [ ] T8: User file saver (#18) – covers no AC directly (used by T10)
  - Blocked by: T1
  - Modules: `core/storage` (`UserFileSaver` + Android and iOS implementations), `composeApp` (activity result wiring), `core/testing`
  - Done when: the Android save dialog works in a host test; iOS document picker opens in a Maestro step in `ios.yml`.
- [ ] T9: Settings, export list and passphrase dialog (#19) – covers AC-25 to AC-27, AC-38 to AC-41
  - Blocked by: T5
  - Modules: `composeApp`
  - Done when: tests for every AC listed, including removed-with-keep addons in the list.
- [ ] T10: Write, save and clean up the export (#20) – covers AC-28 to AC-33
  - Blocked by: T7, T8, T9
  - Modules: `composeApp`, `core/storage`
  - Done when: tests for save, cancel, write failure, copy failure, snackbar texts and cleanup at start.
- [ ] T11: Accessibility check and shell smoke flow (#21) – covers AC-37
  - Blocked by: T6, T10
  - Modules: `composeApp`, `core/ui`, `maestro/shell/`
  - Done when: UI tests assert labels and 48 dp targets on every screen of this spec; Maestro add/remove flow runs
    in `ios.yml`; `/retro 000` run and its **Claude setup changes** in the PR.
