# 002 – Tasks

Spec: [spec.md](spec.md) · Plan: [plan.md](plan.md) · Feature issue: #123

All are full tier (DEC-0004). T1 and T3 can run at the same time.

- [ ] T1: Import in the addon contract (#124) – covers no AC by itself
  - Blocked by: none
  - Modules: `core/addon-api`, `core/testing`, `addons/_template`, `addons/bowel-tracker` and, if it is on `main`, `addons/leaving-home` (the `InvalidContent` line only)
  - Done when: `AddonContractTests` check import for the template and accept `importsData = false`; the `AddonData` KDoc, the `new-addon` and `architecture` skills and spec 000's contract sketch name `importData`.
- [ ] T2: Bowel tracker import (#125) – covers AC-12 to AC-16, AC-20 to AC-24, AC-31 to AC-39, AC-46 to AC-52
  - Blocked by: T1
  - Modules: `addons/bowel-tracker` (`data/`, `domain/`, `di/`, the three place strings)
  - Done when: the contract tests pass with import on; every rejection leaves the database unchanged; the round trip of edge entries passes; one 20 MB import measured.
- [ ] T3: Open a file through the system picker (#126) – covers AC-4
  - Blocked by: none
  - Modules: `core/storage`, `core/testing`, `androidApp`
  - Done when: `DialogFilePicker` with KDoc; tests for cancel, the size limit with and without a declared size, a failing read and a pick that nobody asked for; `check-offline.sh` and `check-input-safety.sh` pass.
- [ ] T4: Import from Settings and the menu (#127) – covers AC-1 to AC-3, AC-5 to AC-11, AC-17 to AC-19, AC-25 to AC-30, and shows the messages of AC-13, AC-14 and AC-31
  - Blocked by: T2, T3
  - Modules: `composeApp`, `core/security`, `core/testing`, `androidApp`, `maestro/shell/`
  - Done when: `ImportFlowTest` passes; labels, 48 dp and 200% text asserted on the dialog; the Maestro flow runs on the emulator.
