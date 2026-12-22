# DEC-0006 – Which Claude Code plugins are on, adopted or off

- Type: AI setup
- Status: Accepted
- Date: 2026-12-16
- Decided by: Claude, at Cata's request ("make the best decisions")
- Model-sensitive: yes – plugins encode generic advice; a stronger model may need less of it
- Revisit when: a plugin changes owner or scope; a new model generation ships

## Decision and justification

The table and the reasons are in `docs/claude-code-setup.md` → Plugins (PR #32). In short: generic,
JS-flavoured or expensive-model plugins are rewritten into our own files for Kotlin, offline and the Pro
limit; `ralph-loop` is off because it would fight the Stop hook and burn the budget unattended.
