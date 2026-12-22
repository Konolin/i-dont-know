# Decisions

Every decision that shapes this project, of any type, with the reasons behind it. The point is that
someone (Cata, a new developer, or a newer and smarter model) can later ask "is this still right?"
without having to reconstruct why it was made.

| Path | What |
| --- | --- |
| [register.md](register.md) | One row per decision, all types: status, who decided, whether it depends on how capable the AI is, and when to revisit it. Start here. |
| [adr/](adr/) | Architecture Decision Records (stack, platform, storage, contract, security). Numbered `0001`, `0002`, … Written with `/adr`. |
| [records/](records/) | Every other kind of decision: process, AI setup, tooling, product, compliance, release. Numbered `DEC-0001`, … Written with `/adr` too ([template](records/template.md)). |
| [model-review.md](model-review.md) | How to re-review the decisions when a new model comes out, and a log of past reviews. |
| [reviews/](reviews/) | The reports of those reviews. |

Product behaviour itself (what a screen does, what text it shows) is decided in the specs under
`docs/specs/`. The register links to a spec section when a product choice was a real decision with
alternatives, so it can be reviewed like the others.

## When to write one

Write a record when a choice is expensive to reverse, when it rules out an obvious alternative, or
when it rests on an assumption that could stop being true (a price, a platform rule, a library's
maturity, or what an AI model can be trusted to do). Small, reversible choices don't need one.

- Architecture, a new library, a contract change, a platform choice → an ADR in `adr/`.
- Anything else → a record in `records/`.
- Either way, add a row to [register.md](register.md) in the same PR.

## What every record must say

1. **Context**: the problem and the facts at the time, with dates and sources.
2. **Options**: at least two, including doing nothing where that makes sense.
3. **Decision and justification**: what was chosen and why, in plain words.
4. **Decided by**: `Cata`, or `Claude, at Cata's request` when Cata delegated the choice. Delegated
   decisions are flagged in the register so Cata can look at them first.
5. **Model-sensitive**: does this decision depend on what the AI can or can't do well today
   (for example "reviewers are needed because the model misses privacy bugs", "hooks are needed because
   the model ignores prose rules")? If yes, say which assumption. These are the decisions a stronger
   model could change.
6. **Revisit when**: the concrete trigger (a date, a release, a library reaching 1.0, a new model, a
   price change), not "periodically".

For ADRs written before 2026-12-22, points 5 and 6 are in their register row.

Status values: `Proposed`, `Accepted`, `Superseded by <id>`, `Retired` (no longer applies, nothing
replaces it). A superseded record is never deleted or rewritten; the new one says what changed and why.
A correction that keeps the decision is added to the record as a dated amendment.
