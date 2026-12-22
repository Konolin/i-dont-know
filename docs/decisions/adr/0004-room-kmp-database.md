# 0004 – Room 3 (KMP) with the bundled SQLite driver

- Status: Accepted (amended 2026-12-17: Room 3, not Room 2)
- Date: 2026-12-06, amended 2026-12-17
- Deciders: Cata; amendment by Claude, at Cata's request

## Context and problem

Addons store structured data locally on Android and iOS.

## Options considered

1. **Room KMP** – official Google KMP support, DAO/entity style close to JPA, migration tooling.
2. **SQLDelight** – SQL-first, mature on KMP; less familiar style.

## Decision

Room KMP with the bundled SQLite driver, on the **Room 3** line (`androidx.room3`, 3.0.x). **One Room database per addon**: each addon module has its own `@Database` class and database file. `core/storage` provides only the shared builder (driver, app-private path, iOS file protection, backup exclusion) and never depends on addon entities. UUID keys, created/updated timestamps on every row, deletes recorded (ADR-0017, ADR-0023).

## Consequences

- Good: familiar for a JPA developer; schema export and migration tests.
- Good: addons version and migrate independently; deleting an addon's data is a file operation (export is JSON through the contract).
- Bad: no cross-addon queries or transactions (addons must not share data anyway).
- Follow-up: migration tests in CI for every version bump. Schema JSON is committed and frozen once on `main`; destructive migration is never used (rules in `kmp-conventions`).

## Amendment 2026-12-17: Room 3, not Room 2

The original record said "Room KMP" without a major version. Room 3.0.0 shipped as stable on
2026-07-01 (3.0.3 on 2026-09-09) and Room 2.x is in maintenance mode
([release notes](https://developer.android.com/jetpack/androidx/releases/room3),
[announcement](https://android-developers.googleblog.com/2026/03/room-30-modernizing-room.html)).
Options: (1) Room 2.x – more examples online, but a package migration later; (2) Room 3 – the
maintained line, built for KMP and coroutines. **Room 3**, chosen before the first entity exists so no
migration is ever needed. What changes for us:

- Package `androidx.room3`; annotation processing with KSP only.
- A `SQLiteDriver` is mandatory: `BundledSQLiteDriver` on both platforms (already the plan).
- DAO functions are `suspend` or return `Flow`, which matches our coroutines conventions.
- Transactions use `db.withWriteTransaction { … }` (an extension on `RoomDatabase`, not on the connection).
- Migration tests use `androidx.room3.testing.MigrationTestHelper` (`testing-kmp` skill).
- `fallbackToDestructiveMigration` is still never used (it deletes user data).

## Privacy impact

Each addon's data lives in its own database file plus app-private files; deleting an addon's data removes them.
