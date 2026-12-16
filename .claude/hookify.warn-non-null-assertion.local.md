---
name: warn-non-null-assertion
enabled: true
event: file
action: warn
conditions:
  - field: file_path
    operator: regex_match
    pattern: [/\\]src[/\\][A-Za-z0-9]+Main[/\\].*\.kt$
  - field: content
    operator: regex_match
    pattern: [\w)\]]!!
---

**`!!` in production code.** `kmp-conventions` allows it only in tests: handle the null, or make the
type non-null where the value is created (a validated type, `requireNotNull` with a message for a
programmer error).
