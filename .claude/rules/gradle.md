---
paths:
  - "**/*.gradle.kts"
  - "gradle/**"
  - "build-logic/**"
---
# Rules for Gradle files

- Versions live only in `gradle/libs.versions.toml`. Module scripts use `libs.*` aliases and convention plugins.
- Shared configuration (targets, minSdk 29, iOS 17 deployment target, detekt, ktlint, Kover) lives in
  `build-logic` convention plugins, not copied into modules.
- Adding a library needs an ADR. Check it publishes artifacts for Android and the iOS targets.
- Forbidden: any networking, analytics, crash-reporting or ads library (Ktor, OkHttp, Retrofit, Firebase,
  Play services location, Sentry, Crashlytics, …). `scripts/check-offline.sh` fails CI if one appears.
- Kotlin, Compose Multiplatform, AGP and detekt versions are coupled: upgrade them together on one branch.
