---
name: spec
description: Turn an idea for a feature or addon into docs/specs/NNN-name/spec.md with user stories, EARS acceptance criteria, data classification and open questions. Use when Cata types /spec.
argument-hint: "<idea in a sentence or two>"
disable-model-invocation: true
allowed-tools: Read, Glob, Grep, Edit(docs/specs/**), WebSearch
---

# /spec

Write a specification for: $ARGUMENTS

Best run with `/model opusplan` (Opus plans, Sonnet executes).

## Steps

1. Read `docs/constitution.md`, `CLAUDE.md` and existing specs in `docs/specs/` so you don't duplicate one.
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
5. Data classification: list every field the feature stores, its class (normal / personal / health /
   financial / location / photo) and how export and delete cover it.
6. Privacy check: confirm nothing leaves the device. If the idea seems to need the network, sync or a
   cloud service, write that as an open question instead of designing it.
7. Put every assumption you made into **Open questions**. Don't invent answers to them.
8. Stop. Show Cata the open questions and ask for answers. Do not write a plan or code.
