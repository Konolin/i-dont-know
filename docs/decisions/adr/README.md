# Architecture Decision Records

MADR-style records of architecture decisions that are expensive to reverse. Write new ones with `/adr`.
Other kinds of decision live in [../records/](../records/); all of them are listed in [../register.md](../register.md).
New libraries, Addon contract changes and platform choices need an ADR before the code.

| ADR | Title | Status |
| --- | --- | --- |
| [0001](0001-compose-multiplatform-ui.md) | Compose Multiplatform for all UI | Accepted |
| [0002](0002-public-github-repository.md) | Public GitHub repository | Accepted |
| [0003](0003-ios-on-ci-only.md) | iOS is built and tested only on GitHub macOS runners | Accepted |
| [0004](0004-room-kmp-database.md) | Room 3 (KMP) with the bundled SQLite driver | Accepted (amended 2026-12-17) |
| [0005](0005-koin-dependency-injection.md) | Koin for dependency injection | Accepted (amended 2026-12-22) |
| [0006](0006-navigation-3.md) | Navigation 3 | Accepted (amended 2026-12-22) |
| [0007](0007-encryption-at-rest-and-app-lock.md) | OS encryption at rest plus an optional app lock | Accepted (amended 2026-12-22) |
| [0008](0008-minimum-os-versions.md) | Minimum OS: Android 10 and iOS 17 | Accepted |
| [0009](0009-english-only-string-resources.md) | English only for v1, all text in string resources | Accepted |
| [0010](0010-testing-framework.md) | kotlin.test + Turbine + kotlinx-coroutines-test, hand-written fakes | Accepted (amended 2026-12-28) |
| [0011](0011-fully-offline.md) | The app is fully offline: no data leaves the device | Accepted |
| [0012](0012-no-sync-encrypted-export.md) | No sync; encrypted export/import files | Accepted |
| [0013](0013-local-crash-log.md) | Crash reporting is a local on-device log only | Accepted |
| [0014](0014-small-libraries.md) | DataStore KMP, Kermit, Coil 3 (local only), own camera wrappers | Accepted |
| [0015](0015-addon-layers-and-boundary-checks.md) | Layers inside an addon, naming, and cheap boundary checks | Accepted |
| [0016](0016-konsist-architecture-tests.md) | Konsist for architecture tests | Accepted (adopt after 000 T6) |
| [0017](0017-opt-in-sharing-later.md) | Sharing between users may come later, opt-in per addon | Accepted (direction, amended 2026-12-22) |
| [0018](0018-one-shot-device-location.md) | One-shot device location for addons that ask for it | Accepted (amended 2026-12-22) |
| [0019](0019-export-file-encryption.md) | Export file encryption: PBKDF2 and AES-GCM through `dev.whyoleg.cryptography` | Accepted |
| [0020](0020-addon-contract-v1.md) | Addon contract v1 | Accepted |
| [0022](0022-project-structure-and-build-tools.md) | Project structure, test target and build tool versions | Accepted |
| [0023](0023-deleted-records-in-their-own-table.md) | Deleted records in their own table | Accepted |
| [0024](0024-constitution-wording.md) | Constitution wording: GDPR term and what is enforced | Accepted |
| [0025](0025-bundle-outfit-font.md) | Bundle the Outfit font | Accepted |
| [0026](0026-mutation-testing-with-pit.md) | PIT for mutation testing of domain code | Accepted |
| [0027](0027-shared-problem-report.md) | The user can share the problem report unencrypted | Accepted |
| [0028](0028-temporary-photos-not-exported.md) | Photos and clips that delete themselves may stay out of the export | Accepted |
| [0029](0029-reminders-alarms-and-notifications.md) | Reminders with Android's alarms and notifications, in `core/notifications` | Proposed |
| [0030](0030-camera-and-proof-files.md) | Proof with CameraX in `core/media`, stored as private files | Proposed |
| [0031](0031-background-addons-and-export-note.md) | Addons with reminders, and a note in the export dialog | Proposed |

0021 was planned for baseline libraries, which 0022 now covers, and stays unused. The next free number is 0032.
