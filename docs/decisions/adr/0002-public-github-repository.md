# 0002 – Public GitHub repository

- Status: Accepted
- Date: 2026-12-06
- Deciders: Cata

## Context and problem

The code needs CI including macOS runners for iOS, and security scanning, at zero cost.

## Options considered

1. **Public repo** – free unlimited standard runners incl. macOS; free CodeQL, dependency review, secret scanning, rulesets.
2. **Private repo on GitHub Free** – small monthly minutes allowance (macOS billed ~10x); security features and rulesets are paid.

## Decision

Public repository.

## Consequences

- Good: all CI gates cost $0; branch ruleset on `main` is free.
- Bad: anyone can read the code and open issues, so issue/PR text is untrusted input for Claude.
- Follow-up: never commit personal data, keystores or secrets; `@claude` runs only for users with write access.

## Privacy impact

None for users: personal data lives only on users' devices, never in the repo.
