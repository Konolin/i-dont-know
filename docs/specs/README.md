# Specs

One folder per feature: `NNN-short-name/` with `spec.md`, then `plan.md` and `tasks.md`.

- `/spec <idea>` writes `spec.md` (EARS acceptance criteria, data classification, open questions).
- Cata answers the open questions.
- `/plan-tasks NNN` writes `plan.md` and `tasks.md` and creates GitHub Issues that link back here: one
  Feature issue per spec, one sub-issue per task, with "blocked by" links in the task order. Agents pick
  any open task issue that nothing blocks; one issue = one PR.
- If behaviour changes in a PR, the spec changes in the same PR.

The first spec is `000-addon-platform`: the app shell (Home, Addons, Settings), the Addon contract, registry,
capabilities and export/delete. The first real addon is `001-bowel-tracker`; a trivial "hello" addon can
still become `addons/_template`.
