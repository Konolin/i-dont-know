---
name: adr
description: Record a decision under docs/decisions/ - an ADR for architecture, a library, the addon contract, storage or platform choices; a DEC record for process, AI setup, tooling, product, compliance or release choices - and add it to the decision register. Use when Cata types /adr, when a plan lists a decision needing an ADR, or when Cata delegates a choice ("you decide", "make the best decision").
argument-hint: "<decision title>"
allowed-tools: Read, Glob, Grep, Edit(docs/decisions/**), WebSearch, WebFetch
---

# /adr

Record the decision: $ARGUMENTS

1. Read `docs/decisions/register.md` and check no existing record already covers this. If one does,
   propose superseding it instead.
2. Pick the kind:
   - architecture, a new library, the addon contract, storage, platform → ADR in `docs/decisions/adr/`,
     next free `NNNN` (4 digits; the register says which numbers are reserved), from [template.md](template.md);
   - anything else → `docs/decisions/records/DEC-NNNN-kebab-title.md`, from
     `docs/decisions/records/template.md`.
3. If the decision is about a library: confirm with a web search that it publishes artifacts for Android
   **and** the iOS targets, check its licence, last release date, and that it makes no network calls
   (or that its network part can be left out). Note the version you checked and the date.
   Then compile a small sketch of its use for JVM and iOS in a throwaway project and say in the record what ran:
   only the build showed that Compose refuses a `compileSdk` below 37.1 (#39).
4. Keep it under one page. At least two options, including "do nothing" where it makes sense. Say who
   decided, whether it is **model-sensitive** (rests on what today's AI can or can't do, and which
   assumption), and a concrete **revisit when** trigger (`docs/decisions/README.md`).
5. Status starts as `Proposed`. Only Cata changes it to `Accepted`, unless Cata delegated the choice in
   this session: then write `Accepted`, `Decided by: Claude, at Cata's request`, and say so in the PR.
6. If it supersedes a record, set the old one's status to `Superseded by <id>`; never rewrite the old one.
   A correction that keeps the decision is a dated `## Amendment` in the same file.
7. Add or update its row in `docs/decisions/register.md` (and the ADR index in
   `docs/decisions/adr/README.md` for an ADR).
