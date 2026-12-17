# DEC-0001 – Claude Code writes the code; Claude Pro is the only paid item

- Type: AI setup
- Status: Accepted
- Date: 2026-12-06
- Decided by: Cata
- Model-sensitive: yes – assumes the model can implement a Kotlin Multiplatform app end to end when
  given specs, rules and fast checks, and that a human reviews intent rather than every line
- Revisit when: a new model generation ships; Pro limits or pricing change; Claude Code changes what
  a Pro subscription includes (for example CI usage)

## Context

Solo project. Cata is an experienced Java/Angular developer, new to Kotlin Multiplatform and mobile,
working from a Windows PC with no Mac. Everything must be free except one subscription.

## Options considered

1. **Cata writes the code, AI assists** – slower to start; Cata learns the platform deeply.
2. **Claude Code writes the code, Cata directs and reviews** – fast; risk of comprehension debt
   (owner approves code they don't fully understand).
3. **Paid API usage or a bigger plan** – more headroom; breaks the "one paid item" constraint.

## Decision and justification

Option 2 on Claude Pro. It lets one person ship a two-platform app in their spare time. The
comprehension risk is handled by specs Cata answers, small PRs, decision records (this folder) and the
rule that Cata merges.

## Consequences

- Good: speed; consistent conventions across the codebase.
- Bad / accepted trade-offs: every review, subagent and CI run draws on one Pro budget
  ([DEC-0004](DEC-0004-review-tiers.md)); the owner must make a habit of understanding what merges.
- Follow-ups: track cycle time and reverts rather than how productive it feels (METR 2025 found
  developers 19% slower with AI while feeling ~20% faster).
