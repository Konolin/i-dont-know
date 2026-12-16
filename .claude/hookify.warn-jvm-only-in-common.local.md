---
name: warn-jvm-only-in-common
enabled: true
event: file
action: warn
conditions:
  - field: file_path
    operator: regex_match
    pattern: [/\\]src[/\\]commonMain[/\\].*\.kt$
  - field: content
    operator: regex_match
    pattern: (?-i:\bjava\.(time|io|util)\.|\bsynchronized\s*\(|System\.currentTimeMillis|\bDispatchers\.(IO|Default|Main)\b)
---

**JVM-only API or hard-coded dispatcher in `commonMain`.** iOS can't run it, and only CI on macOS would
tell you. Use `kotlinx-datetime` / an injected `Clock` for time, `kotlinx-io` for files, `Mutex` or
atomicfu instead of `synchronized`, and the injected `DispatcherProvider` instead of `Dispatchers.*`
(`kmp-conventions` → Source sets, Dependency injection).
