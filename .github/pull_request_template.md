## What and why

Spec: docs/specs/NNN-…/spec.md · Task: # · Review tier: full | standard | light (CLAUDE.md workflow step 3)

## Acceptance criteria covered

- AC-

## Decisions

<New or changed records in `docs/decisions/` (ADR or DEC), and anything decided by Claude at Cata's request. Otherwise delete this section.>

## Verification

<Commands run by `/verify` and the last lines of their output.>

## Claude setup changes

<Only in a `/retro` PR: its table. Otherwise delete this section.>

## Checklist

- [ ] Tests cover the acceptance criteria above (and export/delete if stored data changed), with a flow test for each journey or failure that could lose data
- [ ] Each new test was seen to fail: unnoticed breaks from `mutationTest`, or what was broken by hand, are under Verification
- [ ] Spec updated if behaviour changed
- [ ] No new dependency, or an ADR is linked and `docs/decisions/register.md` updated
- [ ] `/verify` passes (offline, architecture, input safety, code smells, tests; Room schemas if entities changed)
- [ ] No personal, health or financial data in logs, fixtures or screenshots
- [ ] Reviewers for the tier were run: full = `acceptance-reviewer`, `privacy-reviewer`, `/code-review`, `/claude-security`; standard = `acceptance-reviewer`, plus `test-writer` when there is behaviour to test
- [ ] UI strings are in string resources
- [ ] `architecture` skill's checklist walked
- [ ] `/learn` run: the Learnings section below is filled in, or says "None"
- [ ] Marked ready only once the above is done; that starts the independent review
- [ ] Every independent-review comment fixed or answered with a reason (`/address-review`)

## Learnings

<Written by `/learn`; `/retro` collects them. Write "None" if there are none; never delete this section.>
