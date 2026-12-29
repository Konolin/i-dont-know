# 003 – Language and formats

- Status: Draft
- Addon / module: `composeApp`, `androidApp`, `core/ui`, `core/storage`, every addon (its translations)
- Related: spec 000 (Settings screen, Today), spec 001 (dates, times and rating of the bowel tracker),
  spec 002 (its result message counts things), ADR-0009 (English only for v1; this spec's plan replaces it), ADR-0025
  (Outfit font)

## Problem

The app speaks only English and has one fixed way to write dates and times: "7 Dec 2026" and a 24-hour clock. Someone
who reads another language more easily, or whose phone uses a 12-hour clock, gets an app that doesn't match the rest of
their phone. All text already sits in string resources (ADR-0009), so the app can be translated, but it has no
translations, no way to choose a language, and no format settings.

## User stories

- As a user, I want the app in my own language so that I understand every screen without translating in my head.
- As a user, I want to choose the app's language myself so that it can differ from my phone's language.
- As a user, I want to choose how dates are written so that I read them correctly at a glance.
- As a user, I want to choose a 12-hour or 24-hour clock so that times look the way I'm used to.
- As a user, I want calendars to start on the day my week starts so that I don't pick the wrong date.
- As a user, I want the app to follow my phone's language, clock and week from the first start so that I only open these settings if I want
  something different.

## Acceptance criteria (EARS)

Settings screen
- AC-1: THE Settings screen SHALL show, above `settings_export`, the heading `settings_formats` and below it four rows in this order: `settings_language`, `settings_date`, `settings_time` and `settings_week_start`, each with its current choice as a second line.
- AC-2: WHEN the user taps one of these rows THE app SHALL show a dialog titled with the row's name, with that setting's options as a single-choice list, the current choice selected, and the button `remove_cancel`.
- AC-3: WHEN the user picks an option THE app SHALL save it and close the dialog.
- AC-4: WHEN a choice is saved THE app SHALL show it in every text, date, time and calendar of the app without a restart, and stay on the Settings screen.
- AC-5: WHEN the user taps `remove_cancel` or dismisses the dialog THE app SHALL close the dialog and change nothing.
- AC-6: IF saving a choice fails THEN THE app SHALL close the dialog, keep the previous choice and show `settings_save_failed` in a snackbar.
- AC-7: THE app SHALL remember the four choices across app restarts and device reboots.
- AC-8: IF the stored choices can't be read, or a stored value is one this version doesn't know, THEN THE app SHALL use the default of each affected setting, start normally, and overwrite a stored choice only when the user picks a new one.

Language
- AC-9: THE language setting SHALL offer `settings_same_as_phone` (the default), `language_english` and `language_romanian`. Each language's name is written in that language, whatever language the app is in.
- AC-10: WHILE the language is `settings_same_as_phone` THE app SHALL use the first language in the phone's language list that the app offers, or English if it offers none of them.
- AC-11: THE app SHALL keep the chosen language only in its own storage, and SHALL NOT hand it to Android's app-language setting (question 6).
- AC-12: WHEN the phone's language changes while the app is open and the language setting is `settings_same_as_phone` THE app SHALL show the new language when it is next in the foreground.
- AC-30: WHILE Android hasn't ended the app, a change of language SHALL leave the open screen open and keep what the user typed there, except a passphrase (AC-31).
- AC-31: WHEN the language changes while a passphrase dialog is open THE app SHALL empty its passphrase fields, and SHALL NOT write a passphrase to storage or saved screen state (spec 000 AC-42).
- AC-13: THE app SHALL show every text of the shell and of every addon in the chosen language. Text the user typed, the app's name and the font's licence text (spec 000 AC-61) stay as they are.
- AC-14: THE CI checks SHALL fail when a language misses a text or a plural form it needs, has a text that English doesn't, or uses different placeholders in one.
- AC-15: WHERE a text counts things THE app SHALL use the plural forms of the chosen language (Romanian has three: "1 intrare", "2 intrări", "20 de intrări"). A text with several counts, such as `import_done` (spec 002 AC-18), is built from one plural text per count.
- AC-16: THE app SHALL show the bottom bar's labels on one line without cutting them off, in every language, on a 360 dp wide screen at font scale 1.3.

Dates
- AC-17: THE date setting SHALL offer the five formats in the table below, each shown as in the column "Shown in the setting", which is always 31 December 2026: a day above 12 shows which number is the day. The first is the default.
- AC-18: THE app SHALL write every date it shows in the chosen format, using the "with weekday" form where a spec asks for a date without the year (spec 001 AC-47). "Today" and "Yesterday" stay words.
- AC-19: THE app SHALL take the short names of months and weekdays from its own texts in the chosen language, so a date looks the same on every phone.

The last two columns show 7 December 2026 as an example.

| Format | Shown in the setting | Full date | With weekday, without year |
| --- | --- | --- | --- |
| Day, month name, year | 31 Dec 2026 | 7 Dec 2026 | Mon 7 Dec |
| Day.month.year | 31.12.2026 | 07.12.2026 | Mon 07.12 |
| Day/month/year | 31/12/2026 | 07/12/2026 | Mon 07/12 |
| Month/day/year | 12/31/2026 | 12/07/2026 | Mon 12/07 |
| Year-month-day | 2026-12-31 | 2026-12-07 | Mon 12-07 |

Times
- AC-20: THE time setting SHALL offer `settings_same_as_phone` (the default), `time_24_hour` and `time_12_hour`.
- AC-21: WHILE the time setting is `settings_same_as_phone` THE app SHALL use the phone's own 12-hour or 24-hour setting, and read it again each time the app returns to the foreground.
- AC-22: THE app SHALL write a time on the 24-hour clock with two-digit hours ("08:05", "20:05"), and on the 12-hour clock as in `time_am` and `time_pm` with no leading zero ("8:05 AM", "8:05 PM"); five past midnight is "12:05 AM" and five past noon "12:05 PM".

Week, pickers and numbers
- AC-23: THE week setting SHALL offer `settings_same_as_phone` (the default), `week_monday`, `week_saturday` and `week_sunday`. WHILE it is `settings_same_as_phone` THE app SHALL use the phone's own first day of the week where the phone has that setting, otherwise the one usual in the phone's region, and read it again each time the app returns to the foreground.
- AC-24: THE app's date pickers SHALL show month and weekday names in the chosen language, start the week on the chosen day, and write the picked date in the chosen format. A date is picked from the calendar, not typed.
- AC-25: THE app's time pickers SHALL use the chosen clock.
- AC-26: THE app SHALL write decimal numbers with the decimal separator of the chosen language ("3.5" in English, "3,5" in Romanian). There is no separate setting for it.

What doesn't change
- AC-27: THE app SHALL store and export the same data whatever the four choices are: stored values, the export's content and its file name (spec 000 AC-29) SHALL NOT depend on them.
- AC-28: For dates and times, THE choices SHALL change only how they are written, never which one is meant: the time zone, the time-of-day names (spec 001 AC-3) and what counts as today stay as their specs say.

Accessibility
- AC-29: THE app SHALL give every control in this spec a screen-reader label and a touch target of at least 48 × 48 dp, and SHALL announce which option is selected.

## Data classification

| Field | Class | Stored where | Export | Delete |
| --- | --- | --- | --- | --- |
| Language | normal | DataStore (`core/storage`) | no (app setting, not user content) | on uninstall |
| Date format | normal | DataStore (`core/storage`) | no | on uninstall |
| Clock (12-hour or 24-hour) | normal | DataStore (`core/storage`) | no | on uninstall |
| First day of the week | normal | DataStore (`core/storage`) | no | on uninstall |

The phone's language list, region and clock setting are read when needed and not stored or logged.

## User-facing text

The English wording. The Romanian wording of these and of all existing texts is recorded only in the Romanian string files
(question 3).

| Key | Text | Used by |
| --- | --- | --- |
| `settings_formats` | Language and formats | AC-1 |
| `settings_language` | Language | AC-1 |
| `settings_date` | Date format | AC-1 |
| `settings_time` | Time format | AC-1 |
| `settings_week_start` | First day of the week | AC-1 |
| `settings_same_as_phone` | Same as phone | AC-9, AC-20, AC-23 |
| `settings_save_failed` | Couldn't save the change. Check there's free space and try again. | AC-6 |
| `language_english` | English | AC-9; the same in every language |
| `language_romanian` | Română | AC-9; the same in every language |
| `time_24_hour` | 24-hour (20:05) | AC-20 |
| `time_12_hour` | 12-hour (8:05 PM) | AC-20 |
| `time_am` | %1$s AM | AC-22 |
| `time_pm` | %1$s PM | AC-22 |
| `week_monday` | Monday | AC-23 |
| `week_saturday` | Saturday | AC-23 |
| `week_sunday` | Sunday | AC-23 |
| `month_short_1` to `month_short_12` | Jan, Feb, Mar, Apr, May, Jun, Jul, Aug, Sep, Oct, Nov, Dec | AC-19 |
| `weekday_short_1` to `weekday_short_7` | Mon, Tue, Wed, Thu, Fri, Sat, Sun | AC-19 |

`remove_cancel` is spec 000's.

## Permissions and platform services

None. Text the system draws itself, such as permission prompts, the save dialog and the system location button
(spec 001 AC-27), is in the language Android picks.

## Out of scope

- Languages other than English and Romanian. A later one is a set of string files, unless it needs right-to-left
  layout or letters the Outfit font lacks (ADR-0025).
- Currency and amounts: they belong to the accounting addon's spec.
- Units of measure: the only one shown today is metres.
- Choosing the time zone, custom date patterns, other calendars than the Gregorian one, week numbers.
- Android's own page for choosing an app's language (Android 13 and later; question 6).
- The Google Play listing in Romanian.
- iOS, until release 1 is fully developed (DEC-0014).

## Open questions

Question 1 is answered. Each of the others has a proposed answer, which the criteria above already assume.

1. When is this built? **Answered by Cata, 29 Dec 2026: after release 1.** None of release 1's goals
   (`docs/product/vision.md`) need it, and by then the wording has settled, so nothing is translated twice.
2. Which languages first? – blocks: AC-9. Proposed: only Romanian next to English; more later, one at a time.
3. Who approves the Romanian wording, and where is it recorded? – blocks: AC-13. Proposed: Claude writes it straight into
   the string files, and Cata reads it in the pull request before merging, because no check can tell whether a translation
   sounds natural. A copy in every spec would only drift.
4. Are these defaults right: the clock follows the phone, and dates stay as "7 Dec 2026"? – blocks: AC-17, AC-20.
   Proposed: yes. Today the clock is always 24-hour, so only phones set to 12-hour see a change. A month written as a
   word can't be misread as another date, unlike 07/12.
5. Is the first day of the week worth a setting? – blocks: AC-23, AC-24. Proposed: yes, although only the date picker
   shows a week today, because calendar views are a likely later addition.
6. Should the language also appear on Android's own app-language page? – blocks: AC-11. Proposed: no. Android then stores
   the choice itself and
   [puts it in its own backup](https://gitlab.e.foundation/e/os/android_frameworks_base/-/commit/e5fffb8ecff347f6f7c40363d032b2345a38528f),
   and we found no documented way for an app to opt out. It is only a language, but constitution 1 allows no OS cloud
   backup. The setting inside the app does the same job.

## Notes for the plan

- New ADR replacing ADR-0009 (its "revisit when" has come). It also settles how the language is switched: the Compose
  Multiplatform docs call their own way a
  [temporary workaround](https://kotlinlang.org/docs/multiplatform/compose-resource-environment.html) and point to
  Android's per-app language API for production apps, which question 6 rules out.
- There is [no common API](https://kotlinlang.org/docs/multiplatform/compose-regional-format.html) for regional formats, so
  one formatter in `core/ui` should write every date, time and decimal number, and no screen its own.
- Check first, on a temporary screen: whether the Material 3 date picker can start the week on a chosen day and write its
  headline in the chosen format and language (AC-24). If it can't, AC-24 comes back to Cata before anything is built.
- The Outfit font file in `core/ui` already has the Romanian letters ă, â, î, ș and ț (checked 29 Dec 2026).
- The pull requests that build this also change: spec 000 AC-25, AC-54 and the settings line in its Out of
  scope; spec 001 AC-7, AC-13, AC-18 and AC-47; spec 002 AC-18 (`import_done`); the "English only" rule in `CLAUDE.md`;
  the spec template; and `addons/_template` with `/new-addon`, so a new addon starts with every language.

## Reviewer notes

spec-reviewer findings (29 Dec 2026) applied: ended app and passphrase fields (AC-30, AC-31),
no overwriting after a failed read (AC-8), dialog on a failed save (AC-6), texts that stay in English (AC-13), plural
forms in the check and in `import_done` (AC-14, AC-15), when the week start is read (AC-23), every date in the picker (AC-24),
Android's own backup of the language (AC-11, question 6), and the full list of specs to change.
