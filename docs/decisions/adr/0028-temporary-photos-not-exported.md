# 0028 – Photos and clips that delete themselves may stay out of the export

- Status: Accepted
- Date: 2026-12-29
- Decided by: Cata, from Claude's proposal
- Model-sensitive: no
- Revisit when: an addon keeps photos for good; users ask to take proof to a new phone

## Context and problem

Constitution 2 gives every addon a complete export. The leaving-home addon (spec 004) keeps photos and short clips that show the oven was off. They
delete themselves after 7 days, or after 1 or 30 if the user picks that.

## Options considered

1. **Leave them out and say so** – small files, and pictures of the home stay in one place. Cons: the export isn't complete, and proof doesn't move to a new phone.
2. **Export them too** – complete. Cons: files too large for the 20 MB import limit of spec 002, for pictures that are gone within days, and
   a copy in the export file would outlive the time after which the app promises to delete them.
3. **Let the user choose at each export** – complete for those who want it. Cons: the same large files, and one more question in a rare step.

## Decision

Option 1. Constitution 2 now ends with: "Photos and clips that delete themselves may be left out of the export if the app says so." It covers only pictures
with an end date that the app deletes by itself. Photos an addon keeps for good belong in its export.

## Consequences

- Good: exports stay small, and "deleted after 7 days" is true for every copy the app makes.
- Bad / accepted trade-offs: someone who changes phones loses the proof of the last days; the checks themselves move.
- Follow-ups: spec 004 shows `leaving_export_note` in the export dialog; a small addition to the addon contract (ADR-0020) carries that text.

## Privacy impact

Fewer copies of photos of the home. The user can't take these photos out of the app, which the export dialog says before the export.
