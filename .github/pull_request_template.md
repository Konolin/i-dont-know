## What and why

Spec: docs/specs/NNN-…/spec.md · Task: #

## Acceptance criteria covered

- AC-

## Claude setup changes

<Only in a feature's last PR: the table from `/retro`. Otherwise delete this section.>

## Checklist

- [ ] Tests cover the acceptance criteria above (and export/delete if stored data changed)
- [ ] Spec updated if behaviour changed
- [ ] No new dependency, or an ADR is linked
- [ ] Nothing can leave the device (`./scripts/check-offline.sh` passes)
- [ ] No personal, health or financial data in logs, fixtures or screenshots
- [ ] `acceptance-reviewer` run for the task
- [ ] `privacy-reviewer` run if this touches storage, permissions, logging, export or platform code
- [ ] UI strings are in string resources
- [ ] `/learn` run for this task (and `/retro NNN` if it's the feature's last task)
- [ ] `./scripts/check-architecture.sh` passes and the `architecture` skill's checklist is walked
- [ ] Opened as a draft; Claude marks it ready for review once the above is done (that starts the independent review)
- [ ] Every independent-review comment fixed or answered with a reason (`/address-review`)
