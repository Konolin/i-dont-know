# 0012 – No sync; encrypted export/import files

- Status: Accepted
- Date: 2026-12-06
- Deciders: Cata

## Context and problem

Users may want a backup or to move data to a new phone.

## Options considered

1. **Encrypted export file per addon** – the user decides where it goes.
2. **Sync service** – contradicts ADR-0011.
3. **OS cloud backup** – data leaves the device without explicit action.

## Decision

No sync. Each addon exports to an encrypted file the user moves themselves, and can import it. The app opts out of OS cloud backup (Android `allowBackup=false` and data extraction rules; iOS excluded from iCloud backup).

## Consequences

- Good: the user is in control of every copy.
- Bad: no automatic backup; losing the phone loses un-exported data.
- Follow-up: export format is versioned; UUID keys and timestamps make merging imports safe.

## Privacy impact

Export files must be encrypted; the app never chooses a remote destination itself.
