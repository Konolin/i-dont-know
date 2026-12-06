# Constitution

The principles every spec, plan and change in this project follows. Changing this file needs an ADR
and is done by Cata only (a Claude Code hook blocks edits).

1. **Data never leaves the device.** No network access, no backend, no sync, no analytics, crash or ads
   SDKs, no OS cloud backup. The only way data moves is an encrypted export file the user moves themselves.
2. **Privacy by default.** Health, financial, location and photo data are special categories. Store the
   minimum, classify every field in the spec, never log user content, and give every addon complete
   export and delete.
3. **Secure at rest.** App-private storage, OS encryption with iOS complete file protection, and an
   optional biometric/PIN app lock that also hides content in the app switcher and notifications.
4. **Addons are isolated.** Each addon talks only to the addon contract and core services, never to
   another addon. Everything ships in the reviewed binary; no downloaded code.
5. **Spec first.** Behaviour is specified with testable EARS acceptance criteria before it is built, and
   the spec is updated when behaviour changes.
6. **Tested and gated.** Every behaviour has tests; hooks and CI enforce format, tests, coverage, the
   offline check and dependency rules. Rules that matter are enforced, not just written down.
7. **Decisions are recorded.** New libraries, contract changes and platform choices get an ADR first.
8. **Accessible and simple.** Material 3, readable at large font sizes, screen-reader labels, 48dp targets.
   Small, focused screens over clever ones.
