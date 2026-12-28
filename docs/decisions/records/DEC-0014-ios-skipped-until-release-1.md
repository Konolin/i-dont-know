# DEC-0014 – iOS is skipped until release 1 is fully developed

- Type: release
- Status: Accepted
- Date: 2026-12-28
- Decided by: Cata; how it is done by Claude
- Model-sensitive: no
- Revisit when: Cata says release 1 is fully developed

## Context

Android is released first (DEC-0012) and iOS PR builds were already paused, because free GitHub Macs were slow to start
(ADR-0003). iOS still ran after each merge, and several tasks could only be finished with an iOS build or test. Cata:
"ios is skipped until release 1 is fully developed". Release 1 is the first Android release (v1 in
[vision.md](../../product/vision.md)); Cata decides when it is fully developed.

## Options considered

1. **Pause iOS on PRs only** (until now) – iOS mistakes show up after the merge; tasks still wait for iOS checks.
2. **Skip iOS work, keep the project able to return to it** – no waiting; the iOS work comes later, in one go.
3. **Drop iOS and Kotlin Multiplatform** – least work now; bringing iOS back would mean a rewrite. Not what Cata asked.

## Decision and justification

Option 2. Until release 1 is fully developed:

- No task or PR needs iOS code, an iOS build, an iOS test or a check on an iPhone. iOS parts of ACs, plans and tasks wait;
  they are collected in [ios-later.md](../../specs/ios-later.md), and a task that skips a new one adds it there.
- iOS stays possible: the iOS targets stay in the build, shared code stays in `commonMain`, platform code sits behind
  interfaces, and a new library must still support iOS. An `expect` still gets the smallest iOS `actual` that compiles.
- `ios.yml` runs only when started by hand. The `ios` check stays required and shows as skipped on PRs, which GitHub
  counts as passed, so the repository settings don't change.

## Consequences

- Good: tasks finish without a Mac queue; less code to write and review before the first release.
- Bad / accepted trade-offs: iOS mistakes in shared code pile up unseen and are fixed together later; the iOS app may not
  start in the meantime.
- Follow-ups: `ios.yml` stops running on `main` in its own PR. The steps to resume are in `ios-later.md`.
