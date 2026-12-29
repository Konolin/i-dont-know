# 005 – Report a problem

- Status: Ready for planning
- Addon / module: `composeApp`, `androidApp`, `core/logging`, `core/storage`
- Related: ADR-0013 (local crash log), ADR-0027 (sharing the report), ADR-0014 (Kermit), spec 000 (About screen, on-device log), issue #34 (view or export the
  log). Number 004 is kept for the leaving-home checklist.

## Problem

The app keeps a log of errors and crashes on the phone, because it sends nothing (ADR-0011). ADR-0013 promises that the user
can view and export that log, but no screen does it, so a tester who hits a bug can only describe it from memory. The log also
leaves out facts needed to find a bug: the app and Android version, which database error it was, crashes while the app starts,
and freezes. This feature gives the user a report they can read and share by hand, and fills those gaps.

## User stories

- As a user, I want to send a report of a problem so that it can be fixed without me explaining technical details.
- As a user, I want to read the report before I share it so that I know what I give away.
- As a user, I want to hear after a crash that there is a report so that I don't have to know where it is.
- As the developer, I want the report to say what failed, where in the code and on which version so that I can reproduce the bug.

## Acceptance criteria (EARS)

Report screen
- AC-1: THE About screen SHALL show the entry `problem_title` between `about_version` and `about_font_licence`.
- AC-2: WHEN the user taps `problem_title` THE app SHALL show a screen titled `problem_title` with a back button and no bottom bar, holding `problem_explanation`, the button `problem_share` and below them the report.
- AC-3: THE report SHALL start with these four lines, then an empty line, then the log lines, newest first: `App <version name> (<version code>)`, `Android <version>`, `Phone <manufacturer> <model>`, `Times are in UTC`.
- AC-4: THE report SHALL hold at most 50,000 characters, counting everything that is shared: the first lines, line breaks and the closing line below. IF the whole log doesn't fit THEN THE app SHALL keep the newest lines that fit in full together with the closing line `Older lines left out`, and leave out all others. IF not even the newest line fits that way THEN THE app SHALL cut off its end so that the report has exactly 50,000 characters, closing line included.
- AC-5: IF the log has no lines THEN THE app SHALL show the four first lines and `problem_empty` below the report, and `problem_share` SHALL still work.
- AC-6: IF the log can't be read THEN THE app SHALL show the four first lines and `problem_load_failed` with the button `home_retry`, and `problem_share` SHALL still work.
- AC-23: WHILE the log is being read THE app SHALL show the four first lines and disable `problem_share`.
- AC-7: WHILE the screen is open THE app SHALL NOT change the shown report, except when the log has been read (AC-23), also after `home_retry`.
- AC-27: WHEN the user taps `problem_share` THE app SHALL show a dialog with `problem_warning_title`, `problem_warning` and the buttons `problem_warning_share` and `remove_cancel`, every time. `remove_cancel`, a tap outside it or back SHALL close it and share nothing.
- AC-8: WHEN the user taps `problem_warning_share` THE app SHALL close the dialog and open Android's share sheet with exactly the shown report as plain text. `problem_empty` and `problem_load_failed` are not part of it.
- AC-9: THE app SHALL share the report only through that button, SHALL NOT write it to a file, and SHALL NOT suggest an app or a recipient.
- AC-10: THE report SHALL be in English whatever the app's language is.

After a crash
- AC-11: WHEN Home is first shown after a crash that the app stored as not told (AC-26) THE app SHALL show `problem_crashed` in a snackbar with the action `problem_open`, until the user taps it or dismisses it, for at most 10 seconds. Once it has been shown, the crash counts as told and isn't shown again. Several crashes since the last time count as one.
- AC-12: WHEN the user taps `problem_open` THE app SHALL open the report screen; back from it returns to Home.
- AC-13: IF the app can't store or read that it crashed THEN THE app SHALL start normally without the snackbar. IF it can't store that the user was told THEN the snackbar MAY return at the next start.

What the log holds
- AC-14: THE app SHALL start noting uncaught errors as the first step of its own start code, before it loads storage, the addons or any other part, and SHALL note each with the error types and the places in the code, and never the error's message (ADR-0013).
- AC-26: WHEN an uncaught error is noted (AC-14) THE app SHALL also store, in a file of its own and without needing storage, Koin or the addons to be loaded, that the user hasn't been told. IF either the log line or this file can't be written THEN THE app SHALL still try the other, and SHALL let Android end the app as usual.
- AC-15: WHEN the first line since the process started is written to the log THE app SHALL first write a line with the app version, its version code and the Android version. A start without any other line SHALL write nothing.
- AC-16: WHEN a database error is logged THE app SHALL add SQLite's number for the error if it is known, and no other part of the error's message.
- AC-17: WHEN the app starts on Android 11 or later THE app SHALL log each time, newer than the newest one already logged, that Android ended the app because it froze, crashed in native code, couldn't start or used too many resources, or ended it for lack of memory while it was on screen: the kind and Android's time of it, and nothing else that Android recorded. The first check covers every record Android still has. The line's place in the log is when it was written.
- AC-18: IF Android's record or the time of the newest one logged can't be read or saved THEN THE app SHALL start normally and log the kind of failure. The same record may then be logged twice, but none is lost.
- AC-19: WHEN an addon's database has been upgraded to a new schema version THE app SHALL log the addon's id and both versions.
- AC-20: WHEN the app finds that the stored list of added addons is damaged (spec 000 AC-44) THE app SHALL log it, once per process.
- AC-21: THE app SHALL NOT log normal use: no opened screen, no start of the app by itself, and no entry that was saved, changed or deleted without an error.
- AC-24: WHEN the user has deleted an addon's data (`remove_delete`, spec 000 AC-19) THE app SHALL also delete the whole log, because its lines can show when that addon was used. IF that fails THEN the addon still counts as removed and the app SHALL try again at its next start.

Accessibility
- AC-22: THE app SHALL give every control in this spec a screen-reader label and a touch target of at least 48 × 48 dp.
- AC-25: THE app SHALL wrap the report's lines instead of scrolling them sideways, also at font scale 2.0.

## Data classification

| Field | Class | Stored where | Export | Delete |
| --- | --- | --- | --- | --- |
| On-device log, with the new lines of AC-15 to AC-20 | health: ids, versions, kinds of error and places in the code, never what the user entered. A line can still show that the bowel tracker is used, and when something in it failed | app-private file, at most about 512 KB (spec 000) | not in an addon's export; the user can share it as the report | oldest lines overwritten when full; all with any addon's data (AC-24) and on uninstall |
| The report, with the phone's manufacturer and model | health, as the log; the model is normal | memory only, while the screen is open | shared by the user (AC-8) | gone when the screen closes |
| That the app crashed and the user hasn't been told | normal | app-private file | no | once told (AC-11); on uninstall |
| Time of the newest Android record logged (AC-17) | normal | app-private file | no | overwritten by a newer one; on uninstall |
| That the log still has to be deleted (AC-24) | normal | app-private file | no | once the log is deleted; on uninstall |

The app the user picks in the share sheet receives the report and can keep or send it. That is the user's own step, as with an
export file. The app itself still has no network access.

## User-facing text

| Key | Text | Used by |
| --- | --- | --- |
| `problem_title` | Report a problem | AC-1, AC-2 |
| `problem_explanation` | This report helps find out what went wrong. It has errors with their times, your app and Android versions and your phone model, but nothing you entered. Nothing is sent until you share it. | AC-2 |
| `problem_share` | Share report | AC-2, AC-27 |
| `problem_warning_title` | Share this report? | AC-27 |
| `problem_warning` | It isn't locked with a passphrase, and it can show which addons you use and when. Send it only to someone you trust, and don't post it publicly. | AC-27 |
| `problem_warning_share` | Share | AC-27 |
| `problem_empty` | No problems noted so far. | AC-5 |
| `problem_load_failed` | Couldn't load the error details. | AC-6 |
| `problem_crashed` | The app closed because of an error last time. | AC-11 |
| `problem_open` | See report | AC-11 |
| `privacy_text` (spec 000, changed) | Everything stays on this phone unless you share it. The app can't use the internet. Backups are files you save yourself, locked with your passphrase. Problem reports leave only when you share one. | spec 000 AC-61 |

`home_retry` and `remove_cancel` are spec 000's. The lines of the report itself (AC-3, AC-4) are fixed technical English, not string resources (AC-10).

## Permissions and platform services

No permission. Sharing uses Android's share sheet (`ACTION_SEND`, plain text), so no file and no file provider is needed. The
reasons Android ended the app come from
[`ApplicationExitInfo`](https://developer.android.com/reference/android/app/ApplicationExitInfo), which exists from Android 11;
on Android 10 AC-17 does nothing.

## Out of scope

- Sending anything by itself, a crash SDK, or a form in the app (ADR-0011, ADR-0013).
- Screenshots or addon data in the report.
- A button that clears only the log: deleting an addon's data does it (AC-24), and old lines are overwritten.
- The snackbar of AC-11 after a freeze or a crash in native code. The log has them (AC-17).
- Reaching the report when the app crashes at every start. The crash is noted (AC-14) and can be shared once an update starts again.
- iOS, until release 1 is fully developed (DEC-0014).

## Open questions

None. Cata answered all four on 29 Dec 2026, each as proposed, and added the warning before sharing (AC-27).

## Decisions

1. **The report leaves the phone unencrypted** (AC-8), after a warning that the user confirms (AC-27). Cata, 29 Dec 2026:
   the warning is enough protection. It holds nothing the user
   entered, and a passphrase would only get in the way of whoever helps (ADR-0027, constitution 1).
2. **Reports go privately to Cata**, who tells testers where; the app names no address. GitHub issues are public, and a report can
   show when someone used the bowel tracker, so the bug form asks for the first four lines and the error, not the whole report.
3. **The app says once after a crash that there is a report** (AC-11 to AC-13). Otherwise most people never find the screen.
4. **Built after spec 001 and before anyone besides Cata tests the app.**

## Notes for the plan

- The pull requests that build this also change: spec 000 AC-19, AC-61, `privacy_text` and its row about the log; the bug form in
  `.github/ISSUE_TEMPLATE/bug.yml` (decision 2); issue #34; and `ios-later.md`.
- When the release build starts shortening class names (R8), the error types and places in the log become unreadable without
  that build's mapping file. Keep it with every release.
- Check on a phone that the share sheet takes the longest report (AC-4).

## Reviewer notes

spec-reviewer findings (29 Dec 2026) applied: the log and report classed as health and deleted with an addon's data (AC-24), the ADR
and constitution change (decision 1), reports kept out of public issues (decision 2), the loading state (AC-23), when a crash counts
as told (AC-11, AC-13), Android's records (AC-17, AC-18), where crash noting starts (AC-14) and a fuller `problem_explanation`.
Whether a freeze also shows the snackbar was settled as no, under Out of scope.
