# 0013 – Crash reporting is a local on-device log only

- Status: Accepted
- Date: 2026-12-06
- Deciders: Cata

## Context and problem

Crashes need diagnosing without sending anything.

## Options considered

1. **Local log** – the user can view and export it manually.
2. **Crash SDK (Crashlytics, Sentry)** – contradicts ADR-0011.

## Decision

Crashes and errors are written to an on-device log the user can view and export manually. No crash SDK.

## Consequences

- Good: nothing sent.
- Bad: crashes are only known when the user shares the log.
- Note: the OS may share crash diagnostics with Google/Apple if the user opted in at the system level; the app sends nothing.

## Privacy impact

Logs never contain addon data, only error types, ids and states.
