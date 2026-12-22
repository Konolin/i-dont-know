# 0001 – Compose Multiplatform for all UI

- Status: Accepted
- Date: 2026-12-06
- Deciders: Cata

## Context and problem

Solo developer building many small form-and-list screens for Android and iOS. Options: native UI per platform (Jetpack Compose + SwiftUI) or one shared Compose Multiplatform UI.

## Options considered

1. **Compose Multiplatform** – one UI codebase, stable on iOS since CMP 1.8 (May 2025); iOS feel is close but not pixel-perfect native.
2. **Jetpack Compose + SwiftUI** – best native feel; doubles UI work per addon and needs Swift skills and a Mac.

## Decision

Compose Multiplatform with Material 3 for all screens. `iosApp` is a thin `MainViewController`. Camera preview, maps or share sheets can be native views embedded via UIKit/SwiftUI interop when needed.

## Consequences

- Good: roughly half the UI work per addon; UI tests and screenshots in common code.
- Bad: some iOS idioms need care (back gesture, keyboard, text input).
- Follow-up: no SKIE or Swift export needed while Swift calls almost nothing in Kotlin.

## Privacy impact

None.
