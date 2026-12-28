# 0023 – Deleted records in their own table

- Status: Accepted (amends the soft-delete part of ADR-0017)
- Date: 2026-12-22
- Decided by: Claude, at Cata's request (delegated review). Confirmed by Cata on 2026-12-28, because it changes Cata's ADR-0017
- Model-sensitive: no
- Revisit when: a sharing feature is specified

## Context and problem

ADR-0017 keeps a deleted record's id and timestamps, so a later sharing feature can tell other phones about the delete. The first
convention did this inside the entity's own table: set `deletedAt` and clear every other column. In spec 001 this makes the
entry time, time zone and rating nullable although every real entry has them, and every query needs `deletedAt IS NULL`. One
forgotten filter shows an empty entry. Changing this is free now; after the first release each addon needs a migration.

## Options considered

1. **Keep tombstones in the entity table** – no change to the plan. Cons: as above, in every addon, for ever.
2. **A small `deleted_record` table per database** with `id` and `deletedAt`. A delete removes the row and adds its id there,
   in one transaction. Pros: required columns stay required, nothing to filter or clear, the same information for sharing.
   Cons: one more table per addon.
3. **Plain deletes, no trace** – simplest. Cons: sharing could later bring deleted entries back; goes against ADR-0017.

## Decision

Option 2, before the first schema is written (001 T2). `core/storage` provides the entity and its DAO, and every addon's
database includes them.

It still supports sharing, the reason ADR-0017 has soft delete. To pass a delete on, another phone needs the record's id
and when it was deleted, to compare with its own `updatedAt`; both are kept. What is lost is `createdAt` of a deleted
record, which no merge needs. `deletedAt` is never earlier than the record's last `updatedAt` plus 1 ms, so a phone
clock set back can't make a delete look older than the edit before it.

## Consequences

- Good: the database itself rejects an incomplete entry; list, export and "has data" queries get simpler.
- Bad / accepted trade-offs: a delete writes two tables.
- Applied in the same pull request: `kmp-conventions`, the `architecture` checklist, specs 000 to 002 and their plans. An
  import that restores an entry removes its `deleted_record` row (spec 002 AC-16).
- To go back: put `deletedAt` on each entity again. Free until the first release.

## Privacy impact

Same as today: only an id and a time remain after a delete, and `deleteAllData()` removes those too.
