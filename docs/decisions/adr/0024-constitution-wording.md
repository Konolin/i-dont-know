# 0024 – Constitution wording: GDPR term and what is enforced

- Status: Accepted
- Date: 2026-12-28
- Decided by: Claude, at Cata's request; Cata approves it by merging
- Model-sensitive: no
- Revisit when: a principle itself changes

## Context and problem

Two sentences in the constitution were wrong. Principle 2 called financial, location and photo data "special categories",
but GDPR Article 9 uses that term only for some data, such as health data. Principle 6 said that hooks and CI enforce
format, tests and coverage, but hooks don't run in claude.ai project threads (DEC-0003), and those checks start only when
the Gradle project exists.

## Options considered

1. **Leave it** – no work. Cons: a reader trusts gates that aren't there.
2. **Correct the wording, keep the principles** – accurate, and nothing changes in practice.

## Decision

Option 2. All four kinds of data still get special-category care. Principle 6 now names what CI enforces today, what it
enforces from the first Gradle build, and what hooks are for.

## Consequences

- Good: the text matches the CI jobs in `ci.yml`.
- Bad / accepted trade-offs: principle 6 has to be updated when the gates change.

## Privacy impact

None. The level of protection stays the same.
