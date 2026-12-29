# Decision register

Every decision in the project, one row each. "Model-sensitive" marks decisions that rest on what
today's AI can or can't be trusted to do; those are the first to re-check with a newer model
([model-review.md](model-review.md)). "Claude" in *Decided by* means Claude decided at Cata's request;
Cata can override any of those in review.

Last updated: 2026-12-29.

## Architecture and stack (ADRs)

| ID | Decision | Status | Decided by | Model-sensitive | Revisit when |
| --- | --- | --- | --- | --- | --- |
| [ADR-0001](adr/0001-compose-multiplatform-ui.md) | Compose Multiplatform for all UI | Accepted | Cata | no | Compose Multiplatform iOS regresses, or a native look becomes a requirement |
| [ADR-0002](adr/0002-public-github-repository.md) | Public GitHub repository | Accepted | Cata | no | Free private CI minutes cover macOS builds, or a secret leaks |
| [ADR-0003](adr/0003-ios-on-ci-only.md) | iOS built and tested only on GitHub macOS runners; skipped until release 1 (DEC-0014) | Accepted, amended 2026-12-28 | Cata | no | Before the first App Store release (hands-on pass on a real Mac) |
| [ADR-0004](adr/0004-room-kmp-database.md) | Room 3 (KMP), bundled SQLite driver, one database per addon | Accepted, amended 2026-12-17 | Cata; Room 3 by Claude | no | Room 4, or SQLDelight becomes clearly better on KMP |
| [ADR-0005](adr/0005-koin-dependency-injection.md) | Koin for dependency injection | Accepted, amended 2026-12-28 | Cata | no | Koin stops supporting the Kotlin version we need |
| [ADR-0006](adr/0006-navigation-3.md) | Navigation 3 | Accepted, amended 2026-12-22 | Cata | no | JetBrains' multiplatform artifact lags Google's by more than a release |
| [ADR-0007](adr/0007-encryption-at-rest-and-app-lock.md) | OS encryption at rest, optional app lock (lock deferred past v1) | Accepted, amended 2026-12-22 | Cata | no | Before v2 planning |
| [ADR-0008](adr/0008-minimum-os-versions.md) | Minimum Android 10, iOS 17 | Accepted | Cata | no | Yearly, with store target-SDK rules |
| [ADR-0009](adr/0009-english-only-string-resources.md) | English only for v1, all text in string resources | Accepted | Cata | no | A second language is wanted |
| [ADR-0010](adr/0010-testing-framework.md) | kotlin.test, Turbine, coroutines-test, hand-written fakes | Accepted, amended 2026-12-28 (DEC-0013 limits fakes to phone features) | Cata | yes: fakes are cheap because the AI writes them | Fakes become a maintenance burden |
| [ADR-0011](adr/0011-fully-offline.md) | Fully offline, no data leaves the device | Accepted; location line superseded by ADR-0018 | Cata | no | Only through a new ADR (ADR-0017 sketches opt-in sharing) |
| [ADR-0012](adr/0012-no-sync-encrypted-export.md) | No sync; encrypted export/import files | Accepted | Cata | no | Opt-in sharing (ADR-0017) is planned |
| [ADR-0013](adr/0013-local-crash-log.md) | Crash log on the device only | Accepted | Cata | no | Android vitals and user-sent logs prove too little |
| [ADR-0014](adr/0014-small-libraries.md) | DataStore, Kermit, Coil 3 (local), own camera wrappers | Accepted | Cata | yes: own wrappers assume the AI writes and maintains platform code cheaply | First camera addon |
| [ADR-0015](adr/0015-addon-layers-and-boundary-checks.md) | Layers inside an addon and grep-based boundary checks | Accepted 2026-12-17 | Claude | yes: rules are checked because the model drifts from prose | Konsist tests exist (ADR-0016) |
| [ADR-0016](adr/0016-konsist-architecture-tests.md) | Konsist for architecture tests | Accepted 2026-12-17 (adopt after 000 T6) | Claude | yes: same as ADR-0015 | T1 merges; Konsist 1.0 |
| [ADR-0017](adr/0017-opt-in-sharing-later.md) | Opt-in sharing later; sync-ready data now (UUIDs, timestamps, recorded deletes) | Accepted (direction), amended 2026-12-22 | Cata | no | Any sharing feature is specified |
| [ADR-0018](adr/0018-one-shot-device-location.md) | One-shot foreground location on a tap | Accepted, amended 2026-12-22 (Play location button) | Claude | no | A map view or offline tiles are wanted |
| [ADR-0019](adr/0019-export-file-encryption.md) | Export files: PBKDF2 and AES-GCM through `dev.whyoleg.cryptography` | Accepted | Claude; accepted by Cata 2026-12-28 | no | Library stale for a year; OWASP raises its number; exports over 20 MB |
| [ADR-0020](adr/0020-addon-contract-v1.md) | Addon contract v1: `Addon` and `AddonData` | Accepted, amended 2026-12-29 (`importData`) | Claude; accepted by Cata 2026-12-28 | no | First addon with reminders or photos |
| [ADR-0022](adr/0022-project-structure-and-build-tools.md) | `androidApp` + `composeApp` + `iosApp`, a test-only `jvm()` target, baseline libraries and versions | Accepted | Claude | no | Kotlin supports newer Gradle or AGP |
| [ADR-0023](adr/0023-deleted-records-in-their-own-table.md) | Deleted records in their own table | Accepted | Claude; confirmed by Cata 2026-12-28 | no | A sharing feature is specified |
| [ADR-0024](adr/0024-constitution-wording.md) | Constitution wording: GDPR term and what is enforced | Accepted | Claude | no | A principle itself changes |
| [ADR-0025](adr/0025-bundle-outfit-font.md) | Bundle the Outfit font (OFL 1.1) | Accepted | Claude; Cata chose the look that uses it | no | A second script or language is wanted |
| [ADR-0026](adr/0026-mutation-testing-with-pit.md) | PIT for mutation testing of domain code, as a report | Accepted | Cata, from Claude's proposal | yes: AI-written tests need a check that they can fail | A mutation tool with multiplatform support appears |
| [ADR-0027](adr/0027-shared-problem-report.md) | The user can share the problem report unencrypted | Accepted | Cata, from Claude's proposal | no | A report holds something the user entered; opt-in sharing is planned |
| [ADR-0028](adr/0028-temporary-photos-not-exported.md) | Photos and clips that delete themselves may stay out of the export | Accepted | Cata, from Claude's proposal | no | An addon keeps photos for good; users ask to take proof to a new phone |
| [ADR-0029](adr/0029-reminders-alarms-and-notifications.md) | Reminders with Android's alarms and notifications, in `core/notifications` | Proposed | Claude | no | A ringing alarm is wanted |
| [ADR-0030](adr/0030-camera-and-proof-files.md) | Proof with CameraX in `core/media`, stored as private files | Proposed | Claude | no | Clips need sound or more length |
| [ADR-0031](adr/0031-background-addons-and-export-note.md) | Optional `BackgroundAddon` interface and an export note in the contract | Proposed | Claude | no | A second addon needs more |

ADR-0021 stays unused (ADR-0022 covers it). The
next free number is ADR-0032.

## Process, AI setup, tooling, release

| ID | Type | Decision | Status | Decided by | Model-sensitive | Revisit when |
| --- | --- | --- | --- | --- | --- | --- |
| [DEC-0001](records/DEC-0001-claude-writes-the-code.md) | AI setup | Claude Code writes the code; Claude Pro is the only paid item | Accepted | Cata | yes | New model generation; Pro limits change |
| [DEC-0002](records/DEC-0002-spec-first-workflow.md) | process | Spec-first with EARS ACs; lighter process until the skeleton exists | Accepted, amended 2026-12-17 | Cata; amendment by Claude | yes | After feature 001 ships |
| [DEC-0003](records/DEC-0003-enforce-in-ci.md) | AI setup | Hard rules enforced in CI; `verify` skill; hooks are fail-closed tripwires | Accepted | Claude | yes | Project threads run repo hooks |
| [DEC-0004](records/DEC-0004-review-tiers.md) | process | Review tiers: full chain only for risky areas | Accepted | Claude | yes | After 5 PRs, using `/usage` |
| [DEC-0005](records/DEC-0005-independent-ci-review.md) | process | Independent CI review when a PR is marked ready | Accepted | Cata | yes | After 10 reviewed PRs |
| [DEC-0006](records/DEC-0006-plugins.md) | AI setup | Plugins on, adopted into own files, or off | Accepted, updated 2026-12-28 | Claude; update by Cata | yes | Plugin changes; new model |
| [DEC-0007](records/DEC-0007-learnings-in-prs.md) | AI setup | `/learn` notes go in every PR body; `/retro` runs weekly over all merged PRs and prunes as well as adds | Accepted, amended 2026-12-28 | Cata; amendments by Claude | yes | After four weekly runs |
| [DEC-0008](records/DEC-0008-work-tracking.md) | process | Specs are the source of truth; one GitHub issue per task | Accepted | Cata | no | A second contributor joins |
| [DEC-0009](records/DEC-0009-decision-log.md) | process | This folder: every decision, with model review | Accepted | Cata; layout by Claude | no | ~100 rows |
| [DEC-0010](records/DEC-0010-release-and-compliance.md) | release | Store declarations, privacy policy, signing only in a protected release environment | Accepted, updated 2026-12-22 | Claude | no | Before the first submission; yearly store rule changes |
| [DEC-0011](records/DEC-0011-no-licence-for-now.md) | product | No licence for now: readable, not reusable | Superseded by DEC-0015 | Cata | no | Someone asks to reuse the code; a second contributor joins |
| [DEC-0012](records/DEC-0012-android-first.md) | release | Android is released first; iOS follows | Accepted, amended 2026-12-28 (DEC-0014) | Cata | no | Android is stable, or a Mac becomes available |
| [DEC-0013](records/DEC-0013-testing-standard.md) | process | Flow tests on the real app, fakes only for phone features, tests must be able to fail | Accepted | Cata, from Claude's proposal | yes | Feature 001 ships; flow tests become slow or flaky |
| [DEC-0014](records/DEC-0014-ios-skipped-until-release-1.md) | release | iOS is skipped until release 1 is fully developed; shared code stays portable | Accepted | Cata; how by Claude | no | Cata says release 1 is fully developed |
| [DEC-0015](records/DEC-0015-all-rights-reserved.md) | product | All rights reserved: nobody may use, copy or sell the code or app without written permission | Accepted | Cata | no | Someone asks to use the code; a second contributor joins; before the first store release |

## Product (decided in specs)

| Where | Decision | Decided by | Revisit when |
| --- | --- | --- | --- |
| [Spec 000 → Decisions](../specs/000-addon-platform/spec.md#decisions) (8, 9) | Header "iDontKnow"; no addons installed by default; removing asks whether to delete data; no app lock in v1; Home as a house, burger menu, bottom bar Home / Today / Add / Addons / Settings | Cata | v2 planning |
| [Spec 000 → Decisions](../specs/000-addon-platform/spec.md#decisions) | Export passphrase (≥15 characters, no recovery); content hidden in the app switcher; import as its own spec; no "export all"; Home in added order; kept data stays exportable | Claude | Second addon ships (export all) |
| [Spec 001 → Decisions](../specs/001-bowel-tracker/spec.md#decisions) (6) | The bowel tracker is a drawn bathroom: a duck on the toilet, pull the paper to add, a toilet roll as the rating, kinds, trophies, and ducks to unlock and choose from | Cata, from mockups | Cata wants another look |
| [Spec 001 → Decisions](../specs/001-bowel-tracker/spec.md#decisions) (8, 9) | Stats behind the mirror (calendar, company time, tier list), an optional Bristol type, own places, and settings of the addon with the pay; every entry at Work stores its pay, so a raise counts for new entries only | Cata, from mockups; details by Claude | After real use |
| [Spec 001 → Decisions](../specs/001-bowel-tracker/spec.md#decisions) | The lines, the exact kinds, trophies and ducks, and what unlocks them; trophies are worked out, not stored; time-of-day boundaries; relative dates; location only when adding; Android system location button, built last | Claude | After real use |
| [Spec 004 → Decisions](../specs/004-leaving-home/spec.md#decisions) (1, 2) | Leaving home is a drawn hall: lists from a collection, things to take, five windows that light up, a key to slide, 24 stamps, silent clips and photos that delete themselves after 7 days and stay out of the export, reminders as ordinary notifications at the exact time | Cata, from a proposal and mockups | Cata wants another look; a ringing alarm or a widget is wanted |
| [Spec 004 → Decisions](../specs/004-leaving-home/spec.md#decisions) (3) | A skipped item keeps the fifth window dark; starter lists; one open check at a time, closed after 12 hours; leaving times follow the clock, not the time zone; the same neutral notification on every screen; all limits and texts | Claude | After real use |
| [Spec 002 → Decisions](../specs/002-import-data/spec.md#decisions) | Newer `updatedAt` wins per record; a deleted entry comes back; all-or-nothing import; 20 MB limit; import adds the addon; `importData` added to the contract by this spec | Claude | First photo addon (size limit) |
| [Spec 005 → Decisions](../specs/005-report-a-problem/spec.md#decisions) | Problem reports are shared by hand and go privately to Cata; one notice after a crash; built after spec 001 and before other testers | Cata, from Claude's proposals | The app is in a store |

## Not decided yet

Found in the December 2026 review. Nobody wrote these down, and some can't be changed later.

| Question | Why it matters | Needed by |
| --- | --- | --- |
| Who holds the signing keys (the app and bundle id is `com.konolin.idontknow`, chosen by Cata 2026-12-28) | Both are permanent after the first release | first store upload |
