# i-dont-know

A private, fully offline personal toolkit for Android and iOS, built with Kotlin Multiplatform and
Compose Multiplatform as a set of small internal addons (leaving-home checklist, meals, accounting,
bowel tracker). No accounts, no sync, nothing leaves the device.

- Principles: [docs/constitution.md](docs/constitution.md)
- Decisions: [docs/decisions/](docs/decisions/register.md)
- Specs: [docs/specs/](docs/specs/)
- Working with Claude Code in this repo: [CLAUDE.md](CLAUDE.md), [docs/claude-code-setup.md](docs/claude-code-setup.md)

Status: the shell around the addons is built; the first addon, the [bowel tracker](docs/specs/001-bowel-tracker/spec.md), is being built.

Build it with JDK 21 and the Android SDK: `./gradlew :androidApp:installDebug` puts it on a connected phone,
`./gradlew check` runs the tests, detekt, ktlint and Android Lint.

## Licence

Copyright © 2026 Mandru Catalin. All rights reserved. This is not open source: you may read the code here, but not use,
copy, change, distribute or sell it or the app without written permission. Third-party libraries and the font keep their
own licences. The full text is in [LICENSE](LICENSE), the reasons in
[DEC-0015](docs/decisions/records/DEC-0015-all-rights-reserved.md).
