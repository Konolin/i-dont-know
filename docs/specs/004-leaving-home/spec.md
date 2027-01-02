# 004 – Leaving home

- Status: Ready for planning
- Addon / module: `addons/leaving-home`, `core/notifications` (new), `core/media` (new), and changes to `core/addon-api`, `composeApp` and `androidApp`
- Look: the [approved mockups and decisions](../../design/hall/README.md), which are binding, and `docs/design/direction.md` → The hall
- Related: spec 000 (addon platform), spec 002 (import), ADR-0011 (offline, no location triggers), ADR-0014 (own camera wrappers, Coil), ADR-0017
  and ADR-0023 (sync-ready data), ADR-0020 (addon contract)

## Problem

On the way out it is easy to forget the oven, a window or the wallet, and on the tram it is easy to doubt whether everything was off. The addon has
two jobs. Before leaving, it walks the user through their own list in under a minute, at a time they set if they want. Later, it answers in one glance
what was checked and when, with a photo if the user took one. The data says when a home is empty and what it looks like inside, so it stays on the phone
and photos delete themselves.

## User stories

- As a user, I want a list of what to check before I leave, built from a collection, so that I don't have to think of everything myself.
- As a user, I want to say how each thing should be (off, closed, 18 °C) and to add my own things with a name and a picture, so that the list fits my home.
- As a user, I want to see what to take with me, every time or only today, so that I don't leave without my wallet.
- As a user, I want to tick things off with one tap, skip one or undo it, so that a check takes less than a minute.
- As a user, I want to be reminded at the time I leave, once or every week, so that I don't forget to check.
- As a user, I want to take a photo or a short clip as proof so that I can look at it when I start to wonder.
- As a user, I want to see at once, after I left, what was checked, so that I can stop thinking about it.
- As a user, I want different lists for an ordinary day and for a trip, so that neither is too long.

## Acceptance criteria (EARS)

Words used below. A **list** has **check items** (something with a state it should be in) and **take items** (something to bring along). A take item is
**every time** or **only today**. The **collection** is the ready-made things (Text of the collection) and the user's own, under **Yours**. A **check** is
going through one list once. It is **open** from its first change (AC-38) until it is **finished** by leaving or **closed** by the app (AC-59). In a
check a thing is **ticked**, **skipped** or neither; only check items can be skipped. A thing is **counted** if it is not hidden by AC-50. **Proof** is a
photo or a clip. The **leaving time** is when the user wants to go and the **reminder time** is when the app says so. All texts in quotation marks are examples.

The hall (the addon's start screen)
- AC-1: WHEN the user opens the addon THE app SHALL show the hall, titled `leaving_name`: the key rack (AC-2), the clock (AC-3), the door with its sign (AC-4), the frame that opens the earlier checks (AC-6), the table with `leaving_take` that opens the things to take (AC-35), a gear `leaving_settings` that opens the settings (AC-103), and at the bottom the latest check (AC-7). While AC-60 applies, the summary stands in front of it.
- AC-2: THE key rack SHALL hold one key per list with the list's name, in the order the lists were created, and `leaving_list_new` last. WHILE they don't fit next to each other THE rack SHALL scroll sideways. WHEN the user taps a key THE app SHALL open that list (AC-9).
- AC-3: THE clock SHALL show the next leaving time of all reminders that are on, with `leaving_today_at`, `leaving_tomorrow_at` or `leaving_day_at` below it and `leaving_next_today`, `leaving_next_tomorrow` or `leaving_next_day` with the next reminder time still to come under the title; or the present time with `leaving_set_time` and `leaving_next_none` WHILE there is none. WHEN the user taps it THE app SHALL open the reminder screen (AC-81).
- AC-4: THE sign on the door SHALL say `leaving_start` with `leaving_start_count` for the **next list**: the list of the open check, otherwise the list of the next reminder that is due today, otherwise the first list. WHILE there is an open check it SHALL say `leaving_continue` with `leaving_left`. WHILE there are two or more lists it SHALL also name the list.
- AC-5: WHEN the user taps the sign THE app SHALL show the check screen of the next list (AC-37). WHILE that list has nothing in it THE sign SHALL say `leaving_add_items` and open the collection for it instead.
- AC-6: THE frame SHALL show the stamps of the three latest finished checks and `leaving_history`. WHEN the user taps it THE app SHALL open the earlier checks (AC-63).
- AC-7: THE card at the bottom SHALL show the latest check that is not open: its stamp, its day and time, the result as in AC-65, and `leaving_open`, which opens it (AC-66); or `leaving_no_checks` WHILE there is none.
- AC-8: WHEN the addon is opened for the first time THE app SHALL create two lists, `leaving_list_everyday` and `leaving_list_away`, with the things marked in the table under Text of the collection, in the order of that table. These lists and things SHALL have ids that are the same on every phone and an `updatedAt` of 1 January 2026, so that whatever the user changes counts as newer (spec 002 AC-15).

Lists
- AC-9: THE list screen SHALL show the list's name with `leaving_list_order`, its check items in walking order (`leaving_list_empty` WHILE there are none), each with its picture, its name and `leaving_item_line` (room and the state it should be in), then a card `leaving_take` with the pictures of its take items and `leaving_change`, and the button `leaving_add_items`. Its top bar SHALL have a button `leaving_start` that opens the check screen of this list, and a menu with `leaving_list_rename` and `leaving_list_delete`.
- AC-10: WHEN the user taps `leaving_add_items` on a list THE app SHALL open the collection (AC-19) for that list on `leaving_tab_check`. WHEN the user taps the card with `leaving_change` THE app SHALL open the take screen (AC-35) for that list.
- AC-11: WHEN the user drags an item by its handle THE app SHALL store the new order when the user lets go. THE handle SHALL offer screen readers the actions `leaving_move_up` and `leaving_move_down`.
- AC-12: WHEN the user taps the minus of an item (`leaving_remove`) THE app SHALL take it off the list at once and show `leaving_removed` with `leaving_undo`, which puts it back in its place as if it had never been removed: with its id, and with the remembered setup (AC-13) that the removal replaced.
- AC-13: WHEN an item is removed THE app SHALL remember how it was set up, one setup for each thing of the collection and only the latest, but not whether it was only today, which AC-20 decides. WHEN that thing is added again, to any list, THE app SHALL set it up like that and forget the remembered setup.
- AC-14: WHEN the user taps an item THE app SHALL open the item form with its values, titled `leaving_item_edit` with the list's name.
- AC-15: WHEN the user taps `leaving_list_new` or `leaving_list_rename` THE app SHALL show a dialog with one field `leaving_name_label`, `leaving_save` and `leaving_cancel`. A new list is empty and opens after saving.
- AC-16: THE app SHALL remove spaces around a list's name and accept 1 to 30 characters (code points). IF the field is empty THEN `leaving_save` SHALL be disabled. IF another list has the name, whatever its capitals, THEN THE app SHALL show `leaving_list_name_taken` and not save.
- AC-17: WHILE there are 10 lists THE app SHALL NOT show `leaving_list_new`, and WHILE a list has 100 things THE app SHALL NOT add another and SHALL show `leaving_list_full` when the user tries.
- AC-18: WHEN the user taps `leaving_list_delete` THE app SHALL ask `leaving_list_delete_title` with `leaving_list_delete_text`, `leaving_delete` and `leaving_cancel`. WHEN the user confirms THE app SHALL delete the list with its things, its reminders and its open check, and keep its earlier checks. WHILE there is only one list the menu SHALL NOT show `leaving_list_delete`.

The collection
- AC-19: THE collection SHALL have the tabs `leaving_tab_check` and `leaving_tab_take`, each with the groups and things of the table under Text of the collection in that order, then `leaving_group_yours` with the user's own things of that tab and `leaving_own_new`. Its subtitle SHALL name the list, as `leaving_coll_sub` or, when opened from only today, `leaving_coll_sub_today`.
- AC-20: WHEN the user taps a thing THE app SHALL add it to the list at once: a check item at the end of the items of its room, or at the end of the list if none has that room; a take item at the end, as only today if the collection was opened from there and otherwise as every time. The same thing can be added more than once.
- AC-21: THE collection SHALL show on each thing how often it is in the list, if it is at all, and on the button `leaving_coll_done` or `leaving_coll_done_added` with the number added since the collection was opened. The button and back SHALL return to the screen the collection was opened from.
- AC-22: WHILE there is something in Yours its group SHALL have a button `leaving_own_manage`, which opens a list of the user's own things. A tap on one opens the item form with it, and saving changes it in Yours only.

The item form
- AC-23: WHEN the user taps `leaving_own_new` THE app SHALL open the item form titled `leaving_item_new` with an empty name, the first picture picked, `leaving_kind_onoff` with `leaving_word_off`, no room, and both switches of AC-31 off.
- AC-24: THE item form of a check item SHALL have a name (`leaving_name_label`), a picture from the pictures of all check items (AC-25), a kind (AC-27), the state it should be in, a room (AC-30) and the two switches of AC-31. For a take item it SHALL have only a name and a picture from the pictures of all take items.
- AC-25: THE form SHALL show twelve pictures and `leaving_picture_more`, which opens all of them. IF the picked one is not among the twelve THEN it SHALL take the place of the last one.
- AC-26: THE app SHALL remove spaces around the name and accept 1 to 40 characters (code points). IF it is empty THEN THE app SHALL disable `leaving_item_save`.
- AC-27: THE app SHALL offer these kinds, and for each the states below as the one it should be in; the first is picked when the kind is chosen: `leaving_kind_onoff` (`leaving_word_off`, `leaving_word_on`), `leaving_kind_open` (`leaving_word_closed`, `leaving_word_open`), `leaving_kind_locked` (`leaving_word_locked`, `leaving_word_unlocked`), `leaving_kind_temperature` (AC-28), `leaving_kind_done` (`leaving_word_done` only) and `leaving_kind_words` (AC-29).
- AC-28: THE temperature SHALL be a whole number from 5 to 30 °C, 18 to begin with, changed by `leaving_temp_less` and `leaving_temp_more`, which are disabled at the ends. THE app SHALL show only this temperature, here and in the check, and SHALL NOT ask for the one the thermostat shows.
- AC-29: WHERE the kind is `leaving_kind_words` THE form SHALL show the fields `leaving_words_ready` (how it should be) and `leaving_words_other`, each 1 to 20 characters (code points) without spaces around them. IF one is empty or both are the same, whatever their capitals, THEN THE app SHALL disable `leaving_item_save`.
- AC-30: WHEN the user taps `leaving_room` THE app SHALL let the user pick `leaving_room_none`, one of the ready-made rooms (Text of the collection), a room another item already has, or type one of 1 to 30 characters (code points) without spaces around them. A typed room that is the same as one offered, whatever its capitals, SHALL count as that one.
- AC-31: THE form SHALL have the switches `leaving_always_photo` with `leaving_always_photo_sub` and `leaving_only_empty` with `leaving_only_empty_sub`.
- AC-32: WHEN the user taps `leaving_item_save` THE app SHALL store the item and return: a new one is added to Yours and to the list, and an edited one changes in this list only. WHERE the item is the user's own, Yours SHALL take over what was changed too, for the next time it is added. A thing changed in Yours, this way or by AC-22, loses the setup remembered for it (AC-13). Saving a thing unchanged SHALL change nothing.
- AC-33: IF the user leaves the form or a dialog of this addon with unsaved changes THEN THE app SHALL ask `leaving_discard_title` with `leaving_discard` and `leaving_keep_editing`.
- AC-34: WHERE the edited item is the user's own THE form SHALL show `leaving_own_delete`. WHEN the user taps it THE app SHALL ask `leaving_own_delete_title` with `leaving_own_delete_text`, `leaving_delete` and `leaving_cancel`, and on confirming delete it from Yours and from every list. Earlier checks keep it.

Take with me
- AC-35: THE take screen SHALL show, for the list picked at the top, the section `leaving_take_always` and the section `leaving_take_today` with `leaving_take_today_sub`, each with its things and `leaving_add`. It opens with the list it was opened from, or with the next list (AC-4) from the hall. Each thing has a minus that works as in AC-12, and a tap on it opens the item form. `leaving_add` opens the collection on `leaving_tab_take`, as only today from that section, and `leaving_done` and back return.
- AC-36: WHEN a check of a list is finished THE app SHALL take the things that are only today off that list. A check that is closed (AC-59) leaves them on it.

Doing a check
- AC-37: THE check screen SHALL show the list's name with the number left (AC-47), the front of a house with five windows (AC-48), `leaving_stay` (AC-50), the check items in walking order with a heading wherever the room changes, then `leaving_take` with `leaving_take_count` and the take items as tiles, and at the bottom the key (AC-53). A tile `leaving_take_today` after the take items SHALL open the collection for something to take only today.
- AC-38: THE app SHALL store a check as open with its first tick, skip, note, proof or change of `leaving_stay`, and store every further change at once. Looking at the list stores nothing.
- AC-39: WHEN the user returns to an open check, also after the app was ended or the phone restarted, THE app SHALL show it as it was.
- AC-40: THE app SHALL keep at most one open check. IF the user opens the check screen of another list while a check is open THEN THE app SHALL ask `leaving_other_title` with `leaving_other_continue`, which goes to the open check, and `leaving_other_start`, which closes the open check as in AC-59 and starts the other. Back or a tap beside the dialog SHALL close it, leave the open check as it is and return to where the check screen was opened from.
- AC-41: THE app SHALL show under an item's name `leaving_should` or `leaving_should_set` while it is neither ticked nor skipped, its state and the time of the tick (`leaving_ticked`, "Off, 13:56") while it is ticked, and `leaving_skipped_line` while it is skipped. The picture of a ready-made thing SHALL show it as it should be once it is ticked.
- AC-42: WHEN the user taps an item or a take item that isn't ticked THE app SHALL tick it with the present time, also if it was skipped. WHEN the user taps a ticked one THE app SHALL take the tick away and keep its note and proof.
- AC-43: WHERE an item has `leaving_always_photo` on and no proof in this check, WHEN the user taps it THE app SHALL open the camera (AC-69) instead of ticking it, and SHALL show a camera in place of its empty circle.
- AC-44: WHEN the user taps `leaving_more` on an item THE app SHALL show a sheet with its picture, name, room and state, `leaving_photo`, `leaving_clip`, `leaving_note`, `leaving_skip` and a button that ticks it, also without a photo: `leaving_now_it` or `leaving_now_they`, and `leaving_now_set_it` for a temperature. WHILE the item is ticked the button SHALL be `leaving_untick`.
- AC-45: WHEN the user taps `leaving_skip` THE app SHALL mark the item as skipped, take its tick away and close the sheet. THE item SHALL then have a yellow background and a yellow circle with an exclamation mark, never a green tick, until it is ticked. WHILE it is skipped the sheet SHALL show `leaving_unskip` instead, which removes the mark.
- AC-46: WHEN the user taps `leaving_note` THE app SHALL show a dialog with a field for up to 200 characters (code points), `leaving_save` and `leaving_cancel`. A note belongs to this check only, is shown under the item, and is removed by saving an empty one.
- AC-47: THE app SHALL show how much is left as `leaving_left` ("5 of 13 left"), where the second number is everything counted and the first is what is neither ticked nor skipped, and add `leaving_left_skipped` if something is skipped. WHILE nothing is left it SHALL show `leaving_all_checked`, or `leaving_rest_checked` if something is skipped.
- AC-48: THE house SHALL always have five windows, whatever the number of things. All five SHALL be lit only WHILE everything counted is ticked. Otherwise the number lit SHALL be the ticked share of everything counted, times five, rounded up, and at most four: none at 0%, one up to 20%, two up to 40%, three up to 60%, four above that. Skipped things don't count as ticked.
- AC-49: WHILE nothing is counted (an empty list, or everything hidden) THE check screen SHALL show no lit window, `leaving_list_empty` in place of the number left, and the key greyed out, so that no check of nothing can be finished.
- AC-50: WHILE `leaving_stay` is on THE app SHALL hide the check items that have `leaving_only_empty` on, unless the item is ticked or skipped or has a note or proof in this check, leave the hidden ones out of every count and show `leaving_stay_on` with their number; WHILE it is off, `leaving_stay_off`. It is off when a check starts.
- AC-51: WHILE a check is open THE app SHALL follow changes of its list: a new thing is not ticked, a removed one is gone, and an item whose state it should be in was changed is no longer ticked.
- AC-52: WHEN a thing is removed from the list of an open check THE app SHALL keep its tick, skip, note and proof as long as `leaving_undo` is offered, bring them back with it, and delete them afterwards.

Leaving
- AC-53: WHEN the user drags the key at the bottom of the check screen to at least 88% of the way to the lock and lets go THE app SHALL leave (AC-56). IF the user lets go earlier THEN THE key SHALL go back and nothing SHALL happen. A tap on the key or the lock does nothing.
- AC-54: THE key SHALL offer screen readers and keyboards the action `leaving_im_leaving`, which does the same as the full drag.
- AC-55: THE app SHALL show above the key `leaving_dock_open` while something is left, `leaving_dock_skipped` while nothing is left and something is skipped, and `leaving_dock_ready` otherwise, and on the way `leaving_slide`.
- AC-56: IF something is left (AC-47) when the user leaves THEN THE app SHALL ask `leaving_ask_title` with the names and rooms of what is left (`leaving_take` in place of a room for a take item), `leaving_ask_back` and `leaving_ask_leave`. It SHALL name all of them up to five, and of more the first four with `leaving_ask_more`. Skipped things are not asked about.
- AC-57: WHEN the user leaves, after `leaving_ask_leave` if AC-56 applies, THE app SHALL finish the check with the present time and a copy of everything counted, so that later changes to the list don't change it: name, picture, room, the state it should be in, the tick with its time or the skip, note and proof. Leaving is also possible with nothing ticked.
- AC-58: WHILE `leaving_set_stamp` is on THE app SHALL give a finished check one of the 24 stamps (Text of the stamps) at random, but none of the five given last to the checks still kept (AC-105), and show it full screen with `leaving_left_at`, the result (`leaving_all_things` or `leaving_some_things`, with the number skipped if there are any), `leaving_stamp_today`, `leaving_stamp_all` or `leaving_stamp_some`, a postmark with the day and time over the stamp, and `leaving_done`, which opens the summary. WHILE it is off the summary SHALL open directly.
- AC-59: WHEN 12 hours have passed since the first change of an open check THE app SHALL close it as not finished, at the latest when the addon is next opened, with a copy as in AC-57 and without a stamp or a time of leaving. It counts as ended 12 hours after its start. IF nothing in it is ticked, skipped, noted or proven THEN THE app SHALL remove it instead.

After leaving
- AC-60: WHEN the user opens the addon from Home or Today within 12 hours after a check was finished THE app SHALL show that check's summary first, until the user taps `leaving_back_home` or starts another check (tapping `leaving_new_check` counts). Back from it leaves the addon. Opened from a notification or quick add it SHALL show what those ask for; back from there SHALL lead to the hall after a notification, and to where the sheet was opened after quick add (spec 000 AC-63).
- AC-61: THE summary, titled `leaving_name` with `leaving_light_out`, SHALL show the stamp, the result (AC-65), `leaving_left_today`, `leaving_left_yesterday` or `leaving_left_day`, then every check item with its room, its proof, its note and the time of its tick, `leaving_skipped` on yellow or `leaving_not_checked`, then `leaving_with_me` with `leaving_take_count` and the take items, pale if they weren't ticked. Below it stand `leaving_new_check`, which opens the check screen of the same list (the next list if that one was deleted), and `leaving_back_home`.
- AC-62: WHEN the user taps `leaving_back_home` THE app SHALL show the hall and not show this summary by itself again.
- AC-63: THE history SHALL show the finished and closed checks as stamps, newest first, under a heading per month ("December 2026"), with `leaving_history_count` under the title. Under each stamp SHALL stand the day and the time of leaving; for a closed check the day it was started; and instead of the time `leaving_count_short` for a closed check and for one where not everything was ticked. A check without a stamp SHALL show an empty stamp. WHILE there is none it SHALL show `leaving_history_empty`.
- AC-64: WHEN the user taps a stamp THE app SHALL show a card with its day, its time and `leaving_history_card`, or the result alone for a check without a stamp, `leaving_open` and `leaving_close_card`.
- AC-65: THE app SHALL show the result of a check as `leaving_not_finished` for a closed one, even if everything was ticked, otherwise as `leaving_everything_checked` or `leaving_count_checked`.
- AC-66: WHEN the user opens an earlier check THE app SHALL show its summary (AC-61) with `leaving_check_delete` in place of `leaving_new_check` and without `leaving_back_home`. For a closed check it SHALL show `leaving_not_finished_today`, `leaving_not_finished_yesterday` or `leaving_not_finished_since` in place of the time of leaving.
- AC-67: WHEN the user taps `leaving_check_delete` THE app SHALL ask `leaving_check_delete_title` with `leaving_delete` and `leaving_cancel`, and on confirming delete the check with its notes and proof and return.
- AC-68: THE app SHALL write days as `leaving_today`, `leaving_yesterday`, "Mon 28 Dec" in the present year and "28 Dec 2025" otherwise, on the postmark of a stamp and in the camera as "29 Dec" without a weekday (the postmark prints it in capitals, as drawn), and times as hours and minutes on a 24-hour clock. Those of a check SHALL be in the time zone it was started in. IF the phone doesn't know that zone THEN THE app SHALL use its own.

Proof
- AC-69: WHEN the user taps `leaving_photo`, `leaving_clip` or an item of AC-43 THE app SHALL show its own camera with the item's name, the present date and time, the modes `leaving_mode_photo` and `leaving_mode_clip`, the shutter, `leaving_camera_note` with the number of days of AC-78, and a close button.
- AC-70: IF the app may not use the camera THEN THE app SHALL ask Android for it when the camera is opened, and only then. IF the user says no THEN THE app SHALL return to the check and show `leaving_camera_denied` with `leaving_open_settings`; everything else SHALL keep working, and the item can be ticked from its sheet (AC-44).
- AC-71: WHERE the phone has no camera THE app SHALL NOT offer photos, clips and `leaving_always_photo`, and SHALL treat an item that has that switch on like any other.
- AC-72: WHEN the user takes a photo THE app SHALL store it with the time it was taken, tick the item and return to the check. An item that is already ticked SHALL keep the time of its tick, here and in AC-73. The picture SHALL be at most 1,920 pixels on its longer side and SHALL NOT hold a position or other details of the phone.
- AC-73: WHEN the user starts a clip THE app SHALL show `leaving_clip_seconds` and stop after 10 seconds or at a second tap, then store it, tick the item and return. A clip SHALL have no sound, and THE app SHALL NOT ask for the microphone.
- AC-74: IF the camera is closed, the app leaves the foreground or the phone is locked while a clip is being taken THEN THE app SHALL throw the clip away and leave the item as it was.
- AC-75: THE app SHALL keep up to 3 photos or clips per item in one check. WHILE there are 3 `leaving_photo` and `leaving_clip` SHALL be disabled with `leaving_proof_full`.
- AC-76: WHEN the user taps the small picture of a proof, in a check or a summary, THE app SHALL show it full screen with its day and time and `leaving_proof_delete`, which asks `leaving_proof_delete_title` with `leaving_delete` and `leaving_cancel` before it deletes it; several of one item can be swiped through. Deleting a proof leaves the tick.
- AC-77: IF the camera can't be started THEN THE app SHALL return to the check and show `leaving_camera_not_started`. IF a photo or clip can't be stored THEN THE app SHALL leave the item as it was, keep no part of the file and show `leaving_camera_failed`.
- AC-78: THE app SHALL delete each proof 7 days after it was taken, or after the number of days in `leaving_set_proof_keep`. It SHALL do so within 24 hours after that time without being opened, through a daily alarm, and IF the phone was off or Android had stopped the app THEN the next time it runs. It SHALL never show a proof whose time is over.
- AC-79: THE app SHALL keep proof only in its own private storage, never in the phone's gallery, never in the export (AC-117), and SHALL offer no way to share it. Like the database, it is in no backup and no transfer to another phone (spec 000 AC-35).
- AC-80: WHEN the addon is opened THE app SHALL delete every photo or clip file that no check knows of.

Reminders
- AC-81: THE reminder screen, titled `leaving_rem_title`, SHALL show a clock with the leaving time, buttons for 5 minutes earlier and later, `leaving_rem_before` with five choices (on time, 5, 10, 15 or 30 minutes before), `leaving_rem_list` with the lists while there are two or more, the button `leaving_rem_save` with the reminder time, and below it the weekly reminders (AC-85). WHEN the user taps the time THE app SHALL open Android's time picker for any minute.
- AC-82: THE leaving time for once SHALL be the next moment the phone's clock shows the picked time, today or tomorrow, and the subtitle SHALL say which (`leaving_rem_once_today`, `leaving_rem_once_tomorrow`). The screen opens with the reminder that is set, or with the present time plus one hour, rounded up to 5 minutes, and 10 minutes before.
- AC-83: WHILE a choice of `leaving_rem_before` would be in the past THE app SHALL disable it. IF the picked one is disabled by a new time THEN THE app SHALL pick the longest one that is still possible.
- AC-84: WHEN the user taps `leaving_rem_save` THE app SHALL store the reminder in place of an earlier one for once, and return to the hall. WHILE one is set the screen SHALL show `leaving_rem_remove`, which removes it.
- AC-85: THE reminder screen SHALL list the weekly reminders under `leaving_rem_weekly`, each with its days and time, its list and how long before, and a switch, then `leaving_rem_weekly_new`. A tap on one or on `leaving_rem_weekly_new` SHALL open a form with days (Monday to Sunday, at least one), time, before and list, with `leaving_save` and, for an existing one, `leaving_rem_delete`, which deletes it at once and shows `leaving_rem_deleted` with `leaving_undo`. A new one starts without a day, with the time and minutes of AC-82 and the next list (AC-4). WHILE no day is picked `leaving_save` SHALL be disabled, and WHILE there are 10 `leaving_rem_weekly_new` SHALL NOT be shown.
- AC-86: THE app SHALL write the days of a weekly reminder as `leaving_days_every`, as a range for three or more days in a row ("Monday to Friday"), and otherwise as their names in the order of the week with commas.
- AC-87: WHEN a reminder time comes THE app SHALL show a notification with only the text `leaving_notif_title` and the buttons `leaving_start`, `leaving_notif_later` and `leaving_notif_not_today`, the same on the locked and the unlocked screen. It SHALL NOT name the list, the leaving time or anything in the home.
- AC-88: IF a check of the reminder's list was finished in the 60 minutes before the notification would be shown THEN THE app SHALL NOT show the notification.
- AC-89: WHEN the user taps the notification or `leaving_start` on it THE app SHALL remove it and open the check screen of that list. Back from there leads to the hall.
- AC-90: WHEN the user taps `leaving_notif_later` THE app SHALL remove the notification and store the time 10 minutes later as the new reminder time of this one leaving, as often as the user asks.
- AC-91: WHEN the user taps `leaving_notif_not_today` THE app SHALL remove the notification and store on the list that it is silent for that day, so that no reminder of it is shown until the day is over.
- AC-92: WHEN the leaving time of a reminder for once has come and no notification of it is still due THE app SHALL remove that reminder.
- AC-93: WHEN a check of its list is finished, its reminder is removed or switched off, or its list is deleted THE app SHALL take a notification that is still shown away.
- AC-94: THE app SHALL keep a leaving time as the time on the clock, so that 08:10 is 08:10 wherever the phone is, and the days of a weekly reminder as the days of the leaving time. The reminder time SHALL be the chosen minutes before that moment, even if that is the day before. A leaving time that a change to summer time skips is the first minute after the gap; one that comes twice is the first of the two.
- AC-95: WHEN the phone was restarted and unlocked once, when its time, date or time zone changed, and when the app starts THE app SHALL set all reminders again. IF a reminder time has passed by then without a notification THEN THE app SHALL show it at once if the leaving time is still to come, and otherwise drop it. A weekly reminder SHALL be shown at most once per date.
- AC-96: WHEN the user saves a reminder or switches one on and the app may not show notifications THE app SHALL ask Android for it. IF the user says no THEN THE app SHALL keep the reminder. WHILE notifications are not allowed THE app SHALL show `leaving_notif_off` with `leaving_open_settings` in the settings, and on the reminder screen if a reminder is on.
- AC-97: WHEN the user saves a reminder for the first time on Android 12 or later and the app may not set exact alarms THE app SHALL show `leaving_exact_title` with `leaving_exact_text`, `leaving_exact_allow`, which opens Android's page for it, and `leaving_exact_late`. It comes over the reminder screen after AC-96, and AC-84 returns to the hall after it. It SHALL NOT be shown again by itself.
- AC-98: WHILE the app may not set exact alarms THE app SHALL still set every reminder with the best timing Android allows, and SHALL set them again as soon as it learns that the permission was given or taken away.
- AC-99: WHILE `leaving_set_nudge` is on, WHEN 10 minutes have passed since the last change of an open check with something left THE app SHALL show one notification with `leaving_nudge_title` and the button `leaving_continue`; that button and a tap on the notification open the check.
- AC-100: THE app SHALL show that notification at most once per check. IF the check screen is in front at that time THEN it SHALL count the 10 minutes from when the user leaves the screen. It doesn't survive a restart of the phone.
- AC-101: WHEN the check is finished or closed or its screen is opened THE app SHALL take the notification away. IF notifications are not allowed THEN nothing SHALL be shown; THE app SHALL NOT ask for them only for this.
- AC-102: WHILE the addon is not added (spec 000 AC-17) THE app SHALL show none of its notifications. WHEN it is added again THE app SHALL set its reminders again, except a reminder for once whose time has passed. Deleting by AC-78 and AC-105 SHALL go on while it is not added.

Settings
- AC-103: THE settings, titled `leaving_settings` with `leaving_name`, SHALL show, each change counting at once: under `leaving_set_reminders` whether reminders come on time (AC-104) and the switch `leaving_set_nudge`; under `leaving_set_proof` the choice `leaving_set_proof_keep` (1, 7 or 30 days, 7 to begin with) and `leaving_proof_delete_all`; under `leaving_history` the choice `leaving_set_history_keep` (30 days, 90 days or `leaving_never`, 90 to begin with); and under `leaving_set_leaving` the switch `leaving_set_stamp`. Both switches are on to begin with.
- AC-104: THE settings SHALL show `leaving_exact_on` or `leaving_exact_off` with `leaving_change`, which opens Android's page for it, and nothing about it on Android 10 and 11.
- AC-105: THE app SHALL delete finished and closed checks with their notes and proof once the number of days in `leaving_set_history_keep` has passed since they ended, as reliably as AC-78 says, and keep them all for `leaving_never`.
- AC-106: IF a shorter choice of AC-78 or AC-105 would delete something now THEN THE app SHALL first ask `leaving_shorter_title` with `leaving_shorter_proof` or `leaving_shorter_checks`, `leaving_delete` and `leaving_cancel`.
- AC-107: WHEN the user taps `leaving_proof_delete_all` THE app SHALL ask `leaving_proof_all_title` with `leaving_delete` and `leaving_cancel`, and on confirming delete every photo and clip. WHILE there is none it SHALL be disabled.

When something can't be read or saved
- AC-108: IF lists, checks, reminders or settings can't be read THEN each screen that needs them SHALL show `leaving_load_failed` and change nothing, and SHALL NOT show a text for having none.
- AC-109: IF storing a change fails THEN THE app SHALL show the stored state again and `leaving_save_failed`; a form or dialog SHALL stay open with what was typed. IF finishing a check fails THEN the check SHALL stay open and the key go back.
- AC-110: IF deleting fails THEN THE app SHALL keep everything as it was and show `leaving_delete_failed`. A file that can't be deleted is tried again each time the addon is opened.
- AC-111: IF a reminder was stored but can't be set with Android THEN THE app SHALL show `leaving_rem_failed` and try again each time it starts.

The addon in the app
- AC-112: THE addon SHALL be registered as `leaving-home` with the name `leaving_name`, the description `leaving_description`, the room `leaving_room_name`, the room colour sage, and the capabilities `leaving_cap_camera` and `leaving_cap_notifications` (spec 000 AC-11, AC-12). Adding it asks for no permission (spec 000 AC-14).
- AC-113: THE addon SHALL offer the quick action `leaving_start`, which does the same as tapping the sign (AC-5).
- AC-114: THE addon SHALL report something done today when a check was finished on today's date in the phone's time zone, with the latest such time, and SHALL NOT create its database to answer (spec 000 AC-53 to AC-55). A closed check doesn't count.
- AC-115: THE app SHALL open a check screen from outside only through its own notifications, and take from them nothing but which kind of notification it was and the id of a list. IF the id isn't the id of a list THEN THE app SHALL show the hall. No new component of the app SHALL be reachable for other apps.
- AC-116: THE app SHALL NOT log names, rooms, notes, pictures, file names, leaving times or what was ticked.

Export, import and delete
- AC-117: THE addon's `export()` SHALL write the lists, their things, the remembered setups (AC-13), Yours, the reminders, the settings and all checks that are not open, each reminder without its day-to-day state (AC-90), with every field marked "yes" under Data classification and a top-level `formatVersion` of 1. It SHALL leave out photos and clips. ADR-0028 allows this.
- AC-118: WHEN the user picks this addon on the Export data screen THE app SHALL show `leaving_export_note` in the passphrase dialog, above `export_passphrase_warning` (spec 000 AC-38).
- AC-119: WHILE there is nothing but the starter lists and things of AC-8, unchanged, THE addon SHALL NOT be exportable (spec 000 AC-26).
- AC-120: THE addon's `deleteAllData()` SHALL cancel every reminder and notification, and remove every row, every photo and clip, the remembered setups, the settings, every record of something deleted, and the database file (spec 000 AC-19 to AC-21).
- AC-121: WHEN one of the exported things is deleted, by the user or by the app, THE app SHALL remove it and record its id with the time of the delete in the same transaction (ADR-0023).
- AC-122: WHERE import (spec 002) is included THE addon SHALL merge a file by spec 002 AC-15 to AC-17, except that a check whose time to be deleted (AC-105) is over on this phone is counted as skipped, and set the imported reminders with Android afterwards. The settings have one id that is the same on every phone; of two different times to keep proof or checks the longer SHALL win, so that an import never deletes what is on the phone.
- AC-123: WHERE import is included, IF the merged data goes beyond a limit of AC-17 or AC-85 THEN THE addon SHALL keep all of it, and nothing can be added until it is below the limit again. IF there are two reminders for once THEN it SHALL keep the one changed last.
- AC-124: WHERE import is included THE addon SHALL reject a file with a missing or unknown field, an id that is not a valid UUID or is there twice, a reference to something that isn't in the file (except the list of an earlier check, and the thing on a list and the own thing that an item of it was a copy of, which may all be deleted), a picture, stamp, kind or room code this version doesn't know, or a value outside the limits of this spec, and SHALL accept every file its own `export()` can produce.
- AC-125: WHERE import is included, IF a list in the file has another id but the same name as one on the phone THEN THE addon SHALL add it with the first free number behind its name ("Summer 2"), shortened to stay within 30 characters.

Accessibility
- AC-126: THE app SHALL give every control in this addon a screen-reader label and a touch target of at least 48 × 48 dp, and SHALL say for each thing whether it is ticked, skipped or neither, and for the house what AC-47 says.
- AC-127: Every screen of the addon SHALL scroll when it is higher than the phone's screen, and SHALL show its texts without cutting them off at 200% text size.
- AC-128: WHILE the phone is set to reduce motion THE windows, the key's turn in the lock and the stamp SHALL change without animation. Dragging still moves the key.

## Data classification

When a home is empty, and what is in it, is useful to a burglar. So all of it is personal data and nothing of it appears on Home, on Today (except that
something was done, and when). A notification only says that it is time, or how many things are left (AC-99). Names, rooms and notes are typed by the
user and can also say something about health, such as a medicine; they are treated like it.

| Field | Class | Stored where | Export | Delete | `deleteAllData()` |
| --- | --- | --- | --- | --- | --- |
| Lists: id, name or the code of a starter list, position, day it is silent (AC-91; not exported), createdAt, updatedAt | personal | `leaving_list` | yes | AC-18 | removed |
| Things on a list: id, list, which ready-made or own thing, check or take, name, picture, kind, words, temperature, state it should be in, room, always a photo, only when nobody is home, only today, position, createdAt, updatedAt | personal | `leaving_item` | yes | AC-12 | removed |
| Remembered setups (AC-13): the same fields without a list | personal | `leaving_item` | yes | replaced by the next one or used up; AC-34 | removed |
| Yours: id and the fields of a thing, createdAt, updatedAt | personal | `leaving_own` | yes | AC-34 | removed |
| Reminders: id, once or weekly, date or days, leaving time, minutes before, list, on or off, last date shown and time put off to (AC-95, AC-90; both not exported), createdAt, updatedAt | personal (when the home is empty) | `leaving_reminder` | yes | AC-84, AC-85, AC-92 | removed |
| Finished and closed checks: id, list's name and id, time zone, started, left or closed, stamp, summary put away (AC-62), createdAt, updatedAt | personal (when the home was empty) | `leaving_check` | yes | AC-67, AC-105 | removed |
| What was in a check: id, which thing of the list and which ready-made or own thing it was, the copy of AC-57, tick with its time and the state it was ticked for (not exported), skip, note (≤ 200 characters), createdAt, updatedAt | personal | `leaving_check_item` | yes | with its check | removed |
| The open check with its items | personal | the same two tables | no, until it ends | AC-59, AC-18 | removed |
| Whether someone stays home in a check, and when it was last changed and nudged | personal | `leaving_check` | no | with its check | removed |
| Photos and clips, and their small pictures | photo | app-private files | no (AC-117) | AC-78, AC-76, AC-107, AC-67 | removed |
| Proof: id, item, kind, file name (a random id), time taken, createdAt, updatedAt | photo | `leaving_proof` | no | with its file | removed |
| Settings: id (AC-122), nudge, days to keep proof and checks, stamps on or off, whether AC-97 was shown, createdAt, updatedAt | normal | `leaving_settings` | yes, except whether AC-97 was shown | kept | removed |
| Id and delete time of something deleted | normal | `deleted_record` | no | added | removed |
| Pending alarms, with an id only | personal | Android, until due | no | AC-84, AC-102 | cancelled |
| That a check was finished today, and when | personal | not stored; asked from the addon (spec 000 AC-53, AC-54) | no | nothing to delete | nothing to delete |

## User-facing text

| Key | Text | Used by |
| --- | --- | --- |
| `leaving_name` | Leaving home | AC-1, AC-112, AC-103, AC-61 |
| `leaving_today` | Today | AC-68 |
| `leaving_yesterday` | Yesterday | AC-68 |
| `leaving_weekday_1` to `leaving_weekday_7` | Monday, Tuesday, Wednesday, Thursday, Friday, Saturday, Sunday | AC-3, AC-86 |
| `leaving_weekday_short_1` to `leaving_weekday_short_7` | Mon, Tue, Wed, Thu, Fri, Sat, Sun | AC-3, AC-68 |
| `leaving_month_1` to `leaving_month_12` | January, February, March, April, May, June, July, August, September, October, November, December | AC-63 |
| `leaving_month_short_1` to `leaving_month_short_12` | Jan, Feb, Mar, Apr, May, Jun, Jul, Aug, Sep, Oct, Nov, Dec | AC-68 |
| `leaving_rack_key` | %1$s, %2$d to check | AC-2 (screen-reader label) |
| `leaving_clock_change` | Change the reminder | AC-3 (screen-reader action) |
| `leaving_description` | Check your home and what to take before you go. | AC-112 |
| `leaving_room_name` | Hall | AC-112 |
| `leaving_cap_camera` | Camera, for photos and short clips without sound | AC-112 |
| `leaving_cap_camera_why` | To take a photo or clip of something you checked. It stays in this app. | AC-112 (rationale of the capability) |
| `leaving_cap_notifications` | Notifications, for reminders | AC-112 |
| `leaving_cap_notifications_why` | To remind you when it's time to leave. | AC-112 (rationale of the capability) |
| `leaving_list_everyday` | Everyday | AC-8 |
| `leaving_list_away` | Away for days | AC-8 |
| `leaving_list_new` | New list | AC-2, AC-15, AC-17 |
| `leaving_set_time` | Set a time | AC-3 |
| `leaving_today_at` | Today %1$s | AC-3 |
| `leaving_tomorrow_at` | Tomorrow %1$s | AC-3 |
| `leaving_day_at` | %1$s %2$s | AC-3 ("Mon 08:10") |
| `leaving_next_today` | Next reminder today at %1$s | AC-3 |
| `leaving_next_tomorrow` | Next reminder tomorrow at %1$s | AC-3 |
| `leaving_next_day` | Next reminder on %1$s at %2$s | AC-3 ("on Monday") |
| `leaving_next_none` | No reminder set | AC-3 |
| `leaving_start` | Start check | AC-4, AC-9, AC-87, AC-89, AC-113 |
| `leaving_continue` | Continue | AC-4, AC-99 |
| `leaving_start_count` | %1$d to check, %2$d to take | AC-4 |
| `leaving_history` | Earlier checks | AC-6, AC-103; title of AC-63 |
| `leaving_open` | Open | AC-7, AC-64 |
| `leaving_no_checks` | No checks yet. Start one at the door. | AC-7 |
| `leaving_list_order` | In the order you walk | AC-9 |
| `leaving_item_line` | %1$s, %2$s | AC-9 ("Kitchen, off"; without a room only "Off") |
| `leaving_item_line_photo` | %1$s, always a photo | AC-9 (when AC-31 asks for one) |
| `leaving_change` | Change | AC-9, AC-104, AC-10 |
| `leaving_add_items` | Add items | AC-5, AC-9, AC-10 |
| `leaving_list_empty` | Nothing to check yet. | AC-9, AC-49 |
| `leaving_list_rename` | Rename list | AC-9, AC-15 |
| `leaving_list_delete` | Delete list | AC-9, AC-18 |
| `leaving_list_menu` | More for this list | AC-9 (screen-reader label) |
| `leaving_move` | Move %1$s | AC-11 (screen-reader label) |
| `leaving_move_up` | Move up | AC-11 |
| `leaving_move_down` | Move down | AC-11 |
| `leaving_remove` | Remove %1$s | AC-12 (screen-reader label) |
| `leaving_removed` | %1$s removed | AC-12 |
| `leaving_undo` | Undo | AC-12, AC-52, AC-85 |
| `leaving_name_label` | Name | AC-15, AC-24 |
| `leaving_save` | Save | AC-15, AC-16, AC-46, AC-85 |
| `leaving_cancel` | Cancel | AC-15, AC-18, AC-34, AC-46, AC-67, AC-76, AC-106, AC-107 |
| `leaving_delete` | Delete | AC-18, AC-34, AC-67, AC-76, AC-106, AC-107 |
| `leaving_list_name_taken` | You already have a list with this name. | AC-16 |
| `leaving_list_full` | A list can hold 100 things. Remove one first. | AC-17 |
| `leaving_list_delete_title` | Delete %1$s? | AC-18 |
| `leaving_list_delete_text` | Its items, reminders and any check you haven't finished are deleted too. Earlier checks stay. This can't be undone. | AC-18 |
| `leaving_collection` | Collection | AC-19 (title) |
| `leaving_coll_sub` | Tap to add to %1$s | AC-19 |
| `leaving_coll_sub_today` | Tap to add to %1$s, only today | AC-19 |
| `leaving_tab_check` | To check | AC-19, AC-10 |
| `leaving_tab_take` | To take | AC-19, AC-35 |
| `leaving_group_yours` | Yours | AC-19 |
| `leaving_own_new` | Make your own | AC-19, AC-23 |
| `leaving_own_manage` | Edit yours | AC-22 |
| `leaving_coll_done` | Done | AC-21 |
| `leaving_coll_done_added` | Done, %1$d added | AC-21 |
| `leaving_coll_in_list` | %1$s, %2$d in the list | AC-21 (screen-reader label) |
| `leaving_item_new` | New item | AC-23 |
| `leaving_item_new_sub` | Goes into Yours and %1$s | AC-23 (subtitle) |
| `leaving_item_edit` | Edit item | AC-14 |
| `leaving_item_edit_sub` | In %1$s | AC-14 (subtitle) |
| `leaving_item_save` | Save item | AC-26, AC-29, AC-32 |
| `leaving_picture` | Picture | AC-24 |
| `leaving_picture_more` | All pictures | AC-25 |
| `leaving_kind` | What can it be? | AC-24 |
| `leaving_should_be` | When I leave it should be | AC-24 |
| `leaving_kind_onoff` | On or off | AC-27, AC-23 |
| `leaving_kind_open` | Open or closed | AC-27 |
| `leaving_kind_locked` | Locked | AC-27 |
| `leaving_kind_temperature` | Temperature | AC-27 |
| `leaving_kind_done` | Done | AC-27 |
| `leaving_kind_words` | Own words | AC-27, AC-29 |
| `leaving_word_off` | off | AC-27, AC-23 (with a capital where it stands first) |
| `leaving_word_on` | on | AC-27 |
| `leaving_word_closed` | closed | AC-27 |
| `leaving_word_open` | open | AC-27 |
| `leaving_word_locked` | locked | AC-27 |
| `leaving_word_unlocked` | unlocked | AC-27 |
| `leaving_word_done` | done | AC-27 |
| `leaving_degrees` | %1$d °C | AC-28 |
| `leaving_picture_degrees` | %1$d° | AC-28 (on the dial in the thermostat's picture) |
| `leaving_temp_less` | One degree lower | AC-28 (screen-reader label) |
| `leaving_temp_more` | One degree higher | AC-28 (screen-reader label) |
| `leaving_words_ready` | How it should be | AC-29 |
| `leaving_words_other` | How it shouldn't be | AC-29 |
| `leaving_room` | Room | AC-30 |
| `leaving_room_none` | No room | AC-30 |
| `leaving_room_other` | Another room | AC-30 (label of the field) |
| `leaving_always_photo` | Always ask for a photo | AC-31, AC-43, AC-71 |
| `leaving_always_photo_sub` | A tap opens the camera first | AC-31 |
| `leaving_only_empty` | Only when nobody is home | AC-31, AC-50 |
| `leaving_only_empty_sub` | Hidden while someone stays home | AC-31 |
| `leaving_discard_title` | Discard your changes? | AC-33 |
| `leaving_discard` | Discard | AC-33 |
| `leaving_keep_editing` | Keep editing | AC-33 |
| `leaving_own_delete` | Delete from Yours | AC-34 |
| `leaving_own_delete_title` | Delete %1$s? | AC-34 |
| `leaving_own_delete_text` | It goes from Yours and from every list. Earlier checks keep it. This can't be undone. | AC-34 |
| `leaving_take` | Take with me | AC-1, AC-9, AC-37, AC-56 |
| `leaving_take_sub` | At the end of every check | AC-35 (subtitle) |
| `leaving_take_always` | Every time | AC-35 |
| `leaving_take_today` | Only today | AC-35, AC-37 |
| `leaving_take_today_sub` | Gone from the list once you have left | AC-35 |
| `leaving_take_today_mark` | only today | AC-37 (below the name on the tile) |
| `leaving_take_today_add` | Take something else, only today | AC-37 (screen-reader label) |
| `leaving_take_count` | %1$d of %2$d | AC-37, AC-61 |
| `leaving_add` | Add | AC-35 |
| `leaving_done` | Done | AC-58, AC-35 |
| `leaving_stay` | Someone stays home | AC-37, AC-50, AC-38 |
| `leaving_stay_off` | Hides what only matters in an empty home | AC-50 |
| `leaving_stay_on` | one: 1 item is hidden; other: %1$d items are hidden | AC-50 (plural; 0 is "0 items are hidden") |
| `leaving_should` | Should be %1$s | AC-41 |
| `leaving_should_set` | Should be set to %1$s | AC-41 (temperature) |
| `leaving_ticked` | %1$s, %2$s | AC-41 |
| `leaving_ticked_set` | Set to %1$s, %2$s | AC-41 (temperature) |
| `leaving_skipped_line` | Skipped, not checked | AC-41 |
| `leaving_more` | More for %1$s | AC-44 (screen-reader label, with the room: "Window, Kitchen") |
| `leaving_sheet_line` | %1$s, should be %2$s | AC-44 (below the name) |
| `leaving_photo` | Take a photo | AC-44, AC-69, AC-75 |
| `leaving_photo_sub` | With the time on it | AC-44 |
| `leaving_clip` | Record a clip | AC-44, AC-69, AC-75 |
| `leaving_clip_sub` | 10 seconds, no sound | AC-44 |
| `leaving_note` | Add a note | AC-44, AC-46 |
| `leaving_note_edit` | Change the note | AC-44, AC-46 (when there is one) |
| `leaving_note_sub` | For this check only | AC-44 |
| `leaving_skip` | Skip this time | AC-44, AC-45 |
| `leaving_skip_sub` | It stays yellow until you check it | AC-44 |
| `leaving_unskip` | Don't skip | AC-45 |
| `leaving_now_it` | It's %1$s now | AC-44 |
| `leaving_now_they` | They're %1$s now | AC-44 (things marked "several" in Text of the collection) |
| `leaving_now_set_it` | It's set to %1$s | AC-44 |
| `leaving_untick` | Not checked after all | AC-44 |
| `leaving_close_sheet` | Close | AC-44, AC-69 (screen-reader label) |
| `leaving_left` | %1$d of %2$d left | AC-4, AC-47 |
| `leaving_left_skipped` | %1$s, %2$d skipped | AC-47 |
| `leaving_all_checked` | Everything is checked | AC-47 |
| `leaving_rest_checked` | %1$d skipped, the rest is checked | AC-47 |
| `leaving_other_title` | Your %1$s check isn't finished | AC-40 |
| `leaving_other_continue` | Continue %1$s | AC-40 |
| `leaving_other_start` | Start %1$s | AC-40 |
| `leaving_im_leaving` | I'm leaving | AC-54 |
| `leaving_slide` | Slide to leave | AC-55 |
| `leaving_dock_open` | You can leave now, the rest stays unchecked | AC-55 |
| `leaving_dock_skipped` | %1$d skipped, the rest is ready | AC-55 |
| `leaving_dock_ready` | Everything is ready | AC-55 |
| `leaving_ask_title` | one: 1 thing isn't checked; other: %1$d things aren't checked | AC-56 (plural) |
| `leaving_ask_more` | And %1$d more | AC-56 |
| `leaving_ask_back` | Go back and check | AC-56 |
| `leaving_ask_leave` | Leave anyway | AC-56, AC-57 |
| `leaving_left_at` | You left at %1$s | AC-58 |
| `leaving_all_things` | one: The 1 thing is checked; other: All %1$d things are checked | AC-58 (plural) |
| `leaving_some_things` | %1$d of %2$d checked | AC-58 |
| `leaving_some_things_skipped` | %1$d of %2$d checked, %3$d skipped | AC-58 |
| `leaving_stamp_today` | Today is the %1$s | AC-58 |
| `leaving_stamp_all` | If you wonder later, think of the %1$s. That was the day everything was checked. | AC-58 |
| `leaving_stamp_some` | If you wonder later, think of the %1$s. The list says what was left. | AC-58 |
| `leaving_light_out` | The light is out | AC-61 (subtitle) |
| `leaving_everything_checked` | Everything is checked | AC-65 |
| `leaving_count_checked` | %1$d of %2$d checked | AC-65 |
| `leaving_left_today` | You left today at %1$s | AC-61 |
| `leaving_left_day` | You left on %1$s at %2$s | AC-61 |
| `leaving_left_yesterday` | You left yesterday at %1$s | AC-61 |
| `leaving_skipped` | skipped | AC-61 |
| `leaving_not_checked` | not checked | AC-61 |
| `leaving_with_me` | With me | AC-61 |
| `leaving_new_check` | New check | AC-61, AC-66 |
| `leaving_back_home` | I'm back | AC-60, AC-61, AC-62, AC-66 |
| `leaving_history_count` | one: 1 check since %2$s; other: %1$d checks since %2$s | AC-63 (plural; the date as "3 November", with the year if it isn't this one) |
| `leaving_count_short` | %1$d of %2$d | AC-63 |
| `leaving_history_empty` | No earlier checks yet. They appear here once you have left. | AC-63 |
| `leaving_history_card` | %1$s stamp, %2$s | AC-64 (the stamp and the result; "Teapot stamp, 11 of 12 checked") |
| `leaving_stamp_label` | %1$s stamp | AC-63, AC-58 (screen-reader label) |
| `leaving_close_card` | Close | AC-64 (screen-reader label) |
| `leaving_not_finished` | Not finished, %1$d of %2$d checked | AC-65 |
| `leaving_not_finished_since` | Started on %1$s at %2$s, never finished | AC-66 |
| `leaving_not_finished_today` | Started today at %1$s, never finished | AC-66 |
| `leaving_not_finished_yesterday` | Started yesterday at %1$s, never finished | AC-66 |
| `leaving_check_delete` | Delete this check | AC-66, AC-67 |
| `leaving_check_delete_title` | Delete this check with its photos? This can't be undone. | AC-67 |
| `leaving_mode_photo` | Photo | AC-69 |
| `leaving_mode_clip` | Clip | AC-69 |
| `leaving_shutter_photo` | Take the photo | AC-69 (screen-reader label) |
| `leaving_shutter_start` | Start recording | AC-69, AC-73 (screen-reader label) |
| `leaving_shutter_stop` | Stop recording | AC-73 (screen-reader label) |
| `leaving_camera_note` | one: Stays in this app and deletes itself after 1 day.; other: Stays in this app and deletes itself after %1$d days. | AC-69 (plural) |
| `leaving_camera_denied` | The app can't use the camera. You can allow it in Android settings. | AC-70 |
| `leaving_open_settings` | Open settings | AC-70, AC-96 |
| `leaving_camera_failed` | Couldn't save the photo or clip. Check there's free space and try again. | AC-77 |
| `leaving_camera_not_started` | Couldn't start the camera. Close other apps that use it and try again. | AC-77 |
| `leaving_clip_seconds` | %1$d of 10 seconds | AC-73 |
| `leaving_proof_full` | 3 is the most for one item. Delete one first. | AC-75 |
| `leaving_proof_photo_of` | Photo of %1$s, %2$s | AC-76 (screen-reader label) |
| `leaving_proof_clip_of` | Clip of %1$s, %2$s | AC-76 (screen-reader label) |
| `leaving_proof_delete` | Delete | AC-76 |
| `leaving_proof_delete_title` | Delete this photo or clip? This can't be undone. | AC-76 |
| `leaving_rem_title` | When do you leave? | AC-81 |
| `leaving_rem_once_today` | One time, today | AC-82 |
| `leaving_rem_once_tomorrow` | One time, tomorrow | AC-82 |
| `leaving_rem_earlier` | 5 minutes earlier | AC-81 (screen-reader label) |
| `leaving_rem_later` | 5 minutes later | AC-81 (screen-reader label) |
| `leaving_rem_before` | Remind me | AC-81, AC-83 |
| `leaving_rem_on_time` | On time | AC-81 |
| `leaving_rem_min_before` | %1$d min before | AC-81 |
| `leaving_rem_list` | To check | AC-81 |
| `leaving_rem_save` | Remind me at %1$s | AC-81, AC-84 |
| `leaving_rem_remove` | Remove this reminder | AC-84 |
| `leaving_rem_weekly` | Every week | AC-85 |
| `leaving_rem_weekly_title` | %1$s, %2$s | AC-85 ("Monday to Friday, 08:10") |
| `leaving_rem_weekly_sub` | %1$s, %2$s | AC-85 ("Everyday, 10 min before") |
| `leaving_rem_weekly_new` | New weekly time | AC-85 |
| `leaving_rem_weekly_edit` | Weekly time | AC-85 (title of the form for an existing one) |
| `leaving_rem_delete` | Delete this time | AC-85 |
| `leaving_rem_deleted` | Weekly time deleted | AC-85 |
| `leaving_days_every` | Every day | AC-86 |
| `leaving_days_range` | %1$s to %2$s | AC-86 |
| `leaving_notif_channel` | Reminders to check your home | AC-87 (name of the channel in Android's settings) |
| `leaving_notif_title` | Time for your check | AC-87 |
| `leaving_notif_later` | In 10 minutes | AC-87, AC-90 |
| `leaving_notif_not_today` | Not today | AC-87, AC-91 |
| `leaving_nudge_title` | one: 1 thing left to check; other: %1$d things left to check | AC-99 (plural) |
| `leaving_notif_off` | Notifications are off, so reminders won't show. | AC-96 |
| `leaving_exact_title` | Reminders can be an hour late or more | AC-97 |
| `leaving_exact_text` | Android delays them unless you allow alarms for iDontKnow. Then the reminder comes at %1$s, not later. | AC-97 |
| `leaving_exact_allow` | Allow in Android settings | AC-97 |
| `leaving_exact_late` | Late is fine | AC-97 |
| `leaving_settings` | Settings | AC-1, AC-103 |
| `leaving_set_reminders` | Reminders | AC-103 |
| `leaving_exact_on` | Reminders come on time | AC-104 |
| `leaving_exact_on_sub` | You allowed it in Android settings | AC-104 |
| `leaving_exact_off` | Reminders can be late | AC-104 |
| `leaving_exact_off_sub` | Allow alarms in Android settings to get them on time | AC-104 |
| `leaving_set_nudge` | Remind me to finish | AC-103, AC-99 |
| `leaving_set_nudge_sub` | Once, if I stop halfway for 10 minutes | AC-103 |
| `leaving_set_proof` | Photos and clips | AC-103 |
| `leaving_set_proof_keep` | Delete them after | AC-103, AC-78 |
| `leaving_set_proof_sub` | They stay in this app and are never in the export file | AC-103 |
| `leaving_days` | one: 1 day; other: %1$d days | AC-103 (plural) |
| `leaving_never` | Never | AC-103, AC-105 |
| `leaving_proof_delete_all` | Delete all photos and clips | AC-103, AC-107 |
| `leaving_proof_all_title` | Delete all photos and clips? This can't be undone. | AC-107 |
| `leaving_set_history_keep` | Delete them after | AC-103, AC-105 |
| `leaving_set_history_sub` | With their stamps | AC-103 |
| `leaving_set_leaving` | When I leave | AC-103 |
| `leaving_set_stamp` | Stamp of the day | AC-103, AC-58 |
| `leaving_set_stamp_sub` | A picture to remember the day by | AC-103 |
| `leaving_shorter_title` | Delete older ones now? | AC-106 |
| `leaving_shorter_proof` | Photos and clips older than that are deleted right away. This can't be undone. | AC-106 |
| `leaving_shorter_checks` | Checks older than that are deleted right away, with their photos. This can't be undone. | AC-106 |
| `leaving_load_failed` | Couldn't load this. Close the app and try again. | AC-108 |
| `leaving_save_failed` | Couldn't save the change. Check there's free space and try again. | AC-109 |
| `leaving_delete_failed` | Couldn't delete it. Try again. | AC-110 |
| `leaving_rem_failed` | The reminder is saved, but Android didn't accept it. Open the app again before you leave. | AC-111 |
| `leaving_export_note` | Photos and clips are not in the file. | AC-118 |

`nav_back` and `export_passphrase_warning` are the shell's (spec 000). A picture in the item form is read out as the name of its thing (Text of the collection; `fish` is "Fish tank", `leaving_thing_fish`).

### Text of the collection

The key of a name is `leaving_thing_` and the code. "Alone" means `leaving_only_empty` is on. "Several" means the texts say "They're". The last column says
which starter list has it at first (AC-8).

| Group | Code | Name | Should be | Room | Alone | In a starter list |
| --- | --- | --- | --- | --- | --- | --- |
| Kitchen | `oven` | Oven | off | Kitchen | no | Everyday |
| | `hob` | Hob | off | Kitchen | no | Everyday |
| | `gas` | Gas valve | closed | Kitchen | no | |
| | `coffee` | Coffee machine | off | Kitchen | no | |
| | `kettle` | Kettle | off | Kitchen | no | |
| | `toaster` | Toaster | off | Kitchen | no | |
| | `dishwasher` | Dishwasher | off | Kitchen | no | |
| | `fridge` | Fridge door | closed | Kitchen | no | Away for days |
| Doors and windows | `window` | Window | closed | none | yes | Everyday, Away for days |
| | `balcony` | Balcony door | closed | Living room | yes | |
| | `front` | Front door | locked | Hall | yes | |
| | `back` | Back door | locked | none | yes | |
| | `garage` | Garage | closed | Outside | yes | |
| | `gate` | Gate | closed | Outside | yes | |
| | `blinds` | Blinds, several | closed | none | yes | |
| Heating and power | `thermostat` | Thermostat | 18 °C (16 °C in Away for days) | Living room | yes | Away for days |
| | `ac` | Air con | off | Living room | yes | |
| | `heater` | Heater | off | none | no | |
| | `fan` | Fan | off | none | yes | |
| | `lights` | Lights, several | off | none | yes | Everyday |
| | `iron` | Iron | off | none | no | |
| | `straightener` | Hair straightener | off | Bathroom | no | |
| | `tv` | TV | off | Living room | yes | |
| | `strip` | Power strip | off | none | yes | |
| | `candles` | Candles, several | off | Living room | no | |
| Water | `tap` | Taps, several | closed | none | no | |
| | `washer` | Washing machine | off | Bathroom | no | |
| | `main` | Water main | closed | none | yes | Away for days |
| Pets and plants | `pet` | Pet fed | done | none | yes | |
| | `bowl` | Water bowl | own words: full (not: empty) | none | yes | |
| | `plants` | Plants watered | done | none | no | Away for days |
| Security | `alarm` | Alarm system | on | Hall | yes | |
| Take with me | `keys` | Keys | | | | both |
| | `wallet` | Wallet | | | | both |
| | `phone` | Phone | | | | both |
| | `charger` | Charger | | | | Away for days |
| | `medicine` | Medicine | | | | |
| | `umbrella` | Umbrella | | | | |
| | `id` | ID | | | | Away for days |
| | `headphones` | Headphones | | | | |
| | `glasses` | Glasses | | | | |
| | `bottle` | Water bottle | | | | |
| | `laptop` | Laptop | | | | |
| | `lunch` | Lunch box | | | | |
| | `card` | Transit card | | | | |
| | `backpack` | Backpack | | | | |

One more picture without a ready-made thing can be picked in the item form: `fish`, a fish tank. The keys of the groups are `leaving_group_kitchen`, `leaving_group_doors`,
`leaving_group_power`, `leaving_group_water`, `leaving_group_pets`, `leaving_group_security` and `leaving_group_take`; those of the full bowl `leaving_word_full`
and `leaving_word_empty`. The ready-made rooms are `leaving_room_kitchen` Kitchen, `leaving_room_living` Living room, `leaving_room_bedroom` Bedroom,
`leaving_room_bathroom` Bathroom, `leaving_room_hall` Hall and `leaving_room_outside` Outside. A ready-made name or room is stored as its code until the user
changes it.

### Text of the stamps

Two keys each: `leaving_stamp_name_` and the code with a capital (AC-64), and `leaving_stamp_word_` and the code in small letters (AC-58).

heron, teapot, lighthouse, snail, cactus, moon, sailboat, mushroom, pear, whale, balloon, fox, owl, penguin, octopus, bee, hedgehog, lemon, tent, rocket,
snowman, bicycle, umbrella, cat.

## Permissions and platform services

| Android | For | Asked |
| --- | --- | --- |
| `CAMERA` | AC-69 | the first time the camera is opened |
| `POST_NOTIFICATIONS` (Android 13 and later) | AC-87, AC-99 | when a reminder is saved (AC-96) |
| `SCHEDULE_EXACT_ALARM` (Android 12 and later) | reminders at the exact minute | explained once, then on Android's own page (AC-97) |
| `RECEIVE_BOOT_COMPLETED` | AC-95 | never, Android gives it |

- `SCHEDULE_EXACT_ALARM` is [not given to new installs](https://developer.android.com/training/scheduling/alarms) and the user can take it away; Android then stops the
  app and cancels its exact alarms, so reminders are only set again when the app next runs (AC-98). `USE_EXACT_ALARM`, which needs no asking, is
  [only for alarm and calendar apps](https://support.google.com/googleplay/android-developer/answer/16558241) on Google Play.
- Without it Android delivers an alarm within an hour, or later while the phone saves battery (same page).
- The camera is declared as not required, so the app can be installed on a phone without one. No microphone, no location, no access to the gallery, no full-screen alarm.
- The receivers for alarms, the restart, time changes and notification buttons are not exported.
- A phone that was restarted and not yet unlocked shows no reminder, because the app's data is locked until then.

## Out of scope

- A reminder when the user walks out, or anything else that needs the location in the background (ADR-0011).
- Sharing a list or a check, and sending proof to someone.
- Later, not in this version: a back home list, a home screen widget, an alarm that rings.
- Sound, voice notes, a flashlight, zoom, and picking a photo from the gallery.
- Noting that something was still on (dropped by Cata), streaks, and a count of how often the user looked.
- Degrees Fahrenheit, half degrees, and what the thermostat really shows.
- Doing a check one thing at a time (version B of the mockups).
- More than one reminder for once, and a history of reminders.
- iOS, until release 1 is fully developed (DEC-0014).

## Open questions

Both answered by Cata on 29 December 2026.

1. May principle 2 of the constitution get one more sentence? **Yes:** "Photos and clips that delete themselves may be left out of the export if the app says so."
   ADR-0028 records it.
2. When is this built? **After the bowel tracker (spec 001), as part of release 1**, in three steps that each work alone: lists and checks, then reminders, then
   photos and clips.

## Decisions

1. **Features** (Cata, 29 Dec 2026, on the [proposal](https://claude.ai/artifact/61T48qdVjdKShT6F6s1kuN), private to Cata): clips without sound of up to 10 seconds, proof deleted after
   7 days and not in the export, an ordinary notification at the exact time, several lists, turning the key, a stamp of the day, someone stays home, one reminder to finish.
2. **After seeing the mockups** (Cata, 29 Dec 2026): no "it was still on" button; only the temperature to set, never the present one; 24 stamps; things to take
   with me; always five windows that light up with the share that is done; leaving by sliding the key; a yellow warning for what is skipped. The [mockups](../../design/hall/README.md) show all of it.
3. **Decided by Claude; Cata can override them:**
   - A skipped item keeps the fifth window dark (AC-48), because it wasn't checked.
   - Both starter lists have a few things in them from the start (AC-8), so the first check is possible right away.
   - One open check at a time (AC-40), closed after 12 hours (AC-59).
   - The sign starts the list of today's next reminder, or the first list (AC-4). Every other list starts from its own screen.
   - An item that already has a tick, note or photo stays visible when someone stays home is switched on (AC-50).
   - A check that is still open isn't in the export; it is once it has ended (AC-117).
   - Taking a tick away keeps the photo (AC-42), so a slip of the finger loses nothing.
   - A leaving time follows the clock, not the time zone (AC-94).
   - Notifications have the same neutral text on the locked and the unlocked screen (AC-87).
   - The one reminder to finish a check says how many things are left, never which (AC-99).
   - A shorter time to keep things asks before it deletes (AC-106).
   - The limits: 10 lists, 100 things on a list, 10 weekly reminders, 3 proofs per item, 200 characters per note.

## Notes for the plan

- Records needed first: an ADR for reminders and `core/notifications`; one for proof and `core/media` (files, sizes, how a clip is recorded and played without a new
  library where Android's own player is enough, and which CameraX parts ADR-0014 covers).
- The addon contract (ADR-0020) lacks four things: being told that the addon was added or removed (AC-102), being called when the app starts, the phone
  restarts or an alarm goes off (AC-95, AC-78), opening one of its screens from a notification (AC-115), and a note for the export dialog (AC-118).
- The pull requests that build this also change: spec 000 AC-17 and AC-38, spec 002 (this addon's import and the "photo addon" remark on the size limit), ADR-0020,
  the store declarations of DEC-0010, and `ios-later.md`. This addon changes `core/*`, while a goal in `docs/product/vision.md` says a second addon needs no change there.
- `leaving_item_line` and the other joined texts have to survive translation (spec 003), so words like "off" are whole texts of their own. Spec 003 also lets
  the user choose how dates and times are written, which then replaces AC-68.
- Try on a real phone early: whether an exact alarm and the daily deletion still come after a night of battery saving, and whether the key can be dragged where Android's back
  gesture starts at the edge of the screen.

## Reviewer notes

spec-reviewer findings (29 Dec 2026) applied, about 40: references to deleted lists in the export, where "Not today" and "In 10 minutes" are stored, limits and settings after an
import, what each button opens, what happens to items with a photo when someone stays home, when proof and open checks end without the app being opened, a check of nothing, closed
checks in the history, reminders after travelling or a restart, the order of the two permission questions, a phone without a camera, own things that are on no list, and texts for
dates and screen readers.
Not applied: splitting AC-103 and AC-61, which describe one screen each; and a nudge without a number, because the number says
nothing about the home (Decisions 3).
Its questions for Cata are answered under Decisions 3 and in AC-50, AC-122 and AC-92.
