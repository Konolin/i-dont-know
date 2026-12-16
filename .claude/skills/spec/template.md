# NNN – <Feature name>

- Status: Draft | Ready for planning | Implemented
- Addon / module: <addons/x or core/y>
- Related: <issues, ADRs, other specs>

## Problem

<Who needs what and why, in 3–5 sentences.>

## User stories

- As <user>, I want <goal> so that <benefit>.

## Acceptance criteria (EARS)

- AC-1: WHEN … THE app SHALL …
- AC-2: IF … THEN THE app SHALL …

## Data classification

| Field | Class | Stored where | Export | Delete |
| --- | --- | --- | --- | --- |
| | normal / personal / health / financial / location / photo | table or file | yes | yes |

## User-facing text

Exact wording for messages the ACs mention, written with the `ui-design` skill's "Words on screen"
rules. English only for now; keys become `Res.string.<key>`.

| Key | Text | Used by |
| --- | --- | --- |
| `<addon>_<screen>_<what>` | | AC-n |

## Permissions and platform services

<Camera, notifications…; location only one-shot in the foreground (ADR-0018); the rationale text shown to the user; iOS vs Android differences.>

## Out of scope

-

## Open questions

1. <question>? – blocks: <AC or section>

## Reviewer notes

<spec-reviewer findings that were not applied, and why.>
