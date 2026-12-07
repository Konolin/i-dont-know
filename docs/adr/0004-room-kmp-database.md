# 0004 – Room KMP with the bundled SQLite driver

- Status: Accepted
- Date: 2026-12-06
- Deciders: Cata

## Context and problem

Addons store structured data locally on Android and iOS.

## Options considered

1. **Room KMP** – official Google KMP support, DAO/entity style close to JPA, migration tooling.
2. **SQLDelight** – SQL-first, mature on KMP; less familiar style.

## Decision

Room KMP with the bundled SQLite driver. **One Room database per addon**: each addon module has its own `@Database` class and database file. `core/storage` provides only the shared builder (driver, app-private path, iOS file protection, backup exclusion) and never depends on addon entities. UUID keys, created/updated timestamps and soft delete on every row (ADR-0017).

## Consequences

- Good: familiar for a JPA developer; schema export and migration tests.
- Good: addons version and migrate independently; per-addon export/delete is a file operation.
- Bad: no cross-addon queries or transactions (addons must not share data anyway).
- Follow-up: migration tests in CI for every version bump. Schema JSON is committed and frozen once on `main`; destructive migration is never used (rules in `kmp-conventions`).

## Privacy impact

Each addon's data lives in its own database file plus app-private files; deleting an addon's data removes them.
