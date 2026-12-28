---
name: verify
description: Run the project's pass/fail checks on the current changes and show the commands with their output. Use before every commit, before saying a task is done, and when asked to check, verify or test the work.
allowed-tools: Read, Glob, Grep, Bash(./gradlew *), Bash(./scripts/check-*), Bash(./scripts/test-hooks.sh*), Bash(git status*), Bash(git diff*)
---

# /verify

The same checks CI runs (DEC-0003). Hooks don't run in claude.ai project threads, so there this is the only
check before a push.

1. See what changed: `git status --short` and `git diff --name-only origin/main...HEAD` plus uncommitted files.
2. Run every step that applies, in this order, and stop to fix the first failure before going on:

   | Changed | Run |
   | --- | --- |
   | anything | `./scripts/check-offline.sh` |
   | `*.kt`, manifests, `res/xml/`, `Info.plist`, Swift | `./scripts/check-architecture.sh`, `./scripts/check-input-safety.sh`, `./scripts/check-code-smells.sh` (with the changed files as arguments) |
   | test files (`src/*Test/`, `core/testing/`) | `./scripts/check-tests.sh` (with the changed files as arguments) |
   | Room entities, databases or `schemas/` | `./scripts/check-room-schemas.sh` |
   | `.claude/**`, `scripts/**` | `./scripts/check-claude-setup.sh` and `./scripts/test-hooks.sh` |
   | Kotlin or Gradle files, once `gradlew` exists | the changed modules' tests (`./gradlew :<module>:jvmTest`), then `./gradlew check` before the PR |
   | `domain` code or its tests, once `gradlew` exists | `./gradlew :<module>:mutationTest`: add the missing case for each unnoticed break in the changed lines, or say why it doesn't matter |
   | `iosMain` code, once `gradlew` exists | `./gradlew :<module>:compileTestKotlinIosSimulatorArm64` type-checks it; nothing runs it until release 1 is developed (DEC-0014) |

3. Report evidence, not a claim: for each step, the exact command and the last lines of its output
   (pass line or the failures). Never write "all tests pass" without the output that shows it.
4. If a check can't run here (no Android SDK, no network for Gradle), say which one and why, and
   leave it to CI. Don't skip or weaken a check, a test or an assertion to get a pass.
