# 0008 – Minimum OS: Android 10 and iOS 17

- Status: Accepted
- Date: 2026-12-06
- Deciders: Cata

## Context and problem

Fewer OS versions mean fewer code paths and tests.

## Options considered

1. **Android 10 (API 29) / iOS 17** – scoped storage, modern location/background permissions, current SwiftUI interop.
2. **Lower minimums** – more users; more compatibility code.

## Decision

minSdk 29 and iOS deployment target 17, set in the convention plugin and the Xcode project.

## Consequences

- Good: simpler permission and storage code.
- Bad: excludes very old devices.

## Privacy impact

Modern permission models give users finer control over location and photos.
