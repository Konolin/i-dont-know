package com.konolin.idontknow.addons.boweltracker.ui

import androidx.compose.runtime.Composable
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.domain.TimeOfDay
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_easy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_emergency
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_false_alarm
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_hard
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_long
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_quick
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_round_two
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_spicy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tag_friends_home
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tag_home
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tag_work
import com.konolin.idontknow.addons.boweltracker.resources.bowel_time_evening
import com.konolin.idontknow.addons.boweltracker.resources.bowel_time_morning
import com.konolin.idontknow.addons.boweltracker.resources.bowel_time_night
import com.konolin.idontknow.addons.boweltracker.resources.bowel_time_noon
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** The number as the app writes it: "3" or "3.5", with a dot on every phone (AC-18). */
internal fun Rating.asNumber(): String = if (halfPoints % 2 == 0) "${halfPoints / 2}" else "${halfPoints / 2}.5"

internal val EntryKind.label: StringResource
    get() =
        when (this) {
            EntryKind.EASY -> Res.string.bowel_kind_easy
            EntryKind.HARD -> Res.string.bowel_kind_hard
            EntryKind.LONG -> Res.string.bowel_kind_long
            EntryKind.QUICK -> Res.string.bowel_kind_quick
            EntryKind.SPICY -> Res.string.bowel_kind_spicy
            EntryKind.EMERGENCY -> Res.string.bowel_kind_emergency
            EntryKind.FALSE_ALARM -> Res.string.bowel_kind_false_alarm
            EntryKind.ROUND_TWO -> Res.string.bowel_kind_round_two
        }

/** "Easy, Long", or empty without any. */
@Composable
internal fun List<EntryKind>.text(): String = map { stringResource(it.label) }.joinToString()

internal val PlaceTag.label: StringResource
    get() =
        when (this) {
            PlaceTag.HOME -> Res.string.bowel_tag_home
            PlaceTag.WORK -> Res.string.bowel_tag_work
            PlaceTag.FRIENDS_HOME -> Res.string.bowel_tag_friends_home
        }

@Composable
internal fun Place.text(): String =
    when (this) {
        is Place.BuiltIn -> stringResource(tag.label)
        is Place.Own -> name.value
    }

internal val TimeOfDay.label: StringResource
    get() =
        when (this) {
            TimeOfDay.MORNING -> Res.string.bowel_time_morning
            TimeOfDay.NOON -> Res.string.bowel_time_noon
            TimeOfDay.EVENING -> Res.string.bowel_time_evening
            TimeOfDay.NIGHT -> Res.string.bowel_time_night
        }
