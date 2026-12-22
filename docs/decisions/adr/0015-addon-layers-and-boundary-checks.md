# 0015 – Layers inside an addon, naming, and cheap boundary checks

- Status: Accepted (2026-12-17, by Claude at Cata's request; already enforced by `scripts/check-architecture.sh`)
- Date: 2026-12-07
- Deciders: Claude, at Cata's request

## Context and problem

The constitution and CLAUDE.md fix the module rules (addons only talk to `core`), but not how code is
organised inside an addon. With four addons planned and more later, each one would otherwise grow its
own structure, and a developer reading the code would have to relearn it per addon. Rules that only
live in prose also drift: we want the important ones checked by a tool, without new dependencies
before the Gradle project exists.

## Options considered

1. **Do nothing** – each addon decides. Pros: no up-front rules. Cons: inconsistent addons, rules
   enforced only by review, hard for a newcomer.
2. **Package-by-feature with three layers per addon (`ui`, `domain`, `data`) plus `di` and
   `navigation`, dependencies pointing inward, and a grep-based import check** – Pros: the common
   Android/KMP layout, pure-Kotlin domain is easy to test, the check runs today in the edit hook and
   needs no library. Cons: some ceremony for very small addons; grep can't see everything (types used
   without an import, transitive leaks).
3. **Separate Gradle modules per layer (`addons/<id>/domain`, `…/data`, `…/ui`)** – Pros: the compiler
   enforces the layers. Cons: 3× the modules and build config for a solo project; slower builds.

## Decision

Option 2. The layout, the allowed imports per layer, the naming table and the "lint can't see this"
checklist live in `.claude/skills/architecture/SKILL.md`. `scripts/check-architecture.sh` checks the
import rules (addon → addon, core → addon, domain purity, data → ui, ui → data, platform imports in
`commonMain`, `GlobalScope`, `KoinComponent` outside `di/`). If an addon outgrows this, splitting it
into layer modules (option 3) stays possible without changing the rules.

## Consequences

- Good: every addon reads the same way; the template (`addons/_template`) shows the pattern; the most
  important rules fail fast in the editor.
- Bad / accepted trade-offs: the grep check is shallow. Richer checks (naming, annotations, "every
  `*ViewModel` exposes one `StateFlow`") need Konsist, see ADR-0016.
- Follow-ups: when the Gradle project exists, add `./scripts/check-architecture.sh` to the `check` job
  in `ci.yml` (Cata edits workflows), turn on `explicitApi()` for `core/*` in `build-logic`, and enable
  detekt's `UndocumentedPublicClass`/`UndocumentedPublicFunction` for `core/*`. `.editorconfig` uses
  `ktlint_official` style with 120-column lines.

## Privacy impact

None. Keeping storage types inside `data` makes it easier to see where personal data is stored.
