# 000 – Addon platform and app shell

- Status: Ready for planning
- Addon / module: `composeApp`, `core/addon-api`, `core/registry`, `core/storage`, `core/ui`
- Related: ADR-0006 (Navigation 3), ADR-0011 (offline), ADR-0012 (encrypted export), ADR-0017 (sync-ready
  data), spec 001 (bowel tracker, the first real addon)

## Problem

The app is a set of small private tools (addons) on one shared core. Before any addon is useful, the app
needs a shell: a way to see which addons exist, add the ones the user wants, open them, remove them,
and move their data off the phone. Every addon ships inside the app (no downloads, no third-party
addons), and the user starts with none, so the shell decides what the app looks like on first launch.

## User stories

- As a user, I want to see the addons I use on one screen so that I can open any of them in one tap.
- As a user, I want to browse every addon the app offers and add only the ones I want, so that the app
  shows nothing I don't use.
- As a user, I want to remove an addon and choose whether its data is kept or erased, so that I can
  hide an addon for a while or get rid of its data for good.
- As a user, I want to export an addon's data to an encrypted file I move myself, so that I have a
  backup that never goes through a server.

## Acceptance criteria (EARS)

Shell and navigation
- AC-1: THE app SHALL show a top bar with the title `app_title` on the Home, Addons and Settings screens.
- AC-2: THE app SHALL show a bottom navigation bar with three items in this order: `nav_settings`, `nav_home`, `nav_addons`.
- AC-3: WHEN the app starts THE app SHALL show the Home screen with the `nav_home` item selected.
- AC-4: WHEN the user taps a bottom navigation item THE app SHALL show that item's screen and mark the item selected.
- AC-5: WHILE an addon's screen or the Export data screen is open THE app SHALL hide the bottom navigation bar and show a top bar with that screen's title and a back button.
- AC-6: WHEN the user taps the back button or uses system back THE app SHALL return to the previous screen; from an addon's start screen that is Home, and from the Export data screen that is Settings.

Home
- AC-7: THE Home screen SHALL show one card per added addon, with the addon's icon and display name, in the order the addons were added.
- AC-8: WHEN the user taps an addon card THE app SHALL open that addon's start screen.
- AC-9: WHILE no addon is added THE Home screen SHALL show `home_empty` and a button `home_empty_action`.
- AC-10: WHEN the user taps `home_empty_action` THE app SHALL show the Addons screen.

Addons catalog
- AC-11: THE Addons screen SHALL list every addon registered in `core/registry`, each with its icon, display name and short description (from the addon's own spec).
- AC-12: THE Addons screen SHALL show, under each addon, the capability texts the addon declares, or `addons_no_permissions` if it declares none.
- AC-13: WHILE an addon is not added THE Addons screen SHALL show an `addons_add` button for it.
- AC-14: WHEN the user taps `addons_add` THE app SHALL mark the addon added and show its card on Home, without asking for any permission.
- AC-15: WHILE an addon is added THE Addons screen SHALL show `addons_added` and an `addons_remove` button for it.
- AC-16: WHEN the user taps `addons_remove` THE app SHALL show a dialog with `remove_dialog_title`, `remove_dialog_body` and the buttons `remove_keep`, `remove_delete` and `remove_cancel`.
- AC-17: WHEN the user picks `remove_keep` THE app SHALL remove the addon's card from Home and leave its stored data unchanged.
- AC-18: WHEN the user adds an addon that was removed with `remove_keep` THE addon SHALL show the data it had before removal.
- AC-19: WHEN the user picks `remove_delete` THE app SHALL first call the addon's `deleteAllData()`, and only after it succeeds mark the addon not added and remove its card from Home.
- AC-20: THE addon's `deleteAllData()` SHALL remove every row and file the addon owns, including its database file, and calling it again after a partial failure SHALL finish the job.
- AC-21: IF `deleteAllData()` fails THEN THE app SHALL keep the addon added and show `remove_delete_failed`.
- AC-22: WHEN the user picks `remove_cancel` THE app SHALL close the dialog and change nothing.
- AC-23: THE app SHALL remember which addons are added, and their order, across app restarts and device reboots.
- AC-24: IF the stored list names an addon id that the app no longer registers THEN THE app SHALL skip it on Home and the Addons screen and leave its stored data untouched.

Settings and export
- AC-25: THE Settings screen SHALL show the entry `settings_export` (spec 002 adds `settings_import` below it).
- AC-26: WHEN the user taps `settings_export` THE app SHALL show the Export data screen listing each addon that has at least one record that is not deleted, whether the addon is added or was removed with `remove_keep`.
- AC-27: IF no addon has such a record THEN THE Export data screen SHALL show `export_nothing`.
- AC-28: WHEN the user confirms a valid passphrase (AC-38 to AC-41) THE app SHALL write the addon's `export()` output, already encrypted (AC-42), to a temporary file in app-private storage.
- AC-29: WHEN the temporary file is written THE app SHALL open the system save dialog with the file name `idontknow-<addon id>-<yyyy-MM-dd>.export`, and the name SHALL contain nothing else.
- AC-30: WHEN the user confirms the save dialog THE app SHALL copy the file to the chosen place, delete the temporary file and show `export_done` in a snackbar.
- AC-31: IF the user cancels the save dialog THEN THE app SHALL delete the temporary file and show nothing.
- AC-32: IF writing the temporary file or copying it to the chosen place fails THEN THE app SHALL delete the temporary file and show `export_failed` in a snackbar.
- AC-33: WHEN the app starts THE app SHALL delete any temporary export file left from an earlier run.

Privacy and accessibility
- AC-34: THE app SHALL NOT declare the network permission or include network code, as checked by `scripts/check-offline.sh`.
- AC-35: THE Android app SHALL set `allowBackup="false"` and data extraction rules that exclude all app data from cloud backup and device-to-device transfer.
- AC-36: THE iOS app SHALL mark every file it stores as excluded from backup (`isExcludedFromBackup`) with complete file protection.
- AC-37: THE app SHALL give every card, button and navigation item in this spec a screen-reader label and a touch target of at least 48 × 48 dp.

Export passphrase
- AC-38: WHEN the user picks an addon on the Export data screen THE app SHALL show the dialog `export_passphrase_title` with `export_passphrase_warning`, two password fields `export_passphrase` and `export_passphrase_repeat`, and the buttons `export_continue` and `remove_cancel`.
- AC-39: IF the passphrase is shorter than 10 characters THEN THE app SHALL show `export_passphrase_too_short` and disable `export_continue`.
- AC-40: IF the two fields differ THEN THE app SHALL show `export_passphrase_mismatch` and disable `export_continue`.
- AC-41: WHEN the user taps `remove_cancel` in the passphrase dialog THE app SHALL close it and write nothing.
- AC-42: THE app SHALL encrypt the export with a key derived from the passphrase and a random salt, so the file can be decrypted on any device with the passphrase alone, and SHALL NOT store or log the passphrase.
- AC-43: THE export file SHALL start with an unencrypted header holding only a file format version, the addon id and the key-derivation parameters, followed by the encrypted data.

## Data classification

| Field | Class | Stored where | Export | Delete |
| --- | --- | --- | --- | --- |
| Added addon ids, in the order added | normal | DataStore (`core/storage`) | no (app setting, not user content) | entry removed on `remove_keep` or `remove_delete`; all cleared on uninstall |
| Export passphrase | secret | memory only, during the export | never | discarded when the dialog closes |
| Temporary export file | same as the exported addon's data; encrypted before it is written | app-private storage with complete file protection | is the export | deleted after save, cancel, failure (AC-30 to AC-32) or at next start (AC-33) |

Each addon's own data is classified in its spec. Data an addon keeps after `remove_keep` stays under
that addon's classification and is covered by its `deleteAllData()`.

## User-facing text

| Key | Text | Used by |
| --- | --- | --- |
| `app_title` | iDontKnow | AC-1 |
| `nav_settings` | Settings | AC-2 |
| `nav_home` | Home | AC-2 |
| `nav_addons` | Addons | AC-2 |
| `nav_back` | Back | AC-5 (screen-reader label) |
| `home_empty` | No addons yet. Add the ones you want from the Addons tab. | AC-9 |
| `home_empty_action` | Browse addons | AC-9 |
| `addons_no_permissions` | Needs no permissions. | AC-12 |
| `addons_add` | Add | AC-13 |
| `addons_added` | Added | AC-15 |
| `addons_remove` | Remove | AC-15 |
| `remove_dialog_title` | Remove %1$s? | AC-16 |
| `remove_dialog_body` | Keep its data to get it back if you add it again, or delete everything it stored. Deleting can't be undone. | AC-16 |
| `remove_keep` | Keep data | AC-16 |
| `remove_delete` | Delete data | AC-16 |
| `remove_cancel` | Cancel | AC-16 |
| `remove_delete_failed` | Couldn't delete the data. The addon is still added. Try again. | AC-21 |
| `settings_export` | Export data | AC-25 |
| `export_title` | Export data | AC-5 |
| `export_passphrase_title` | Choose a passphrase | AC-38 |
| `export_passphrase_warning` | You'll need this passphrase to open the file. It can't be recovered if you forget it. | AC-38 |
| `export_passphrase` | Passphrase | AC-38 |
| `export_passphrase_repeat` | Repeat passphrase | AC-38 |
| `export_continue` | Export | AC-38 |
| `export_passphrase_too_short` | Use at least 10 characters. | AC-39 |
| `export_passphrase_mismatch` | The passphrases don't match. | AC-40 |
| `export_nothing` | There's nothing to export yet. | AC-27 |
| `export_done` | Export saved. | AC-30 |
| `export_failed` | Couldn't save the export. Check there's free space and try again. | AC-32 |

## Permissions and platform services

None for the shell itself. Adding an addon asks for nothing (AC-14); each addon asks for its own
permissions at the moment a feature needs them. The save dialog is the Storage Access Framework
(`ACTION_CREATE_DOCUMENT`) on Android and the document picker in export mode on iOS; neither needs a
permission.

## Out of scope

- Downloading addons. Every addon ships in the app binary (constitution 4); downloads may come later
  and would need an ADR.
- Reordering or favouriting cards on Home.
- Settings other than Export data and Import data (spec 002).
- Import of export files: spec 002 (Decision 2).
- Exporting all addons at once (Decision 3).
- App lock (ADR-0007 keeps it optional; not in v1).
- Sharing between users. The `shareable` flag from ADR-0017 is in the contract, off for every addon, and
  not shown anywhere in the shell in v1.
- Keeping the open screen across process death: the app always starts on Home (AC-3).

## Open questions

None. The questions below were answered on 7 Dec 2026 by Claude at Cata's request; Cata can override any of them.

## Decisions

1. **Export encryption: a passphrase typed at export time** (AC-38 to AC-43). A key kept on the phone
   would make the file useless after losing the phone, which is the main reason to export. The exact
   key derivation and cipher are chosen in the plan, using platform crypto only (no new library without
   an ADR). The passphrase has no recovery; the dialog says so.
2. **Import: yes for v1, but as its own spec 002**, planned after 000 and 001. A backup you can't restore
   is a trap, but merge rules (same id twice, newer `updatedAt` wins, unknown format versions) deserve
   their own review. This spec makes the file importable: format version and addon id in the header (AC-43).
3. **No "export all at once" in v1.** There is one addon; one file per addon is enough. Revisit when a
   second addon ships.
4. **Home order: the order addons were added** (AC-7). Predictable, and needs no reordering UI.
5. **Kept data of a removed addon:** it appears on the Export data screen (AC-26), so a backup is always
   possible. Deleting it means adding the addon again and removing it with `remove_delete`: one extra
   step for a rare case, instead of a second delete path to build and test.

## Reviewer notes

spec-reviewer findings (7 Dec 2026) applied: split remove and export ACs, delete order and retry,
encrypted temporary file in app-private storage with cleanup at start, named backup checks, unknown
addon ids, back navigation, capability text and empty case, accessibility, export file name, keys used
in every AC. Turned into open question 5: export and delete of kept data for removed addons.
