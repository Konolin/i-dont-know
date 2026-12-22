---
name: retro
description: At the end of a feature, turn the learnings in the feature's PR descriptions into small edits to the project's skills, agents, rules and CLAUDE.md, listed for review in the feature's last PR. Use when finishing the last task of a feature, or when Cata asks for a retro.
argument-hint: "<spec number, e.g. 003>"
---

# /retro

Improve the Claude setup from what feature `$ARGUMENTS` taught us, on the branch of the feature's last task.

1. Collect the learnings (task PRs are titled `NNN T<n>: …`):
   `gh api "repos/{owner}/{repo}/pulls?state=all&per_page=100" --jq '.[] | select(.title | startswith("$ARGUMENTS ")) | {number, body}'`.
   None → say so and stop.
2. Decide per learning: **apply** (evidence, and it changes future behaviour), **merge** with a duplicate,
   **drop** (one-off, taste, already covered, or against the constitution or an accepted ADR), or **ask**
   (needs Cata: a dependency, a hard rule, a hook, a check script, `settings.json`, a workflow).
3. Apply each as the smallest edit where it will be read at the right moment: a skill for conventions, the
   agent's file for its behaviour, `.claude/rules/` for paths, `CLAUDE.md` only for what every session needs.
   Replace a line rather than adding one, and give the reason instead of capitals. A skill that wasn't used
   needs a better description, not more body.
4. Then prune: remove rules no learning, review or check has needed. Touched files end no longer than they
   began, unless the gain is clear.
5. Run `./scripts/check-claude-setup.sh`.
6. Put this table under **Claude setup changes** in the PR description, followed by the `ask` items as questions:

   | Learning (PR) | Decision | File | Change |
   | --- | --- | --- | --- |
