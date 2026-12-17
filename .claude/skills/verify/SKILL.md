---
name: verify
description: Run the project's pass/fail checks on the current changes and show the commands with their output. Use before every commit, before saying a task is done, and when asked to check, verify or test the work. Claude Code also runs a project skill named verify before each commit.
allowed-tools: Read, Glob, Grep, Bash(./gradlew *), Bash(./scripts/check-*), Bash(./scripts/test-hooks.sh*), Bash(git status*), Bash(git diff*)
---

# /verify

These are the same checks CI runs as required status checks (DEC-0003). Hooks may not run in this
session (claude.ai project threads skip `.claude/settings.json`), so this skill is how the rules get
checked before a push.

1. See what changed: `git status --short` and `git diff --name-only origin/main...HEAD` plus uncommitted files.
2. Run every step that applies, in this order, and stop to fix the first failure before going on:

   | Changed | Run |
   | --- | --- |
   | anything | `./scripts/check-offline.sh` |
   | `*.kt`, manifests, `Info.plist`, Swift | `./scripts/check-architecture.sh`, `./scripts/check-input-safety.sh`, `./scripts/check-code-smells.sh` (with the changed files as arguments) |
   | Room entities, databases or `schemas/` | `./scripts/check-room-schemas.sh` |
   | `.claude/**`, `scripts/**` | `./scripts/check-claude-setup.sh` and `./scripts/test-hooks.sh` |
   | Kotlin or Gradle files, once `gradlew` exists | the changed modules' tests (`./gradlew :<module>:jvmTest`), then `./gradlew check` before the PR |
   | iOS-only code | nothing local runs it (no Mac, ADR-0003); say that `ios.yml` will check it in CI |

3. Report evidence, not a claim: for each step, the exact command and the last lines of its output
   (pass line or the failures). Never write "all tests pass" without the output that shows it.
4. If a check can't run here (no Android SDK, no network for Gradle), say which one and why, and
   leave it to CI. Don't skip or weaken a check, a test or an assertion to get a pass.
