# DEC-0011 – No licence for now

- Type: product
- Status: Superseded by DEC-0015
- Date: 2026-12-28
- Decided by: Cata
- Model-sensitive: no
- Revisit when: someone asks to reuse the code, or a second contributor joins

## Context

The repository is public (ADR-0002) and had no licence and no statement about it. Without a licence, others may read the
code on GitHub but have no permission to reuse it.

## Options considered

1. **No licence** – keeps every option open. Con: nobody can legally reuse or build on the code.
2. **Apache 2.0** – anyone can reuse it. Con: copies already taken stay licensed.
3. **GPL 3.0** – reuse only with published source. Con: outside contributions could complicate App Store release.

## Decision and justification

Option 1: a licence can be added at any time, but one that was given can't be taken back. The README says so.

## Consequences

- Good: nothing is given away by accident.
- Bad / accepted trade-offs: no outside reuse.
- Follow-ups: before accepting outside contributions, choose a licence.
