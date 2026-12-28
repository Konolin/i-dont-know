# Claude Code setup

What is in the repo, what you need to install once, and the one-time GitHub settings.

## In the repo

| Path | What |
| --- | --- |
| `CLAUDE.md` | Project memory: commands, module map, addon contract, hard rules, workflow |
| `.claude/settings.json` | Cheaper default model on the PC, permissions, hooks (fail closed), plugins, `ENABLE_CODE_SECURITY_REVIEW=0`. Not applied in claude.ai project threads (below) |
| `.claude/rules/` | Path-scoped rules for `addons/`, `core/`, UI, iOS and Gradle files |
| `.claude/skills/` | `/spec`, `/plan-tasks`, `/adr` (every decision type), `/verify` (runs the checks, also before each commit), `/new-addon`, `/retro`, `/learn`, `/address-review`, `pr-review` (CI only), `architecture`, `kmp-conventions`, `testing-kmp`, `ui-design` (reference) |
| `.claude/agents/` | `spec-reviewer`, `architect`, `test-writer`, `acceptance-reviewer`, `privacy-reviewer` subagents (Sonnet) |
| `.claude/hooks/` | 4 local gates, plus 2 helpers that subagents use (below) |
| `.claude/claude-security-guidance.md` | GDPR rules for the security-guidance plugin |
| `scripts/check-code-smells.sh` | Flags swallowed failures, `!!`, console logging and JVM-only APIs in `commonMain`; silence a deliberate line with `// smell-ok: <reason>`; runs per file in the edit hook |
| `scripts/check-tests.sh` | Flags tests that can't fail (no check, only not-null), mocking libraries, real waiting and ignored tests without a reason (DEC-0013); silence a deliberate line with `// test-ok: <reason>`; runs per file in the edit hook |
| `scripts/check-claude-setup.sh` | Checks skills, agents and `settings.json` still load |
| `scripts/check-offline.sh` | Fails if a network permission, library or API appears; with `--classpath` (CI) also if a library adds a component that other apps can open |
| `scripts/check-architecture.sh` | Fails on module/layer import violations (ADR-0015); runs per file in the edit hook |
| `scripts/check-input-safety.sh` | Fails on string-built SQL, unreviewed raw queries, WebView, deep links and exported components; runs per file in the edit hook |
| `scripts/check-room-schemas.sh` | Fails if a committed Room schema JSON was edited, renamed or deleted |
| `scripts/test-hooks.sh` | Tests the guard hooks and check scripts with known bypasses as fixtures; runs in CI |
| `docs/decisions/` | Every decision with its reasons: register, ADRs, other records, the model-review procedure |
| `.gitattributes`, `.editorconfig` | LF line endings, UTF-8, final newline; ktlint style for the IDE and the hook |
| `scripts/scaffold-addon.sh` | Copies `addons/_template` to a new addon (used by `/new-addon`) |
| `.github/workflows/` | `ci` (offline, all check scripts, hook tests, build, and a report of breaks no test noticed), `ios`, `android-smoke` (Maestro flows on an Android emulator: weekly, on Android changes, and by hand before a release; not a required check), `security` (dependency review, CodeQL for the workflows, zizmor), `scorecard` (weekly OpenSSF check of the repo), `claude`, `pr-review` |

### Learning loop

Every PR description ends with a **Learnings** section written by `/learn` ("None" is fine; the CI reviewer says when it
is missing). A claude.ai scheduled task runs `/retro` every Sunday morning. With at least 3 merged PRs it hasn't read, it
turns their learnings and review threads into small setup edits, removing as well as adding, in one `Retro: …` PR for Cata
to merge, and labels what it read `retro-done`. Nothing worth changing means no PR (DEC-0007). `/retro now` runs it
at any time. To turn it off, pause or delete the scheduled task "Weekly retro" in claude.ai.

### Where rules are enforced

Three layers, because no single one holds everywhere (DEC-0003):

1. **CI required checks** – `ci.yml` runs every `scripts/check-*.sh` and `scripts/test-hooks.sh`. This is
   the only layer that holds for every session, so it is the gate.
2. **`/verify`** – Claude runs the same checks before each commit and shows the output. Skills load in
   every kind of session.
3. **Hooks** – fast local tripwires on the PC. They **don't run in claude.ai project threads**: there
   Claude Code loads CLAUDE.md, rules, skills and agents, but not `.claude/settings.json` (hooks,
   permissions, `env`). To have them in a thread, run it as a Remote Control session on the PC.

Guard hooks fail closed: they block when jq/python3 is missing or the input can't be parsed, and
`settings.json` sets `"onFailure": "block"` so a crash or timeout blocks too. They are still regex
heuristics, not a sandbox.

### Hooks

| Hook | When | Does |
| --- | --- | --- |
| `protect-files.sh` | before Edit/Write and Bash | Denies secrets, keystores, Gradle wrapper, workflows, constitution; asks for `libs.versions.toml`, `build-logic/`, the hooks and settings. For Bash it catches the obvious shell writes (`>`, `sed -i`, `cp`, `mv`, `rm`, `git checkout --`) to the denied files; best effort, not a sandbox |
| `format-and-check.sh` | after Edit/Write of `.kt`/`.kts` | Flags hard-coded UI text in `src/*Main` (`Text("…")`, `contentDescription = "…"`; silence one line with `// i18n-ignore` and a reason) architecture-rule violations (`scripts/check-architecture.sh`), input-safety and code-smell hits (`scripts/check-input-safety.sh`, `scripts/check-code-smells.sh`), tests that can't fail (`scripts/check-tests.sh`), then `ktlint -F` the file; leftovers go back to Claude |
| `require-tests-on-commit.sh` | before `git commit` (also `git add … && git commit`, `-a`) | Denies commits changing `src/*Main` without `src/*Test`, unless the message has `[no-tests]` and a reason |
| `tests-before-stop.sh` | when Claude finishes | Runs unit tests of changed modules only; on failure Claude keeps working |

Subagent helpers (wired in the agents' frontmatter, because a subagent's `tools` list can't hold
patterns like `Bash(git diff*)`):

| Hook | Used by | Does |
| --- | --- | --- |
| `bash-allowlist.sh` | reviewers, `test-writer` | Allows only commands starting with the given prefixes, with no `;`, `&&`, pipes or redirects |
| `path-allowlist.sh` | `test-writer` | Allows edits only under test source sets, `core/testing/` and `maestro/` |

`scripts/test-hooks.sh` tests each of them, including the bypasses found in the December 2026 audit;
add a case whenever you find a new way around one.

## Install once on your PC (all free)

1. Claude Code (logged in with Claude Pro).
2. **Git for Windows** (Claude Code runs hooks with Git Bash on Windows).
3. **jq** – the hooks read their input with it (`winget install jqlang.jq`); python3 also works as a fallback.
4. Optional: the **ktlint** CLI for the format hook, from its [releases](https://github.com/pinterest/ktlint/releases)
   (it isn't in winget). Without it the hook skips formatting and CI still runs ktlint.
5. JDK 21 and the Android SDK. Cata uses VS Code with the SDK command-line tools; Android Studio with the Kotlin
   Multiplatform plugin also works and adds previews and a debugger.
6. Plugins: settings.json enables the plugins marked **on** in the table below, from the official
   marketplace; accept the prompt on first start, or run `/plugin install <name>@claude-plugins-official`.
   `kotlin-lsp` also needs JetBrains' `kotlin-lsp` binary; `claude-security` needs `python3`.
7. `gh` CLI, logged in (`gh auth login`); the skills use it for issues.

Personal tweaks go in `.claude/settings.local.json` (git-ignored).

## Plugins

Reviewed 16 Dec 2026 (DEC-0006). `.claude/settings.json` only controls plugins on the PC. claude.ai project
threads load the plugins enabled for the account at https://claude.ai/customize/plugins, so turn the "off" ones
off there too; each adds its skills to every thread's context.

| Plugin | Status | Why |
| --- | --- | --- |
| `kotlin-lsp`, `security-guidance` | on | Type errors while editing; GDPR guidance (`.claude/claude-security-guidance.md`) |
| `claude-security` | on | `/claude-security` → scan changes, on full-tier tasks only (heavy). Once the app has code, `/claude-security:threat-model` |
| `code-review`, `commit-commands` | off | `/code-review` is built into Claude Code; commits need no plugin. |
| `frontend-design`, `skill-creator` | on for the account | Cata's choice (28 Dec 2026), at claude.ai, not in `settings.json`. For this app's screens the `ui-design` skill wins where the two disagree |
| `hookify`, `pr-review-toolkit`, `plugin-dev` | off | Useful ideas are already in our scripts and skills |
| `ralph-loop` | off | Fights the Stop hook and can burn a day's Pro limit unattended |

## One-time GitHub settings

1. **Secret** `CLAUDE_CODE_OAUTH_TOKEN`: run `claude setup-token`, add it under Settings → Secrets and
   variables → Actions. Install the [Claude GitHub App](https://github.com/apps/claude) on this repo.
2. **Ruleset on `main`** (Settings → Rules → Rulesets): require a PR, require status checks `offline`,
   `checks`, `check`, `ios`, `dependency-review`, `zizmor`; block force pushes; require linear history.
3. **Security** (Settings → Code security): enable the **Dependency graph** (the `dependency-review` check
   fails until it is on), Dependabot alerts, secret scanning and push protection.
4. **Projects**: create a board for the Feature and Task issues.

## Using Claude on GitHub

- **Independent review** (`pr-review.yml`, skill `pr-review`): when one of your PRs is marked **ready for
  review** (or opened as non-draft). A fresh Claude in CI reviews the diff against the task's ACs,
  `CLAUDE.md`, the architecture and kmp-conventions rules and privacy. It posts up to 10 inline comments
  and one "Independent review" summary, as `github-actions[bot]`. It doesn't share the authoring
  session's context, which is the point: it catches what the author talked itself into.
  - Runs once per PR. Add the `re-review` label for another run; the workflow removes the label after.
  - Only for PRs you (or Claude on your behalf, which shows as you) opened from a branch in this repo,
    and only when you are the one who marked it ready or added the label. No fork PRs, no Dependabot,
    no `pull_request_target`. Read-only contents, `pull-requests: write`, no secret but the OAuth token.
  - The author answers every comment with `/address-review` (fix, or reply with a reason) before you merge.
  - Sonnet, 30 turns max, 20 min timeout: roughly one review's worth of your Pro limit per PR.
- `@claude <request>` on an issue or PR gets interactive help.
- Both use your Pro limits. Nothing runs automatically on every push.
