---
paths:
  - "iosApp/**"
  - "**/src/iosMain/**"
---
# Rules for iOS code

- There is no local Mac. You cannot build or run this code here; `ios.yml` on GitHub's macOS runners is the
  only check. Keep iOS code small and simple so CI failures are easy to read.
- `iosApp` stays a thin wrapper: `MainViewController` hosting Compose. No business logic in Swift.
- No SKIE, no Swift export (see ADRs). Objective-C export defaults are enough.
- Mark stored files with `NSFileProtectionComplete` and exclude them from iCloud backup.
- No networking APIs (`URLSession`, etc.). Core Location only "When In Use" with `requestLocation()` (ADR-0018); no "Always", no region monitoring.
- Remember iOS limits: one-shot permission prompts, background execution limits, photo library vs camera permissions.
