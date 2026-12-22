# Reviewing decisions with a newer model

Many choices in this project were made around what today's AI does well or badly: extra reviewers
because one pass misses privacy bugs, hooks and CI because prose rules get ignored, small PRs because
the owner has to keep up. A stronger model can make some of that unnecessary, or show that an
architecture choice was weaker than it looked. This page is how to check, without throwing away
decisions that are still right.

## When

- A new model generation becomes the default in Claude Code.
- Before each major release (v1, v2).
- When a "Revisit when" trigger in [register.md](register.md) fires.

## How

Run it in a fresh session with the new model, on a branch named `decision-review-YYYY-MM`.

1. Read `CLAUDE.md`, `docs/constitution.md`, [register.md](register.md) and every record marked
   *Model-sensitive: yes*, then the rest of the register. Skim the code it refers to.
2. For each record, answer in a table: **still right / change / retire**, with the evidence. Check:
   - Does the assumption about AI capability still hold? Test it where you can (for example, run the
     standard-tier review on a past PR whose full-tier review found a real bug: does one reviewer now
     catch it?).
   - Has a "Revisit when" trigger fired (library 1.0, store rule change, price change)?
   - Was the decision made by Claude at Cata's request? Look harder at those.
   - Would you, starting today, choose the same option? If not, what would migrating cost?
3. Look for decisions that were never written down but shape the code (a pattern every module repeats,
   a library used without an ADR). Add them to the register as `Proposed`.
4. Write the findings to `docs/decisions/reviews/YYYY-MM.md` (date and Claude Code version in its first line): the table, the top three changes
   worth making, and what you would leave alone and why.
5. Correct facts and decisions Claude made at Cata's request with a dated amendment. A change to something Cata decided is
   only proposed: a new record with status `Proposed`, which Cata accepts or rejects.
6. Add a row to the log below.

The constitution changes only by Cata, with an ADR, whatever the review finds.

## Log

| Date | Model generation | Report | Outcome |
| --- | --- | --- | --- |
| 2026-12-16 | default in Claude Code, Dec 2026 | Research audit of AI-built app practices (project files, `research/`) | Led to DEC-0002 amendment, DEC-0003, DEC-0004, DEC-0007 amendment, DEC-0010, ADR-0004 amendment |
| 2026-12-22 | newer default in Claude Code, Dec 2026 | [reviews/2026-12.md](reviews/2026-12.md), extended to specs, plans, scripts and workflows | ADR-0022; ADR-0023 (Proposed); amendments to ADR-0005, 0006, 0007, 0018; corrections to DEC-0004, 0005, 0006, 0010; spec fixes |
