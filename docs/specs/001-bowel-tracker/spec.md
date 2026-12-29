# 001 – Bowel tracker

- Status: Ready for planning
- Addon / module: `addons/bowel-tracker`, `core/location` (new, ADR-0018)
- Look: the [approved mockups and decisions](../../design/bathroom/README.md), which are binding, and `docs/design/direction.md` → The bathroom
- Related: spec 000 (addon platform), ADR-0018 (one-shot device location), ADR-0017 (sync-ready
  data), ADR-0011, ADR-0012

## Problem

Cata wants a quick, private log of bowel movements: when it happened, how it went, and optionally where.
Logging has to take a few seconds, so only the time and a rating are required. The data is health data
and, with a position, location data, so it stays on the phone and is fully covered by export and delete.
v1 is logging, plus a bathroom that makes it fun to open; statistics and a map come later.

## User stories

- As a user, I want to log a bowel movement in a few taps, with the time filled in, so that logging is not a chore.
- As a user, I want to rate each one from 0 to 5 in half steps by how much of a toilet roll is left, so that I can record how it went.
- As a user, I want to tap what kind it was (easy, hard, long and so on) so that I don't have to type it.
- As a user, I want the addon to be a bathroom with a duck that has opinions, so that logging is fun.
- As a user, I want to find trophies and unlock ducks, and to choose which duck sits on my toilet, so that there is something to look forward to.
- As a user, I want to optionally record where it happened (my phone's position, a tag like Home or
  Work, a short note) so that I can look back at it later.
- As a user, I want to see past entries newest first and open one for its details so that I can review my log.
- As a user, I want to edit or delete an entry so that I can fix mistakes.

## Acceptance criteria (EARS)

Words used below: the **roll** is the drawing of a toilet roll that shows a rating ([ratings.png](../../design/bathroom/ratings.png)), always seen from the front. Its size has
six steps, for 0 (a bare tube) to 5 (a full roll), with one ring for every full point; a half point has the size of the full point below it and half a
torn sheet hanging off. A full roll has the end of its paper folded to a point. On the entry form the shape of a full roll stays visible behind it. A
**kind** is one of the eight categories of AC-62. The **kind line** is what the duck says about the picked kinds (AC-71). A duck is **unlocked** as AC-77
says and a trophy is **found** as AC-65 says. The **chosen duck** is the stored choice (AC-80); the **shown duck** is the one the app draws in the room and on
the form: the chosen one, or Classic while there is no choice, the choice is locked (AC-81) or it can't be read. The user **opens the room** by coming
from outside the addon; going back to it from another screen of the addon doesn't count.

The room (the addon's start screen)
- AC-54: WHEN the user opens the bowel tracker THE app SHALL show the room, titled `bowel_name`: the wall roll with its paper (AC-55), the shelf (AC-73) with a `bowel_trophies` button (AC-64), the duck on the toilet (AC-59, AC-76), and at the bottom the latest entry (AC-57).
- AC-55: WHEN the user taps the paper of the wall roll (`bowel_pull`), or pulls it down by at least 60 dp and lets go, THE app SHALL open the entry form as in AC-12; IF the user lets go earlier THEN THE paper SHALL go back up and nothing SHALL open.
- AC-56: THE room SHALL show under its title `bowel_last_seen_today`, `bowel_last_seen_yesterday` or `bowel_last_seen_date` for the entry with the latest entry time: the first two with its time (hours and minutes), the third with its date as in AC-47; or `bowel_last_seen_never` WHILE there are no entries.
- AC-57: THE room SHALL show the entry that is first in the order of AC-1 with its date, time of day, tag and roll (read out as `bowel_rating_value`), and `bowel_all_entries`; WHEN the user taps it THE app SHALL open the entry list.
- AC-58: THE wall roll SHALL have the size of that same entry's rating, or be a full roll WHILE there are no entries or they can't be loaded.
- AC-59: THE shown duck in the room SHALL say its own `…_hello` line (Text of the ducks). WHEN a new entry has been saved while the room is open THE duck SHALL say the kind line of that entry instead, until the entry is deleted, another duck is chosen or the room is opened again.
- AC-60: Every screen of the addon SHALL scroll when it is higher than the phone's screen, and SHALL show its texts without cutting them off at 200% text size.

Entry list
- AC-1: WHEN the user opens the entry list THE app SHALL show all entries, sorted by entry time newest first, and by creation time newest first when two entry times are equal.
- AC-2: THE entry list SHALL show for each entry its local calendar date, its time of day (AC-3), its roll with `bowel_rating_value`, its tag if it has one, and its kinds in the order of AC-62 if it has any.
- AC-3: THE app SHALL compute the time of day from the entry's local time in its stored time zone: `bowel_time_morning` 05:00–11:59, `bowel_time_noon` 12:00–16:59, `bowel_time_evening` 17:00–21:59, `bowel_time_night` 22:00–04:59. The date shown is the local calendar date, so an entry at 02:00 on 8 Dec shows 8 Dec, Night.
- AC-4: THE room and the entry list SHALL NOT show the description or the location.
- AC-47: THE entry list SHALL show the date as `bowel_date_today` or `bowel_date_yesterday` when the entry's local date (AC-3) equals today's or yesterday's date in the device's time zone, as weekday, day and short month ("Mon 7 Dec") for other dates in the current year, and as day, short month and year ("7 Dec 2025") for any other year.
- AC-5: WHILE there are no entries THE room, in place of the latest entry, and the entry list SHALL show `bowel_list_empty`.
- AC-6: THE entry list SHALL show the end of its paper with `bowel_pull` at its top, which a tap or a pull opens the entry form with, as in AC-55 and AC-12.
- AC-50: IF loading entries fails THEN THE room, the entry list, the trophies screen and the ducks screen SHALL show `bowel_load_failed`, and SHALL NOT show `bowel_list_empty`, `bowel_last_seen_never` or a number of trophies or ducks; the shelf stays empty. IF the entries can't be read right after saving THEN THE app SHALL skip AC-74 and AC-75.

Detail
- AC-7: WHEN the user taps an entry THE app SHALL show its detail screen with the date and time (hours and minutes) in the entry's stored time zone, and the rating as a roll with `bowel_rating_value`.
- AC-8: THE detail screen SHALL show the tag, or `bowel_detail_no_tag` if there is none.
- AC-61: THE detail screen SHALL show the entry's kinds in the order of AC-62, or `bowel_detail_no_kind` if it has none.
- AC-9: THE detail screen SHALL show the description, or `bowel_detail_no_description` if it is empty.
- AC-10: THE detail screen SHALL show `bowel_detail_location` with the accuracy in metres if a location was saved, or `bowel_detail_no_location` if not, and SHALL NOT show the coordinates.
- AC-11: THE detail screen SHALL show `bowel_edit` and `bowel_delete` buttons.
- AC-51: THE detail screen SHALL show `bowel_not_medical_advice` below the entry (DEC-0010).

Entry form (add and edit)
- AC-12: WHEN the user opens the entry form for a new entry (AC-6, AC-52, AC-55) THE app SHALL show it titled `bowel_form_add_title`, with the time set to the current device time in the device's time zone, no rating, no kind, no tag, no location and an empty description.
- AC-13: THE entry form SHALL let the user change the date, from 2 Jan 1970 on (so its UTC time is never before 1970, spec 002 AC-22), and the time (hours and minutes). It SHALL show and read them in the zone the form opened with for a new entry, and in the entry's stored zone (AC-3, AC-45) when editing, and show the value as `bowel_time_value`.
- AC-14: IF the chosen local time does not exist because of a daylight-saving change THEN THE app SHALL move it forward by the length of the gap (02:30 becomes 03:30); IF it exists twice THEN THE app SHALL use the earlier one.
- AC-49: WHILE the user has not changed the date or time THE app SHALL save the exact time the form opened with, and SHALL NOT apply AC-15.
- AC-15: IF the chosen date and time is later than the current time when the user taps `bowel_save` THEN THE app SHALL keep the form open with all values, show `bowel_time_in_future` under the time field, and save nothing.
- AC-16: THE entry form SHALL let the user pick a rating from 0 to 5 in steps of 0.5, 0 included, with one rating control: a roll whose paper is pulled down to lower the rating and pushed up to raise it, half a step for every 15 dp, together with a `bowel_rating_less` and a `bowel_rating_more` button that change it by half a step. Screen readers can raise and lower the value of the roll by half a step. `bowel_rating_hint` stands below the value.
- AC-17: WHILE no rating is picked THE entry form SHALL show a full roll in a paler colour, `bowel_rating_none`, and disable `bowel_save`; the duck says `bowel_line_ask` until the user changes a rating or a kind. The first change starts from 5: a tap on the roll or `bowel_rating_more` picks 5, `bowel_rating_less` picks 4.5, and pulling counts down from 5.
- AC-18: THE rating control SHALL show its value as `bowel_rating_left` and announce it to screen readers as `bowel_rating_value`, with whole values written without decimals ("3") and half values with one decimal and a dot ("3.5"), or as `bowel_rating_none` when no rating is picked.
- AC-70: WHEN the user changes the rating THE duck on the entry form SHALL say the line for the new rating (`bowel_rating_0` to `bowel_rating_10`, counted in half steps). WHILE a rating is picked THE duck SHALL turn to the wall from 0 to 1, look unimpressed from 0 to 2.5 and happy at 5; a duck whose drawing has no group `eyes` (`docs/design/bathroom/art/`) keeps its own.
- AC-62: THE entry form SHALL let the user pick any number of kinds, or none, from these, in this order: `bowel_kind_easy`, `bowel_kind_hard`, `bowel_kind_long`, `bowel_kind_quick`, `bowel_kind_spicy`, `bowel_kind_emergency`, `bowel_kind_false_alarm`, `bowel_kind_round_two`. Tapping a picked one removes it.
- AC-71: WHEN the user picks or removes a kind THE duck on the entry form SHALL say the kind line: for no kind `bowel_line_none`; for one kind its own line (`bowel_line_easy` and so on); for two kinds the line of that pair (`bowel_line_easy_hard` and so on); for three or four kinds the line of the pair of the two picked last; for five to seven `bowel_line_many`; for all eight `bowel_line_all`. The order of picking is not stored: WHERE it is not known (in the room, and for the kinds an entry had when it was opened for editing) THE order of AC-62 SHALL count as the order of picking.
- AC-72: WHEN the user opens the form to edit an entry THE duck SHALL say the line for the entry's rating.
- AC-19: THE entry form SHALL let the user pick at most one tag from `bowel_tag_home`, `bowel_tag_work` and `bowel_tag_friends_home`, or no tag.
- AC-20: THE entry form SHALL let the user type a description of at most 500 Unicode code points and show `bowel_description_count`.
- AC-21: IF typed or pasted text would make the description longer than 500 code points THEN THE app SHALL drop the part of the new text that doesn't fit and keep the text already there.
- AC-22: WHEN the user taps `bowel_save` for a new entry with a rating and a time that is not in the future THE app SHALL store the entry once (further taps are ignored), with the time zone the form opened with (AC-12), show what the entry brought (AC-74, AC-75) if it brought anything, and return to the screen the form was opened from: the room or the entry list, which show it, or the screen quick add was opened on (spec 000 AC-63).
- AC-23: IF storing the entry fails THEN THE app SHALL keep the form open with all values and show `bowel_save_failed`.
- AC-24: WHEN the user taps `bowel_edit` THE app SHALL open the entry form titled `bowel_form_edit_title`, filled with that entry's values.
- AC-25: WHEN the user saves an edited entry THE app SHALL update that entry, set its `updatedAt` to now, or to 1 ms after its previous `updatedAt` if that is later, keep its stored time zone, and return to the detail screen, which shows the changes. It doesn't show AC-74 or AC-75: what an edit brings is in the collections.
- AC-26: WHEN the user taps back or uses system back on the entry form while any value differs from the values the form opened with THE app SHALL ask `bowel_discard_title` with `bowel_discard` and `bowel_keep_editing`.

Trophies
- AC-64: WHEN the user taps `bowel_trophies` THE app SHALL open the trophies screen: a cabinet with the 18 trophies of AC-65 in that order, in three sections of six (`bowel_trophies_rating`, `bowel_trophies_kind`, `bowel_trophies_place`), each with `bowel_part_found`, and `bowel_trophies_count` with the number found.
- AC-65: A trophy SHALL count as found WHILE the entries that exist now meet its condition, in local time (AC-3). Its rarity is fixed and says nothing about other people.

  | Trophy | Section | Rarity | Condition | Its duck |
  | --- | --- | --- | --- | --- |
  | `bowel_trophy_ghost_wipe` | `bowel_trophies_rating` | Epic | an entry rated 5 | `bowel_duck_king` |
  | `bowel_trophy_perfectly_mid` | `bowel_trophies_rating` | Common | an entry rated 2.5 | `bowel_duck_zen` |
  | `bowel_trophy_comeback` | `bowel_trophies_rating` | Rare | an entry rated 1 or lower and, next in entry time, one rated 4.5 or higher | `bowel_duck_zombie` |
  | `bowel_trophy_plot_twist` | `bowel_trophies_rating` | Rare | an entry rated 4.5 or higher and, next in entry time, one rated 1 or lower | `bowel_duck_clown` |
  | `bowel_trophy_rock_bottom` | `bowel_trophies_rating` | Cursed | an entry rated 0 | `bowel_duck_mummy` |
  | `bowel_trophy_completionist` | `bowel_trophies_rating` | Legendary | all eleven ratings used | `bowel_duck_wizard` |
  | `bowel_trophy_speedrun` | `bowel_trophies_kind` | Rare | 5 entries of the kind `bowel_kind_quick` | `bowel_duck_speedrunner` |
  | `bowel_trophy_side_quest` | `bowel_trophies_kind` | Common | an entry of the kind `bowel_kind_long` | `bowel_duck_knight` |
  | `bowel_trophy_sequel` | `bowel_trophies_kind` | Common | an entry of the kind `bowel_kind_round_two` | `bowel_duck_sequel` |
  | `bowel_trophy_nothing_burger` | `bowel_trophies_kind` | Common | an entry of the kind `bowel_kind_false_alarm` | `bowel_duck_ghost` |
  | `bowel_trophy_slow_learner` | `bowel_trophies_kind` | Epic | 5 entries of the kind `bowel_kind_spicy` | `bowel_duck_dragon` |
  | `bowel_trophy_clutch` | `bowel_trophies_kind` | Epic | an entry of the kind `bowel_kind_emergency` rated 4 or higher | `bowel_duck_firefighter` |
  | `bowel_trophy_away_game` | `bowel_trophies_place` | Common | an entry tagged `bowel_tag_friends_home` | `bowel_duck_burglar` |
  | `bowel_trophy_on_the_clock` | `bowel_trophies_place` | Epic | 10 entries tagged `bowel_tag_work` | `bowel_duck_manager` |
  | `bowel_trophy_quick_sync` | `bowel_trophies_place` | Rare | an entry of the kind `bowel_kind_long` tagged `bowel_tag_work` | `bowel_duck_philosopher` |
  | `bowel_trophy_three_am` | `bowel_trophies_place` | Rare | an entry timed from 02:00 to 03:59 | `bowel_duck_night_owl` |
  | `bowel_trophy_frequent_flyer` | `bowel_trophies_place` | Legendary | entries with 2 different stored time zones | `bowel_duck_tourist` |
  | `bowel_trophy_same_me` | `bowel_trophies_place` | Epic | an entry dated 1 January | `bowel_duck_rocket` |

- AC-66: WHILE a trophy is not found THE cabinet SHALL show only its outline and `bowel_unknown`; screen readers SHALL say `bowel_trophy_hidden`.
- AC-67: WHEN the user taps a trophy THE trophies screen SHALL show it large in a card at the bottom: if found, its name, its text, and `bowel_trophy_found` with its rarity and the local date (AC-3) of the entry that completed it, as day and short month, and the year if it isn't the current one; if not, its outline, `bowel_unknown`, its hint and `bowel_trophy_not_found` with its rarity, and for a condition that counts (5, 10, 11 or 2 in AC-65) also `bowel_progress`. Until the first tap the card SHALL show the first found trophy in the order of AC-65, or `bowel_trophies_hint` if there is none.
- AC-68: THE app SHALL work out trophies and unlocked ducks from the entries each time and SHALL NOT store them: deleting or changing an entry can take one away. The entry that completed a trophy is the one at which its condition is first met when the entries are taken in order of entry time, and of creation time when two are equal. "Next in entry time" in AC-65 means the same order.
- AC-73: THE shelf in the room SHALL show the four found trophies completed last (AC-68), the latest on the right and those of the same entry in the order of AC-65, or fewer while fewer are found.
- AC-74: WHEN a new entry has been stored and trophies are found that would not be found without it THE app SHALL show the found screen: the rarest of them (Cursed, Legendary, Epic, Rare, Common; the first in AC-65 if equal) with its rarity, name and text, `bowel_found_number` with the number found after saving, `bowel_found_more` with the names of the others if there are any, `bowel_found_ducks` with the names of all ducks the entry unlocked (AC-77), and the button `bowel_found_done`. The button and back both return as AC-22 says.
- AC-75: WHEN a new entry has been stored and unlocks a duck but brings no trophy THE app SHALL show that duck with its name, its text, `bowel_ducks_at_entries`, a `bowel_duck_use` button that chooses it (AC-80) and a `bowel_duck_keep` button; both, and back, return as AC-22 says. IF storing the choice fails THEN THE screen SHALL stay and show `bowel_duck_failed`.
- AC-69: THE app SHALL NOT show kinds, the duck's lines, ducks or trophies on Home, on Today or in the export screens.

Ducks
- AC-76: WHEN the user taps the duck in the room THE app SHALL open the ducks screen: a bath with 24 ducks in the order of the table in Text of the ducks, in two sections, `bowel_ducks_entries` (6) and `bowel_ducks_trophies` (18), each with `bowel_part_found`, and `bowel_ducks_count` with the number unlocked.
- AC-77: A duck SHALL be unlocked WHILE the entries that exist now number at least 0 (Classic), 10 (Regular), 25 (VIP), 50 (Veteran), 100 (Golden) or 250 (Final boss), or, for the other 18, WHILE its trophy (AC-65) is found.
- AC-78: WHILE a duck is not unlocked THE ducks screen SHALL show only its outline and `bowel_unknown`; screen readers SHALL say `bowel_duck_hidden`.
- AC-79: WHEN the user taps a duck THE ducks screen SHALL show it large in a card at the bottom: if unlocked, its name, its text and where it came from (`bowel_duck_from_start`, `bowel_duck_from_entries` or `bowel_duck_from_trophy`), with a `bowel_duck_use` button, or `bowel_duck_in_use` if it is the shown one; if not, its outline, `bowel_unknown`, and `bowel_duck_needs_entries` with `bowel_progress`, or `bowel_duck_needs_trophy` with the trophy's hint. Until the first tap the card SHALL show the shown duck.
- AC-80: WHEN the user taps `bowel_duck_use` THE app SHALL store that duck as the chosen one and show it in the room and on the entry form from then on; in the room it starts with its own `…_hello`. A new choice replaces the old one, also one that is locked.
- AC-81: WHILE the chosen duck is not unlocked any more THE app SHALL show Classic in its place and keep the stored choice, so the duck returns if it is unlocked again and nothing else was chosen.
- AC-82: IF storing the choice fails THEN THE app SHALL keep the previous duck and show `bowel_duck_failed`.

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
- AC-40: WHEN the user confirms the delete THE app SHALL, in one transaction, remove the entry and record its id with the time of the delete (now, or 1 ms after the entry's `updatedAt` if that is later), and return without it to the screen the detail was opened from.
- AC-41: IF the delete fails THEN THE app SHALL keep the entry unchanged and show `bowel_delete_failed`.

Addon contract
- AC-42: THE addon's `export()` SHALL write every entry with these fields: id, entry time (UTC), time zone id, rating, kinds, tag, latitude, longitude, accuracy, description, createdAt, updatedAt; plus a top-level `formatVersion` of 1 and the chosen duck with its id, createdAt and updatedAt, or null if none was chosen. The keys are those of the sample in plan.md; kinds are written as `EASY`, `HARD`, `LONG`, `QUICK`, `SPICY`, `EMERGENCY`, `FALSE_ALARM` and `ROUND_TWO`, and a duck as its key without `bowel_duck_`, in capitals (`NIGHT_OWL`). A chosen duck without any entry doesn't make the addon exportable (spec 000 AC-26).
- AC-43: THE addon's `deleteAllData()` SHALL physically remove every entry, every record of a deleted one, the chosen duck, and its database file (spec 000 AC-19 to AC-21).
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
| Entry id (UUID) | health | `bowel_entry` | yes | removed | removed |
| Entry time (UTC instant) | health | `bowel_entry` | yes | removed | removed |
| Time zone id at logging | health | `bowel_entry` | yes | removed | removed |
| Rating (stored as 0–10 half points) | health | `bowel_entry` | yes | removed | removed |
| Kinds (any of eight, or none) | health | `bowel_entry` | yes | removed | removed |
| Tag (Home / Work / Friend's home / none) | health | `bowel_entry` | yes | removed | removed |
| Latitude, longitude, accuracy (m) | location, health | `bowel_entry` | yes | removed | removed |
| Description (≤ 500 code points) | health | `bowel_entry` | yes | removed | removed |
| createdAt | health | `bowel_entry` | yes | removed | removed |
| updatedAt | health | `bowel_entry` | yes | removed | removed |
| Id and delete time of a deleted entry | normal | `deleted_record` | no | added | removed |
| Chosen duck, with its id, createdAt and updatedAt | health (some ducks tell what was logged) | `chosen_duck` | yes | kept (AC-81) | removed |
| Trophies found, ducks unlocked, "last seen" | health | not stored; worked out from the entries (AC-56, AC-65, AC-77) | no | follow the entries | nothing to delete |

The time zone is stored so the time of day (AC-3) doesn't change when the user later travels.

## User-facing text

| Key | Text | Used by |
| --- | --- | --- |
| `bowel_name` | Bowel tracker | spec 000 AC-7, AC-11 |
| `bowel_room` | Bathroom | spec 000 AC-7 |
| `bowel_description` | Log when, how it went, and optionally where. | spec 000 AC-11 |
| `bowel_last_seen_today` | Last seen today, %1$s | AC-56 |
| `bowel_last_seen_yesterday` | Last seen yesterday, %1$s | AC-56 |
| `bowel_last_seen_date` | Last seen %1$s | AC-56 |
| `bowel_last_seen_never` | Not seen yet | AC-56 |
| `bowel_pull` | Pull to add entry | AC-6, AC-55 |
| `bowel_all_entries` | All entries | AC-57, AC-1 (top bar) |
| `bowel_list_empty` | No entries yet. Pull the paper to add one. | AC-5 |
| `bowel_load_failed` | Couldn't load your entries. Close the app and try again. | AC-50 |
| `bowel_add` | Add entry | AC-52 |
| `bowel_time_morning` | Morning | AC-3 |
| `bowel_time_noon` | Noon | AC-3 |
| `bowel_time_evening` | Evening | AC-3 |
| `bowel_time_night` | Night | AC-3 |
| `bowel_date_today` | Today | AC-47 |
| `bowel_date_yesterday` | Yesterday | AC-47 |
| `bowel_detail_title` | Entry | AC-7 (top bar) |
| `bowel_detail_no_tag` | No tag | AC-8 |
| `bowel_detail_no_kind` | No kind picked | AC-61 |
| `bowel_detail_no_description` | No notes | AC-9 |
| `bowel_detail_location` | Location saved (±%1$d m) | AC-10 |
| `bowel_detail_no_location` | No location | AC-10 |
| `bowel_not_medical_advice` | For your own records. Not medical advice. | AC-51 |
| `bowel_edit` | Edit | AC-11 |
| `bowel_delete` | Delete | AC-11 |
| `bowel_form_add_title` | New entry | AC-12 |
| `bowel_form_edit_title` | Edit entry | AC-24 |
| `bowel_time_label` | Time | AC-13 |
| `bowel_time_value` | %1$s, %2$s | AC-13 (the date as in AC-47, and the time: "Today, 17:26") |
| `bowel_date_change` | Change date | AC-13 (button and title of the date picker) |
| `bowel_time_change` | Change time | AC-13 (button and title of the time picker) |
| `bowel_picker_done` | Done | AC-13 (both pickers; `bowel_cancel` closes them without a change) |
| `bowel_time_in_future` | The time can't be in the future. | AC-15 |
| `bowel_rating_left` | Roll left: %1$s of 5 | AC-18 |
| `bowel_rating_hint` | Pull the paper down to use it up | AC-16 (below the value) |
| `bowel_rating_none` | Not rated | AC-17, AC-18 |
| `bowel_rating_value` | %1$s of 5 | AC-2, AC-7, AC-18 |
| `bowel_rating_less` | Half a point less | AC-16 (screen readers; the button shows −) |
| `bowel_rating_more` | Half a point more | AC-16 (screen readers; the button shows +) |
| `bowel_rating_0` | The whole roll. We don't talk about this one | AC-70 (0) |
| `bowel_rating_1` | Contacting support | AC-70 (0.5) |
| `bowel_rating_2` | Character building | AC-70 (1) |
| `bowel_rating_3` | Unskippable cutscene | AC-70 (1.5) |
| `bowel_rating_4` | It happened | AC-70 (2) |
| `bowel_rating_5` | Mid | AC-70 (2.5) |
| `bowel_rating_6` | Solid | AC-70 (3) |
| `bowel_rating_7` | Better than expected | AC-70 (3.5) |
| `bowel_rating_8` | Would sit again | AC-70 (4) |
| `bowel_rating_9` | Lighter in every sense | AC-70 (4.5) |
| `bowel_rating_10` | Ghost wipe. Roll untouched | AC-70 (5) |
| `bowel_line_ask` | So. How did it go? | AC-17 |
| `bowel_line_none` | Noted. | AC-71 |
| `bowel_kind_label` | What kind? Pick any | AC-62 |
| `bowel_kind_easy` | Easy | AC-62 |
| `bowel_kind_hard` | Hard | AC-62 |
| `bowel_kind_long` | Long | AC-62 |
| `bowel_kind_quick` | Quick | AC-62 |
| `bowel_kind_spicy` | Spicy | AC-62 |
| `bowel_kind_emergency` | Emergency | AC-62 |
| `bowel_kind_false_alarm` | False alarm | AC-62 |
| `bowel_kind_round_two` | Round two | AC-62 |
| `bowel_line_easy` | In and out. Respect. | AC-71 |
| `bowel_line_hard` | You did your best. | AC-71 |
| `bowel_line_long` | Your legs are still asleep. | AC-71 |
| `bowel_line_quick` | That was fast. Suspicious. | AC-71 |
| `bowel_line_spicy` | Actions have consequences. | AC-71 |
| `bowel_line_emergency` | Close one. | AC-71 |
| `bowel_line_false_alarm` | It's the thought that counts. | AC-71 |
| `bowel_line_round_two` | Back so soon. | AC-71 |
| `bowel_line_easy_hard` | Pick a side. | AC-71 |
| `bowel_line_easy_long` | So you just stayed for the vibes. | AC-71 |
| `bowel_line_easy_quick` | Textbook. Teach a class. | AC-71 |
| `bowel_line_easy_spicy` | It burned, but politely. | AC-71 |
| `bowel_line_easy_emergency` | All that panic for nothing. | AC-71 |
| `bowel_line_easy_false_alarm` | Nothing happened, smoothly. | AC-71 |
| `bowel_line_easy_round_two` | Two easy ones. Stop bragging. | AC-71 |
| `bowel_line_hard_long` | A boss fight with three phases. | AC-71 |
| `bowel_line_hard_quick` | Brief, but personal. | AC-71 |
| `bowel_line_hard_spicy` | I heard everything. | AC-71 |
| `bowel_line_hard_emergency` | You ran here for that? | AC-71 |
| `bowel_line_hard_false_alarm` | All that work. No delivery. | AC-71 |
| `bowel_line_hard_round_two` | You went back for more? | AC-71 |
| `bowel_line_long_quick` | That's not how time works. | AC-71 |
| `bowel_line_long_spicy` | Long and spicy. My condolences. | AC-71 |
| `bowel_line_long_emergency` | You ran in and then moved in. | AC-71 |
| `bowel_line_long_false_alarm` | All that time. For nothing. | AC-71 |
| `bowel_line_long_round_two` | We should talk about rent. | AC-71 |
| `bowel_line_quick_spicy` | Like a firework. Indoors. | AC-71 |
| `bowel_line_quick_emergency` | New personal best. | AC-71 |
| `bowel_line_quick_false_alarm` | You sat down out of habit. | AC-71 |
| `bowel_line_quick_round_two` | Two quick ones. Just commit. | AC-71 |
| `bowel_line_spicy_emergency` | I warned you about that kebab. | AC-71 |
| `bowel_line_spicy_false_alarm` | A warning shot. | AC-71 |
| `bowel_line_spicy_round_two` | The sequel nobody asked for. | AC-71 |
| `bowel_line_emergency_false_alarm` | You left a meeting for this. | AC-71 |
| `bowel_line_emergency_round_two` | Twice? Blink if you need help. | AC-71 |
| `bowel_line_false_alarm_round_two` | Nothing, again. Bold strategy. | AC-71 |
| `bowel_line_many` | That's not a kind, that's a saga. | AC-71 |
| `bowel_line_all` | You just pressed all of them. | AC-71 |
| `bowel_trophies` | Trophies | AC-64 (button and top bar) |
| `bowel_trophies_count` | %1$d of 18 found | AC-64 |
| `bowel_part_found` | %1$d of %2$d | AC-64, AC-76 |
| `bowel_trophies_rating` | How it went | AC-64 |
| `bowel_trophies_kind` | What kind | AC-64 |
| `bowel_trophies_place` | Where and when | AC-64 |
| `bowel_trophies_hint` | Tap a trophy for a hint. | AC-67 |
| `bowel_unknown` | ??? | AC-66, AC-67, AC-78, AC-79 |
| `bowel_trophy_hidden` | Not found yet | AC-66 |
| `bowel_trophy_found` | %1$s, found %2$s | AC-67 (rarity, and "14 Dec" or "14 Dec 2025") |
| `bowel_trophy_not_found` | %1$s, not found yet | AC-67 |
| `bowel_progress` | %1$d of %2$d | AC-67, AC-79 |
| `bowel_rarity_common` | Common | AC-65 |
| `bowel_rarity_rare` | Rare | AC-65 |
| `bowel_rarity_epic` | Epic | AC-65 |
| `bowel_rarity_legendary` | Legendary | AC-65 |
| `bowel_rarity_cursed` | Cursed | AC-65 |
| `bowel_found_number` | Trophy %1$d of 18 | AC-74 |
| `bowel_found_more` | Also found: %1$s | AC-74 (names with commas between them) |
| `bowel_found_ducks` | one: And a new duck moved in: %1$s; more: And new ducks moved in: %1$s | AC-74 (plural) |
| `bowel_found_done` | Put it in the cabinet | AC-74 |
| `bowel_ducks` | Ducks | AC-76 (top bar, and the duck's label for screen readers) |
| `bowel_ducks_count` | %1$d of 24 moved in | AC-76 |
| `bowel_ducks_entries` | From your entries | AC-76 |
| `bowel_ducks_trophies` | From your trophies | AC-76 |
| `bowel_ducks_at_entries` | %1$d entries | AC-75 |
| `bowel_duck_hidden` | Not unlocked yet | AC-78 |
| `bowel_duck_from_start` | Here from the start | AC-79 |
| `bowel_duck_from_entries` | Unlocked at %1$d entries | AC-79 |
| `bowel_duck_from_trophy` | Came with the trophy %1$s | AC-79 |
| `bowel_duck_needs_entries` | Moves in when you have %1$d entries. | AC-79 |
| `bowel_duck_needs_trophy` | Comes with a trophy you have not found. Hint: %1$s | AC-79 |
| `bowel_duck_use` | Use this duck | AC-75, AC-79 |
| `bowel_duck_in_use` | On the toilet now | AC-79 |
| `bowel_duck_keep` | Keep the current one | AC-75 |
| `bowel_duck_failed` | Couldn't change the duck. Try again. | AC-82 |
| `bowel_tag_label` | Where | AC-19 |
| `bowel_tag_home` | Home | AC-19 |
| `bowel_tag_work` | Work | AC-19 |
| `bowel_tag_friends_home` | Friend's home | AC-19 |
| `bowel_description_hint` | Notes (optional). The duck can't read. | AC-20 |
| `bowel_description_count` | %1$d / 500 | AC-20 |
| `bowel_save` | Flush and save | AC-15, AC-22 |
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
| `bowel_cancel` | Cancel | AC-13, AC-39 |
| `bowel_delete_failed` | Couldn't delete the entry. Try again. | AC-41 |
| `bowel_capability_location` | Location (optional): saves your phone's position with an entry when you ask. | AC-44 |

### Text of the trophies

Each row is three keys: the name (`bowel_trophy_…`), the text (`…_text`) and the hint (`…_hint`) (AC-65 to AC-67, AC-74, AC-79).

| Key | Name | Text | Hint |
| --- | --- | --- | --- |
| `bowel_trophy_ghost_wipe` | Ghost wipe | Nothing on the paper. You checked twice anyway. | Leave the roll alone. |
| `bowel_trophy_perfectly_mid` | Perfectly mid | 2.5 out of 5. A ribbon for taking part. | Aim for the middle. |
| `bowel_trophy_comeback` | Comeback | Character development, in two sittings. | Go very low, then very high. |
| `bowel_trophy_plot_twist` | Plot twist | You were doing so well. | Go very high, then very low. |
| `bowel_trophy_rock_bottom` | Rock bottom | The whole roll. Nobody has to know. | Use everything. |
| `bowel_trophy_completionist` | Completionist | Every rating, from bare tube to full roll. Touch grass. | Eleven ratings exist. |
| `bowel_trophy_speedrun` | Speedrun | Five quick ones. Any%. | Don't get comfortable. |
| `bowel_trophy_side_quest` | Side quest | A long one. The main story waited. | Take your time. |
| `bowel_trophy_sequel` | The sequel | Round two. Rarely better than the original. | It isn't over. |
| `bowel_trophy_nothing_burger` | Nothing burger | A false alarm. Zero calories. | Sit down for nothing. |
| `bowel_trophy_slow_learner` | Slow learner | Five spicy ones. You keep ordering it. | Order the hot one. Again. |
| `bowel_trophy_clutch` | Clutch | An emergency that still got a 4. Ice in your veins. | Panic, then greatness. |
| `bowel_trophy_away_game` | Away game | At a friend's home. You ran the tap. | Not your towel. |
| `bowel_trophy_on_the_clock` | On the clock | Ten at work. Thank you for your service. | Get paid for it. |
| `bowel_trophy_quick_sync` | Quick sync | A long one at work. It could have been an email. | Miss a meeting. |
| `bowel_trophy_three_am` | 3 a.m. boss | Between 02:00 and 04:00. Just you and the fridge. | Set no alarm. |
| `bowel_trophy_frequent_flyer` | Frequent flyer | Two time zones, one mission. | Bring your passport. |
| `bowel_trophy_same_me` | Same me | New year, same me. | Check the calendar. |

### Text of the ducks

Each row is three keys: the name (`bowel_duck_…`), the text (`…_text`) and what it says in the room (`…_hello`) (AC-59, AC-76 to AC-79).

| Key | Name | Text | In the room |
| --- | --- | --- | --- |
| `bowel_duck_classic` | Classic | The original. Came with the bathroom. | Occupied. Oh, it's you. |
| `bowel_duck_regular` | Regular | Officially regular. | The shower is free. This is not. |
| `bowel_duck_vip` | VIP | Skips the queue. | You may enter. |
| `bowel_duck_veteran` | Veteran | Has seen things. | You were not there. |
| `bowel_duck_golden` | Golden | Solid gold. Do not flush. | Look, but do not touch. |
| `bowel_duck_final_boss` | Final boss | You did this. | We meet again. |
| `bowel_duck_king` | King | Holds court on a full roll. | You may use my throne. |
| `bowel_duck_zen` | Zen | Not good, not bad. At peace with it. | Breathe in. Maybe not here. |
| `bowel_duck_zombie` | Zombie | Died on that toilet. Came back. | Brains. Or a magazine. |
| `bowel_duck_clown` | Clown | Said it was going great. | This is my circus. |
| `bowel_duck_mummy` | Mummy | So that is where the roll went. | Do not ask about the paper. |
| `bowel_duck_wizard` | Wizard | Has seen every rating. All eleven. | You shall not sit. |
| `bowel_duck_speedrunner` | Speedrunner | Left before the light came on. | The clock is running. |
| `bowel_duck_knight` | Knight | Accepted every side quest. | State your business. |
| `bowel_duck_sequel` | Sequel | Now there are two. | We were here first. |
| `bowel_duck_ghost` | Ghost | Nothing was ever there. | Boo. Occupied. |
| `bowel_duck_dragon` | Dragon | Same kebab, same result. | It burns. I know. |
| `bowel_duck_firefighter` | Firefighter | Runs in when others run out. | Where is the fire? |
| `bowel_duck_burglar` | Burglar | Was never here. | Act natural. |
| `bowel_duck_manager` | Manager | Paid by the hour. | Quick sync? |
| `bowel_duck_philosopher` | Philosopher | Thinking. Allegedly. | I sit, therefore I am. |
| `bowel_duck_night_owl` | Night owl | Knows what the fridge does at night. | Do you know what time it is? |
| `bowel_duck_tourist` | Tourist | Came for the plumbing. | Is this the museum? |
| `bowel_duck_rocket` | Rocket | Starts the year with a bang. | Countdown has started. |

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
- Statistics. The mirror in the room is decoration until they come.
- A timer, custom kinds, the stool chart, a calendar, a ranking of places and a yearly recap: drawn on 29 Dec 2026, not chosen for v1.
- Streaks, and anything that counts per day or week. The total number of entries unlocks ducks and nothing else does.
- Photos.
- Reminders or notifications.
- Paging or a limit on the number of entries; the list loads all entries.
- Keeping an unsaved form across process death.

## Open questions

None. Decisions 1 to 5 were made on 7 Dec 2026 by Claude at Cata's request; Cata can override any of them.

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
6. **The addon is a bathroom** (Cata, 29 Dec 2026, over several rounds of mockups; [what was chosen and dropped](../../design/bathroom/README.md)): a room with a
   big toilet and a duck sitting on it, paper you pull to add an entry, a roll instead of stars that looks different at every rating, kinds to tap that
   the duck answers in every combination, trophies with a drawing each, and a collection of ducks behind the duck, unlocked by trophies and by the number of entries.
   Statistics and the other extras wait.
7. **Details of the bathroom, decided by Claude; Cata can override them.** The rating means how much of the roll is left. The exact kinds beyond
   easy, hard and long; every line, trophy and duck, which duck comes with which trophy, and the entry numbers for the other six.
   Trophies and unlocked ducks are worked out from the entries, so an entry that is deleted takes them with it and a restored one brings them
   back; only the chosen duck is stored. The jokes stay out of errors, delete, location and everything outside the
   addon (`docs/design/direction.md` → Humour).

## Reviewer notes

spec-reviewer findings on the bathroom (29 Dec 2026) applied, all of them: which line the duck says first on a new form, saving an edit apart from
saving a new entry, the zone the form shows, shown and chosen duck, order of equal times, dates of trophies, failures on the found screens,
a second tap on save, codes in the export, date and time picker texts, and the id and times of an entry classed as health.

spec-reviewer findings (7 Dec 2026) applied: soft delete columns, export fields and `formatVersion`,
time zone and daylight-saving rules, Night date example, split detail and location ACs, save and delete
failures, character counting and paste, unsaved-changes definition, location waiting, approximate,
blocked and turned-off cases, sort tie-break, `updatedAt` on edit, whole row classed as health, unknown
time zone fallback, number format for the rating, accessibility, keys in every AC.
Not applied: a cancel button while finding a location (leaving the form cancels it, AC-36, and the rest
of the form stays usable, AC-29, so a second control adds little).
