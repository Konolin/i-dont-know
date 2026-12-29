package com.konolin.idontknow.addons.boweltracker.ui.drawing

import com.konolin.idontknow.addons.boweltracker.domain.DuckLine
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Minutes
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_classic_hello
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_all
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_ask
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_easy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_easy_emergency
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_easy_false_alarm
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_easy_hard
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_easy_long
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_easy_quick
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_easy_round_two
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_easy_spicy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_emergency
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_emergency_false_alarm
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_emergency_round_two
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_false_alarm
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_false_alarm_round_two
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_hard
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_hard_emergency
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_hard_false_alarm
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_hard_long
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_hard_quick
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_hard_round_two
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_hard_spicy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_long
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_long_emergency
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_long_false_alarm
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_long_quick
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_long_round_two
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_long_spicy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_many
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_quick
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_quick_emergency
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_quick_false_alarm
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_quick_round_two
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_quick_spicy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_round_two
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_spicy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_spicy_emergency
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_spicy_false_alarm
import com.konolin.idontknow.addons.boweltracker.resources.bowel_line_spicy_round_two
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_0
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_1
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_10
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_2
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_3
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_4
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_5
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_6
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_7
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_8
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_9
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_line_10
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_line_15
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_line_2
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_line_25
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_line_5
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_line_more
import org.jetbrains.compose.resources.StringResource

/** The text of this line in the spec's table. */
internal val DuckLine.text: StringResource
    get() =
        when (this) {
            DuckLine.Hello -> Res.string.bowel_duck_classic_hello
            DuckLine.Ask -> Res.string.bowel_line_ask
            is DuckLine.ForRating -> rating.line
            is DuckLine.ForMinutes -> minutes.line
            DuckLine.NoKind -> Res.string.bowel_line_none
            is DuckLine.OneKind -> kind.line
            is DuckLine.TwoKinds -> pairLines.getValue(first to second)
            DuckLine.ManyKinds -> Res.string.bowel_line_many
            DuckLine.AllKinds -> Res.string.bowel_line_all
        }

/** Up to how many minutes each line is said, and the line (AC-87). */
private val minuteLines =
    listOf(
        2 to Res.string.bowel_sat_line_2,
        5 to Res.string.bowel_sat_line_5,
        10 to Res.string.bowel_sat_line_10,
        15 to Res.string.bowel_sat_line_15,
        25 to Res.string.bowel_sat_line_25,
    )

private val Minutes.line: StringResource
    get() = minuteLines.firstOrNull { (upTo, _) -> value <= upTo }?.second ?: Res.string.bowel_sat_line_more

/** In the order of the half points, from 0. */
private val ratingLines =
    listOf(
        Res.string.bowel_rating_0,
        Res.string.bowel_rating_1,
        Res.string.bowel_rating_2,
        Res.string.bowel_rating_3,
        Res.string.bowel_rating_4,
        Res.string.bowel_rating_5,
        Res.string.bowel_rating_6,
        Res.string.bowel_rating_7,
        Res.string.bowel_rating_8,
        Res.string.bowel_rating_9,
        Res.string.bowel_rating_10,
    )

private val Rating.line: StringResource
    get() = ratingLines[halfPoints]

private val EntryKind.line: StringResource
    get() =
        when (this) {
            EntryKind.EASY -> Res.string.bowel_line_easy
            EntryKind.HARD -> Res.string.bowel_line_hard
            EntryKind.LONG -> Res.string.bowel_line_long
            EntryKind.QUICK -> Res.string.bowel_line_quick
            EntryKind.SPICY -> Res.string.bowel_line_spicy
            EntryKind.EMERGENCY -> Res.string.bowel_line_emergency
            EntryKind.FALSE_ALARM -> Res.string.bowel_line_false_alarm
            EntryKind.ROUND_TWO -> Res.string.bowel_line_round_two
        }

/** Every pair of kinds, in the order of the kinds. */
private val pairLines =
    mapOf(
        (EntryKind.EASY to EntryKind.HARD) to Res.string.bowel_line_easy_hard,
        (EntryKind.EASY to EntryKind.LONG) to Res.string.bowel_line_easy_long,
        (EntryKind.EASY to EntryKind.QUICK) to Res.string.bowel_line_easy_quick,
        (EntryKind.EASY to EntryKind.SPICY) to Res.string.bowel_line_easy_spicy,
        (EntryKind.EASY to EntryKind.EMERGENCY) to Res.string.bowel_line_easy_emergency,
        (EntryKind.EASY to EntryKind.FALSE_ALARM) to Res.string.bowel_line_easy_false_alarm,
        (EntryKind.EASY to EntryKind.ROUND_TWO) to Res.string.bowel_line_easy_round_two,
        (EntryKind.HARD to EntryKind.LONG) to Res.string.bowel_line_hard_long,
        (EntryKind.HARD to EntryKind.QUICK) to Res.string.bowel_line_hard_quick,
        (EntryKind.HARD to EntryKind.SPICY) to Res.string.bowel_line_hard_spicy,
        (EntryKind.HARD to EntryKind.EMERGENCY) to Res.string.bowel_line_hard_emergency,
        (EntryKind.HARD to EntryKind.FALSE_ALARM) to Res.string.bowel_line_hard_false_alarm,
        (EntryKind.HARD to EntryKind.ROUND_TWO) to Res.string.bowel_line_hard_round_two,
        (EntryKind.LONG to EntryKind.QUICK) to Res.string.bowel_line_long_quick,
        (EntryKind.LONG to EntryKind.SPICY) to Res.string.bowel_line_long_spicy,
        (EntryKind.LONG to EntryKind.EMERGENCY) to Res.string.bowel_line_long_emergency,
        (EntryKind.LONG to EntryKind.FALSE_ALARM) to Res.string.bowel_line_long_false_alarm,
        (EntryKind.LONG to EntryKind.ROUND_TWO) to Res.string.bowel_line_long_round_two,
        (EntryKind.QUICK to EntryKind.SPICY) to Res.string.bowel_line_quick_spicy,
        (EntryKind.QUICK to EntryKind.EMERGENCY) to Res.string.bowel_line_quick_emergency,
        (EntryKind.QUICK to EntryKind.FALSE_ALARM) to Res.string.bowel_line_quick_false_alarm,
        (EntryKind.QUICK to EntryKind.ROUND_TWO) to Res.string.bowel_line_quick_round_two,
        (EntryKind.SPICY to EntryKind.EMERGENCY) to Res.string.bowel_line_spicy_emergency,
        (EntryKind.SPICY to EntryKind.FALSE_ALARM) to Res.string.bowel_line_spicy_false_alarm,
        (EntryKind.SPICY to EntryKind.ROUND_TWO) to Res.string.bowel_line_spicy_round_two,
        (EntryKind.EMERGENCY to EntryKind.FALSE_ALARM) to Res.string.bowel_line_emergency_false_alarm,
        (EntryKind.EMERGENCY to EntryKind.ROUND_TWO) to Res.string.bowel_line_emergency_round_two,
        (EntryKind.FALSE_ALARM to EntryKind.ROUND_TWO) to Res.string.bowel_line_false_alarm_round_two,
    )
