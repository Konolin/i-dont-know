# i-dont-know

A private, fully offline personal toolkit for Android and iOS, built with Kotlin Multiplatform and
Compose Multiplatform as a set of small internal addons (leaving-home checklist, meals, accounting,
bowel tracker). No accounts, no sync, nothing leaves the device.

- Principles: [docs/constitution.md](docs/constitution.md)
- Decisions: [docs/decisions/](docs/decisions/register.md)
- Specs: [docs/specs/](docs/specs/)
- Working with Claude Code in this repo: [CLAUDE.md](CLAUDE.md), [docs/claude-code-setup.md](docs/claude-code-setup.md)

Licence: none for now. You may read the code here, but not reuse it (DEC-0011).

Status: the app builds and shows an empty screen. Next: [000 T0](https://github.com/Konolin/i-dont-know/issues/10), the export encryption and addon contract decisions.

Build it with JDK 21 and the Android SDK: `./gradlew :androidApp:installDebug` puts it on a connected phone,
`./gradlew check` runs the tests, detekt, ktlint and Android Lint.
