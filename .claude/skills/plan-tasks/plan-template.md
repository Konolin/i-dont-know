# NNN – Plan

Spec: [spec.md](spec.md)

## Context

Facts found before planning, each with its source. No opinions here.

- `path/to/File.kt:10-25` – <what it does that matters for this plan>
- Searches with no results: `grep "<term>" in <scope> → 0 matches`

## AC coverage

| AC | Plan section | Task |
| --- | --- | --- |
| AC-1 | Storage | T1 |

## Modules touched

| Module | Change |
| --- | --- |

## Addon contract changes

None / <describe; this needs Cata's approval>

## Storage

The addon's own Room database: entities, columns, indices, migration from version N to N+1.

## Export and delete

How every new table/file is included in `export()` and `deleteAllData()`.

## Platform code

Android and iOS implementations behind which `core` interface. Permission flows.

## Test strategy

Levels as in the `testing-kmp` skill; each AC once, at the lowest level that can catch its failure.

- Logic, storage and screen states: <ACs per level>
- Flow tests: one row per user journey, and per failure that could lose data

| Flow test | Steps, ending in what is checked after a restart | ACs | Task |
| --- | --- | --- | --- |

- Device smoke (Maestro): <1 or 2 journeys that need the installed app>
- Faked, and why: <phone features only>

## Risks

## Decisions needing an ADR

## Architect review notes
