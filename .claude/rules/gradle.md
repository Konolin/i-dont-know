---
paths:
  - "**/*.gradle.kts"
  - "gradle/**"
  - "build-logic/**"
---
# Rules for Gradle files

- Versions live only in `gradle/libs.versions.toml`. Module scripts use `libs.*` aliases and convention plugins.
- Shared configuration (targets including the test-only `jvm()`, minSdk 29, detekt, ktlint, Kover) lives in
  `build-logic` convention plugins, not copied into modules. The iOS 17 deployment target is set in `iosApp`'s Xcode project.
- Adding a library needs an ADR. Check it publishes artifacts for Android and the iOS targets.
- Forbidden: any networking, analytics, crash-reporting or ads library (Ktor, OkHttp, Retrofit, Firebase,
  Play services location, Sentry, Crashlytics, …). `scripts/check-offline.sh` fails CI if one appears.
- Kotlin, Compose Multiplatform, AGP and detekt versions are coupled: upgrade them together on one branch. Check
  Kotlin's compatibility table before bumping Gradle or AGP; the newest release is often outside it. For Kotlin
  2.5.0 the newest supported pair is Gradle 9.8.1 with AGP 9.4.1 (ADR-0022).
- Modules apply `idontknow.kmp.library` (shared code), `idontknow.core` (the same for `core/*`, with explicit API mode and
  required KDoc), `idontknow.compose` (plus UI), `idontknow.room` (plus a database) or
  `idontknow.android.application`; each brings `idontknow.quality`.
- detekt doesn't hook into `check` on a multiplatform module: its `detekt` task finds no sources and passes.
  `idontknow.kmp.library` wires the real tasks. After a detekt or Kotlin upgrade, plant a violation in `commonMain` and
  see `check` fail.
- Maven Central often answers 429 in cloud threads. Put `https://maven-central.storage-download.googleapis.com/maven2`
  first through an init script in `~/.gradle/init.d/`; never change the repositories in the repo for it.
- A plugin a module needs goes on `build-logic`'s classpath and into a convention plugin, without a version in the module.
- A Dependabot alert on `settings.gradle.kts` can be about any resolved classpath, mostly build tools. First see whether
  the library ships: `:androidApp:dependencies --configuration releaseRuntimeClasspath`, and `:composeApp:dependencies`
  for iOS. If only a tool uses it, raise it with a `patched-*` entry in the catalog's `patchedBuildTools` bundle, never
  as a dependency. The bundle reaches the plugin classpath, Android Lint, detekt and KSP; for another tool, extend the
  filter in `idontknow.quality`.
