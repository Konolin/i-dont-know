# Claude Code setup

What is in the repo, what you need to install once, and the one-time GitHub settings.

## In the repo

| Path | What |
| --- | --- |
| `CLAUDE.md` | Project memory: commands, module map, addon contract, hard rules, workflow |
| `.claude/settings.json` | Sonnet default, permissions, hooks, plugins, `ENABLE_CODE_SECURITY_REVIEW=0` |
| `.claude/rules/` | Path-scoped rules for `addons/`, `core/`, iOS and Gradle files |
| `.claude/skills/` | `/spec`, `/plan-tasks`, `/adr`, `/new-addon`, `/retro` (typed only), `/learn`, `/address-review`, `pr-review` (CI only), `architecture`, `kmp-conventions`, `testing-kmp`, `ui-design` (reference) |
| `.claude/agents/` | `spec-reviewer`, `architect`, `test-writer`, `acceptance-reviewer`, `privacy-reviewer` subagents (Sonnet) |
| `.claude/hooks/` | 4 local gates, plus 2 helpers that subagents use (below) |
| `.claude/claude-security-guidance.md` | GDPR rules for the security-guidance plugin |
| `scripts/check-code-smells.sh` | Flags swallowed failures, `!!`, console logging and JVM-only APIs in `commonMain` (below); runs per file in the edit hook |
| `scripts/check-claude-setup.sh` | Checks skills, agents and `settings.json` still load; `/retro` runs it |
| `scripts/check-offline.sh` | Fails if a network permission, library or API appears |
| `scripts/check-architecture.sh` | Fails on module/layer import violations (ADR-0015); runs per file in the edit hook |
| `.gitattributes`, `.editorconfig` | LF line endings, UTF-8, final newline; ktlint style for the IDE and the hook |
| `scripts/scaffold-addon.sh` | Copies `addons/_template` to a new addon (used by `/new-addon`) |
| `.github/workflows/` | `ci`, `ios`, `security`, `claude`, `pr-review` |

### Learning loop

The setup improves itself per feature, through the normal PR review:

1. During a feature, `/learn` appends what worked, what didn't, Cata's corrections and the subagents'
   **Learnings** to `.claude/learnings/NNN.md`. The folder is git-ignored: the notes stay on your
   machine across the feature's task branches and never reach `main`. (Cloud sessions lose them when
   the container goes away; run `/retro` from your PC.)
2. In the feature's last task, `/retro NNN` decides per learning (apply / merge / drop / ask), makes
   the smallest edits to skills, agents, rules or CLAUDE.md, puts a table under **Claude setup
   changes** in that PR, and deletes the notes.
3. You review those edits with the feature. Hooks still deny the constitution, workflows and Gradle
   wrapper and ask before hooks or `settings.json` change, so `/retro` lists those as questions.

### Hooks

| Hook | When | Does |
| --- | --- | --- |
| `protect-files.sh` | before Edit/Write and Bash | Denies secrets, keystores, Gradle wrapper, workflows, constitution; asks for `libs.versions.toml`, `build-logic/`, the hooks and settings. For Bash it catches the obvious shell writes (`>`, `sed -i`, `cp`, `mv`, `rm`, `git checkout --`) to the denied files; best effort, not a sandbox |
| `format-and-check.sh` | after Edit/Write of `.kt`/`.kts` | Flags hard-coded UI text in `src/*Main` (`Text("…")`, `contentDescription = "…"`; silence one line with `// i18n-ignore` and a reason) architecture-rule violations (`scripts/check-architecture.sh`), input-safety and code-smell hits (`scripts/check-input-safety.sh`, `scripts/check-code-smells.sh`), then `ktlint -F` the file; leftovers go back to Claude |
| `require-tests-on-commit.sh` | before `git commit` (also `git add … && git commit`, `-a`) | Denies commits changing `src/*Main` without `src/*Test`, unless the message has `[no-tests]` and a reason |
| `tests-before-stop.sh` | when Claude finishes | Runs unit tests of changed modules only; on failure Claude keeps working |

Subagent helpers (wired in the agents' frontmatter, because a subagent's `tools` list can't hold
patterns like `Bash(git diff*)`):

| Hook | Used by | Does |
| --- | --- | --- |
| `bash-allowlist.sh` | reviewers, `test-writer` | Allows only commands starting with the given prefixes, with no `;`, `&&`, pipes or redirects |
| `path-allowlist.sh` | `test-writer` | Allows edits only under test source sets, `core/testing/` and `maestro/` |

Test each once by asking Claude to break the rule (edit a workflow, commit code without tests, …).

### Code smells

`scripts/check-code-smells.sh` catches patterns that compile and pass tests but break a rule quietly.
They can have false positives, so a deliberate line is silenced with `// smell-ok: <reason>`. Tests are
not checked.

| Rule | Flags | Why |
| --- | --- | --- |
| `swallowed-failure` | empty `catch`, `catch (e: Exception/Throwable)`, `runCatching {` | Failures must reach the user or the log; `runCatching` eats coroutine cancellation |
| `non-null-assertion` | `!!` | Only allowed in tests |
| `jvm-only-in-common` | `java.time/io/util`, `synchronized`, `System.currentTimeMillis`, `Dispatchers.*` in `commonMain` | Breaks iOS, which only CI builds; dispatchers are injected |
| `console-logging` | `println`, `print`, `Log.d`, `NSLog`, `printStackTrace` | Logs go through Kermit and never carry user content |

`/learn` and `/retro` propose a new rule here when a mistake is a pattern a regex can see.

## Install once on your PC (all free)

1. Claude Code (logged in with Claude Pro).
2. **Git for Windows** (Claude Code runs hooks with Git Bash on Windows).
3. **jq** – the hooks read their input with it (`winget install jqlang.jq`); python3 also works as a fallback.
4. **ktlint** CLI for the format hook (`winget install pinterest.ktlint` or the release jar). Without it the
   hook does nothing and CI still runs ktlint.
5. JDK 21 and Android Studio (or IntelliJ IDEA) with the Kotlin Multiplatform plugin.
6. Plugins: settings.json enables the plugins marked **on** in the table below, from the official
   marketplace; accept the prompt on first start, or run `/plugin install <name>@claude-plugins-official`.
   `kotlin-lsp` also needs JetBrains' `kotlin-lsp` binary; `claude-security` needs `python3`.
7. `gh` CLI, logged in (`gh auth login`); the skills use it for issues.

Personal tweaks go in `.claude/settings.local.json` (git-ignored).

## Plugins

Reviewed 16 Dec 2026. "On" means enabled for everyone in `.claude/settings.json`; "adopted" means the
plugin's useful ideas were rewritten into our own files for Kotlin, offline and the Pro limit, and the
plugin itself stays off so it doesn't add generic advice or Opus-priced agents to every session.

| Plugin | Status | What we use and where |
| --- | --- | --- |
| `kotlin-lsp`, `security-guidance`, `code-review`, `commit-commands` | on | As before: LSP, GDPR guidance (`.claude/claude-security-guidance.md`), `/code-review`, commit commands |
| `hookify` | adopted | Its idea (catch a bad pattern while it's written) is `scripts/check-code-smells.sh` in our edit hook. The plugin itself stays off: its warnings go to the user's screen as a system message, which Claude may not see, while our hook's output reliably goes back to Claude |
| `claude-security` | on | `/claude-security` → scan changes, before the PR of a task that touches export/import, crypto, storage paths or permissions (CLAUDE.md workflow). Multi-agent and heavy on the Pro limit, so only those. `/claude-security:threat-model` once the app has code, to write `.claude-security/threat-model.md` that scans read. Its GitHub Action needs a paid API key, so it isn't used; reports are git-ignored so a finding is never published |
| `frontend-design` | adopted | Its design method and copy rules, rewritten for Compose Multiplatform and Material 3, are the `ui-design` skill (offline fonts, theme tokens in `core/ui`, previews and screenshots instead of a browser) |
| `pr-review-toolkit` | adopted | Silent-failure and type-design rules are in `kmp-conventions` (Errors, Types) and the `architecture` checklist; test-quality and comment-accuracy checks are in `acceptance-reviewer` and `pr-review`. Its agents assume JS/React and two run on Opus |
| `skill-creator`, `plugin-dev` | adopted | Their validation rules are `scripts/check-claude-setup.sh`; their writing advice (descriptions say when to use, reasons over capitals, detail in sibling files) is in `/retro`. Install them personally if you want their eval loop for a skill that keeps not triggering |
| `ralph-loop` | off | Loops a prompt until a promise appears. It would fight `tests-before-stop.sh` (both are Stop hooks) and can burn a day's Pro limit unattended. If you try it for a mechanical job, enable it in `settings.local.json` and always pass `--max-iterations 5` or less and a completion promise tied to `./gradlew check` passing |

## One-time GitHub settings

1. **Secret** `CLAUDE_CODE_OAUTH_TOKEN`: run `claude setup-token`, add it under Settings → Secrets and
   variables → Actions. Install the [Claude GitHub App](https://github.com/apps/claude) on this repo.
2. **Ruleset on `main`** (Settings → Rules → Rulesets): require a PR, require status checks `offline`,
   `check`, `ios`, `dependency-review`; block force pushes; require linear history.
3. **Security** (Settings → Code security): enable the **Dependency graph** (the `dependency-review` check
   fails until it is on), Dependabot alerts, secret scanning and push protection.
4. **Projects**: create a board for the Feature and Task issues.

## Using Claude on GitHub

- **Independent review** (`pr-review.yml`, skill `pr-review`): when one of your PRs is marked **ready for
  review** (or opened as non-draft). Claude opens PRs as drafts and marks them ready itself once its local
  reviewers pass and CI is green, so the review starts without you, a fresh Claude in CI reviews the diff against the task's ACs,
  `CLAUDE.md`, the architecture and kmp-conventions rules and privacy. It posts up to 10 inline comments
  and one "Independent review" summary, as `github-actions[bot]`. It doesn't share the authoring
  session's context, which is the point: it catches what the author talked itself into.
  - Runs once per PR. Add the `re-review` label for another run; the workflow removes the label after.
  - Only for PRs you (or Claude on your behalf, which shows as you) opened from a branch in this repo,
    and only when you are the one who marked it ready or added the label. No fork PRs, no Dependabot,
    no `pull_request_target`. Read-only contents, `pull-requests: write`, no secret but the OAuth token.
  - The author answers every comment with `/address-review` (fix, or reply with a reason) before you merge.
  - Sonnet, 30 turns max, 20 min timeout: roughly one review's worth of your Pro limit per PR.
- `@claude review` on a PR runs the code-review plugin and posts inline comments.
- `@claude <request>` on an issue or PR gets interactive help.
- Both use your Pro limits, so use them on PRs that touch storage, permissions, crypto or the addon contract.
  Nothing runs automatically on every push.
