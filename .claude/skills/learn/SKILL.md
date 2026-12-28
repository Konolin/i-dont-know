---
name: learn
description: Write what was learned while working (an approach that failed, a skill or agent instruction that was wrong, missing or wasted effort) in the Learnings section of the pull request, for /retro to use later. Use before marking any pull request ready for review, task or not, and when Cata corrects how Claude works.
argument-hint: "[what happened]"
---

# /learn

Note learnings for: $ARGUMENTS

They go in a `## Learnings` section at the end of the PR description (DEC-0007). Every PR has the section, also
setup and docs PRs: with nothing to note it says `None`, so `/retro` can tell "nothing" from "forgotten".
No PR yet: include it when you open one.

1. Collect from this piece of work: what you tried that failed, a convention you had to guess, a command that didn't
   work as documented, the **Learnings** of subagent reports, and Cata's corrections (quote them).
   Leave out the CI reviewer's comments: `/retro` reads those threads itself.
2. Keep only what would change a future session's behaviour; usually zero to three. Facts about this
   feature's code belong in the spec, plan or comments. A mistake a regex could spot → propose a rule for
   `scripts/check-code-smells.sh`.
3. One bullet each: `- <what happened, with the evidence> → <file to change>: <the rule as it would read there>`.
4. Read the current body and write the whole body back:
   `gh api repos/{owner}/{repo}/pulls/<n> --jq .body > <file>`, edit it, then
   `gh api -X PATCH repos/{owner}/{repo}/pulls/<n> -F body=@<file>`.
   It's a public repo: describe the situation, never personal data or user content.
