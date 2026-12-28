# 0016 – Konsist for architecture tests

- Status: Accepted (2026-12-17, by Claude at Cata's request; adopt when the Gradle project exists and Konsist supports Kotlin 2.5, otherwise revisit)
- Date: 2026-12-07
- Deciders: Claude, at Cata's request

## Context and problem

ADR-0015 checks module and layer boundaries with a grep over imports. Some rules need to understand
the code: naming (`*ViewModel` only in `ui`, `*Entity` only in `data`), "every `Addon` implementation
lives in the addon root package", "every `*Repository` interface in `domain` has a `Fake*` for tests",
"no public mutable state in ViewModels". In Java projects ArchUnit does this; it works on JVM bytecode
and doesn't fit Kotlin Multiplatform common code well.

## Options considered

1. **Do nothing beyond ADR-0015** – Pros: no dependency. Cons: naming and structural rules stay
   review-only.
2. **Konsist** (`com.lemonappdev:konsist`, Apache-2.0) – analyses Kotlin source files, so it covers
   `commonMain`, `androidMain` and `iosMain` alike; tests are plain JUnit/kotlin.test tests in one JVM
   test source set. Checked 2026-12-07: the README installs `1.0.0-beta.1`; the author's last release
   note (0.18.0) added Kotlin 2.4 support, so Kotlin 2.5 support must be confirmed before adoption.
   Actively maintained, stable 1.0 planned for Q1 2027, documented as field-tested on KMP projects.
   Test-only, never shipped in the app, no network calls.
3. **ArchUnit** – mature, but bytecode-based and JVM-only, so it can't see `commonMain` as such or
   `iosMain` at all.
4. **detekt custom rules** – detekt is already in the stack, but writing custom rules is far more work
   than Konsist tests and they're harder for a reader to follow.

## Decision

Konsist, in a JVM test source set of a small `:architecture-tests` module (or `composeApp`'s JVM tests),
once the Gradle project exists and Kotlin 2.5 support is confirmed. It complements, not replaces,
`scripts/check-architecture.sh`, which stays as the fast editor check.

## Consequences

- Good: rules from the `architecture` skill become executable tests that fail `./gradlew check`, with
  readable test names a developer can look up.
- Bad / accepted trade-offs: pre-1.0 API may change; one more test-only dependency to keep updated.
- Follow-ups: add the version to `gradle/libs.versions.toml`; first tests: layer imports, naming
  suffixes per layer, one `Addon` per addon module, ViewModels expose `StateFlow` only.

## Privacy impact

None. Test-only dependency, never part of the app binary, makes no network calls.

## Note 2026-12-22

Konsist 0.18.1 and 1.0.0-beta.1 both parsed ordinary code in a Kotlin 2.5.0 build, although they embed the 2.4.21
compiler; syntax new in 2.5 is untested. (2026-12-28: the "every repository has a fake" example is dropped, DEC-0013.) The condition is met once there is code worth checking, after 000 T6.
