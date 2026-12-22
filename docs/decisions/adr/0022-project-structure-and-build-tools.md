# 0022 – Project structure, test target and build tool versions

- Status: Accepted
- Date: 2026-12-22
- Decided by: Claude, at Cata's request
- Model-sensitive: no
- Revisit when: Kotlin's compatibility table supports a newer Gradle or AGP, or the first real build (000 T1) disproves a row

## Context and problem

The plan had one `composeApp` module holding both the Android app and the shared code. From Android Gradle Plugin 9 that no
longer works: the multiplatform plugin is incompatible with `com.android.application` in the same module
([Kotlin docs](https://kotlinlang.org/docs/multiplatform/multiplatform-project-agp-9-migration.html)). Tests were planned in
`jvmTest`, but nothing said modules have a JVM target. "Use the latest versions" would also pick a Gradle and an AGP that
Kotlin 2.5.0 doesn't support ([table](https://kotlinlang.org/docs/multiplatform/multiplatform-compatibility-guide.html)).

## Options considered

1. **Stay on AGP 8** – keeps one module. Cons: a migration soon, on a line that is going away.
2. **AGP 9 with a separate `androidApp` module** – the structure JetBrains' wizard creates now. Cons: one more module.
3. For tests: **Android host tests** need Robolectric for Compose UI; a **`jvm()` target** in every module needs a JVM
   implementation or fake for each platform interface, but runs fast on Linux and covers Room, migrations and UI.

## Decision

Option 2, with a `jvm()` target.

| Module | Holds |
| --- | --- |
| `androidApp` | `MainActivity`, manifest, application id, activity-result wiring |
| `iosApp` | thin Swift wrapper |
| `composeApp` | the shell as a KMP library (`com.android.kotlin.multiplatform.library`), with `registeredAddons` |
| `composeApp`, `core/*`, `addons/*` | KMP libraries: `android`, `iosArm64`, `iosSimulatorArm64`, and `jvm` for tests only, never shipped |

`core/registry` is gone: the list of addons imports every addon, which `core` may never do, so it lives in `composeApp`.

This record also accepts the libraries and tools in the table below that no other ADR names, because the conventions, tests
or annotation processing already depend on them: KSP, kotlinx-serialization, coroutines and datetime, lifecycle, Compose
`ui-test`, detekt, ktlint and Kover. Anything beyond the table needs its own ADR.

Starting versions for 000 T1. "Built" means compiled and tested in a throwaway project on 22 Dec 2026 (JVM and iOS targets,
on Linux). "Docs" means read from release notes or package metadata only, because Google's Maven repository was blocked.

| What | Version | Evidence |
| --- | --- | --- |
| Kotlin and its Compose and serialization plugins | 2.5.0 | built |
| Gradle | 9.8.1 | built (newest that Kotlin 2.5.0 supports) |
| Android Gradle Plugin | 9.4.1 | docs (newest that Kotlin 2.5.0 supports) |
| KSP | 2.3.16 | built, not with Room's processor |
| Compose Multiplatform, material3, ui-test | 1.13.0 | docs |
| Navigation 3 (JetBrains `navigation3-ui`) | 1.2.0 | docs |
| Lifecycle (JetBrains) | 2.11.0 | docs |
| Room 3 / bundled SQLite | 3.0.3 / 2.7.1 | docs |
| DataStore | 1.3.0 | docs |
| kotlinx-serialization / coroutines / datetime | 1.13.0 / 1.11.0 / 0.9.1 | built |
| Koin | 4.2.2 | built |
| Kermit | 2.2.1 | compiled only |
| Turbine | 1.2.1 | built |
| detekt (`dev.detekt`) | 2.0.0-alpha.8 | built; an alpha, because the stable 1.23 predates Kotlin 2.5 |
| ktlint / its Gradle plugin | 1.8.0 / 15.0.1 | plugin built |
| Kover | 0.9.11 | applied; report not checked |

## Consequences

- Good: matches the current default structure, so the wizard's output needs little change; the same tests run on Linux in
  seconds; `compileTestKotlinIosSimulatorArm64` type-checks iOS code without a Mac.
- Bad / accepted trade-offs: one more module; platform interfaces need a JVM fake.
- Follow-ups: 000 T1 confirms every "docs" row and corrects this table. If `ios.yml` fails on the Xcode version, try the
  `xcode-27` runner first. T1 also confirms each new library's licence and
  that it makes no network calls.

## Privacy impact

None. The JVM target is never shipped.
