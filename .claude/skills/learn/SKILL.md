---
name: learn
description: Add what was learned while working (an approach that failed, a skill or agent instruction that was wrong, missing or wasted effort) to the Learnings section of the task's PR description, for /retro to use later. Use at the end of each task or when Cata corrects how Claude works.
argument-hint: "[spec number] [what happened]"
---

# /learn

Note learnings for: $ARGUMENTS

They go in a `## Learnings` section at the end of the task's PR description (DEC-0007). No PR yet: include them
when you open it.

1. Collect from this task: what you tried that failed, a convention you had to guess, a command that didn't
   work as documented, the **Learnings** of subagent reports, and Cata's corrections (quote them).
2. Keep only what would change a future session's behaviour; usually zero to three. Facts about this
   feature's code belong in the spec, plan or comments. A mistake a regex could spot → propose a rule for
   `scripts/check-code-smells.sh`.
3. One bullet each: `- <what happened, with the evidence> → <file to change>: <the rule as it would read there>`.
4. Read the current body and write the whole body back:
   `gh api repos/{owner}/{repo}/pulls/<n> --jq .body > <file>`, edit it, then
   `gh api -X PATCH repos/{owner}/{repo}/pulls/<n> -F body=@<file>`.
   It's a public repo: describe the situation, never personal data or user content.
