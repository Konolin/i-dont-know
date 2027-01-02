# iOS work that waits for release 1

iOS is skipped until Cata says release 1 is fully developed ([DEC-0014](../decisions/records/DEC-0014-ios-skipped-until-release-1.md)).
Everything skipped is listed here, so nothing is lost. A task that leaves out iOS work that isn't listed yet adds a line. The plans
keep their iOS design; it is still the starting point.

## Resume

1. In `ios.yml`, restore the `push` trigger on `main` and delete the `event_name` line from the `ios` job's `if` (ADR-0003). Its TODO
   about the project and scheme names is answered: `iosApp.xcodeproj` and the shared scheme `iosApp` exist.
2. Run the job, and fix what broke in shared code.
3. Plan the list below as tasks of their own, then update CLAUDE.md, DEC-0014 and this file.

## Skipped

| From | iOS work |
| --- | --- |
| 000 T2, T4 | `MainViewController` calls `startShell()`, as `ShellApplication` does on Android. It takes the shell as a parameter now, so `ContentView.swift` doesn't compile until then. Since 000 T13 it also takes the app's version, from `CFBundleShortVersionString` |
| 000 T3 | AC-36: `ProtectedFiles` with complete file protection and backup exclusion on the root directory. Test on a simulator: after two DataStore writes and a Room write, every file under the root reports complete protection and the root is excluded from backup (read through `NSURL` resource values) |
| 000 T4 | AC-48: hide the content in the app switcher, checked by hand before the first iOS release |
| 000 T7 | `ExportCipher` with the CryptoKit and CommonCrypto providers (`cryptography-provider-apple` and `-cryptokit` in `libs.versions.toml` and `iosMain` of `core/security`); move `ExportCipherTest`'s fixed file to `commonTest`; the fixed test vector and the other cipher tests pass on iOS (ADR-0019) |
| 000 T8 | `UserFileSaver` with the document picker, bound in `storageModule` instead of `DialogFileSaver` |
| 000 T11 | The shell Maestro flow on a simulator |
| 001 T1 | `core/location` with Core Location, and the normal `LocationButton` |
| 001 T2 | The Maestro flow that adds and removes the addon |
| 001 T3 | Date and time pickers and the roll in a Maestro screenshot; whether VoiceOver can change the rating (plan, Risks), and whether pulling the roll works inside a scrolling form |
| 001 T11 | Whether the popover with the types keeps VoiceOver inside it |
| 001 T6 | The iOS parts of AC-27 and AC-33, the `Info.plist` usage text, and the Maestro flow with a simulated location |
| 001 T7 | The add-entry Maestro flow, and one that opens the export save dialog |
| 004 T10 | `core/notifications` with `UNUserNotificationCenter` instead of `noNotificationsModule()`: alarms as scheduled notifications, the permission prompt and the taps |
| 002 | The document picker in import mode (AC-2) |
| #34 | `PrivacyInfo.xcprivacy`, `performAccessibilityAudit()`, `release-ios.yml` |
| #8 | Apple Developer account, privacy label, signing key |
