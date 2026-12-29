# 0022 – Project structure, test target and build tool versions

- Status: Accepted
- Date: 2026-12-22, amended 2026-12-28 after the first real build (000 T1)
- Decided by: Claude, at Cata's request
- Model-sensitive: no
- Revisit when: Kotlin's compatibility table supports a newer Gradle or AGP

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

Versions, confirmed by 000 T1 on 28 Dec 2026 except where a row says otherwise. "In the app" means the skeleton uses it. "Compiled" means it was compiled
together with the rest for Android, iOS and the JVM in a temporary module, and is added to `gradle/libs.versions.toml` by
the task that first needs it.

| What | Version | Evidence |
| --- | --- | --- |
| Kotlin and its Compose and serialization plugins | 2.5.0 | in the app; the serialization plugin compiled |
| Gradle | 9.8.1 | in the app (newest that Kotlin 2.5.0 supports) |
| Android Gradle Plugin | 9.4.1 | in the app (newest that Kotlin 2.5.0 supports) |
| KSP | 2.3.16 | in the app, with Room's compiler |
| Android `compileSdk` / `targetSdk` | 37.1 / 37 | in the app; Compose 1.13.0 refuses to build against less than 37.1 |
| `androidx.activity:activity-compose` | 1.13.1 | in the app; hosts Compose in `MainActivity` |
| Compose Multiplatform, material3, ui-test | 1.13.0 | in the app |
| Navigation 3 (`navigation3-runtime`, JetBrains `navigation3-ui`), with the `navigationevent` 1.1.1 it brings | 1.2.0 | in the app; `navigationevent` is used directly in `core/testing`, to press back |
| Lifecycle (JetBrains: `viewmodel-compose`, `runtime-compose`, `viewmodel-navigation3`) | 2.11.0 | in the app |
| Room 3 / bundled SQLite | 3.0.3 / 2.7.1 | in the app (`core/storage`); migration helper compiled |
| DataStore, with the Okio 3.17.0 it brings | 1.3.0 | in the app. Okio is used directly for files in common code |
| kotlinx-serialization / coroutines / datetime | 1.13.0 / 1.11.0 / 0.9.1 | serialization and coroutines in the app; coroutines-test and datetime in its tests |
| Koin (`koin-core`, `koin-compose-viewmodel`; `koin-test` in tests) | 4.2.2 | in the app |
| Kermit | 2.2.1 | in the app |
| Turbine | 1.2.1 | in the app's tests |
| detekt (`dev.detekt`) | 2.0.0-alpha.8 | in the app; an alpha, because the stable 1.23 predates Kotlin 2.5 |
| ktlint / its Gradle plugin | 1.8.0 / 15.0.1 | in the app |
| Kover | 0.9.11 | in the app |

## Consequences

- Good: matches the current default structure, so the wizard's output needs little change; the same tests run on Linux in
  seconds; `compileTestKotlinIosSimulatorArm64` type-checks iOS code without a Mac.
- Bad / accepted trade-offs: one more module; platform interfaces need a JVM fake.
- Licences, read from each package's metadata on 28 Dec 2026: Apache-2.0 for all of them, except ktlint (MIT, build tool only).
  None is a networking library, and `check-offline.sh --classpath` scans what the release app resolves.
- Follow-ups: if `ios.yml` fails on the Xcode version, try the `xcode-27` runner first.
- The root `build.gradle.kts` loads `build-logic` once for every module. Without that, two modules with different plugins
  each get their own copy of the Kotlin plugin and the iOS build fails.

## Privacy impact

None. The JVM target is never shipped.
