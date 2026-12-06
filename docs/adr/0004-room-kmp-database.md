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

Room KMP with the bundled SQLite driver. One database per app in `core/storage`; addons contribute entities/DAOs with tables prefixed by the addon id. UUID keys and created/updated timestamps on every row.

## Consequences

- Good: familiar for a JPA developer; schema export and migration tests.
- Bad: one shared database version means addon schema changes bump the global version.
- Follow-up: migration tests in CI for every version bump.

## Privacy impact

All addon data lives in this database or app-private files; both are covered by export/delete.
