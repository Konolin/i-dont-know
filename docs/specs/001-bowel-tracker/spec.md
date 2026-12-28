# 001 – Bowel tracker

- Status: Ready for planning
- Addon / module: `addons/bowel-tracker`, `core/location` (new, ADR-0018)
- Related: spec 000 (addon platform), ADR-0018 (one-shot device location), ADR-0017 (sync-ready
  data), ADR-0011, ADR-0012

## Problem

Cata wants a quick, private log of bowel movements: when it happened, how it went, and optionally where.
Logging has to take a few seconds, so only the time and a rating are required. The data is health data
and, with a position, location data, so it stays on the phone and is fully covered by export and delete.
v1 is logging only; statistics and a map come later.

## User stories

- As a user, I want to log a bowel movement in a few taps, with the time filled in, so that logging is not a chore.
- As a user, I want to rate each one from 0 to 5 stars in half steps so that I can record how it went.
- As a user, I want to optionally record where it happened (my phone's position, a tag like Home or
  Work, a short note) so that I can look back at it later.
- As a user, I want to see past entries newest first and open one for its details so that I can review my log.
- As a user, I want to edit or delete an entry so that I can fix mistakes.

## Acceptance criteria (EARS)

Entry list (the addon's start screen)
- AC-1: WHEN the user opens the bowel tracker THE app SHALL show the entry list, sorted by entry time newest first, and by creation time newest first when two entry times are equal.
- AC-2: THE entry list SHALL show for each entry its local calendar date, its time of day (AC-3), its star rating and its tag if it has one.
- AC-3: THE app SHALL compute the time of day from the entry's local time in its stored time zone: `bowel_time_morning` 05:00–11:59, `bowel_time_noon` 12:00–16:59, `bowel_time_evening` 17:00–21:59, `bowel_time_night` 22:00–04:59. The date shown is the local calendar date, so an entry at 02:00 on 8 Dec shows 8 Dec, Night.
- AC-4: THE entry list SHALL NOT show the description or the location.
- AC-47: THE entry list SHALL show the date as `bowel_date_today` or `bowel_date_yesterday` when the entry's local date (AC-3) equals today's or yesterday's date in the device's time zone, as weekday, day and short month ("Mon 7 Dec") for other dates in the current year, and as day, short month and year ("7 Dec 2025") for any other year.
- AC-5: WHILE there are no entries THE entry list SHALL show `bowel_list_empty`.
- AC-6: THE entry list SHALL show a `bowel_add` button.
- AC-50: IF loading entries fails THEN THE app SHALL show `bowel_load_failed`, and SHALL NOT show `bowel_list_empty`.

Detail
- AC-7: WHEN the user taps an entry THE app SHALL show its detail screen with the date and time (hours and minutes) in the entry's stored time zone, and the rating.
- AC-8: THE detail screen SHALL show the tag, or `bowel_detail_no_tag` if there is none.
- AC-9: THE detail screen SHALL show the description, or `bowel_detail_no_description` if it is empty.
- AC-10: THE detail screen SHALL show `bowel_detail_location` with the accuracy in metres if a location was saved, or `bowel_detail_no_location` if not, and SHALL NOT show the coordinates.
- AC-11: THE detail screen SHALL show `bowel_edit` and `bowel_delete` buttons.
- AC-51: THE detail screen SHALL show `bowel_not_medical_advice` below the entry (DEC-0010).

Entry form (add and edit)
- AC-12: WHEN the user taps `bowel_add` THE app SHALL open the entry form titled `bowel_form_add_title`, with the time set to the current device time in the device's time zone, no rating, no tag, no location and an empty description.
- AC-13: THE entry form SHALL let the user change the date, from 2 Jan 1970 on (so its UTC time is never before 1970, spec 002 AC-22), and the time (hours and minutes).
- AC-14: IF the chosen local time does not exist because of a daylight-saving change THEN THE app SHALL move it forward by the length of the gap (02:30 becomes 03:30); IF it exists twice THEN THE app SHALL use the earlier one.
- AC-49: WHILE the user has not changed the date or time THE app SHALL save the exact time the form opened with, and SHALL NOT apply AC-15.
- AC-15: IF the chosen date and time is later than the current time when the user taps `bowel_save` THEN THE app SHALL keep the form open with all values, show `bowel_time_in_future` under the time field, and save nothing.
- AC-16: THE entry form SHALL let the user pick a rating from 0 to 5 stars in steps of 0.5, 0 included, with one rating control: tapping or dragging along the stars sets the nearest half star, the area before the first star sets 0, and screen readers can raise and lower the value by half a star. AC-46 applies to the control as a whole.
- AC-17: WHILE no rating is picked THE entry form SHALL show `bowel_rating_none` and disable `bowel_save`.
- AC-18: THE rating control SHALL announce its value to screen readers as `bowel_rating_a11y`, with whole values written without decimals ("3") and half values with one decimal and a dot ("3.5"), or as `bowel_rating_none` when no rating is picked.
- AC-19: THE entry form SHALL let the user pick at most one tag from `bowel_tag_home`, `bowel_tag_work` and `bowel_tag_friends_home`, or no tag.
- AC-20: THE entry form SHALL let the user type a description of at most 500 Unicode code points and show `bowel_description_count`.
- AC-21: IF typed or pasted text would make the description longer than 500 code points THEN THE app SHALL drop the part of the new text that doesn't fit and keep the text already there.
- AC-22: WHEN the user taps `bowel_save` with a rating and a time that is not in the future THE app SHALL store the entry with the time zone the form opened with (AC-12) and return to the screen the form was opened from: the entry list, which shows it, or the screen quick add was opened on (spec 000 AC-63).
- AC-23: IF storing the entry fails THEN THE app SHALL keep the form open with all values and show `bowel_save_failed`.
- AC-24: WHEN the user taps `bowel_edit` THE app SHALL open the entry form titled `bowel_form_edit_title`, filled with that entry's values.
- AC-25: WHEN the user saves an edited entry THE app SHALL update that entry, set its `updatedAt` to now, or to 1 ms after its previous `updatedAt` if that is later, and keep its stored time zone.
- AC-26: WHEN the user taps back or uses system back on the entry form while any value differs from the values the form opened with THE app SHALL ask `bowel_discard_title` with `bowel_discard` and `bowel_keep_editing`.

Location
- AC-27: WHILE the user is adding a new entry THE entry form SHALL show a location button and SHALL NOT read the device location until the user taps it. On iOS the button's text is `bowel_location_use`; on Android it is the system's own location button with its label "Use precise location", which Google Play requires (ADR-0018).
- AC-48: WHILE the user is editing an existing entry THE entry form SHALL NOT show the location button; it SHALL show `bowel_location_remove` if the entry has a location.
- AC-28: WHILE the location button is shown THE entry form SHALL show `bowel_location_rationale` below it. WHEN the user taps the button, device location is on, and permission is neither granted nor blocked, THE app SHALL show the system prompt for location while the app is in use. On Android 17 and later the system's button shows its own prompt.
- AC-29: WHILE the app is waiting for a position THE entry form SHALL show `bowel_location_finding` in place of the location button, and the rest of the form SHALL stay usable.
- AC-30: WHEN permission is granted THE app SHALL request one current position and attach its latitude, longitude and accuracy to the form, showing `bowel_location_saved`.
- AC-31: WHERE the user granted only approximate location THE app SHALL attach the approximate position with its reported accuracy.
- AC-32: IF the user denies the permission THEN THE app SHALL show `bowel_location_denied` and keep the form usable without a location.
- AC-33: IF the system refuses the permission without showing a prompt (denied permanently, or "Don't Allow" on iOS) when the user taps the location button THEN THE app SHALL show `bowel_location_blocked` with a `bowel_open_settings` button that opens the app's system settings.
- AC-34: WHEN the user taps the location button THE app SHALL check whether device location is on, before asking for the permission or, on Android 17 and later where the system's button asks by itself, right after; IF it is off THEN THE app SHALL show `bowel_location_off` and keep the form usable without a location.
- AC-35: IF no position with a valid accuracy arrives within 30 seconds, or the platform reports a failure earlier, THEN THE app SHALL stop the request, show `bowel_location_unavailable` and keep the form usable without a location.
- AC-36: WHEN the user leaves the entry form, or the app goes to the background, while a position request is running THE app SHALL cancel the request. Saving while a request runs saves the entry without a position.
- AC-37: WHILE a location is attached to the form THE entry form SHALL show a `bowel_location_remove` button that removes it.
- AC-38: THE app SHALL request location only while the entry form is on screen, never in the background, and SHALL NOT store or log any position that is not saved in an entry, including one removed or discarded from the form.

Delete
- AC-39: WHEN the user taps `bowel_delete` THE app SHALL ask `bowel_delete_title` with `bowel_delete_confirm` and `bowel_cancel`.
- AC-40: WHEN the user confirms the delete THE app SHALL, in one transaction, remove the entry and record its id with the time of the delete (now, or 1 ms after the entry's `updatedAt` if that is later), and return to the entry list without it.
- AC-41: IF the delete fails THEN THE app SHALL keep the entry unchanged and show `bowel_delete_failed`.

Addon contract
- AC-42: THE addon's `export()` SHALL write every entry with these fields: id, entry time (UTC), time zone id, rating, tag, latitude, longitude, accuracy, description, createdAt, updatedAt; plus a top-level `formatVersion` of 1.
- AC-43: THE addon's `deleteAllData()` SHALL physically remove every entry, every record of a deleted one, and its database file (spec 000 AC-19 to AC-21).
- AC-44: THE addon SHALL declare the location capability with the text `bowel_capability_location` (spec 000 AC-12).
- AC-45: IF an entry's stored time zone id is not known to the device THEN THE app SHALL show that entry in the device's current time zone.
- AC-52: THE addon SHALL offer the quick action `bowel_add`, which opens the entry form as in AC-12 (spec 000 AC-62, AC-63).
- AC-53: THE addon SHALL report something done today when an entry's time falls on today's date in the device's time zone, with the latest such time, and SHALL NOT create its database file to answer (spec 000 AC-53 to AC-55).
- AC-46: THE app SHALL give every control in this addon a screen-reader label and a touch target of at least 48 × 48 dp.

## Data classification

The whole entry row is treated as health data: even the tag or the time alone, next to a bowel movement,
is health-related. Location fields are also location data.

| Field | Class | Stored where | Export | Delete (AC-40) | `deleteAllData()` |
| --- | --- | --- | --- | --- | --- |
| Entry id (UUID) | normal | `bowel_entry` | yes | removed | removed |
| Entry time (UTC instant) | health | `bowel_entry` | yes | removed | removed |
| Time zone id at logging | health | `bowel_entry` | yes | removed | removed |
| Rating (stored as 0–10 half stars) | health | `bowel_entry` | yes | removed | removed |
| Tag (Home / Work / Friend's home / none) | health | `bowel_entry` | yes | removed | removed |
| Latitude, longitude, accuracy (m) | location, health | `bowel_entry` | yes | removed | removed |
| Description (≤ 500 code points) | health | `bowel_entry` | yes | removed | removed |
| createdAt | normal | `bowel_entry` | yes | removed | removed |
| updatedAt | normal | `bowel_entry` | yes | removed | removed |
| Id and delete time of a deleted entry | normal | `deleted_record` | no | added | removed |

The time zone is stored so the time of day (AC-3) doesn't change when the user later travels.

## User-facing text

| Key | Text | Used by |
| --- | --- | --- |
| `bowel_name` | Bowel tracker | spec 000 AC-7, AC-11 |
| `bowel_room` | Bathroom | spec 000 AC-7 |
| `bowel_description` | Log when, how it went, and optionally where. | spec 000 AC-11 |
| `bowel_list_title` | Bowel tracker | AC-1 (top bar) |
| `bowel_list_empty` | No entries yet. Log your first one with the button below. | AC-5 |
| `bowel_load_failed` | Couldn't load your entries. Close the app and try again. | AC-50 |
| `bowel_add` | Add entry | AC-6 |
| `bowel_time_morning` | Morning | AC-3 |
| `bowel_time_noon` | Noon | AC-3 |
| `bowel_time_evening` | Evening | AC-3 |
| `bowel_time_night` | Night | AC-3 |
| `bowel_date_today` | Today | AC-47 |
| `bowel_date_yesterday` | Yesterday | AC-47 |
| `bowel_detail_title` | Entry | AC-7 (top bar) |
| `bowel_detail_no_tag` | No tag | AC-8 |
| `bowel_detail_no_description` | No notes | AC-9 |
| `bowel_detail_location` | Location saved (±%1$d m) | AC-10 |
| `bowel_detail_no_location` | No location | AC-10 |
| `bowel_not_medical_advice` | For your own records. Not medical advice. | AC-51 |
| `bowel_edit` | Edit | AC-11 |
| `bowel_delete` | Delete | AC-11 |
| `bowel_form_add_title` | New entry | AC-12 |
| `bowel_form_edit_title` | Edit entry | AC-24 |
| `bowel_time_label` | Time | AC-13 |
| `bowel_time_in_future` | The time can't be in the future. | AC-15 |
| `bowel_rating_label` | Rating | AC-16 |
| `bowel_rating_none` | Not rated | AC-17, AC-18 |
| `bowel_rating_a11y` | %1$s of 5 stars | AC-18 |
| `bowel_tag_label` | Tag | AC-19 |
| `bowel_tag_home` | Home | AC-19 |
| `bowel_tag_work` | Work | AC-19 |
| `bowel_tag_friends_home` | Friend's home | AC-19 |
| `bowel_description_hint` | Notes (optional) | AC-20 |
| `bowel_description_count` | %1$d / 500 | AC-20 |
| `bowel_save` | Save | AC-15, AC-22 |
| `bowel_save_failed` | Couldn't save the entry. Try again. | AC-23 |
| `bowel_discard_title` | Discard your changes? | AC-26 |
| `bowel_discard` | Discard | AC-26 |
| `bowel_keep_editing` | Keep editing | AC-26 |
| `bowel_location_use` | Use my location | AC-27 (iOS) |
| `bowel_location_rationale` | Your position is saved only in this entry, on this phone. It's never sent anywhere. | AC-28 |
| `bowel_location_finding` | Finding your location… | AC-29 |
| `bowel_location_saved` | Location saved (±%1$d m) | AC-30 |
| `bowel_location_denied` | Location permission is off. You can still save the entry without it. | AC-32 |
| `bowel_location_blocked` | Location is blocked for this app. You can allow it in Settings, or save without it. | AC-33 |
| `bowel_open_settings` | Open settings | AC-33 |
| `bowel_location_off` | Location is turned off on this phone. You can still save the entry without it. | AC-34 |
| `bowel_location_unavailable` | Couldn't get your location. You can still save the entry without it. | AC-35 |
| `bowel_location_remove` | Remove location | AC-37 |
| `bowel_delete_title` | Delete this entry? This can't be undone. | AC-39 |
| `bowel_delete_confirm` | Delete | AC-39 |
| `bowel_cancel` | Cancel | AC-39 |
| `bowel_delete_failed` | Couldn't delete the entry. Try again. | AC-41 |
| `bowel_capability_location` | Location (optional): saves your phone's position with an entry when you ask. | AC-44 |

## Permissions and platform services

- Location, foreground only, asked when the user taps the location button (ADR-0018), through
  a new `core/location` service. Android: `ACCESS_FINE_LOCATION` (for the location button only),
  `ACCESS_COARSE_LOCATION` and `USE_LOCATION_BUTTON`, read with
  the platform `LocationManager` (no Google Play services, which `check-offline.sh` forbids). iOS: Core
  Location "When In Use", with `bowel_location_rationale` as `NSLocationWhenInUseUsageDescription`.
- No background location, no geofencing, no map tiles, no network.

## Out of scope

- Map view and placing a pin by hand (needs offline map data and an ADR).
- Custom tags.
- Statistics.
- Photos.
- Reminders or notifications.
- Paging or a limit on the number of entries; the list loads all entries.
- Keeping an unsaved form across process death.

## Open questions

None. The questions below were answered on 7 Dec 2026 by Claude at Cata's request; Cata can override any of them.

## Decisions

1. **Time-of-day boundaries as proposed** (AC-3): Morning 05:00–11:59, Noon 12:00–16:59, Evening
   17:00–21:59, Night 22:00–04:59. They match how people describe their day; the date shown stays the
   calendar date.
2. **Relative dates in the list** (AC-47): "Today", "Yesterday", then "Mon 7 Dec" this year and
   "7 Dec 2025" for older years. Recent entries are what you scan most, and the weekday helps spot routines.
3. **"Use my location" only when adding** (AC-27, AC-48). When editing later, the phone is usually
   somewhere else, so the position would be wrong. Editing can still remove a saved location.
4. **Android uses the system location button** (AC-27, AC-28). Google Play requires it for one-time precise location in
   apps that target Android 17, and every app asking for precise location needs a declaration in the Play Console. The
   text comes from a fixed list, so the explanation sits below the button instead of in a step before the prompt. Its
   library is still an alpha, so location is built last and the addon works without it.
5. **No file for an empty export.** An addon with no entries isn't listed on the Export data screen
   (spec 000 AC-26), so `export()` is only called without data if every entry is deleted while the screen is open; it then
   writes an empty `entries` list.

## Reviewer notes

spec-reviewer findings (7 Dec 2026) applied: soft delete columns, export fields and `formatVersion`,
time zone and daylight-saving rules, Night date example, split detail and location ACs, save and delete
failures, character counting and paste, unsaved-changes definition, location waiting, approximate,
blocked and turned-off cases, sort tie-break, `updatedAt` on edit, whole row classed as health, unknown
time zone fallback, number format for the rating, accessibility, keys in every AC.
Not applied: a cancel button while finding a location (leaving the form cancels it, AC-36, and the rest
of the form stays usable, AC-29, so a second control adds little).
