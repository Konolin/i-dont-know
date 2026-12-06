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
