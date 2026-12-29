# 0027 – The user can share the problem report unencrypted

- Status: Accepted
- Date: 2026-12-29
- Decided by: Cata, from Claude's proposal; the exact constitution wording is approved by merging
- Model-sensitive: no
- Revisit when: a report turns out to hold something the user entered, or opt-in sharing (ADR-0017) is planned

## Context and problem

ADR-0013 lets the user export the on-device log by hand. Constitution 1 said that data moves only as an encrypted export file.
Spec 005 builds the screen that shares the log, so one of the two had to change.

## Options considered

1. **Plain text the user shares** – anyone who helps can read it. Cons: the app the user picks can read it too.
2. **An encrypted file, like an export** – fits the old wording. Cons: the passphrase has to travel with the file, so it protects
   little, and most testers would give up.
3. **No sharing** – nothing to change. Cons: bugs on other phones stay invisible, and ADR-0013 stays a promise.

## Decision

Option 1. The report is shown in full, and leaves only when the user taps share and confirms a warning. It never holds what the user entered.
Constitution 1 now names it next to the export file. Exports of addon data stay encrypted (ADR-0012), and ADR-0013 stays: no
crash SDK, and the app sends nothing by itself.

## Consequences

- Good: a tester's bug can be found without a cable and a debug build.
- Bad / accepted trade-offs: once shared, the report is out of the app's control.
- Follow-ups: spec 005. Reports go to Cata privately, not into public GitHub issues.

## Privacy impact

A report can show that an addon is used and when something in it failed, which for the bowel tracker is health data. So a
warning says so before every share (spec 005 AC-27), and deleting an addon's data deletes the log too (spec 005 AC-24).
