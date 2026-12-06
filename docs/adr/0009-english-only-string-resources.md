# 0009 – English only for v1, all text in string resources

- Status: Accepted
- Date: 2026-12-06
- Deciders: Cata

## Context and problem

Romanian may come later.

## Options considered

1. **English now, resources from day one** – translation later is only new files.
2. **Hard-coded strings now** – faster today, expensive later.

## Decision

English only. All user-facing text goes through Compose Multiplatform string resources; a lint/review rule bans hard-coded UI strings.

## Consequences

- Good: adding a language is translation work only.

## Privacy impact

None.
