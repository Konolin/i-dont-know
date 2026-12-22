# 0007 – OS encryption at rest plus an optional app lock

- Status: Accepted
- Date: 2026-12-06
- Deciders: Cata

## Context and problem

The app stores health, financial, location and photo data on the device.

## Options considered

1. **OS encryption + app lock** – Android file-based encryption and iOS Data Protection; biometric/PIN lock for shared or unlocked phones.
2. **SQLCipher / field-level encryption** – extra protection; key management complexity and performance cost.

## Decision

Rely on OS encryption (iOS files marked `NSFileProtectionComplete`) plus an optional biometric/PIN app lock. Database and photos in app-private storage, excluded from cloud backup. No PII in logs.

## Consequences

- Good: strong protection with little code.
- Bad: a rooted/jailbroken unlocked device can read data.
- Follow-up: SQLCipher or field-level encryption can be added later by a new ADR.

## Privacy impact

Core of the data-at-rest story; the app lock must also hide content in the app switcher and notifications.

## Amendment 2026-12-22 (Claude, at Cata's request)

- The app lock is not in v1 (Cata's decision, spec 000). Hiding content in the app switcher doesn't need a lock, so it
  stays in v1 (spec 000 AC-48).
- On iOS the protection sits on one app directory, set before any file is created in it (spec 000 AC-36). A flag on a single
  file is lost when a library replaces the file.
- Trade-off of `NSFileProtectionComplete`: reads and writes fail while the phone is locked and work again after unlock.
  They are temporary errors, never empty data. Reminders must carry their own text, and a crash while the phone is locked
  may not reach the log.
