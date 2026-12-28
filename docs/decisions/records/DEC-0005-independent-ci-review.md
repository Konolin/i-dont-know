# DEC-0005 – Independent Claude review in CI when a PR is marked ready

- Type: process
- Status: Accepted (the workflow is on `main` since 2026-12-22; it can't run until the `CLAUDE_CODE_OAUTH_TOKEN` secret exists)
- Date: 2026-12-07
- Decided by: Cata
- Model-sensitive: yes – assumes a fresh-context reviewer catches what the authoring session talked
  itself into
- Revisit when: after 10 reviewed PRs (count findings that led to real fixes); claude-code-action
  security advisories; Pro limits change

## Context

Cata wanted a reviewer that doesn't share the author's context. A 2026 flaw in claude-code-action
(fixed in v1.0.94) let a crafted issue leak workflow secrets, so the workflow must be locked down.

## Options considered

1. **Only local reviewers** – share the author's blind spots.
2. **CI review on every push** – too expensive.
3. **CI review once, when the PR is marked ready; re-run by label** – one run per PR.

## Decision and justification

Option 3, with: `pull_request` only (never `pull_request_target`), only Cata's own branches and
actions, read-only contents, comment-only tools, the action at v1.0.94 or later (pinned by commit SHA since 2026-12-28; Dependabot proposes updates).

## Consequences

- Follow-ups: Cata adds the secret (issue #8).
