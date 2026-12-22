# DEC-0003 – Rules that must hold are enforced in CI; hooks are tripwires

- Type: AI setup
- Status: Accepted
- Date: 2026-12-17
- Decided by: Claude, at Cata's request
- Model-sensitive: yes – assumes the model sometimes ignores prose rules (CLAUDE.md, skills), so hard
  rules need deterministic checks
- Revisit when: Claude Code project threads start running repo hooks; a new model generation ships

## Context

Verified 2026-12-16 in the Claude Code docs: cloud threads inside a claude.ai project load CLAUDE.md,
skills, agents and root rules, but **not** `.claude/settings.json` hooks or permission rules
([docs](https://code.claude.com/docs/en/claude-projects#what-threads-pick-up-from-your-repositories)).
Cata works mostly from such threads. Hooks also fail open: only exit code 2 blocks, and a crash or
timeout lets the action through unless the hook sets `onFailure: "block"`
([hooks reference](https://code.claude.com/docs/en/hooks)). An audit reproduced bypasses in every
guard script, and only `check-offline.sh` ran in CI.

## Options considered

1. **Keep relying on hooks** – they don't run where most work happens.
2. **Only CI** – reliable, but feedback arrives late, after a push.
3. **Three layers**: CI required checks are the gate; a `verify` skill makes Claude run the same
   checks before each commit (skills do load in project threads); hooks stay as fast, fail-closed
   tripwires in local sessions.

## Decision and justification

Option 3. CI is the only layer that holds in every environment, so every `scripts/check-*.sh` runs
there and is a required check. The `verify` skill gives fast feedback everywhere. Hooks catch
accidents early on the PC, now fail closed, and have their own tests (`scripts/test-hooks.sh`).

## Consequences

- Good: the constitution's "rules that matter are enforced" becomes true once the CI PR merges and
  the checks are required in the ruleset.
- Bad / accepted trade-offs: regex checks remain heuristics a determined author can dodge; Konsist
  tests (ADR-0016) and CodeQL cover more once code exists.
- Follow-ups: Cata makes the new CI jobs required status checks.
