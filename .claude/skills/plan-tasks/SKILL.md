---
name: plan-tasks
description: Turn an approved spec into plan.md and tasks.md, get the architect subagent to review the plan, and create GitHub Issues for the tasks. Use when Cata types /plan-tasks with a spec number.
argument-hint: "<spec number, e.g. 003>"
disable-model-invocation: true
allowed-tools: Read, Glob, Grep, Edit(docs/specs/**), Bash(gh issue *), Bash(gh label *)
---

# /plan-tasks

Plan spec `$ARGUMENTS`.

1. Open `docs/specs/$ARGUMENTS-*/spec.md`. If **Open questions** still has unanswered items, list them
   and stop: planning waits for Cata's answers.
2. Gather context before designing. Read `CLAUDE.md`, the relevant `.claude/rules/` file, the ADRs in
   `docs/adr/`, and the code in the modules you expect to touch: entry points, the addon contract,
   existing Room entities and migrations, fakes in `core/testing`, and one or two existing features of
   the same kind to copy patterns from. Write what you found in the plan's **Context** section as facts,
   each with its source (`path:line`, ADR number, spec AC), and list searches that found nothing
   (`grep "Reminder" in core/** → 0 matches`). Anything you inferred rather than read is not a fact:
   if it changes the design, stop and ask Cata.
3. Write `plan.md` next to the spec from [plan-template.md](plan-template.md): modules touched, contract
   changes, storage schema and migrations, export/delete changes, platform code, test strategy, risks.
   Any new library or irreversible choice is listed under **Decisions needing an ADR**.
4. Fill the **AC coverage** table: every AC from the spec maps to the plan section and the task that
   delivers it. An AC with no task is a gap; fix the plan, don't drop the AC.
5. Ask the `architect` subagent to review `plan.md`. Apply its blocking findings; list the rest at the end
   of the plan.
6. Write `tasks.md` from [tasks-template.md](tasks-template.md). Each task is one PR: small, independently
   testable, naming the acceptance criteria it covers. Tests are part of each task, not a separate task.
   Order tasks so no task needs a later one; an AC belongs to the first task that can fully deliver it.
   The last task's "Done when" includes `/retro NNN`.
7. Show Cata the plan summary, the task list and any ADRs needed. After Cata confirms, create Issues:
   one Feature issue for the spec (if missing) and one issue per task. Create the `task` and `feature`
   labels first if `gh label list` doesn't show them. Then
   `gh issue create --title "<NNN> T<n>: <title>" --body "<task text + link to tasks.md>" --label task`.
   Don't copy spec text into issues; link to it. Write each issue number back into `tasks.md`.
