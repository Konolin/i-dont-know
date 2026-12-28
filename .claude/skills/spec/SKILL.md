---
name: spec
description: Turn an idea for a feature or addon into docs/specs/NNN-name/spec.md with user stories, EARS acceptance criteria, data classification and open questions. Use when Cata asks for a spec or describes a new feature to build.
argument-hint: "<idea in a sentence or two>"
allowed-tools: Read, Glob, Grep, Edit(docs/specs/**), WebSearch
---

# /spec

Write a specification for: $ARGUMENTS

## Steps

1. Read `docs/constitution.md` and existing specs in `docs/specs/` so you don't duplicate one.
2. Pick the next number: highest `docs/specs/NNN-*` + 1, zero-padded to 3 digits. Name the folder
   `NNN-short-kebab-name`.
3. Copy [template.md](template.md) to `docs/specs/NNN-name/spec.md` and fill it in.
4. Acceptance criteria use EARS, one behaviour per line, each testable on its own:
   - Ubiquitous: `THE <system> SHALL <response>`
   - Event: `WHEN <trigger> THE <system> SHALL <response>`
   - State: `WHILE <state> THE <system> SHALL <response>`
   - Unwanted: `IF <condition> THEN THE <system> SHALL <response>`
   - Optional: `WHERE <feature is included> THE <system> SHALL <response>`
   Number them `AC-1`, `AC-2`, … so tests can name them.
5. Data classification: list every field the feature stores, and every fact it
   derives and shows outside its own screens ("done today"), its class (normal / personal / health /
   financial / location / photo) and how export and delete cover it.
6. Privacy check: confirm nothing leaves the device. If the idea seems to need the network, sync or a
   cloud service, write that as an open question instead of designing it.
7. User-facing text: put the exact wording of every message the ACs mention (errors, confirmations,
   empty states, permission rationale) in the **User-facing text** table, with a proposed resource key.
   Follow the `ui-design` skill's "Words on screen": the user's words, buttons that say what happens,
   errors that say what to do next.
   Code and tests match this wording word for word.
8. Put every assumption you made into **Open questions**, each with what it blocks. Don't invent
   answers to them. No `TBD` or `TODO` anywhere else: a section that doesn't apply says "None" and why.
9. Ask the `spec-reviewer` subagent to review the spec. Fix its blocking findings that don't need
   Cata's input; turn the rest into open questions. Don't argue with a finding silently: either fix it
   or list it under "Reviewer notes" at the end of the spec with the reason.
10. Stop. Show Cata the open questions and ask for answers. Do not write a plan or code. Once they are
    answered, set the spec's Status to `Ready for planning`.
