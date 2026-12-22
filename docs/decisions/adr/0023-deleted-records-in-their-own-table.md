# 0023 – Deleted records in their own table

- Status: Proposed
- Date: 2026-12-22
- Decided by: Cata (waiting; would amend the soft-delete part of ADR-0017)
- Model-sensitive: no
- Revisit when: a sharing feature is specified

## Context and problem

ADR-0017 keeps a deleted record's id and timestamps, so a later sharing feature can tell other phones about the delete. Today's
convention does this inside the entity's own table: set `deletedAt` and clear every other column. In spec 001 this makes the
entry time, time zone and rating nullable although every real entry has them, and every query needs `deletedAt IS NULL`. One
forgotten filter shows an empty entry. Changing this is free now; after the first release each addon needs a migration.

## Options considered

1. **Keep tombstones in the entity table** – no change to the plan. Cons: as above, in every addon, for ever.
2. **A small `deleted_record` table per database** with `id` and `deletedAt`. A delete removes the row and adds its id there,
   in one transaction. Pros: required columns stay required, nothing to filter or clear, the same information for sharing.
   Cons: one more table per addon.
3. **Plain deletes, no trace** – simplest. Cons: sharing could later bring deleted entries back; goes against ADR-0017.

## Decision

Proposed: option 2, before the first schema is written (001 T2).

## Consequences

- Good: the database itself rejects an incomplete entry; list, export and "has data" queries get simpler.
- Bad / accepted trade-offs: a delete writes two tables.
- Follow-ups if accepted: ADR-0017's convention, `kmp-conventions` → Storage, the `architecture` checklist, spec 001 AC-40 with
  its data classification and plan, and the addon template (000 T6). An import that restores an entry removes its
  `deleted_record` row (spec 002 AC-16).

## Privacy impact

Same as today: only an id and a time remain after a delete, and `deleteAllData()` removes those too.
