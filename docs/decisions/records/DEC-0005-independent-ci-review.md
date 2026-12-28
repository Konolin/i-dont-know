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

## Amendment 2026-12-28: the reviewer closes its threads

Cata wants a thread resolved once it is addressed and the reviewer agrees. After answering, the author
adds `re-review`; the reviewer judges only the answers, and a separate `resolve` job (no model, no
checkout) resolves the threads it marked `agreed`. That job needs `contents: write`, which GitHub asks
for to resolve a thread. Cost: a second, shorter model run on PRs that had findings.

This changes who may add the label: the authoring session may, without asking, once every comment is
answered, at most twice per PR. While the reviewer has threads on a PR, the label runs a follow-up, not
a second full review.
