# 0006 – Navigation 3

- Status: Accepted
- Date: 2026-12-06
- Deciders: Cata

## Context and problem

Addons must contribute their own screens without knowing about each other.

## Options considered

1. **Navigation 3** – stable for Compose Multiplatform; app owns the back stack as a list of keys.
2. **Navigation 2 (KMP)** – graph-based, harder to compose from independent modules.
3. **Voyager/Decompose** – third-party.

## Decision

Navigation 3. Each addon defines `@Serializable` route keys and entry providers, contributed through the Addon contract.

## Consequences

- Good: addons stay decoupled; back stack is plain state and easy to test.
- Bad: newer API, fewer examples.

## Privacy impact

Route keys must not carry personal data (they may be saved in state).
