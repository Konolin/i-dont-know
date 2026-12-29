# 000 – Addon platform and app shell

- Status: Implemented (iOS parts wait, DEC-0014; two checks by hand are open in tasks.md, T4 and T10)
- Addon / module: `androidApp`, `iosApp`, `composeApp`, `core/addon-api`, `core/storage`, `core/security`, `core/ui`
- Related: ADR-0006 (Navigation 3), ADR-0011 (offline), ADR-0012 (encrypted export), ADR-0017 (sync-ready
  data), spec 001 (bowel tracker, the first real addon)

## Problem

The app is a set of small private tools (addons) on one shared core. Before any addon is useful, the app
needs a shell: a way to see which addons exist, add the ones the user wants, open them, remove them,
and move their data off the phone. The shell looks like the user's own house: every added addon is a room
(`docs/design/direction.md`). Every addon ships inside the app (no downloads, no third-party
addons), and the user starts with none, so the shell decides what the app looks like on first launch.

## User stories

- As a user, I want to see the addons I use as rooms of one house so that I can open any of them in one tap.
- As a user, I want to add something or see what I've done today from anywhere in the shell, so that logging stays quick.
- As a user, I want to browse every addon the app offers and add only the ones I want, so that the app
  shows nothing I don't use.
- As a user, I want to remove an addon and choose whether its data is kept or erased, so that I can
  hide an addon for a while or get rid of its data for good.
- As a user, I want to export an addon's data to an encrypted file I move myself, so that I have a
  backup that never goes through a server.

## Acceptance criteria (EARS)

Shell and navigation
- AC-1: THE app SHALL show a top bar on the Home, Today, Addons and Settings screens, titled `app_title` (`today_title` on Today), with a `menu_open` button (AC-57).
- AC-2: THE app SHALL show a bottom navigation bar with, in this order, `nav_home`, `nav_today`, a raised `nav_add` button, `nav_addons` and `nav_settings`.
- AC-3: WHEN the app starts THE app SHALL show the Home screen with the `nav_home` item selected.
- AC-4: WHEN the user taps `nav_home`, `nav_today`, `nav_addons` or `nav_settings` THE app SHALL show that item's screen and mark the item selected. `nav_add` opens quick add (AC-62) and is never selected.
- AC-5: WHILE an addon's screen or the Export data, Privacy or About screen is open THE app SHALL hide the bottom navigation bar and show a top bar with that screen's title and a back button.
- AC-6: WHEN the user taps the back button or uses system back THE app SHALL return to the previous screen (from an addon's screen, Export data, Privacy or About, the screen it was opened from). From Today, Addons or Settings, system back SHALL show Home; from Home it SHALL leave the app. WHILE the menu, quick add or rearranging is open, back SHALL only close it.

Home
- AC-7: THE Home screen SHALL show a house with one room per added addon, filled two to a floor from the ground floor up, left to right, in the room order: the order the addons were added until the user rearranges them (AC-59). Each room shows the addon's display name, room name and furniture (`roomArt`, in its own colours). The house looks as in `docs/design/home.png`; `docs/design/direction.md` (The house) has the details.
- AC-51: WHILE at least one addon is added and at least one registered addon is not THE Home screen SHALL show one empty room `home_add_room`, with the name of its floor as in the menu (AC-57), in the next free place, on a new floor if needed; tapping it shows the Addons screen.
- AC-52: WHILE the house is taller than the screen THE Home screen SHALL scroll, and SHALL open at the ground floor, unless a floor was picked in the menu (AC-58).
- AC-53: WHILE an added addon reports something done today THE app SHALL show a tick on its room, announced as `home_done_today`, and SHALL NOT show any value, rating or amount on Home. It SHALL ask the addons again each time Home or Today is shown and when the app returns to the foreground. A screen left open over midnight updates at the next of these.
- AC-8: WHEN the user taps an addon's room THE app SHALL open that addon's start screen.
- AC-9: WHILE no addon is added THE Home screen SHALL show the house with one empty floor, and on that floor `home_empty` and a button `home_empty_action`.
- AC-10: WHEN the user taps `home_empty_action` THE app SHALL show the Addons screen.
- AC-50: THE app SHALL show an addon's room and every screen of that addon in the addon's room colour (`docs/design/direction.md`).
- AC-66: THE Home screen SHALL show the day of the week and the part of the day under the title: `home_morning` 05:00–11:59, `home_afternoon` 12:00–16:59, `home_evening` 17:00–21:59 or `home_night` 22:00–04:59, with the name of the day (`day_monday` to `day_sunday`) in the device's time zone. After midnight the night still has the name of the day before. It is updated each time Home is shown and when the app returns to the foreground.
- AC-67: WHILE two or more addons are added THE top bar of the Home screen SHALL show a button `menu_rearrange` that does the same as that entry of the menu (AC-59).

Today
- AC-54: THE Today screen SHALL list every added addon, one row each with the addon's icon and display name: under `today_done` those that report something done today, each with `today_done_at` and the time of the latest one as hours and minutes on a 24-hour clock, then under `today_todo` the rest. Both groups are in room order. "Today" is the current date in the device's time zone. A heading with no addon under it is not shown.
- AC-55: IF an addon can't tell whether something was done today THEN THE app SHALL list it under `today_todo` with `today_unknown`, and show no tick for it.
- AC-56: WHEN the user taps a row on the Today screen THE app SHALL open that addon's start screen. WHILE no addon is added THE screen SHALL show `home_empty` and `home_empty_action`.

Menu and rearranging
- AC-57: WHEN the user taps `menu_open` THE app SHALL show a side menu with `menu_house`, one row per floor listing its room names, ground floor first and numbered upwards from 1, then `menu_rearrange` (only when two or more addons are added), `menu_backup`, `menu_privacy` and `menu_about`. `menu_close`, a tap outside it or back SHALL close it.
- AC-58: WHEN the user taps a floor in the menu THE app SHALL show Home scrolled to that floor.
- AC-59: WHEN the user taps `menu_rearrange` THE app SHALL show the rooms as a list in room order, each with `rearrange_earlier` and `rearrange_later` buttons (disabled where the room can't move further) and a `rearrange_done` button, under a top bar titled `menu_rearrange`, without the bottom bar. The button, like back, closes the list and shows Home. A move swaps the room with the next visible one in that direction; ids the app no longer registers (AC-24) keep their place in the stored list. Each move SHALL be saved at once; IF saving fails THEN THE app SHALL keep the stored order and show `addons_change_failed`.
- AC-60: WHEN the user taps `menu_backup` THE app SHALL show the Export data screen (spec 002 adds `menu_restore` below it).
- AC-61: WHEN the user taps `menu_privacy` THE app SHALL show the Privacy screen with `privacy_text`; WHEN the user taps `menu_about` THE app SHALL show the About screen with `app_title`, `about_version` and `about_font_licence`, which opens the font's licence text on a screen titled `about_licence_title`. These three screens show a back button and no bottom bar (AC-5); their titles are `menu_privacy`, `menu_about` and `about_licence_title`.

Quick add
- AC-62: WHEN the user taps `nav_add` THE app SHALL show a sheet titled `quick_add_title` with one button per added addon that declares a quick action, in room order, showing the action's label and the addon's name.
- AC-63: WHEN the user taps a quick-add button THE app SHALL open that action's screen; back from it, or saving what was added, returns to the screen the sheet was opened on.
- AC-64: IF no added addon declares a quick action THEN THE sheet SHALL show `quick_add_empty` and `home_empty_action`.
- AC-65: IF the list of added addons can't be read (AC-44) THEN the Today and Addons screens, quick add and the menu's floors SHALL show `home_load_failed` with `home_retry` instead of their content, and `menu_rearrange` SHALL NOT be shown.

Addons catalog
- AC-11: THE Addons screen SHALL list every addon registered in the app, each with its icon, display name and short description (from the addon's own spec).
- AC-12: THE Addons screen SHALL show, under each addon, the capability texts the addon declares, or `addons_no_permissions` if it declares none.
- AC-13: WHILE an addon is not added THE Addons screen SHALL show an `addons_add` button for it.
- AC-14: WHEN the user taps `addons_add` THE app SHALL mark the addon added and give it a room on Home, last in the room order, without asking for any permission.
- AC-15: WHILE an addon is added THE Addons screen SHALL show `addons_added` and an `addons_remove` button for it.
- AC-16: WHEN the user taps `addons_remove` THE app SHALL show a dialog with `remove_dialog_title`, `remove_dialog_body` and the buttons `remove_keep`, `remove_delete` and `remove_cancel`.
- AC-17: WHEN the user picks `remove_keep` THE app SHALL remove the addon's room from Home and leave its stored data unchanged.
- AC-18: WHEN the user adds an addon that was removed with `remove_keep` THE addon SHALL show the data it had before removal.
- AC-19: WHEN the user picks `remove_delete` THE app SHALL first call the addon's `deleteAllData()`, and only after it succeeds mark the addon not added and remove its room from Home.
- AC-20: THE addon's `deleteAllData()` SHALL remove every row and file the addon owns, including its database file, and calling it again after a partial failure SHALL finish the job.
- AC-21: IF `deleteAllData()` fails THEN THE app SHALL keep the addon added and show `remove_delete_failed`.
- AC-22: WHEN the user picks `remove_cancel` THE app SHALL close the dialog and change nothing.
- AC-23: THE app SHALL remember which addons are added, and their room order, across app restarts and device reboots.
- AC-24: IF the stored list names an addon id that the app no longer registers THEN THE app SHALL skip it on Home and the Addons screen and leave its stored data untouched.

Settings and export
- AC-25: THE Settings screen SHALL show the entry `settings_export` (spec 002 adds `settings_import` below it).
- AC-26: WHEN the user taps `settings_export` THE app SHALL show the Export data screen listing each addon that has at least one record, whether the addon is added or was removed with `remove_keep`.
- AC-27: IF no addon has such a record THEN THE Export data screen SHALL show `export_nothing`.
- AC-28: WHEN the user confirms a valid passphrase (AC-38 to AC-41) THE app SHALL encrypt the addon's `export()` output (AC-42) and write only the encrypted bytes to a temporary file in app-private storage.
- AC-29: WHEN the temporary file is written THE app SHALL open the system save dialog with the file name `idontknow-<addon id>-<yyyy-MM-dd>.export` (the phone's local date), and the name SHALL contain nothing else.
- AC-30: WHEN the user confirms the save dialog THE app SHALL replace the whole content of the chosen file with the export, delete the temporary file and show `export_done` in a snackbar. On Android THE app SHALL first check that the number of bytes written equals the temporary file's size.
- AC-31: IF the user cancels the save dialog THEN THE app SHALL delete the temporary file and show nothing.
- AC-32: IF `export()`, encryption, writing the temporary file or copying it to the chosen place fails, or the temporary file no longer exists when the save dialog returns, THEN THE app SHALL delete the temporary file, try to delete the incomplete file at the chosen place (an older file there that wasn't touched yet stays), and show `export_failed` in a snackbar.
- AC-33: WHEN the app process starts THE app SHALL delete any temporary export file left from an earlier run. A save-dialog result that arrives afterwards is a failed copy (AC-32).

Privacy and accessibility
- AC-34: THE app SHALL NOT declare the network permission or include network code, as checked by `scripts/check-offline.sh`.
- AC-35: THE Android app SHALL set `allowBackup="false"` and data extraction rules that exclude every domain in all three sections: `cloud-backup`, `device-transfer` and `cross-platform-transfer`.
- AC-36: THE iOS app SHALL keep every file it stores under one app-private directory that has complete file protection and is excluded from backup (`isExcludedFromBackup`), both set before any file is created in it.
- AC-37: THE app SHALL give every room, card, button and navigation item in this spec a screen-reader label and a touch target of at least 48 × 48 dp.

Export passphrase
- AC-38: WHEN the user picks an addon on the Export data screen THE app SHALL show the dialog `export_passphrase_title` with `export_passphrase_warning`, two password fields `export_passphrase` and `export_passphrase_repeat`, and the buttons `export_continue` and `remove_cancel`.
- AC-39: WHILE the passphrase is not empty and shorter than 15 characters THE app SHALL show `export_passphrase_too_short`; WHILE it is empty or shorter than 15 characters THE app SHALL disable `export_continue`.
- AC-40: IF the two fields differ THEN THE app SHALL disable `export_continue`, and SHALL show `export_passphrase_mismatch` once something is typed in the second one.
- AC-41: WHEN the user taps `remove_cancel` in the passphrase dialog THE app SHALL close it and write nothing.
- AC-42: THE app SHALL encrypt the export with a key derived from the passphrase and a random salt, so the file can be decrypted on any device with the passphrase alone, and SHALL NOT store or log the passphrase. The passphrase SHALL be normalised to Unicode NFC and encoded as UTF-8 before key derivation; its length (AC-39) is counted in code points after normalisation.
- AC-43: THE export file SHALL start with an unencrypted header holding only a file format version, the addon id and the key-derivation parameters, followed by the encrypted data.

When something can't be read or saved
- AC-44: IF the stored list of added addons is corrupt THEN THE app SHALL start with no addon added, leave every addon's data untouched, and show `home_list_reset`. IF it can't be read for another reason (for example, the phone is locked) THEN THE Home screen SHALL show `home_load_failed` with a button `home_retry`, and THE app SHALL NOT show `home_empty` or overwrite the list.
- AC-45: IF saving the list fails when the user adds or removes an addon THEN THE app SHALL keep showing the stored state and show `addons_change_failed`.
- AC-46: IF the app can't tell whether an addon has data THEN THE Export data screen SHALL still list it, and exporting it SHALL end in AC-32.
- AC-47: WHILE an export is being prepared THE app SHALL show `export_working`, disable both dialog buttons and ignore a second request; back SHALL NOT close the dialog. WHILE the file is then being saved THE Export data screen SHALL show `export_working` and disable its list.
- AC-48: WHEN the app leaves the foreground THE app SHALL hide its content in the app switcher (Android 13 and later, and iOS). Android 10 to 12 offers this only together with blocking the user's own screenshots, so there the content stays visible.
- AC-49: IF the encrypted file would be larger than 20 MB (20,000,000 bytes), the most an import accepts (spec 002 AC-5), THEN THE app SHALL write nothing and show `export_too_large`.

## Data classification

| Field | Class | Stored where | Export | Delete |
| --- | --- | --- | --- | --- |
| Added addon ids, in room order | normal | DataStore (`core/storage`) | no (app setting, not user content) | entry removed on `remove_keep` or `remove_delete`; all cleared on uninstall |
| That an addon was used today, and the time of the latest (AC-53, AC-54) | same as the addon's data (health for the bowel tracker) | not stored or logged; asked from the addon and kept in memory while shown on Home and Today; hidden in the app switcher (AC-48) | no | nothing to delete |
| On-device log (`core/logging`) | normal: ids, states, error class names and the places in the code where a crash happened, never user content | app-private file under the protected directory (AC-36) | no | on uninstall |
| Export passphrase | secret | memory only, during the export | never | discarded when the dialog closes |
| Temporary export file | same as the exported addon's data; encrypted before it is written | app-private storage with complete file protection | is the export | deleted after save, cancel, failure (AC-30 to AC-32) or at next start (AC-33) |

Each addon's own data is classified in its spec. Data an addon keeps after `remove_keep` stays under
that addon's classification and is covered by its `deleteAllData()`.

## User-facing text

| Key | Text | Used by |
| --- | --- | --- |
| `app_title` | iDontKnow | AC-1 |
| `menu_open` | Open menu | AC-1 (screen-reader label) |
| `nav_today` | Today | AC-2 |
| `nav_add` | Add | AC-2 |
| `day_monday` … `day_sunday` | Monday, Tuesday, Wednesday, Thursday, Friday, Saturday, Sunday | AC-66 |
| `home_morning` | %1$s morning | AC-66 |
| `home_afternoon` | %1$s afternoon | AC-66 |
| `home_evening` | %1$s evening | AC-66 |
| `home_night` | %1$s night | AC-66 |
| `home_add_room` | Add room | AC-51 |
| `home_done_today` | Done today | AC-53 (screen-reader label) |
| `today_title` | Today | AC-1 |
| `today_done` | Done today | AC-54 |
| `today_todo` | Not yet today | AC-54 |
| `today_done_at` | At %1$s | AC-54 |
| `today_unknown` | Couldn't check. Open it to see. | AC-55 |
| `menu_house` | Your house | AC-57 |
| `menu_floor_ground` | Ground floor | AC-51, AC-57 |
| `menu_floor` | Floor %1$d | AC-51, AC-57 |
| `menu_rearrange` | Rearrange rooms | AC-57, AC-59, AC-67 (screen-reader label) |
| `menu_backup` | Back up to a file | AC-57, AC-60 |
| `menu_privacy` | Privacy | AC-57, AC-61 |
| `menu_about` | About | AC-57, AC-61 |
| `menu_close` | Close menu | AC-57 (screen-reader label) |
| `rearrange_earlier` | Move %1$s earlier | AC-59 (screen-reader label) |
| `rearrange_later` | Move %1$s later | AC-59 (screen-reader label) |
| `rearrange_done` | Done | AC-59 |
| `privacy_text` | Everything stays on this phone. The app can't use the internet. Backups are files you save yourself, locked with your passphrase. | AC-61 |
| `about_version` | Version %1$s | AC-61 |
| `about_licence_title` | Font licence | AC-61 |
| `about_font_licence` | Font: Outfit (SIL Open Font License) | AC-61 |
| `quick_add_title` | Quick add | AC-62 |
| `quick_add_empty` | None of your addons has a quick add yet. | AC-64 |
| `nav_settings` | Settings | AC-2 |
| `nav_home` | Home | AC-2 |
| `nav_addons` | Addons | AC-2 |
| `nav_back` | Back | AC-5 (screen-reader label) |
| `home_empty` | No addons yet. Add the ones you want from the Addons tab. | AC-9 |
| `home_empty_action` | Browse addons | AC-9 |
| `home_list_reset` | Your list of addons was reset. Your data is still here: add an addon again to see it. | AC-44 |
| `home_load_failed` | Couldn't load your addons. | AC-44 |
| `home_retry` | Try again | AC-44 |
| `addons_no_permissions` | Needs no permissions. | AC-12 |
| `addons_add` | Add | AC-13 |
| `addons_added` | Added | AC-15 |
| `addons_remove` | Remove | AC-15 |
| `addons_change_failed` | Couldn't save the change. Check there's free space and try again. | AC-45, AC-59 |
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
| `export_passphrase_too_short` | Use at least 15 characters. A few random words work well. | AC-39 |
| `export_passphrase_mismatch` | The passphrases don't match. | AC-40 |
| `export_working` | Preparing export… | AC-47 |
| `export_too_large` | This export is over 20 MB, too large to import again, so it wasn't saved. | AC-49 |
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
- Dragging rooms, choosing a room's floor, naming rooms or floors, and adding an empty floor: floors appear as rooms fill.
- Calendar and patterns views, a zoomed-out view of the whole house, and choosing what the bottom bar or quick add holds.
- Settings other than Export data and Import data (spec 002).
- Import of export files: spec 002 (Decision 2).
- Exporting all addons at once (Decision 3).
- App lock (ADR-0007 keeps it optional; not in v1).
- Sharing between users. The `shareable` flag from ADR-0017 is in the contract, off for every addon, and
  not shown anywhere in the shell in v1.
- Keeping the open screen across process death: the app always starts on Home (AC-3).

## Open questions

None. The first five decisions below were made on 7 Dec 2026, the rest on 22 Dec 2026 (model review), by Claude at
Cata's request, except numbers 8 and 9. Numbers 10 to 13 are from 28 Dec 2026, number 14 from 29 Dec 2026. Cata can override any of them.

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
4. **Home order: the order addons were added** (AC-7), until the user rearranges the rooms (AC-59, added 28 Dec 2026).
5. **Kept data of a removed addon:** it appears on the Export data screen (AC-26), so a backup is always
   possible. Deleting it means adding the addon again and removing it with `remove_delete`: one extra
   step for a rare case, instead of a second delete path to build and test.
6. **Passphrase of at least 15 characters** (AC-39). The file is meant to sit in a cloud drive, where someone who gets
   it can guess forever, offline. 15 is NIST's current minimum for a password used alone.
7. **Hide content in the app switcher even without an app lock** (AC-48). The lock is out of scope for v1, but health
   notes shouldn't be readable in the list of recent apps.
8. **Decided by Cata, December 2026:** the header says "iDontKnow"; no addon is added by default; removing one asks
   whether to delete its data; no app lock in v1. The bottom bar was Settings, Home, Addons until number 9.
9. **Decided by Cata, 28 Dec 2026:** Home is a house with a room per addon, there is a burger menu, and the bottom bar
   is Home, Today, Add, Addons, Settings (the "G2" mockups). The details below are by Claude at Cata's request:
10. **Floors fill themselves**, two rooms each, so there is no "Add a floor" and no empty floors to manage.
11. **Rearranging uses buttons, not dragging**: it works with a screen reader and needs far less code.
12. **Today and the tick show only that something was done and when**, never a rating, amount or note, because Home and
    Today are the screens someone else is most likely to see. That the tick itself is visible there is accepted: it is in
    the design Cata agreed (`docs/design/direction.md`, principle 2).
13. **Saving from quick add returns you to where you were**, not to the addon's list: it is the quick way in.
14. **Decided by Cata, 29 Dec 2026:** the house looks like the approved mockup. The first build followed a short description of it
    and lost the tiles, chimney, flag, grass, wooden floors, furniture colours, room widths, day line and rearrange button. The
    hours of AC-66 are by Claude, the same as in spec 001.

## Reviewer notes

spec-reviewer findings (7 Dec 2026) applied: split remove and export ACs, delete order and retry,
encrypted temporary file in app-private storage with cleanup at start, named backup checks, unknown
addon ids, back navigation, capability text and empty case, accessibility, export file name, keys used
in every AC. Turned into open question 5: export and delete of kept data for removed addons.
