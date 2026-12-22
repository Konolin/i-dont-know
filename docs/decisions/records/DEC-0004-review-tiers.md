# DEC-0004 – Review tiers sized to risk and to the Pro budget

- Type: process
- Status: Accepted
- Date: 2026-12-17
- Decided by: Claude, at Cata's request
- Model-sensitive: yes – assumes one model pass misses privacy, security and AC gaps often enough that
  independent reviewers pay for themselves on risky changes
- Revisit when: `/usage` shows the budget is fine (or not) after 5 PRs; a new model generation ships;
  the independent CI review's findings are mostly noise or mostly real

## Context

The workflow asked for test-writer, acceptance-reviewer, privacy-reviewer, `/code-review`, the CI
`pr-review`, `/address-review` and `/learn` on every task, plus `/claude-security` for some: 6 to 8
heavy runs per PR, about 120 to 150 for the 19 planned tasks, all from one Pro pool. Anthropic's
best-practices page warns that "a reviewer that's asked to find problems will always find
something", which pushes towards over-engineering.

## Options considered

1. **Full chain on every PR** – most eyes; unaffordable; noise.
2. **No reviewers** – cheapest; privacy-critical code gets one pass.
3. **Tiers**: *full* (test-writer, acceptance-reviewer, privacy-reviewer, `/code-review`,
   `/claude-security`, CI review) only for storage, crypto, export/import, permissions, the addon
   contract and Gradle dependencies; *standard* (test-writer plus acceptance-reviewer, CI review) for
   everything else; *light* (CI review only) for docs and setup-only PRs.

## Decision and justification

Option 3. The risky areas are where an independent pass has caught real problems in AI code; the rest
gets one focused reviewer. 000 T1 sets up dependencies but counts as *standard* (DEC-0002): it has no user data yet. Every reviewer is told to report correctness against the ACs and the rules,
and to skip style.

## Consequences

- Good: about 25 to 40% fewer runs than the full chain (corrected 2026-12-22: 12 of the 18 code tasks planned so far fall in
  the full tier, so it isn't half).
- Bad / accepted trade-offs: a non-risky PR can still hide a bug a second reviewer would have seen;
  the CI review is the backstop.
