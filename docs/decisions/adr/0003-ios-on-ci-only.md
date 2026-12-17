# 0003 – iOS is built and tested only on GitHub macOS runners

- Status: Accepted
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
