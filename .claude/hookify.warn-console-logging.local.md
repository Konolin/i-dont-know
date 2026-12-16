---
name: warn-console-logging
enabled: true
event: file
action: warn
conditions:
  - field: file_path
    operator: regex_match
    pattern: [/\\]src[/\\][A-Za-z0-9]+Main[/\\].*\.(kt|swift)$
  - field: content
    operator: regex_match
    pattern: (?-i:\bprintln\s*\(|\bprint\s*\(|\bLog\.[dviwe]\s*\(|\bNSLog\s*\(|\.printStackTrace\s*\()
---

**Console logging in production code.** Logs go through Kermit to the on-device log only, and never
carry user content, health or money values, or coordinates (`kmp-conventions` → Logging). Replace this
with the injected Kermit logger and log ids, states and error types.
