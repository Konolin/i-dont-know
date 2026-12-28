# i-dont-know

A private, fully offline personal toolkit for Android and iOS, built with Kotlin Multiplatform and
Compose Multiplatform as a set of small internal addons (leaving-home checklist, meals, accounting,
bowel tracker). No accounts, no sync, nothing leaves the device.

- Principles: [docs/constitution.md](docs/constitution.md)
- Decisions: [docs/decisions/](docs/decisions/register.md)
- Specs: [docs/specs/](docs/specs/)
- Working with Claude Code in this repo: [CLAUDE.md](CLAUDE.md), [docs/claude-code-setup.md](docs/claude-code-setup.md)

Status: the app builds and shows an empty screen. Next: [000 T2](https://github.com/Konolin/i-dont-know/issues/12), the addon contract.

Build it with JDK 21 and the Android SDK: `./gradlew :androidApp:installDebug` puts it on a connected phone,
`./gradlew check` runs every test and check.
