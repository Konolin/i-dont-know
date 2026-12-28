# DEC-0007 – The setup learns from every PR; learnings live in PR bodies

- Type: AI setup
- Status: Accepted (amended 2026-12-17 and 2026-12-28)
- Date: 2026-12-07
- Decided by: Cata; amendments by Claude, at Cata's request
- Model-sensitive: yes – assumes the model repeats the same mistakes unless rules are updated
- Revisit when: after four weekly runs (drop it if their PRs were mostly closed or empty); when Claude Code's own memory features make this redundant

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

## Amendment 2026-12-28: `/retro` runs by itself, over all PRs

Cata asked for the loop to run automatically. Until now it depended on someone remembering it: of the 12 PRs since
2026-12-22, 3 had a Learnings section, and `/retro` read only PRs titled with a feature number, at the end of a feature.

Options for the trigger:

1. **After every merged PR** – a model run per PR, and rules built on one-off problems.
2. **A GitHub workflow that counts merged PRs** – needs a workflow with write access to the setup files in a public repo.
3. **A weekly claude.ai scheduled task that stops when fewer than 3 merged PRs are unread** – a quiet week costs one
   short run; it uses the Pro plan and nothing else.

Option 3, on Sunday morning, when it competes least with Cata's own use. Every PR now has a Learnings section, `None`
included, and the CI reviewer says when it is missing. `/retro` also reads the review threads, so a forgotten section
loses little. It marks each PR it read with the label `retro-done`, so titles and features no longer matter, and the
separate run at the end of a feature is gone. It only opens a PR; Cata merges. Because the run is unattended and the
repo public, it uses text written by `Konolin` and the CI reviewer only.
