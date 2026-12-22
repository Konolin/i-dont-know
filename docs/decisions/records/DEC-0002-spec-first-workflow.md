# DEC-0002 – Spec-first workflow with EARS acceptance criteria

- Type: process
- Status: Accepted (amended 2026-12-17: lighter process until the walking skeleton exists)
- Date: 2026-12-06
- Decided by: Cata; amendment by Claude, at Cata's request
- Model-sensitive: yes – assumes the model drifts from intent without a written, testable spec, and
  that a separate reviewer is needed to check code against it
- Revisit when: after feature 001 ships (measure how many ACs caught real bugs vs. cost to write);
  when a new model generation ships

## Context

Constitution principle 5: behaviour is specified with testable EARS criteria before it is built. By
2026-12-16 the project had 130 acceptance criteria across 3 specs, 18 ADRs and 19 planned tasks, and
no compiled code. Independent assessments in 2025-26 (Thoughtworks Radar "Assess"; Böckeler on
martinfowler.com) found spec-driven tools useful for intent but heavy for small work, with long
specs that are tedious to review.

## Options considered

1. **Keep the full workflow for everything** – most rigour; most cost; process outruns product.
2. **Drop specs** – fastest; loses the written intent that keeps an AI implementer on track.
3. **Keep specs for features, but build the walking skeleton (000 T1) first under a light process**
   (plan mode, implement, one reviewer: the standard tier of DEC-0004) and size specs to the feature.

## Decision and justification

Option 3. Specs stay the source of truth for behaviour, but every hook and check was written for code
nobody had compiled. Real build output turns those guesses into verified rules, so the skeleton comes
before more process. Specs should stay short enough for Cata to read in one sitting.

## Consequences

- Good: process gets tested against real code early.
- Bad / accepted trade-offs: T1 runs with fewer reviewers than later tasks.
- Follow-ups: no new skills, agents or ADRs until T1 merges, except those T0 already plans.
