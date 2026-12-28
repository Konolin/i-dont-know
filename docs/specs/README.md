# Specs

One folder per feature: `NNN-short-name/` with `spec.md`, then `plan.md` and `tasks.md`.

- `/spec <idea>` writes `spec.md` (EARS acceptance criteria, data classification, open questions).
- Cata answers the open questions.
- `/plan-tasks NNN` writes `plan.md` and `tasks.md` and creates GitHub Issues that link back here: one
  Feature issue per spec, one sub-issue per task, with "blocked by" links in the task order. Agents pick
  any open task issue that nothing blocks; one issue = one PR.
- If behaviour changes in a PR, the spec changes in the same PR.

iOS parts of specs, plans and tasks wait until release 1 is fully developed: [ios-later.md](ios-later.md) (DEC-0014).

The first spec is `000-addon-platform`: the app shell (Home, Addons, Settings), the Addon contract,
capabilities and export/delete. The first real addon is `001-bowel-tracker`. Task 000 T6 builds
`addons/_template`, which `/new-addon` copies.
