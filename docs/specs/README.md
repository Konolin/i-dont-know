# Specs

One folder per feature: `NNN-short-name/` with `spec.md`, then `plan.md` and `tasks.md`.

- `/spec <idea>` writes `spec.md` (EARS acceptance criteria, data classification, open questions).
- Cata answers the open questions.
- `/plan-tasks NNN` writes `plan.md` and `tasks.md` and creates GitHub Issues that link back here.
- If behaviour changes in a PR, the spec changes in the same PR.

The first spec is `000-addon-platform`: the Addon contract, registry, capabilities and export/delete,
implemented with one trivial "hello" addon that becomes `addons/_template`.
