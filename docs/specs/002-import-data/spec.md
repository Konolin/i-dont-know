# 002 – Import data from an export file

- Status: Ready for planning
- Addon / module: `composeApp`, `core/addon-api`, `core/security`, `core/storage`, every addon (first: `addons/bowel-tracker`)
- Related: spec 000 (export, AC-38 to AC-43), spec 001 (bowel tracker fields), ADR-0012 (export and import),
  ADR-0017 (UUIDs and timestamps make merging safe), ADR-0019 and ADR-0020 (planned in 000 T0), `kmp-conventions` → Input safety

## Problem

Export (spec 000) gives the user an encrypted backup file, but a backup they can't restore is useless when the
phone is lost or replaced. Import reads that file back in on the same or another phone. The file may have been
damaged, tampered with, or come from someone else, so the app treats it as untrusted input: it checks
everything before writing, and either imports all of it or nothing.

## User stories

- As a user, I want to import an export file with its passphrase so that I get my data back on a new phone.
- As a user, I want importing the same file twice, or an older file, to not create duplicates or overwrite newer
  changes, so that I can import without worrying.
- As a user, I want a clear message when a file can't be imported, and my existing data left untouched.

## Acceptance criteria (EARS)

Starting an import
- AC-1: THE Settings screen SHALL show a second entry, `settings_import`, below `settings_export`, and the menu SHALL show `menu_restore` below `menu_backup` (spec 000 AC-60); both do what AC-2 says.
- AC-2: WHEN the user taps `settings_import` THE app SHALL open the system file picker (Android `ACTION_OPEN_DOCUMENT`, iOS document picker in import mode), showing files of every type.
- AC-3: IF the user cancels the file picker THEN THE app SHALL return to the screen it was on and change nothing.
- AC-4: THE app SHALL accept files only through the system file picker, and SHALL NOT register to open files from other apps.

Checking the file before decryption
- AC-5: THE app SHALL read at most 20 MB of the picked file; IF the file is larger, or its size is unknown and the read passes 20 MB, THEN THE app SHALL stop reading and show `import_too_large`.
- AC-26: IF the file can't be opened or reading it fails THEN THE app SHALL show `import_failed`.
- AC-6: IF the header length is 0 or above 1,024 bytes, the file is shorter than its header, nonce and tag need, the header can't be read, or its `fileFormatVersion` is not one the app knows THEN THE app SHALL show `import_not_an_export`.
- AC-7: IF the header names an addon id the app doesn't register THEN THE app SHALL show `import_unknown_addon`.
- AC-27: IF the header's KDF name is not the one ADR-0019 fixes, or its iteration count or salt length is outside the bounds ADR-0019 fixes (600,000 to 2,000,000 iterations, a 16-byte salt) THEN THE app SHALL show `import_not_an_export` without deriving a key.
- AC-28: THE app SHALL show the result and error messages in this spec in a snackbar, except `import_wrong_passphrase`, which SHALL show under the passphrase field. `import_working` SHALL show inside the dialog. Showing a snackbar closes the passphrase dialog.

Passphrase and decryption
- AC-8: WHEN the header is valid THE app SHALL show the dialog `import_passphrase_title` with the addon's display name, one password field `import_passphrase`, and the buttons `import_continue` and `remove_cancel`.
- AC-29: WHILE the passphrase field is empty THE app SHALL disable `import_continue`.
- AC-30: WHILE the key is being derived and the data decrypted and imported THE app SHALL show `import_working`, disable both buttons, keep the dialog from being dismissed, and ignore a second import request.
- AC-9: WHEN the user taps `remove_cancel` or dismisses the dialog THE app SHALL close the dialog and change nothing.
- AC-10: IF decryption fails (wrong passphrase, changed header, or damaged data; the app can't tell these apart) THEN THE app SHALL show `import_wrong_passphrase` and keep the dialog open so the user can try again.
- AC-11: THE app SHALL NOT store or log the passphrase, the file name, its path or any record content, and SHALL keep decrypted data in memory only.

Validating the content
- AC-12: WHEN decryption succeeds THE app SHALL pass the plaintext to the addon's import, which SHALL check its own `formatVersion` and every field before writing anything.
- AC-13: THE addon SHALL read `formatVersion` before any other field; IF it is newer than the app supports THEN THE app SHALL show `import_newer_version`; IF it is missing or below 1 THEN THE app SHALL show `import_invalid_content`.
- AC-14: IF any record fails validation THEN THE app SHALL import nothing and show `import_invalid_content`.
- AC-31: IF the plaintext is not valid JSON, or its `formatVersion` is supported and a field is missing, unknown or wrongly typed, THEN THE app SHALL import nothing and show `import_invalid_content`.

Merging
- AC-15: WHEN all records are valid THE app SHALL write them in one database transaction: a record whose id is not stored is added; a record whose id is stored is applied only if its `updatedAt` is later than the stored row's `updatedAt`, otherwise skipped. The written row keeps the record's own `createdAt` and `updatedAt`.
- AC-16: IF an imported record's entry was deleted on this phone THEN THE app SHALL add it back, count it as added, and remove the record of its delete in the same transaction.
- AC-32: THE app SHALL count as skipped every valid record it does not write.
- AC-17: IF writing fails THEN THE app SHALL roll back the whole transaction and show `import_failed`.
- AC-18: WHEN the import succeeds THE app SHALL show `import_done` with the number of entries added, updated and skipped.
- AC-19: WHEN the records are committed and the addon is not added THE app SHALL add it (spec 000 AC-14) so its room appears on Home; IF adding it fails THEN THE app SHALL still show `import_done` (the data is saved and can be reached by adding the addon by hand).
- AC-20: WHEN the same file is imported twice in a row THE second import SHALL add and update nothing and report every entry as skipped.

Bowel tracker validation (the first addon to support import)
- AC-21: THE bowel tracker's import SHALL reject a record whose id is not a valid UUID.
- AC-33: THE bowel tracker's import SHALL reject a record whose `ratingHalfPoints` is missing or outside 0–10.
- AC-34: THE bowel tracker's import SHALL reject a record whose tag is not `HOME`, `WORK`, `FRIENDS_HOME` or null, whose `placeId` is neither null nor the id of a place in the same file, or that has both.
- AC-49: THE bowel tracker's import SHALL reject a record whose `stoolType` is neither null nor 1–7, or whose `minutes` is neither null nor 1–180.
- AC-50: THE bowel tracker's import SHALL reject a record that has only one of `payPerHourTenThousandths` and `payCurrency`, has them without the tag `WORK`, whose pay is not from 1 to the highest one spec 001 AC-97 allows for an hour, or whose currency is not in the list of spec 001 (plan, Time sat, type, settings and pay).
- AC-51: THE bowel tracker's import SHALL reject a file whose `places` is missing, or that has a place whose id is not a valid UUID, whose name breaks spec 001 AC-95 (spaces around it, empty or longer than 30 code points), whose times break AC-22 or AC-38, or whose name another place in the file or a built-in place has, whatever its capitals.
- AC-46: THE bowel tracker's import SHALL reject a record whose `kinds` is missing, holds a value that is not one of the eight kinds of spec 001 AC-62, or holds the same one twice.
- AC-47: THE bowel tracker's import SHALL reject a file whose `settings` is missing, or is neither null nor an object with a valid UUID, a duck that is null or one of the 24 ducks of spec 001 (Text of the ducks, written as in its AC-42), an amount that is null or within spec 001 AC-97, a currency of the list, `HOUR` or `MONTH`, 1 to 16 hours, true or false for the guess, and times within AC-22 and AC-38.
- AC-48: WHEN the import writes the records and the file has settings THE import SHALL store them as a whole, in the same transaction, if this phone has none or if the file's `updatedAt` is later. The file's id and times replace those on the phone; the old id isn't recorded as deleted, because settings are replaced and never deleted. IF the phone's settings are the later ones THEN they stay, but a duck or a pay that they don't have is taken from the file, so that a choice made on a new phone before the import doesn't cost the user the rest. Settings are not counted in `import_done`, and they change the pay of no entry.
- AC-52: WHEN the import writes the records THE import SHALL write the places of the file by the rules of AC-15 and AC-16, in the same transaction and before the entries. IF a place that is not on this phone has the name of another own place on it, whatever its capitals, THEN THE import SHALL use the phone's place for its entries and not add a second one; IF a newer name of a place would be the same as another one's THEN that place keeps the name it has. More than 30 places are kept. Places are not counted in `import_done`.
- AC-35: THE bowel tracker's import SHALL reject a record whose description is longer than 500 code points.
- AC-36: THE bowel tracker's import SHALL reject a record that has only some of latitude, longitude and accuracy, or where latitude is outside −90 to 90, longitude outside −180 to 180, accuracy negative, or any of them NaN or infinite.
- AC-37: THE bowel tracker's import SHALL reject a record whose time zone id is empty or longer than 64 characters.
- AC-38: THE bowel tracker's import SHALL reject a record whose `createdAt` is later than its `updatedAt`.
- AC-22: THE bowel tracker's import SHALL reject a record whose entry time, `createdAt` or `updatedAt` is before 1 Jan 1970 or after 31 Dec 2100.
- AC-39: THE bowel tracker's import SHALL accept every file its own `export()` can produce, tested by exporting edge-case entries and importing them into an empty database.
- AC-23: THE bowel tracker's import SHALL reject a file that has the same id twice, among the entries or among the places.
- AC-24: THE bowel tracker's import SHALL accept a time zone id the device doesn't know and show the entry per spec 001 AC-45.

Accessibility
- AC-25: THE app SHALL give every control in this spec a screen-reader label and a touch target of at least 48 × 48 dp.

## Data classification

Import stores nothing new of its own, apart from adding the addon's id to the added-addons list (spec 000) under
AC-19. Imported records go into the addon's existing tables with the addon's own
classification (spec 001 for the bowel tracker), and are covered by its export and `deleteAllData()`.

| Field | Class | Stored where | Export | Delete |
| --- | --- | --- | --- | --- |
| Picked file contents | same as the exported addon's data | memory only, during the import | n/a | discarded when the import ends |
| Import passphrase | secret | memory only, during the dialog | never | discarded when the dialog closes |

## User-facing text

| Key | Text | Used by |
| --- | --- | --- |
| `settings_import` | Import data | AC-1 |
| `menu_restore` | Restore from a file | AC-1 |
| `import_too_large` | This file is too large to be an export from this app. | AC-5 |
| `import_not_an_export` | This file isn't an iDontKnow export, or it was made by a newer version of the app. | AC-6 |
| `import_unknown_addon` | This export is for an addon this version of the app doesn't have. | AC-7 |
| `import_passphrase_title` | Import %1$s data | AC-8 |
| `import_passphrase` | Passphrase | AC-8 |
| `import_continue` | Import | AC-8 |
| `import_working` | Importing… | AC-30 |
| `import_wrong_passphrase` | Couldn't open the file. Check the passphrase and try again. | AC-10 |
| `import_newer_version` | This export was made by a newer version of the app. Update the app and try again. | AC-13 |
| `import_invalid_content` | This file contains data the app can't read. Nothing was imported. | AC-14 |
| `import_failed` | Couldn't import the data. Nothing was changed. Try again. | AC-17, AC-26 |
| `import_done` | Import finished: %1$d added, %2$d updated, %3$d skipped. | AC-18 |

## Permissions and platform services

None. The system file picker grants access to the one file the user picks.

## Out of scope

- Importing several files at once, or an "import all" file.
- Opening an export file from another app ("Open with", share sheet).
- Showing a preview of the records before importing.
- Changing the passphrase of an existing file.

## Open questions

None. The decisions below were made by Claude on 7 Dec 2026 at Cata's request; Cata can override any of them.

## Decisions

1. **Newer `updatedAt` wins, per record, except that a deleted entry comes back** (AC-15, AC-16). Every entity already has a UUID and timestamps (ADR-0017),
   so a merge is safe and importing twice is harmless. The alternative, "replace everything", would silently delete
   entries made after the export. A deleted entry comes back (AC-16): undoing a mistake is a main reason to import on the
   same phone. The cost is that importing an old file also brings back entries deleted on purpose.
2. **All or nothing** (AC-14, AC-17). A half-imported file is harder to reason about than a clear failure.
3. **20 MB limit** (AC-5). A text-only addon's export is a few hundred KB even after years of daily use; the limit
   stops the app from reading a huge or hostile file into memory. Photo addons will revisit it.
4. **Importing adds the addon if needed** (AC-19). The user's intent is clearly to have that data in the app.
5. **Contract change.** Each addon needs `importData(plaintext): ImportResult` in `AddonData` next to `export()`, where
   `ImportResult` is `Imported(added, updated, skipped)` or a failure (`NewerVersion`, `InvalidContent`,
   `StorageFailed`). Spec 000 leaves it out, because nothing could implement or test it yet. This
   spec's plan adds it, amends ADR-0020, and adds the export and import round trip to `AddonContractTests`.
6. **Time bounds for imported records** (AC-22). They only catch nonsense values. One bad record rejects the whole file,
   so a phone clock that was once wrong must never make a real backup unreadable.
7. **No record count limit.** The 20 MB cap already bounds the work; a separate count limit adds nothing.
8. **A file whose records are all skipped still adds the addon** (AC-19). The user asked for that data, and it
   is already there.

## Reviewer notes

spec-reviewer findings (7 Dec 2026) applied: KDF parameter bounds before deriving a key (AC-27), strict JSON
decoding (AC-31), complete bowel tracker field rules split per rule (AC-21, AC-33 to AC-38), spec 000 AC-25
amended, `importData` added to the contract sketch in 000's plan, reasons for the time bounds, read cap with
unknown size and read failure (AC-5, AC-26), order and failure of adding the addon (AC-19), empty passphrase and
busy state (AC-29, AC-30), message placement (AC-28), tombstone replacement and skipped count (AC-16, AC-32),
no logging of file name, path or content (AC-11). Its three new questions are answered in Decisions 6 to 8.
