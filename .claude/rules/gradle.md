---
paths:
  - "**/*.gradle.kts"
  - "gradle/**"
  - "build-logic/**"
---
# Rules for Gradle files

- Versions live only in `gradle/libs.versions.toml`. Module scripts use `libs.*` aliases and convention plugins.
- Shared configuration (targets including the test-only `jvm()`, minSdk 29, iOS 17 deployment target, detekt, ktlint, Kover) lives in
  `build-logic` convention plugins, not copied into modules.
- Adding a library needs an ADR. Check it publishes artifacts for Android and the iOS targets.
- Forbidden: any networking, analytics, crash-reporting or ads library (Ktor, OkHttp, Retrofit, Firebase,
  Play services location, Sentry, Crashlytics, …). `scripts/check-offline.sh` fails CI if one appears.
- Kotlin, Compose Multiplatform, AGP and detekt versions are coupled: upgrade them together on one branch. Check
  Kotlin's compatibility table before bumping Gradle or AGP; the newest release is often outside it. For Kotlin
  2.5.0 the newest supported pair is Gradle 9.8.1 with AGP 9.4.1 (ADR-0022).
- detekt doesn't hook into `check` on a multiplatform module: its `detekt` task finds no sources and passes. The
  convention plugin has to wire the real tasks (tested with 2.0.0-alpha.8):
  ```kotlin
  tasks.named("check") {
      dependsOn(tasks.withType<dev.detekt.gradle.Detekt>()
          .matching { it.name.endsWith("SourceSet") || it.name.endsWith("Jvm") })
  }
  ```
