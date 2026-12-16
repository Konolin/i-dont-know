---
name: warn-swallowed-failure
enabled: true
event: file
action: warn
conditions:
  - field: file_path
    operator: regex_match
    pattern: [/\\]src[/\\][A-Za-z0-9]+Main[/\\].*\.kt$
  - field: content
    operator: regex_match
    pattern: catch\s*\([^)]*\)\s*\{\s*\}|\brunCatching\s*\{|catch\s*\(\s*\w+\s*:\s*(Throwable|Exception)\s*\)
---

**Possible silent failure** (empty catch, broad catch or `runCatching`).

This app holds the user's only copy of their data, so a failure that nobody sees looks exactly like
success. See `kmp-conventions` → Errors:
- Catch the narrowest type you can name and map it to the addon's `<Name>Error`, which the screen shows.
- `runCatching` around suspend code also catches `CancellationException`; rethrow it or catch a narrower type.
- Bare `Exception`/`Throwable` only at one top-level boundary that logs the type (no user content) and maps it.

If this one is deliberate, say why in a comment on the line.
