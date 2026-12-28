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

## Update 2026-12-22

- `code-review` and `commit-commands` are off: Claude Code has `/code-review` built in, and commits need no plugin.
- claude.ai project threads load the plugins enabled for the account, not the ones in `.claude/settings.json`, so the "off"
  plugins have to be turned off at https://claude.ai/customize/plugins too (issue #8).

Options considered: install everything useful (each plugin adds its skills to every session's context); none (loses
`kotlin-lsp` and the security scan); a few, with reasons. The third.

## Update 2026-12-28

- Cata keeps `frontend-design` and `skill-creator` on for the account. The cost is their skill text in every thread. For
  this app's screens the repo's `ui-design` skill wins where it disagrees with `frontend-design`.
