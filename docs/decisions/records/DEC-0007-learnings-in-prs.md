# DEC-0007 – The setup learns per feature; learnings live in PR bodies

- Type: AI setup
- Status: Accepted (amended 2026-12-17)
- Date: 2026-12-07
- Decided by: Cata; amendment by Claude, at Cata's request
- Model-sensitive: yes – assumes the model repeats the same mistakes unless rules are updated
- Revisit when: after the first `/retro`; when Claude Code's own memory features make this redundant

## Context

`/learn` wrote notes to git-ignored `.claude/learnings/NNN.md` for `/retro` to turn into setup edits.
Cloud sessions lose that folder when the container goes away, and most work happens there. The loop
also only ever added rules.

## Options considered

1. **Git-ignored local file** – lost in cloud sessions.
2. **Commit the notes to `main`** – permanent clutter.
3. **A "Learnings" section in each task's PR body**, which `/retro` collects with `gh`; the local file
   stays optional on the PC.

## Decision and justification

Option 3: PR bodies survive any session and are already reviewed. `/retro` must also remove at least
one rule that never fired for each it adds, or say why not.
