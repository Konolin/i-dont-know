# DEC-0012 – Android is released first

- Type: release
- Status: Accepted
- Date: 2026-12-28
- Decided by: Cata
- Model-sensitive: no
- Revisit when: the Android release is stable, or a Mac becomes available

## Context

iOS needs a hands-on test on a real Mac (ADR-0003) and an Apple account at 99 USD a year. Cata has no Mac and wants to
keep costs down.

## Options considered

1. **Android first** – release without a Mac or Apple's fee. Con: iPhone users wait.
2. **Both together** – one launch. Con: the Android release waits for the Mac and the Apple account.

## Decision and justification

Option 1. iOS stays in scope: `ios.yml` keeps building and testing it on every PR that touches shared code
(since 2026-12-28 only after the merge, on `main`: ADR-0003, amendment).

## Amendment, 2026-12-28

Cata: iOS is skipped until release 1 is fully developed, so `ios.yml` no longer builds it along the way (DEC-0014).
It stays in scope for after that.

## Consequences

- Good: a cheaper and earlier first release.
- Bad / accepted trade-offs: iOS problems that only show on a real phone are found later.
- Follow-ups: the Apple items on issue #8 wait until the iOS release is planned.
