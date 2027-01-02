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
v1 is logging in a bathroom that makes it fun to open, with stats behind its mirror; a map comes later.

## User stories

- As a user, I want to log a bowel movement in a few taps, with the time filled in, so that logging is not a chore.
- As a user, I want to rate each one from 0 to 5 in half steps by how much of a toilet roll is left, so that I can record how it went.
- As a user, I want to tap what kind it was (easy, hard, long and so on) so that I don't have to type it.
- As a user, I want the addon to be a bathroom with a duck that has opinions, so that logging is fun.
- As a user, I want to find trophies and unlock ducks, and to choose which duck sits on my toilet, so that there is something to look forward to.
- As a user, I want to optionally record where it happened (my phone's position, a tag like Home or
  Work, a short note) so that I can look back at it later.
- As a user, I want to note how long I sat, with a guess filled in, so that I know where my day went.
- As a user, I want to pick what came out from the seven types of the Bristol scale, or skip it, so that my log can say it without words.
- As a user, I want to add my own places, so that the log knows more than Home, Work and Friend's home.
- As a user, I want a calendar with the number of entries on each day, and some numbers about all of them, so that I can see my habits.
- As a user, I want to know what my employer paid me to sit, in my currency and with my pay, so that I can be proud of it.
- As a user, I want a raise to count for new entries only, so that what I earned before stays right.
- As a user, I want a tier list of the toilets I have used, so that I know where to go.
- As a user, I want one place for the settings of this addon, so that I find my pay again.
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
A **place** is one of the three built-in ones (AC-19) or one the user added (AC-94). The **minutes** of an entry are how long the user sat (AC-83). The **pay**
is what the user earns in an hour, with its currency (AC-97, AC-98). A **counted sitting** is an entry with the place `bowel_tag_work`, minutes and a stored pay (AC-100).

The room (the addon's start screen)
- AC-54: WHEN the user opens the bowel tracker THE app SHALL show the room, titled `bowel_name`: the wall roll with its paper (AC-55), the mirror that opens the stats (AC-102), the shelf (AC-73) with a `bowel_trophies` button (AC-64), a gear that opens the settings (AC-96), the duck on the toilet (AC-59, AC-76), and at the bottom the latest entry (AC-57).
- AC-55: WHEN the user taps the paper of the wall roll (`bowel_pull`), or pulls it down by at least 60 dp and lets go, THE app SHALL open the entry form as in AC-12; IF the user lets go earlier THEN THE paper SHALL go back up and nothing SHALL open.
- AC-56: THE room SHALL show under its title `bowel_last_seen_today`, `bowel_last_seen_yesterday` or `bowel_last_seen_date` for the entry with the latest entry time: the first two with its time (hours and minutes), the third with its date as in AC-47; or `bowel_last_seen_never` WHILE there are no entries.
- AC-57: THE room SHALL show the entry that is first in the order of AC-1 with its date, time of day, place and roll (read out as `bowel_rating_value`), and `bowel_all_entries`; WHEN the user taps it THE app SHALL open the entry list.
- AC-58: THE wall roll SHALL have the size of that same entry's rating, or be a full roll WHILE there are no entries or they can't be loaded.
- AC-59: THE shown duck in the room SHALL say its own `…_hello` line (Text of the ducks). WHEN a new entry has been saved while the room is open THE duck SHALL say the kind line of that entry instead, until the entry is deleted, another duck is chosen or the room is opened again.
- AC-60: Every screen of the addon SHALL scroll when it is higher than the phone's screen, and SHALL show its texts without cutting them off at 200% text size.

Entry list
- AC-1: WHEN the user opens the entry list THE app SHALL show all entries, sorted by entry time newest first, and by creation time newest first when two entry times are equal.
- AC-2: THE entry list SHALL show for each entry its local calendar date, its time of day (AC-3), its roll with `bowel_rating_value`, its place if it has one, and its kinds in the order of AC-62 if it has any.
- AC-3: THE app SHALL compute the time of day from the entry's local time in its stored time zone: `bowel_time_morning` 05:00–11:59, `bowel_time_noon` 12:00–16:59, `bowel_time_evening` 17:00–21:59, `bowel_time_night` 22:00–04:59. The date shown is the local calendar date, so an entry at 02:00 on 8 Dec shows 8 Dec, Night.
- AC-4: THE room and the entry list SHALL NOT show the description or the location.
- AC-47: THE entry list SHALL show the date as `bowel_date_today` or `bowel_date_yesterday` when the entry's local date (AC-3) equals today's or yesterday's date in the device's time zone, as weekday, day and short month ("Mon 7 Dec") for other dates in the current year, and as day, short month and year ("7 Dec 2025") for any other year.
- AC-5: WHILE there are no entries THE room, in place of the latest entry, and the entry list SHALL show `bowel_list_empty`.
- AC-6: THE entry list SHALL show the end of its paper with `bowel_pull` at its top, which a tap or a pull opens the entry form with, as in AC-55 and AC-12.
- AC-50: IF loading entries fails THEN THE room, the entry list, the trophies screen and the ducks screen, and every tab of the stats, SHALL show `bowel_load_failed`, and SHALL NOT show `bowel_list_empty`, `bowel_last_seen_never` or a number worked out from entries; the shelf stays empty. IF the places or the settings can't be read THEN the entry form, the detail screen, the settings and the stats SHALL show `bowel_load_failed` in the same way and change nothing. IF the entries can't be read right after saving THEN THE app SHALL skip AC-74 and AC-75.

Detail
- AC-7: WHEN the user taps an entry THE app SHALL show its detail screen, titled with the date (AC-47) and `bowel_detail_when` with the time (hours and minutes) and the time of day, both in the entry's stored time zone; the rating as a roll and as `bowel_rating_value` after `bowel_detail_rating`; and the shown duck saying the entry's kind line (AC-71).
- AC-8: THE detail screen SHALL show the place after `bowel_tag_label`, or `bowel_detail_no_tag` if there is none.
- AC-61: THE detail screen SHALL show the entry's kinds in the order of AC-62 after `bowel_detail_kind`, or `bowel_detail_no_kind` if it has none.
- AC-9: THE detail screen SHALL show the description after `bowel_detail_description`, or `bowel_detail_no_description` if it is empty.
- AC-84: THE detail screen SHALL show the minutes as `bowel_minutes` after `bowel_detail_minutes`, or `bowel_detail_no_minutes` if there are none; for a counted sitting also what it earned (AC-101) after `bowel_detail_earned`; and what came out as its drawing with `bowel_type_value` after `bowel_type_label`, or `bowel_type_none` if nothing was picked.
- AC-10: THE detail screen SHALL show after `bowel_detail_location_label` `bowel_detail_location` with the accuracy in metres if a location was saved, or `bowel_detail_no_location` if not, and SHALL NOT show the coordinates.
- AC-11: THE detail screen SHALL show `bowel_edit` and `bowel_delete` buttons.
- AC-51: THE detail screen SHALL show `bowel_not_medical_advice` below the entry (DEC-0010).

Entry form (add and edit)
- AC-12: WHEN the user opens the entry form for a new entry (AC-6, AC-52, AC-55) THE app SHALL show it titled `bowel_form_add_title`, with the time set to the current device time in the device's time zone, the minutes as AC-86 says, no rating, no kind, no type, no place, no location and an empty description.
- AC-13: THE entry form SHALL let the user change the date, from 2 Jan 1970 on (so its UTC time is never before 1970, spec 002 AC-22), and the time (hours and minutes). It SHALL show and read them in the zone the form opened with for a new entry, and in the entry's stored zone (AC-3, AC-45) when editing, and show the value as `bowel_time_value`.
- AC-14: IF the chosen local time does not exist because of a daylight-saving change THEN THE app SHALL move it forward by the length of the gap (02:30 becomes 03:30); IF it exists twice THEN THE app SHALL use the earlier one.
- AC-49: WHILE the user has not changed the date or time THE app SHALL save the exact time the form opened with, and SHALL NOT apply AC-15.
- AC-15: IF the chosen date and time is later than the current time when the user taps `bowel_save` THEN THE app SHALL keep the form open with all values, show `bowel_time_in_future` under the time field, and save nothing.
- AC-16: THE entry form SHALL let the user pick a rating from 0 to 5 in steps of 0.5, 0 included, with one rating control: a roll whose paper is pulled down to lower the rating and pushed up to raise it, half a step for every 15 dp, together with a `bowel_rating_less` and a `bowel_rating_more` button that change it by half a step. Screen readers can raise and lower the value of the roll by half a step. `bowel_rating_hint` stands below the value.
- AC-17: WHILE no rating is picked THE entry form SHALL show a full roll in a paler colour, `bowel_rating_none`, and disable `bowel_save`; the duck says `bowel_line_ask` until the user changes a rating, a kind or the minutes (AC-87). The first change starts from 5: a tap on the roll or `bowel_rating_more` picks 5, `bowel_rating_less` picks 4.5, and pulling counts down from 5.
- AC-18: THE rating control SHALL show its value as `bowel_rating_left` and announce it to screen readers as `bowel_rating_value`, with whole values written without decimals ("3") and half values with one decimal and a dot ("3.5"), or as `bowel_rating_none` when no rating is picked.
- AC-70: WHEN the user changes the rating THE duck on the entry form SHALL say the line for the new rating (`bowel_rating_0` to `bowel_rating_10`, counted in half steps). WHILE a rating is picked THE duck SHALL turn to the wall from 0 to 1, look unimpressed from 0 to 2.5 and happy at 5; a duck whose drawing has no group `eyes` (`docs/design/bathroom/art/`) keeps its own.
- AC-62: THE entry form SHALL let the user pick any number of kinds, or none, from these, in this order: `bowel_kind_easy`, `bowel_kind_hard`, `bowel_kind_long`, `bowel_kind_quick`, `bowel_kind_spicy`, `bowel_kind_emergency`, `bowel_kind_false_alarm`, `bowel_kind_round_two`. Tapping a picked one removes it.
- AC-71: WHEN the user picks or removes a kind THE duck on the entry form SHALL say the kind line: for no kind `bowel_line_none`; for one kind its own line (`bowel_line_easy` and so on); for two kinds the line of that pair (`bowel_line_easy_hard` and so on); for three or four kinds the line of the pair of the two picked last; for five to seven `bowel_line_many`; for all eight `bowel_line_all`. The order of picking is not stored: WHERE it is not known (in the room, and for the kinds an entry had when it was opened for editing) THE order of AC-62 SHALL count as the order of picking.
- AC-72: WHEN the user opens the form to edit an entry THE duck SHALL say the line for the entry's rating.
- AC-19: THE entry form SHALL let the user pick at most one place, or none: `bowel_tag_home`, `bowel_tag_work`, `bowel_tag_friends_home`, then the user's own places in the order they were added, then a `bowel_place_new` button (AC-94). Tapping the picked one removes it.
- AC-83: THE entry form SHALL show the minutes as `bowel_sat_value`, or `bowel_sat_unset` WHILE there are none, with a `bowel_sat_less` and a `bowel_sat_more` button that change them by 1 and repeat while held, from 1 to 180. The first tap on either WHILE there are none sets 8. `bowel_sat_less` at 1 removes them, which counts as a change by the user (AC-86).
- AC-85: BELOW the minutes THE entry form SHALL show a queue at a door: one duck for every 3 minutes, rounded, at least one and at most 11, or none WHILE there are no minutes. Screen readers get `bowel_sat_queue` for the whole drawing.
- AC-86: WHILE the user has not changed the minutes of a new entry and `bowel_settings_guess` is on (AC-99) THE app SHALL fill in a guess and say so with `bowel_sat_guess` below it: the average of the picked kinds, rounded to a whole minute with halves going up, where easy counts 7, hard 15, long 20, quick 3, spicy 8, emergency 5, false alarm 4 and round two 6; or 8 WHILE no kind is picked. Otherwise it SHALL show `bowel_sat_hint`. A guess that the user leaves alone is saved like any other value. An edited entry shows its own minutes and is never guessed again. WHILE the setting is off a new entry starts without minutes.
- AC-87: WHEN the user changes the minutes with a button THE duck on the entry form SHALL say the line for the new value: `bowel_sat_line_2` up to 2 minutes, `bowel_sat_line_5` up to 5, `bowel_sat_line_10` up to 10, `bowel_sat_line_15` up to 15, `bowel_sat_line_25` up to 25, `bowel_sat_line_more` above. A guess that changes says nothing.
- AC-88: WHILE the picked place is `bowel_tag_work` THE entry form SHALL show below the queue what the sitting earns, worked out as in AC-101 from the minutes on the form and the pay the entry would be saved with (AC-100): `bowel_earned` and `bowel_earned_hint`; or `bowel_earned_unknown` and `bowel_earned_set_pay` IF there is no pay; or only `bowel_earned_none_saved` IF the entry is an old one at Work that was stored without pay and so stays without (AC-100). WHILE there are no minutes it shows neither.
- AC-89: THE entry form SHALL have a button with `bowel_type_label`, `bowel_type_optional` and the name of the picked type, or `bowel_type_none`. WHEN the user taps it THE app SHALL open a popover above it over the dimmed form: the seven types of the Bristol scale in order, each with its drawing, its name, what it looks like and `bowel_type_number` (Text of the types), and `bowel_type_none`; a waiter duck on top says `bowel_type_ask`, or the line of the type that is picked.
- AC-90: WHEN the user taps a type or `bowel_type_none` THE app SHALL pick it, close the popover and show the choice on the button. WHEN the user taps beside the popover or goes back THE app SHALL close it and change nothing. WHILE the popover is open the rest of the form can't be reached, also not by a screen reader.
- AC-91: THE upper part of the entry form with the title, the duck and the roll, and the `bowel_save` button at the bottom, SHALL stay in place while the rest scrolls between them; WHERE less than 200 dp would be left for the rest (a low screen or large text) the whole form scrolls.
- AC-20: THE entry form SHALL let the user type a description of at most 500 Unicode code points and show `bowel_description_count`.
- AC-21: IF typed or pasted text would make the description longer than 500 code points THEN THE app SHALL drop the part of the new text that doesn't fit and keep the text already there.
- AC-22: WHEN the user taps `bowel_save` for a new entry with a rating and a time that is not in the future THE app SHALL store the entry once (further taps are ignored), with the time zone the form opened with (AC-12) and the pay of AC-100, show what the entry brought (AC-74, AC-75) if it brought anything, and return to the screen the form was opened from: the room or the entry list, which show it, or the screen quick add was opened on (spec 000 AC-63).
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
- AC-69: THE app SHALL NOT show kinds, types, minutes, places, the duck's lines, ducks, trophies, stats or anything about pay on Home, on Today or in the export screens.

Ducks
- AC-76: WHEN the user taps the duck in the room THE app SHALL open the ducks screen: a bath with 24 ducks in the order of the table in Text of the ducks, in two sections, `bowel_ducks_entries` (6) and `bowel_ducks_trophies` (18), each with `bowel_part_found`, and `bowel_ducks_count` with the number unlocked.
- AC-77: A duck SHALL be unlocked WHILE the entries that exist now number at least 0 (Classic), 10 (Regular), 25 (VIP), 50 (Veteran), 100 (Golden) or 250 (Final boss), or, for the other 18, WHILE its trophy (AC-65) is found.
- AC-78: WHILE a duck is not unlocked THE ducks screen SHALL show only its outline and `bowel_unknown`; screen readers SHALL say `bowel_duck_hidden`.
- AC-79: WHEN the user taps a duck THE ducks screen SHALL show it large in a card at the bottom: if unlocked, its name, its text and where it came from (`bowel_duck_from_start`, `bowel_duck_from_entries` or `bowel_duck_from_trophy`), with a `bowel_duck_use` button, or `bowel_duck_in_use` if it is the shown one; if not, its outline, `bowel_unknown`, and `bowel_duck_needs_entries` with `bowel_progress`, or `bowel_duck_needs_trophy` with the trophy's hint. Until the first tap the card SHALL show the shown duck.
- AC-80: WHEN the user taps `bowel_duck_use` THE app SHALL store that duck as the chosen one and show it in the room and on the entry form from then on; in the room it starts with its own `…_hello`. A new choice replaces the old one, also one that is locked.
- AC-81: WHILE the chosen duck is not unlocked any more THE app SHALL show Classic in its place and keep the stored choice, so the duck returns if it is unlocked again and nothing else was chosen.
- AC-82: IF storing the choice fails THEN THE app SHALL keep the previous duck and show `bowel_duck_failed`.

Places
- AC-94: WHEN the user taps `bowel_place_new` in the entry form or in the settings THE app SHALL ask for a name (`bowel_place_name`) with `bowel_place_save` and `bowel_cancel`, and store it as a new place. From the entry form the new place is picked at once.
- AC-95: THE app SHALL cut the spaces around a name, keep at most 30 Unicode code points as in AC-21, disable `bowel_place_save` WHILE the name is empty, and show `bowel_place_exists` and store nothing IF a built-in place or another of the user's places has the same name, whatever its capitals. WHILE the user has 30 or more own places (an import can bring more) THE app SHALL show `bowel_place_full` in place of `bowel_place_new`. IF storing fails THEN THE dialog SHALL stay with the name and show `bowel_place_failed`.

Settings (of this addon)
- AC-96: WHEN the user taps the gear in the room (`bowel_settings`) THE app SHALL open the settings, in this order: `bowel_pay` (AC-97), `bowel_settings_guess` (AC-99) and `bowel_places` (AC-107). An accountant duck above them says `bowel_pay_line`. There is no save button: each change counts at once. IF storing one fails THEN THE app SHALL show the stored value again and `bowel_settings_failed`.
- AC-97: THE settings SHALL let the user choose a currency: €, $, £ and lei as buttons and `bowel_currency_other`, which opens the list of currencies in plan.md with the title `bowel_currency_pick`, and shows the code of one picked there; being paid per `bowel_pay_hour` or per `bowel_pay_month`; the amount, typed with a dot or a comma, at most two decimals and at most 999,999,999.99; and for a month the hours worked in a day, from 1 to 16 with a `bowel_hours_less` and a `bowel_hours_more` button, 8 to begin with. An empty amount or 0 means that there is no pay; characters that don't fit are not accepted. The currency starts as € and the pay as an hour.
- AC-98: THE pay SHALL be the amount for an hour; or for a month the amount × 12 ÷ (52 weeks × 5 days × the hours in a day). THE settings SHALL show it as `bowel_pay_minute` with `bowel_pay_example` (paid per hour) or `bowel_pay_is_hour` (per month) WHILE there is one, and always `bowel_pay_new_only` and `bowel_pay_private`. WHEN the user switches between hour and month THE app SHALL convert the amount, rounded to two decimals and at most the highest amount of AC-97; IF the user switches back while the settings stay open and changed neither the amount nor the hours in between THEN the earlier amount returns. A change of currency keeps the number.
- AC-99: `bowel_settings_guess` SHALL be a switch, on to begin with, that turns the guess of AC-86 on and off.
- AC-107: THE settings SHALL list the built-in places and the user's own with the number of entries at each (`bowel_place_entries`, for Work also `bowel_place_company`), a `bowel_place_edit` button on the user's own, and `bowel_place_new` last. `bowel_place_edit` opens the dialog of AC-94 with the name filled in and a `bowel_place_delete` button; a new name shows on all its entries.
- AC-108: WHEN the user taps `bowel_place_delete` THE app SHALL ask `bowel_place_delete_title` with `bowel_place_delete_text` naming the number of entries, `bowel_delete_confirm` and `bowel_cancel`. WHEN the user confirms THE app SHALL, in one transaction, remove the place from those entries, set their `updatedAt` as in AC-25, and delete the place as AC-40 deletes an entry. IF that fails THEN nothing SHALL change and THE app SHALL show `bowel_place_failed`.

Company time
- AC-100: WHEN a new entry with the place `bowel_tag_work` is stored THE app SHALL store with it the pay of that moment, or none IF there is none. A later change of the pay in the settings SHALL NOT change any stored entry. WHEN an entry is edited THE app SHALL keep its stored pay WHILE its place stays Work, also when that is none; remove it when the place is no longer Work; and store the pay of that moment when the place becomes Work.
- AC-101: What a sitting earned SHALL be its stored pay × its minutes ÷ 60. Sums SHALL be made from exact values and only rounded for showing, halves up, to the decimals of the currency. Money is shown as "€6.33", "$6.33", "£6.33" and "6.33 lei", and with the code behind the number for every other currency ("6.33 CHF"), without separators for thousands.

Stats
- AC-102: WHEN the user taps the mirror in the room (the whole mirror, with `bowel_stats` on it) THE app SHALL open the stats, titled `bowel_stats` with `bowel_stats_since`, or `bowel_stats_empty` WHILE there are no entries, and three tabs, `bowel_stats_calendar`, `bowel_stats_company` and `bowel_stats_tiers`. The calendar is open first, and coming back from the background keeps the open tab.
- AC-103: THE calendar tab SHALL show one month, with weeks starting on Monday: `bowel_calendar_month`, `bowel_calendar_count` with the number of entries and of days with entries, and a tile for every day with the day and the number of entries with that local date (AC-3), nothing for 0. The tile has one of four colours, for 0, 1, 2 and 3 or more. Days after today are paler. It opens on the current month; `bowel_calendar_before` and `bowel_calendar_after` go one month back or on, and are disabled at the first month with an entry and at the current one, or at the last month with an entry if that is later (an entry can have a later date than today after travelling west); WHILE there are no entries both are disabled. Screen readers get `bowel_calendar_day` for a tile.
- AC-104: WHEN the user taps a day that is not after today, or a later one with an entry, THE calendar SHALL mark it and show below the month `bowel_calendar_picked` with the weekday, the day and the month, and a line of the shown duck: `bowel_calendar_0`, `bowel_calendar_1`, `bowel_calendar_2`, or `bowel_calendar_many` from 3 on. Today is marked at first; in another month its last day with an entry, or its first day if there is none.
- AC-105: BELOW the month, after `bowel_stats_all`, THE calendar tab SHALL show these cards about all entries, in this order. WHILE there are no entries the heading and all cards are hidden. Dates in them are written as in AC-67, numbers are rounded only for showing, halves up, and a row or a card without anything to count is hidden:
  1. In a mirror with the shown duck: `bowel_total`, the sum of all minutes as hours and minutes (hidden WHILE no entry has minutes), and `bowel_total_1` below 2 hours, `bowel_total_2` below 4, `bowel_total_3` below 10, `bowel_total_4` below 24, `bowel_total_5` from there on.
  2. `bowel_paper`: the sum of (5 − rating) ÷ 5 over all entries, with one decimal, and `bowel_paper_length` with 10 cm for a roll and 8 cm for a duck; below it a row of rolls with a row of ducks of the same length, at most 12 rolls. Hidden WHILE the sum is below 0.5.
  3. `bowel_when` with the number of entries at each time of day (AC-3) as sheets of paper of that length on a rail, and the line for the largest one: `bowel_when_morning`, `bowel_when_noon`, `bowel_when_evening` or `bowel_when_night`; the earliest of these if equal.
  4. `bowel_weekday` naming the weekday with the most entries, or `bowel_weekday_tie` if several are equal, with a stack of rolls for each weekday: one roll for every entry (`bowel_weekday_one`), or for every 2, 3, … entries (`bowel_weekday_more`) so that no stack is higher than 8 rolls, a started one counting as whole.
  5. `bowel_stats_kinds`: the five kinds picked most, with their number, as paper pulled off a roll, those with equal numbers in the order of AC-62; and `bowel_signature`, naming the pair that most entries with exactly two kinds have, if at least two entries have it, the first in the order of AC-62 if equal.
  6. `bowel_types_most` naming the type picked most, the lower number if equal, with `bowel_types_count` and the number for each of the seven.
  7. `bowel_records`: `bowel_record_longest` and `bowel_record_fastest` with the minutes, the date and the place if there is one, for the fastest followed by `bowel_record_fastest_line`; `bowel_record_hour`, the entry between 00:00 and 04:59 whose time is closest to 03:00, with its time, date and place; `bowel_record_average`, the average rating with one decimal, and `bowel_record_average_line` with the line of AC-70 for the exact average rounded to half a point, halves up. The newest entry wins if equal.
  `bowel_not_medical_advice` stands at the end of the tab.
- AC-106: THE company time tab SHALL show the counted sittings as a receipt with an accountant duck that says `bowel_company_line`: `bowel_company_paid`, what they earned together, `bowel_company_time` with the sum of their minutes, `bowel_company_sittings` with their number, `bowel_company_average`, `bowel_company_best` with the one that earned most, the newest if equal, one row for each pay (AC-109), `bowel_company_year`, `bowel_company_total` and `bowel_company_refund`. Always, also WHILE there are none, it says `bowel_company_keeps` and `bowel_company_settings`; it has no button for the pay. WHILE there are none it shows `bowel_company_empty` in place of the numbers.
- AC-109: THE receipt SHALL list the pay of the counted sittings in the order they were created: neighbours with the same pay and currency are one row, `bowel_company_until`, `bowel_company_from_to` or `bowel_company_since` for the first, a middle and the last one, with the dates (as in AC-67) on which its first and last sitting were created, in the device's time zone. An older entry that became Work later (AC-100) stands where it was created, with the pay it got; only the last five rows, the first of which then has `bowel_company_from_to`; and `bowel_company_only` if there is a single one.
- AC-110: IF the counted sittings have more than one currency THEN `bowel_company_paid`, `bowel_company_time`, `bowel_company_sittings`, `bowel_company_average`, `bowel_company_best` and `bowel_company_year` SHALL use only the counted sittings in the currency of the one created last; the rows of AC-109 are about all of them; and `bowel_company_total` lists the sum of each currency, that one first and the others in the order they were first used, with " + " between them. The app never converts money.
- AC-111: `bowel_company_year` SHALL be what was earned ÷ the days from the earliest local date (AC-3) of these sittings to today, both included and at least 1, × 365, and be hidden WHILE these are fewer than 14 days. IF entries at Work have no minutes or no stored pay THEN `bowel_company_skipped` SHALL name how many are not counted.
- AC-112: THE tier list tab SHALL rank the places that have at least 3 entries by their average rating: S from 4.5, A from 3.75, B from 3, C from 2, D from 1, F below 1, compared before rounding. Each tier is a row with its letter and its places, the higher average first, then the more entries, then the order of AC-19; a place shows its name, its average with one decimal (`bowel_rating_value`) and a small Classic duck: happy in S and A, unimpressed in C, D and F, and turned to the wall in D and F. An empty tier shows `bowel_tier_empty`. Places with 1 or 2 entries stand below the tiers with `bowel_tier_unranked`, those with 2 first, then in the order of AC-19; places without entries aren't shown.
- AC-113: WHEN the user taps a place THE tier list SHALL show it in a card at the bottom: the letter with the name of its tier (`bowel_tier_s` and so on), or "?" with `bowel_tier_none`; its name; `bowel_tier_average`; `bowel_tier_visits` with the number of entries, and `bowel_tier_minutes` with their average minutes if any have them; and the kind and the time of day most of them have (`bowel_tier_mostly_morning` and so on, or `bowel_tier_time_morning` and so on if none has a kind), the first in the order of AC-62 or of AC-3 if equal. A judge duck above the tiers says the line of the place: `bowel_judge_home`, `bowel_judge_work` or `bowel_judge_friends_home` for those three once they are ranked, `bowel_judge_s` to `bowel_judge_f` for the others by tier, and `bowel_judge_none` for a place without a rank or WHILE there is none at all. At first the first place in the list is shown; WHILE no entry has a place there is no card.

Location
- AC-27: WHILE the user is adding a new entry THE entry form SHALL show a location button and SHALL NOT read the device location until the user taps it. On iOS the button's text is `bowel_location_use`; on Android it is the system's own location button with its label "Use precise location", which Google Play requires (ADR-0018).
- AC-48: WHILE the user is editing an existing entry THE entry form SHALL NOT show the location button; it SHALL show `bowel_location_remove` if the entry has a location.
- AC-28: WHILE the location button is shown THE entry form SHALL show `bowel_location_rationale` below it. WHEN the user taps the button, device location is on, and permission is neither granted nor blocked, THE app SHALL show the system prompt for location while the app is in use. On Android 17 and later the system's button shows its own prompt.
- AC-29: WHILE the app is waiting for a position THE entry form SHALL show `bowel_location_finding` in place of the location button, and the rest of the form SHALL stay usable.
- AC-30: WHEN permission is granted THE app SHALL request one current position and attach its latitude, longitude and accuracy to the form, showing `bowel_location_saved` in place of the location button.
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
- AC-42: THE addon's `export()` SHALL write every entry with these fields: id, entry time (UTC), time zone id, rating, kinds, type, minutes, tag, place id, pay and its currency, latitude, longitude, accuracy, description, createdAt, updatedAt; the user's own places with id, name, createdAt and updatedAt; the settings with the chosen duck, the pay, the guess switch, and their id, createdAt and updatedAt, or null if no setting was ever changed; and a top-level `formatVersion` of 1. The keys are those of the sample in plan.md; kinds are written as `EASY`, `HARD`, `LONG`, `QUICK`, `SPICY`, `EMERGENCY`, `FALSE_ALARM` and `ROUND_TWO`, and a duck as its key without `bowel_duck_`, in capitals (`NIGHT_OWL`). WHILE there is no entry, no own place and no changed setting THE addon isn't exportable (spec 000 AC-26).
- AC-43: THE addon's `deleteAllData()` SHALL physically remove every entry, every record of a deleted one, the user's places, the settings, and its database file (spec 000 AC-19 to AC-21).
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
| What came out (type 1–7, or none) | health | `bowel_entry` | yes | removed | removed |
| Minutes (1–180, or none) | health | `bowel_entry` | yes | removed | removed |
| Place (Home / Work / Friend's home / id of an own place / none) | health | `bowel_entry` | yes | removed | removed |
| Pay for an hour and its currency, stored with an entry at Work | financial, health | `bowel_entry` | yes | removed | removed |
| Latitude, longitude, accuracy (m) | location, health | `bowel_entry` | yes | removed | removed |
| Description (≤ 500 code points) | health | `bowel_entry` | yes | removed | removed |
| createdAt | health | `bowel_entry` | yes | removed | removed |
| updatedAt | health | `bowel_entry` | yes | removed | removed |
| Id and delete time of a deleted entry | normal | `deleted_record` | no | added | removed |
| Own places: id, name, createdAt, updatedAt | personal (a name can say where someone lives or works) | `bowel_place` | yes | kept; AC-108 removes one | removed |
| Id and delete time of a deleted place | normal | `deleted_record` | no | not touched | removed |
| Chosen duck | health (some ducks tell what was logged) | `bowel_settings` | yes | kept (AC-81) | removed |
| Pay: amount, currency, hour or month, hours in a day | financial | `bowel_settings` | yes | kept | removed |
| Guess switch, and the id, createdAt and updatedAt of the settings | normal | `bowel_settings` | yes | kept | removed |
| Trophies found, ducks unlocked, "last seen", every number in the stats | health; what was earned also financial | not stored; worked out from the entries (AC-56, AC-65, AC-77, AC-102 to AC-113) | no | follow the entries | nothing to delete |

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
| `bowel_detail_when` | %1$s, %2$s | AC-7 (below the title: "12:40, noon", the time of day in small letters) |
| `bowel_detail_rating` | Roll left | AC-7 |
| `bowel_detail_kind` | Kind | AC-61 |
| `bowel_detail_minutes` | Sat for | AC-84 |
| `bowel_detail_no_minutes` | Not noted | AC-84 |
| `bowel_detail_earned` | You earned | AC-84 |
| `bowel_detail_location_label` | Location | AC-10 |
| `bowel_detail_description` | Notes | AC-9 |
| `bowel_detail_no_tag` | No place | AC-8 |
| `bowel_detail_no_kind` | No kind picked | AC-61 |
| `bowel_detail_no_description` | No notes | AC-9 |
| `bowel_detail_location` | Saved (±%1$d m) | AC-10 |
| `bowel_detail_no_location` | Not saved | AC-10 |
| `bowel_not_medical_advice` | For your own records. Not medical advice. | AC-51, AC-105 |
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
| `bowel_tag_label` | Where | AC-8, AC-19 |
| `bowel_tag_home` | Home | AC-19 |
| `bowel_tag_work` | Work | AC-19 |
| `bowel_tag_friends_home` | Friend's home | AC-19 |
| `bowel_place_new` | New place | AC-19, AC-94, AC-107 |
| `bowel_place_name` | Name of the place | AC-94 |
| `bowel_place_save` | Save place | AC-94 |
| `bowel_place_exists` | You already have a place with this name. | AC-95 |
| `bowel_place_full` | 30 places are the most you can add. Delete some to add another. | AC-95 |
| `bowel_place_failed` | Couldn't change your places. Try again. | AC-95, AC-108 |
| `bowel_minutes` | %1$d min | AC-84, AC-105, AC-106 |
| `bowel_hours_minutes` | %1$d h %2$s min | AC-105, AC-106 (from 60 minutes on; the minutes with two digits: "2 h 02 min") |
| `bowel_sat_value` | Sat for %1$d min | AC-83 |
| `bowel_sat_unset` | Sat for how long? | AC-83 |
| `bowel_sat_less` | One minute less | AC-83 (screen readers; the button shows −) |
| `bowel_sat_more` | One minute more | AC-83 (screen readers; the button shows +) |
| `bowel_sat_guess` | The duck's guess. It was waiting outside | AC-86 |
| `bowel_sat_hint` | One duck waits per 3 minutes | AC-86 |
| `bowel_sat_queue` | The queue outside the door: %1$d | AC-85 (screen readers) |
| `bowel_sat_line_2` | Did you even sit? | AC-87 |
| `bowel_sat_line_5` | Quick visit. No souvenirs. | AC-87 |
| `bowel_sat_line_10` | A normal amount of time. | AC-87 |
| `bowel_sat_line_15` | There is a queue now. | AC-87 |
| `bowel_sat_line_25` | My legs fell asleep. I don't have legs. | AC-87 |
| `bowel_sat_line_more` | Do you live here now? | AC-87 |
| `bowel_earned` | You earned %1$s | AC-88 |
| `bowel_earned_hint` | for sitting. Nice work | AC-88 |
| `bowel_earned_unknown` | What did that cost your boss? | AC-88 |
| `bowel_earned_set_pay` | Add your pay in Settings to find out | AC-88 |
| `bowel_earned_none_saved` | This entry was saved without your pay, so it isn't counted. | AC-88 |
| `bowel_type_label` | What came out | AC-84, AC-89 |
| `bowel_type_optional` | (optional) | AC-89 |
| `bowel_type_none` | Didn't look | AC-84, AC-89, AC-90 |
| `bowel_type_ask` | Good evening. What did we have? | AC-89 |
| `bowel_type_number` | Type %1$d | AC-89 |
| `bowel_type_value` | %1$s, type %2$d | AC-84 |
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
| `bowel_delete_confirm` | Delete | AC-39, AC-108 |
| `bowel_cancel` | Cancel | AC-13, AC-39, AC-94, AC-108 |
| `bowel_delete_failed` | Couldn't delete the entry. Try again. | AC-41 |
| `bowel_settings` | Settings | AC-96 (top bar, and the gear for screen readers) |
| `bowel_settings_failed` | Couldn't save this setting. Try again. | AC-96 |
| `bowel_pay` | Your pay | AC-96 |
| `bowel_pay_hint` | For company time only. Leave it empty to skip it. | AC-96 (below `bowel_pay`) |
| `bowel_pay_line` | I count. You sit. | AC-96 |
| `bowel_currency` | Currency | AC-97 |
| `bowel_currency_other` | Other | AC-97 |
| `bowel_currency_pick` | Pick a currency | AC-97 |
| `bowel_pay_per` | Paid per | AC-97 |
| `bowel_pay_hour` | Hour | AC-97 |
| `bowel_pay_month` | Month | AC-97 |
| `bowel_pay_amount_hour` | Pay per hour | AC-97 (label of the amount) |
| `bowel_pay_amount_month` | Pay per month | AC-97 (label of the amount) |
| `bowel_hours` | one: %1$d hour a day; more: %1$d hours a day | AC-97 (plural) |
| `bowel_hours_hint` | Counted with 5 days a week | AC-98 |
| `bowel_hours_less` | One hour less | AC-97 (screen readers; the button shows −) |
| `bowel_hours_more` | One hour more | AC-97 (screen readers; the button shows +) |
| `bowel_pay_minute` | %1$s a minute | AC-98 |
| `bowel_pay_example` | 8 minutes make %1$s | AC-98 |
| `bowel_pay_is_hour` | That is %1$s an hour | AC-98 |
| `bowel_pay_new_only` | Counts for new entries. Old ones keep the pay they were saved with. | AC-98 |
| `bowel_pay_private` | Your pay stays on this phone, like everything else. | AC-98 (at the end of the page) |
| `bowel_settings_guess` | Guess how long I sat | AC-99 |
| `bowel_settings_guess_hint` | The duck looks at the kinds you tapped | AC-99 |
| `bowel_places` | Your places | AC-107 |
| `bowel_place_entries` | one: %1$d entry; more: %1$d entries | AC-107 (plural) |
| `bowel_place_company` | %1$s, counts as company time | AC-107 |
| `bowel_place_edit` | Edit | AC-107 (screen readers: with the name of the place) |
| `bowel_place_delete` | Delete place | AC-107 |
| `bowel_place_delete_title` | Delete %1$s? | AC-108 |
| `bowel_place_delete_text` | zero: No entry uses this place.; one: %1$d entry loses its place. Nothing else in it changes.; more: %1$d entries lose their place. Nothing else in them changes. | AC-108 (zero is a key of its own, `…_none`) |
| `bowel_stats` | Stats | AC-102 (mirror and top bar) |
| `bowel_stats_since` | one: %1$d entry since %2$s; more: %1$d entries since %2$s | AC-102 (plural; the date of the oldest entry as in AC-67) |
| `bowel_stats_empty` | No entries yet | AC-102 |
| `bowel_stats_calendar` | Calendar | AC-102 |
| `bowel_stats_company` | Company time | AC-102 |
| `bowel_stats_tiers` | Tier list | AC-102 |
| `bowel_calendar_month` | %1$s %2$d | AC-103 ("December 2026") |
| `bowel_calendar_count` | one: %1$d on %2$d day; more: %1$d on %2$d days | AC-103 (plural by the days) |
| `bowel_calendar_before` | Previous month | AC-103 (screen readers) |
| `bowel_calendar_after` | Next month | AC-103 (screen readers) |
| `bowel_calendar_day` | %1$s: %2$d | AC-103 (screen readers: "28 December: 2") |
| `bowel_calendar_picked` | %1$s: %2$d | AC-104 ("Sat 26 Dec: 3") |
| `bowel_calendar_0` | Nothing. Nobody is asking. | AC-104 |
| `bowel_calendar_1` | One. As planned. | AC-104 |
| `bowel_calendar_2` | Two. There was a sequel. | AC-104 |
| `bowel_calendar_many` | We don't need to talk about it. | AC-104 |
| `bowel_stats_all` | Everything so far | AC-105 |
| `bowel_total` | On the toilet for | AC-105 |
| `bowel_total_1` | That is one film, minus the ending. | AC-105 |
| `bowel_total_2` | That is one whole film. Nobody asked how it ended. | AC-105 |
| `bowel_total_3` | That is two whole films. You only remember the reels. | AC-105 |
| `bowel_total_4` | That is a working day. Nobody promoted you. | AC-105 |
| `bowel_total_5` | That is more than a day of your life. Time well spent. | AC-105 |
| `bowel_paper` | %1$s rolls used up | AC-105 |
| `bowel_paper_length` | one: Next to each other: %1$s m, or %2$d duck; more: Next to each other: %1$s m, or %2$d ducks | AC-105 (plural by the ducks; metres with one decimal) |
| `bowel_when` | When you go | AC-105 |
| `bowel_when_morning` | %1$d of %2$d in the morning. A morning person, technically | AC-105 |
| `bowel_when_noon` | %1$d of %2$d at noon. Lunch has consequences | AC-105 |
| `bowel_when_evening` | %1$d of %2$d in the evening. You save it for later | AC-105 |
| `bowel_when_night` | %1$d of %2$d at night. The fridge knows you by name | AC-105 |
| `bowel_weekday` | %1$s are busy | AC-105 |
| `bowel_weekdays_1` to `bowel_weekdays_7` | Mondays, Tuesdays, Wednesdays, Thursdays, Fridays, Saturdays, Sundays | AC-105 (for `bowel_weekday`) |
| `bowel_weekday_short_1` to `bowel_weekday_short_7` | Mon, Tue, Wed, Thu, Fri, Sat, Sun | AC-47, AC-103, AC-104, AC-105 |
| `bowel_month_short_1` to `bowel_month_short_12` | Jan, Feb, Mar, Apr, May, Jun, Jul, Aug, Sep, Oct, Nov, Dec | AC-47, AC-67, AC-104, AC-105, AC-106, AC-109 |
| `bowel_month_1` to `bowel_month_12` | January, February, March, April, May, June, July, August, September, October, November, December | AC-103 |
| `bowel_weekday_tie` | No favourite day | AC-105 |
| `bowel_weekday_one` | One roll for every visit | AC-105 |
| `bowel_weekday_more` | One roll for every %1$d visits | AC-105 |
| `bowel_stats_kinds` | What kind | AC-105 |
| `bowel_signature` | Signature move: %1$s and %2$s, %3$d times | AC-105 (the second kind in small letters) |
| `bowel_types_most` | Most ordered: %1$s | AC-105 (in small letters) |
| `bowel_types_count` | %1$d of %2$d times you looked | AC-105 |
| `bowel_records` | Records | AC-105 |
| `bowel_record_longest` | Longest sit | AC-105 |
| `bowel_record_fastest` | Fastest | AC-105 |
| `bowel_record_fastest_line` | %1$s. Barely a visit | AC-105 (after the date and place: "5 Dec, Friend's home. Barely a visit") |
| `bowel_record_hour` | Strangest hour | AC-105 |
| `bowel_record_average` | Average roll | AC-105 |
| `bowel_record_average_line` | %1$s, statistically | AC-105 |
| `bowel_company_line` | Deductible? Don't ask me. | AC-106 |
| `bowel_company_paid` | Your boss has paid you | AC-106 |
| `bowel_company_time` | to sit for %1$s | AC-106 |
| `bowel_company_sittings` | Sittings | AC-106 |
| `bowel_company_average` | Average | AC-106 (value: "17 min, €5.52") |
| `bowel_company_best` | Best paid, %1$s | AC-106 (its date as in AC-67; value: "34 min, €10.20") |
| `bowel_company_only` | Your pay | AC-109 |
| `bowel_company_until` | Until %1$s | AC-109 |
| `bowel_company_from_to` | %1$s to %2$s | AC-109 |
| `bowel_company_since` | Since %1$s | AC-109 |
| `bowel_company_hour` | %1$s an hour | AC-109 (value of the four rows above) |
| `bowel_company_year` | A year at this pace | AC-111 |
| `bowel_company_total` | Total | AC-106 |
| `bowel_company_refund` | No refunds. Keep this for your records, not theirs. | AC-106 |
| `bowel_company_keeps` | Every entry keeps the pay it was saved with. | AC-106 |
| `bowel_company_settings` | You can change your pay in Settings. | AC-106 |
| `bowel_company_empty` | Nothing to count yet. Add your pay, then an entry at Work. | AC-106 |
| `bowel_company_skipped` | one: Not counted: %1$d entry without pay or minutes; more: Not counted: %1$d entries without pay or minutes | AC-111 (plural) |
| `bowel_tier_s` | Would move in | AC-113 |
| `bowel_tier_a` | Would sit again | AC-113 |
| `bowel_tier_b` | No complaints | AC-113 |
| `bowel_tier_c` | It has a door | AC-113 |
| `bowel_tier_d` | Only if I must | AC-113 |
| `bowel_tier_f` | We left early | AC-113 |
| `bowel_tier_none` | Not ranked yet | AC-113 |
| `bowel_tier_empty` | Nobody yet. There is still time. | AC-112 |
| `bowel_tier_unranked` | Not ranked. The judge wants 3 visits first. | AC-112 |
| `bowel_tier_average` | Average roll %1$s of 5 | AC-113 |
| `bowel_tier_visits` | one: %1$d visit; more: %1$d visits | AC-113 (plural) |
| `bowel_tier_minutes` | one: %1$s, %2$d min; more: %1$s, about %2$d min each | AC-113 (plural by the visits; %1$s is `bowel_tier_visits`) |
| `bowel_tier_mostly_morning` | Mostly %1$s, in the morning | AC-113 (the kind in small letters, also below) |
| `bowel_tier_mostly_noon` | Mostly %1$s, around noon | AC-113 |
| `bowel_tier_mostly_evening` | Mostly %1$s, in the evening | AC-113 |
| `bowel_tier_mostly_night` | Mostly %1$s, at night | AC-113 |
| `bowel_tier_time_morning` | Mostly in the morning | AC-113 |
| `bowel_tier_time_noon` | Mostly around noon | AC-113 |
| `bowel_tier_time_evening` | Mostly in the evening | AC-113 |
| `bowel_tier_time_night` | Mostly at night | AC-113 |
| `bowel_judge_home` | Home advantage. Allowed. | AC-113 |
| `bowel_judge_work` | The door has a gap. We all saw. | AC-113 |
| `bowel_judge_friends_home` | They heard everything. | AC-113 |
| `bowel_judge_s` | There was a candle. Case closed. | AC-113 |
| `bowel_judge_a` | Approved. Bring paper anyway. | AC-113 |
| `bowel_judge_b` | No objections. | AC-113 |
| `bowel_judge_c` | The court has seen worse. | AC-113 |
| `bowel_judge_d` | Someone knocked. Twice. | AC-113 |
| `bowel_judge_f` | We do not speak of it. | AC-113 |
| `bowel_judge_none` | The court needs more evidence. | AC-113 |
| `bowel_capability_location` | Location (optional): saves your phone's position with an entry when you ask. | AC-44 |

### Text of the types

The seven types of the Bristol scale. Each row is three keys: the name (`bowel_type_1` and so on), what it looks like (`…_looks`) and what the waiter says (`…_line`) (AC-84, AC-89, AC-105).

| Type | Name | What it looks like | The waiter |
| --- | --- | --- | --- |
| 1 | Gravel | Separate hard lumps | Al dente. Too al dente. |
| 2 | Trail mix | A lumpy sausage | Chewy. |
| 3 | Baguette | A sausage with cracks | Good crust. |
| 4 | Soft serve | Smooth and soft | Compliments to the chef. |
| 5 | Nuggets | Soft blobs, clear edges | Comes with a dip. No. |
| 6 | Porridge | Mushy, ragged edges | Someone rushed the kitchen. |
| 7 | Soup | Liquid, nothing solid | Soup of the day. All day. |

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
- A running timer, custom kinds, a yearly recap, and stats for a chosen period: the numbers below the calendar are about all entries.
- Changing the pay of an entry by hand, converting currencies, taxes, and other workplaces than the built-in Work.
- What a type means for the health, and any advice: the stats only count (DEC-0010).
- Streaks, goals, and praise for going more. The stats say what was logged; the total number of entries unlocks ducks and nothing else does.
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
7. **Details of the bathroom, decided by Claude; Cata can override them.** The rating means how much of the roll is left. The exact kinds beyond
   easy, hard and long; every line, trophy and duck, which duck comes with which trophy, and the entry numbers for the other six.
   Trophies and unlocked ducks are worked out from the entries, so an entry that is deleted takes them with it and a restored one brings them
   back; only the chosen duck is stored. The jokes stay out of errors, delete, location and everything outside the
   addon (`docs/design/direction.md` → Humour).

8. **Stats, company time and a tier list** (Cata, 29 Dec 2026, in three rounds of mockups). The whole mirror is the button. The stats have three tabs:
   calendar, company time and tier list; the other numbers stand below the calendar. The gear in the room leads to every setting, the pay included, and
   company time only says that the pay is changed there. The Bristol type is optional and picked in a popover that a button on the entry form opens.
   The app guesses how long the user sat; at work it says what that cost, in a currency and with a pay per hour or per month the user sets.
   **A changed pay counts for new entries only**, so every entry at Work stores the pay it was saved with.
9. **Details of the stats, decided by Claude; Cata can override them.** Own places, because a tier list of three would be short; at least 3 visits for a rank and
   the limits of the tiers; the minutes each kind stands for; 5 days a week and 52 weeks a year; one sum for each currency; which other numbers are shown; all lines.

## Reviewer notes

spec-reviewer findings on the stats, settings and pay (29 Dec 2026) applied: entries at Work without pay, what the receipt counts with several currencies, converting an amount and back, more than 30 places
after an import, empty stats, unreadable places or settings, ties and rounding, dates after travelling, taking the minutes away again, and texts for months and weekdays.
Its question whether the pay rows follow the creation of the entry or the moment the pay was stored is answered by AC-109: the creation, so no further time has to be stored.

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
