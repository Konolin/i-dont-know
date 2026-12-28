---
paths:
  - "iosApp/**"
  - "**/src/iosMain/**"
---
# Rules for iOS code

- iOS is skipped until release 1 is fully developed (DEC-0014). Don't write iOS code for a task; add what you skip to
  `docs/specs/ios-later.md`. The rules below are for the smallest `actual` that keeps an `expect` compiling, and for later.
- There is no local Mac. You can type-check this code with `./gradlew :<module>:compileTestKotlinIosSimulatorArm64`;
  linking, tests and the app itself run only in `ios.yml` on GitHub's macOS runners. Keep iOS code small and simple so CI failures are easy to read.
- `iosApp` stays a thin wrapper: `MainViewController` hosting Compose. No business logic in Swift.
- No SKIE, no Swift export (see ADRs). Objective-C export defaults are enough.
- Every stored file lives under one app directory that is created with `NSFileProtectionComplete` and excluded
  from iCloud backup. New files inherit the protection, so nothing depends on marking each file. While the phone
  is locked, reads and writes there fail: treat that as a storage error, never as empty data.
- No networking APIs (`URLSession`, etc.). Core Location only "When In Use" with `requestLocation()` (ADR-0018); no "Always", no region monitoring.
- Remember iOS limits: one-shot permission prompts, background execution limits, photo library vs camera permissions.
