# 0010 – kotlin.test + Turbine + kotlinx-coroutines-test, hand-written fakes

- Status: Accepted
- Date: 2026-12-06
- Deciders: Cata

## Context and problem

Tests must run identically on JVM and iOS.

## Options considered

1. **kotlin.test + Turbine** – official, JUnit-like, no extra plugin.
2. **Kotest** – richer DSL; multiplatform engine adds build complexity.
3. **Mocking libraries (MockK, Mokkery)** – limited on Kotlin/Native.

## Decision

kotlin.test in `commonTest`, Turbine for Flows, `runTest` with injected dispatchers, hand-written fakes in `core/testing`. No mocking library.

## Consequences

- Good: same tests on every target; fakes double as documentation.
- Bad: fakes need maintaining.

## Privacy impact

Test data is always generated and obviously fake.

## Amendment (2026-12-28)

The framework stays. DEC-0013 narrows what fakes are for: only phone features and the clock. Repositories, databases and
Koin modules run for real in flow tests. ADR-0026 adds mutation testing.
