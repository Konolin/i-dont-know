# 0017 – Sharing between users may come later, opt-in per addon

- Status: Accepted (as a direction; v1 is unchanged)
- Date: 2026-12-07
- Deciders: Cata

## Context and problem

Cata may later want friends to see each other's data in some addons (for example, a shared poop map).
Finance data must never be shared. v1 is fully offline (ADR-0011) with no sync (ADR-0012). Retrofitting
sync onto auto-increment ids and hard deletes means rewriting every table, so the cheap parts should
be in place from the first addon.

## Options considered

1. **Stay offline forever** – simplest; rules out sharing without a later data rewrite.
2. **Design for sharing now, build nothing yet** – a few data conventions and an off-by-default
   contract flag; no network code.
3. **Build sharing in v1** – needs a backend, accounts and the internet permission now; contradicts
   ADR-0011 and multiplies GDPR scope.

## Decision

Option 2.

- v1 stays fully offline. ADR-0011 and ADR-0012 still hold for every addon.
- Sharing, if built, is **opt-in per addon**. An addon declares an optional `shareable` capability in
  the Addon contract; it is off for every addon in v1. Finance and accounting addons never declare it.
- Every persisted entity follows the sync-ready conventions in the `kmp-conventions` skill: UUID
  primary key, `createdAt`/`updatedAt` in UTC, soft delete with `deletedAt`.
- Building sharing later needs its own spec and an ADR that supersedes ADR-0011 **only for the addons
  that opt in**. That ADR must cover: a backend (free tier is enough for a few friends), end-to-end
  encryption so the server can't read shared data, accounts and friend invites, and GDPR explicit
  consent plus deletion for special-category (health) data. Sync code would live in its own module so
  addons that don't opt in never link it.

## Consequences

- Good: a later switch is a new module per addon, not a schema rewrite. UUIDs and timestamps also make
  merging imported export files safe today (ADR-0012).
- Bad / accepted trade-offs: slightly bigger rows; every query filters out soft-deleted rows; a user
  delete leaves a tombstone row.
- Follow-ups: spec 000 (addon platform) adds the `shareable` flag to the contract, default off.
  `scripts/check-architecture.sh` flags auto-generated primary keys.

## Privacy impact

None in v1: nothing leaves the device. To keep "delete" meaningful, a soft delete clears the row's
user content and keeps only the id and timestamps, and `deleteAllData()` still removes rows physically.

## Amendment 2026-12-22 (Claude, at Cata's request)

The soft delete moved out of the entity tables: a delete removes the row and keeps its id and `deletedAt` in a `deleted_record`
table ([ADR-0023](0023-deleted-records-in-their-own-table.md)). The direction and everything else here is unchanged.
