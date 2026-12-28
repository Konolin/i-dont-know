# 0026 – PIT for mutation testing of domain code

- Status: Accepted
- Date: 2026-12-28
- Decided by: Cata, from Claude's proposal
- Model-sensitive: yes – assumes AI-written tests need an independent check that they can fail
- Revisit when: PIT stops reading the current Kotlin's bytecode; a mutation tool with multiplatform support appears

## Context and problem

Coverage can't tell a test that checks something from one that only runs the code (DEC-0013). Mutation testing can: it breaks
the code in small ways and reports the breaks no test noticed.

## Options considered

1. **Nothing, rely on review** – no tool; reviewers judge by reading, and miss boundaries.
2. **PIT command line** (`org.pitest:pitest-command-line` 1.31.1, Apache-2.0) – mature, works on JVM bytecode, so it covers `commonMain`
   through the test-only `jvm()` target (ADR-0022). Tried on 2026-12-28 with Kotlin 2.5.0: 55 breaks in 8 seconds.
3. **PIT's Gradle plugin** – its [README](https://github.com/szpak/gradle-pitest-plugin/blob/master/README.md) covers only plain Java modules.
4. **PIT with Arcmutate's Kotlin plugin** – fewer meaningless breaks; paid.

## Decision

Option 2. A `mutationTest` task in `build-logic` for every shared module, limited to `domain` packages (`-Pmutate=` picks other
classes) and without flow tests, which would take minutes. Survivors never fail the build (a failing test does), and it isn't part of `check`.
PIT has no iOS version; that rule is for app dependencies, and this is a build tool that never ships.

## Consequences

- Good: shows missing boundary and failure cases by file and line.
- Bad / accepted trade-offs: some breaks are meaningless in Kotlin (generated null checks, data class getters), so a person or
  Claude judges the list; `iosMain` and `androidMain` code isn't covered.
- Don't point `-Pmutate` at code that deletes files: a broken path could delete something outside the test's directory.
- Follow-ups: CI shows the list on each PR (own PR, right after this one).

## Privacy impact

None. A build tool, never part of the app. It reads compiled classes and writes a report into `build/`.
