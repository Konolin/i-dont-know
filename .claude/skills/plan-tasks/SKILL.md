---
name: plan-tasks
description: Turn an approved spec into plan.md and tasks.md, get the architect subagent to review the plan, and create GitHub Issues for the tasks. Use when Cata asks to plan a spec whose open questions are answered.
argument-hint: "<spec number, e.g. 003>"
allowed-tools: Read, Glob, Grep, Edit(docs/specs/**), Bash(gh api repos/*/issues*)
---

# /plan-tasks

Plan spec `$ARGUMENTS`.

1. Open `docs/specs/$ARGUMENTS-*/spec.md`. If **Open questions** still has unanswered items, list them
   and stop: planning waits for Cata's answers.
2. Gather context before designing. Read `CLAUDE.md`, the relevant `.claude/rules/` file, the ADRs in
   `docs/decisions/adr/`, and the code in the modules you expect to touch: entry points, the addon contract,
   existing Room entities and migrations, fakes in `core/testing`, and one or two existing features of
   the same kind to copy patterns from. Write what you found in the plan's **Context** section as facts,
   each with its source (`path:line`, ADR number, spec AC), and list searches that found nothing
   (`grep "Reminder" in core/** → 0 matches`). Anything you inferred rather than read is not a fact:
   mark it as an assumption; ask Cata only if it changes the spec or the addon contract.
3. Write `plan.md` next to the spec from [plan-template.md](plan-template.md): modules touched, contract
   changes, storage schema and migrations, export/delete changes, platform code, test strategy, risks.
   Any new library or irreversible choice is listed under **Decisions needing an ADR**.
4. Fill the **AC coverage** table: every AC from the spec maps to the plan section and the task that
   delivers it. An AC with no task is a gap; fix the plan, don't drop the AC.
5. Write `tasks.md` from [tasks-template.md](tasks-template.md). Each task is one PR: small, independently
   testable, naming the acceptance criteria it covers. Tests are part of each task, not a separate task; the task that completes a journey names its flow test.
   Order tasks so no task needs a later one; an AC belongs to the first task that can fully deliver it.
   Each task lists **Blocked by**: the earlier tasks it needs (`none` if it can start now). Keep the
   graph as wide as the work allows, so independent tasks can run in parallel.
   The last task's "Done when" includes `/retro NNN`.
6. Ask the `architect` subagent to review `plan.md` and `tasks.md`. Apply its blocking findings; list the rest at
   the end of the plan.
7. Show Cata the plan summary, the task list and any ADRs needed. After Cata confirms, create Issues:
   one Feature issue for the spec (if missing) and one issue per task. Use REST, since
   `gh issue` fails in project threads: `gh api -X POST repos/{owner}/{repo}/issues -f title="<NNN> T<n>: <title>"
   -f body="<body>" -f 'labels[]=task'`.
   The body says one PR and links to the task in `tasks.md` and to the spec. Don't copy ACs, modules or "Done when"
   into it: copies drift (DEC-0008).
8. Link the issues so the order shows on GitHub. Links take the numeric issue **id**, not the number:
   `id=$(gh api repos/{owner}/{repo}/issues/<n> --jq .id)`.
   - Each task issue is a sub-issue of the Feature issue:
     `gh api -X POST repos/{owner}/{repo}/issues/<feature n>/sub_issues -F sub_issue_id=<task id>`.
   - Each "Blocked by" becomes a dependency:
     `gh api -X POST repos/{owner}/{repo}/issues/<task n>/dependencies/blocked_by -F issue_id=<blocking task id>`.
   These `gh api` writes ask for approval each time (they can change anything in the repo). If a link
   call fails, write "Blocked by #n" in the issue body instead and carry on.
9. Write each issue number back into `tasks.md`, then show Cata which tasks can start now (nothing
   blocking them).
