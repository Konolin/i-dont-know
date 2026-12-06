---
name: adr
description: Write an Architecture Decision Record in MADR format under docs/adr/. Use when Cata types /adr, or when a plan lists a decision needing an ADR (new dependency, contract change, storage or platform choice).
argument-hint: "<decision title>"
disable-model-invocation: true
allowed-tools: Read, Glob, Grep, Edit(docs/adr/**), WebSearch, WebFetch
---

# /adr

Record the decision: $ARGUMENTS

1. Read `docs/adr/` to find the next number (`NNNN`, 4 digits) and to check no existing ADR already
   covers this. If one does, propose superseding it instead.
2. If the decision is about a library: confirm with a web search that it publishes artifacts for Android
   **and** the iOS targets, check its licence, last release date, and that it makes no network calls
   (or that its network part can be left out). Note the version you checked and the date.
3. Write `docs/adr/NNNN-kebab-title.md` from [template.md](template.md). Keep it under one page.
   At least two options considered, including "do nothing" where it makes sense.
4. Status starts as `Proposed`. Only Cata changes it to `Accepted`.
5. If it supersedes an ADR, set the old one's status to `Superseded by NNNN`.
6. Update the index table in `docs/adr/README.md`.
