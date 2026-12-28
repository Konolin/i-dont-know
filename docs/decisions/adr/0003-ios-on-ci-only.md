# 0003 – iOS is built and tested only on GitHub macOS runners

- Status: Accepted, amended 2026-12-28
- Date: 2026-12-06
- Deciders: Cata

## Context and problem

There is no Mac. Xcode, the simulator and signing need macOS.

## Options considered

1. **GitHub macOS runners** – free on a public repo; no manual iOS debugging.
2. **Buy or rent a Mac now** – costs money, not needed until release.

## Decision

iOS is built and tested only by `ios.yml` on `macos-latest`. It runs on every PR that touches shared or iOS code and is a required check.

## Consequences

- Good: zero cost; iOS breakage caught on every relevant PR.
- Bad: slow feedback for iOS-specific bugs; no manual simulator testing.
- Maestro flows run on an iOS simulator in `ios.yml`, with screenshots uploaded as artifacts, so the iOS UI can be seen without a Mac.
- Follow-up: a manual pass on a Mac before release; revisit before the first App Store release (needs a Mac or a rented cloud Mac, and the $99/yr Apple Developer Program).

## Privacy impact

None.

## Amendment, 2026-12-28: paused on pull requests

Decided by Cata: PRs waited too long for a free GitHub Mac, and iOS isn't important at this stage (Android is released
first, DEC-0012). How it is done was decided by Claude.

- The `ios` job skips itself on pull requests. GitHub counts a skipped job as passed, so `ios` stays in the ruleset's
  required checks and nothing in the repository settings changes.
- It still runs on every push to `main`, and by hand on any branch (Actions → ios → Run workflow).
- Accepted trade-off: an iOS build or test failure shows up after the merge, not before. `/verify` still
  type-checks `iosMain` changes before the PR (`compileTestKotlinIosSimulatorArm64`, no Mac needed).
- Resume by deleting the `event_name` line from the job's `if` in `ios.yml`, at the latest when the iOS release is
  planned.

## Amendment, 2026-12-28 (later that day): skipped until release 1

Decided by Cata: iOS is skipped until release 1 is fully developed. DEC-0014 replaces the pause above: `ios.yml` runs only
when started by hand, and an iOS failure needs no fix until then.
