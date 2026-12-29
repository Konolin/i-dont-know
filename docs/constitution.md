# Constitution

The principles every spec, plan and change in this project follows. Changing this file needs an ADR
and is done by Cata only (on the PC a Claude Code hook blocks edits).

1. **Data never leaves the device.** No network access, no backend, no sync, no analytics, crash or ads
   SDKs, no OS cloud backup. Data moves only by the user's own hand: as an encrypted
   export file, or as a problem report without user content that they have read and choose to share.
2. **Privacy by default.** Health, financial, location and photo data are all treated with the care
   GDPR asks for special categories. Store the minimum, classify every field in the spec, never log user
   content, and give every addon complete export and delete. Photos and clips that delete themselves may be left out
   of the export if the app says so.
3. **Secure at rest.** App-private storage, OS encryption with iOS complete file protection, and an
   optional biometric/PIN app lock that also hides content in the app switcher and notifications.
4. **Addons are isolated.** Each addon talks only to the addon contract and core services, never to
   another addon. Everything ships in the reviewed binary; no downloaded code.
5. **Spec first.** Behaviour is specified with testable EARS acceptance criteria before it is built, and
   the spec is updated when behaviour changes.
6. **Tested and gated.** Every behaviour has tests. CI enforces the offline, architecture, input-safety and
   Room schema checks, and from the first Gradle build also tests, format, lint and coverage. Hooks only give
   earlier feedback on the PC. A rule that matters gets a CI check; one that has none yet is a promise, not a gate.
7. **Decisions are recorded.** New libraries, contract changes and platform choices get an ADR first.
8. **Accessible and simple.** Material 3, readable at large font sizes, screen-reader labels, 48dp targets.
   Small, focused screens over clever ones.
