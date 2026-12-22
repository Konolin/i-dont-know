# DEC-0009 – One folder for every decision, reviewed when models change

- Type: process
- Status: Accepted
- Date: 2026-12-17
- Decided by: Cata (the folder and its purpose); layout by Claude, at Cata's request
- Model-sensitive: no
- Revisit when: the register passes ~100 rows (split by type)

## Context

Cata asked for one place that documents all types of decisions with justifications, to be used for
reviews of global architecture decisions when newer, smarter models appear.

## Options considered

1. **Keep ADRs only** – misses process, AI-setup, product and compliance decisions.
2. **One flat folder, one numbering** – would renumber 18 ADRs and the ADRs planned in spec 000.
3. **`docs/decisions/` with a register of every decision**, ADRs moved to `adr/` with their numbers,
   other decisions in `records/` as `DEC-NNNN`, and a `model-review.md` procedure.

## Decision and justification

Option 3. Existing ADR numbers and references keep working; the register gives a reviewer one table
to scan; the "Model-sensitive" and "Revisit when" columns say which decisions a stronger model could
change and when to look again.
