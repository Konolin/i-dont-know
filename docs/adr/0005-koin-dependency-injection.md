# 0005 – Koin for dependency injection

- Status: Accepted
- Date: 2026-12-06
- Deciders: Cata

## Context and problem

Each addon needs to contribute its own dependencies; platform services need Android/iOS implementations.

## Options considered

1. **Koin** – simple Kotlin DSL, widely used on KMP; wiring errors only at runtime.
2. **kotlin-inject / Metro** – compile-time safety; more setup, smaller community.
3. **Manual DI** – no library; tedious across many addons.

## Decision

Koin. One Koin module per addon, exposed through the Addon contract, plus one per core service.

## Consequences

- Good: low ceremony.
- Bad: wiring errors surface at runtime.
- Follow-up: a `commonTest` verifies the full graph (Koin `verify()`) as part of `./gradlew check`.

## Privacy impact

None.
