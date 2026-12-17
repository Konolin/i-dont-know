---
name: learn
description: Append what was learned while working (an approach that worked or failed, a skill or agent instruction that was wrong, missing or wasted effort) to the Learnings section of the task's PR description, for /retro to turn into setup changes later. Use at the end of each task, after a subagent report has a Learnings section, or when Cata corrects how Claude works.
argument-hint: "[spec number] [what happened]"
allowed-tools: Read, Glob, Bash(git branch*), Bash(git log*), Bash(gh pr view*), Edit(.claude/learnings/**)
---

# /learn

Note learnings for: $ARGUMENTS

The notes go in a `## Learnings` section at the end of the task's PR description (DEC-0007), because PR
descriptions survive any session, cloud containers included. If there is no PR yet, keep them in
`.claude/learnings/NNN.md` (git-ignored) and move them into the PR description when you open it.
Take `NNN` from the arguments, else from the branch name or the task's spec, else use `misc`.

1. Collect learnings from this task only:
   - your own work: something you tried that failed and why, a step that turned out unnecessary, a
     convention you had to guess, a command that didn't work as documented;
   - the **Learnings** sections of subagent reports from this task;
   - corrections from Cata about how to work (these are the most valuable; quote them).
2. Keep only what would change a future session's behaviour. Skip one-off facts about this feature's
   code: they belong in the spec, plan or code comments, not in the setup. If the mistake is a code
   pattern a regex could spot in an edit (like `catch (e: Exception) {}`), propose a new rule in
   `scripts/check-code-smells.sh` as the change; the edit hook then catches the next one as it's written.
3. Read the current section first (`gh pr view --json body`); if the same learning is there, add to its
   `Seen` count instead of a new entry. Update the description with `gh pr edit <n> --body-file <file>`
   (it asks for approval: it publishes text in a public repo).
4. Append each one in this format, newest last:

```markdown
## L<n>: <one-line summary>
- Task: <NNN T<n> or branch>  · Seen: 1  · Source: main session | <agent name> | Cata
- What happened: <the evidence, concrete: command, file, error, correction>
- Worked / didn't: <worked | didn't work | wasted effort | missing rule>
- Proposed change: <file to change> – <the rule, one or two lines, as it would read there>
```

5. Never write personal data, health or financial values, or user content into the file. Describe
   the situation, not the data.
6. Tell Cata in one line how many learnings were added and where.
