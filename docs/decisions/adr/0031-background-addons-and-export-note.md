# 0031 – Addons with reminders, and a note in the export dialog

- Status: Proposed (accepted by merging)
- Date: 2026-12-29
- Decided by: Claude, from spec 004 that Cata approved
- Model-sensitive: no
- Revisit when: a second addon needs something `BackgroundAddon` can't express

## Context and problem

ADR-0020's contract can't tell an addon that it was added or removed, that the phone restarted or an alarm went off, open one of its screens from a notification, or add a line to the export dialog.

## Options considered

1. **Put everything in `core/addon-api`** – every addon sees it, and the contract grows with things only one uses.
2. **A second, optional interface in `core/notifications`; one optional property in the contract** – addons without reminders don't change.
3. **The shell imports the addon** – breaks ADR-0020's point.

## Decision

Option 2.

- `core/addon-api`: `Addon.exportNote: StringResource?`, null by default. The passphrase dialog shows it.
- `core/notifications`: `BackgroundAddon`, which an addon binds in Koin with its id as name, like `AddonData`: `reschedule(isAdded)` (app start, restart, time change, changed permission, addon added or removed), `alarm(...)`, `button(...)` and `screensFor(tap)`, which answers the routes to open, the hall first.
- The shell finds it with `getOrNull(named(id))`. If the list of added addons can't be read, nothing is cancelled.

## Consequences

- Good: the bowel tracker and the template stay as they are.
- Bad / accepted trade-offs: `core/notifications` depends on `core/addon-api` for the routes.
- Follow-ups: ADR-0020 gets a dated amendment when the code lands.

## Privacy impact

None beyond ADR-0029.
