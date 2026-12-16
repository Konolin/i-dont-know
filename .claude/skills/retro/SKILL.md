---
name: retro
description: At the end of a feature, turn the learnings noted in .claude/learnings/NNN.md into small, evidence-backed edits to the project's skills, agents, rules and CLAUDE.md, list them for review in the feature's last PR, and delete the notes. Use when Cata types /retro with a spec number.
argument-hint: "<spec number, e.g. 003>"
disable-model-invocation: true
allowed-tools: Read, Glob, Grep, Edit(.claude/skills/**), Edit(.claude/agents/**), Edit(.claude/rules/**), Edit(.claude/hookify.*), Write(.claude/hookify.*), Edit(CLAUDE.md), Edit(docs/claude-code-setup.md), Edit(.claude/learnings/**), Bash(git diff*), Bash(git log*), Bash(git status*), Bash(./scripts/check-claude-setup.sh*)
---

# /retro

Improve the Claude setup from what feature `$ARGUMENTS` taught us. Run it on the branch of the
feature's last task, so the setup changes are reviewed and merged with that PR.

## Steps

1. Read `.claude/learnings/$ARGUMENTS.md` (and `misc.md` if it exists). If neither exists or both are
   empty, say so and stop.
2. Read every file the learnings propose to change, plus `CLAUDE.md`.
3. Decide per learning, and write the decision next to it:
   - **apply** if it has concrete evidence and would change behaviour in future features;
   - **merge** if another learning says the same (apply once);
   - **drop** if it's a one-off, a matter of taste, already covered, or would contradict the
     constitution, an accepted ADR or CLAUDE.md's hard rules (those change only by Cata, via ADR);
   - **ask** if it needs Cata's decision (a new dependency, a hard rule, a hook or `settings.json`).
4. Apply the `apply` items as the smallest edit that fixes the cause:
   - Put the rule where it will be read at the right moment: a reference skill for conventions, the
     agent's file for agent behaviour, a `.claude/rules/` file for path-specific rules, `CLAUDE.md`
     only for something every session needs.
   - Prefer changing or replacing an existing line over adding one. Remove rules that a learning shows
     were wrong or wasted effort. A skill or agent file should end the retro no longer than it began,
     unless the gain is clear; keep each under ~120 lines.
   - Keep the file's voice: short imperative lines, with the reason when it isn't obvious. A reason
     works better than capitals: "never X, because Y" beats "NEVER X".
   - A skill that wasn't used when it should have been needs a better `description`, not more body:
     say what it does and when to use it, with the words Cata actually types. A reference skill's
     detail that's needed only sometimes moves to a sibling file the SKILL.md links to.
   - A learning that is a code pattern a regex can see becomes a hookify warn rule
     (`.claude/hookify.<name>.local.md`, format in the `hookify:writing-rules` skill), not more prose.
5. Don't edit protected files: hooks deny `docs/constitution.md`, `.github/workflows/**` and the Gradle
   wrapper, and ask before `.claude/hooks/**` and `.claude/settings.json`. Write those as `ask` items
   with the exact change you'd make.
   Then run `./scripts/check-claude-setup.sh` and fix what it reports.
6. Show Cata a table, and paste the same table into the PR description under
   **Claude setup changes**:

   | Learning | Decision | File | Change |
   | --- | --- | --- | --- |
   | L3: … | apply | `.claude/agents/test-writer.md` | replaced step 2 wording: … |

   Follow it with the `ask` items as questions.
7. After Cata has seen the table, delete `.claude/learnings/$ARGUMENTS.md` (and the entries you used
   from `misc.md`). The notes never go into git; the edits and the PR table are the record.
8. Remind Cata that the PR now changes the setup, so its review should look at those files too.
