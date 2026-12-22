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
- Follow-up: a test in `composeApp`'s `jvmTest` verifies the full graph (Koin `verify()`) as part of `./gradlew check`.

## Privacy impact

None.

## Amendment 2026-12-22 (Claude, at Cata's request)

- `verify()` exists only on the JVM, so the graph test moved from `commonTest` to `jvmTest` (tried: in `commonTest` it
  doesn't compile for iOS).
- Koin ignores type arguments: two `Holder<A>` and `Holder<B>` singletons silently replace each other. Bindings that
  several addons repeat are `named("<addon id>")`, and Koin starts with `allowOverride(false)`.
- Koin's compiler plugin now reports missing bindings at build time. Its table stops at Kotlin 2.4.20, so 000 T1 tries it
  on 2.5; if it works, it replaces the `verify()` test. A new plugin still needs a line in ADR-0021.
