package com.konolin.idontknow.addons.boweltracker.ui

import androidx.compose.runtime.Composable
import com.konolin.idontknow.addons.boweltracker.domain.DateLabel
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_date_today
import com.konolin.idontknow.addons.boweltracker.resources.bowel_date_yesterday
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_1
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_10
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_11
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_12
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_2
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_3
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_4
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_5
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_6
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_7
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_8
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_9
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_short_1
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_short_10
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_short_11
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_short_12
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_short_2
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_short_3
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_short_4
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_short_5
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_short_6
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_short_7
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_short_8
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_short_9
import com.konolin.idontknow.addons.boweltracker.resources.bowel_weekday_short_1
import com.konolin.idontknow.addons.boweltracker.resources.bowel_weekday_short_2
import com.konolin.idontknow.addons.boweltracker.resources.bowel_weekday_short_3
import com.konolin.idontknow.addons.boweltracker.resources.bowel_weekday_short_4
import com.konolin.idontknow.addons.boweltracker.resources.bowel_weekday_short_5
import com.konolin.idontknow.addons.boweltracker.resources.bowel_weekday_short_6
import com.konolin.idontknow.addons.boweltracker.resources.bowel_weekday_short_7
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.Month
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** "Today", "Yesterday", "Mon 7 Dec" or "7 Dec 2025" (AC-47). */
@Composable
internal fun DateLabel.text(): String =
    when (this) {
        DateLabel.Today -> stringResource(Res.string.bowel_date_today)
        DateLabel.Yesterday -> stringResource(Res.string.bowel_date_yesterday)
        is DateLabel.ThisYear -> "${stringResource(date.dayOfWeek.shortName)} ${date.dayAndMonth()}"
        is DateLabel.OtherYear -> "${date.dayAndMonth()} ${date.year}"
    }

/** "7 Dec". */
@Composable
internal fun LocalDate.dayAndMonth(): String = "$day ${stringResource(month.shortName)}"

/** Hours and minutes on a 24-hour clock: "08:05". */
internal fun LocalTime.asHoursAndMinutes(): String = "${hour.twoDigits()}:${minute.twoDigits()}"

private fun Int.twoDigits() = toString().padStart(2, '0')

internal val DayOfWeek.shortName: StringResource
    get() = weekdays[ordinal]

/** From Monday. */
private val weekdays =
    listOf(
        Res.string.bowel_weekday_short_1,
        Res.string.bowel_weekday_short_2,
        Res.string.bowel_weekday_short_3,
        Res.string.bowel_weekday_short_4,
        Res.string.bowel_weekday_short_5,
        Res.string.bowel_weekday_short_6,
        Res.string.bowel_weekday_short_7,
    )

internal val Month.shortName: StringResource
    get() = months[ordinal]

private val months =
    listOf(
        Res.string.bowel_month_short_1,
        Res.string.bowel_month_short_2,
        Res.string.bowel_month_short_3,
        Res.string.bowel_month_short_4,
        Res.string.bowel_month_short_5,
        Res.string.bowel_month_short_6,
        Res.string.bowel_month_short_7,
        Res.string.bowel_month_short_8,
        Res.string.bowel_month_short_9,
        Res.string.bowel_month_short_10,
        Res.string.bowel_month_short_11,
        Res.string.bowel_month_short_12,
    )

/** From January. */
internal val monthNames =
    listOf(
        Res.string.bowel_month_1,
        Res.string.bowel_month_2,
        Res.string.bowel_month_3,
        Res.string.bowel_month_4,
        Res.string.bowel_month_5,
        Res.string.bowel_month_6,
        Res.string.bowel_month_7,
        Res.string.bowel_month_8,
        Res.string.bowel_month_9,
        Res.string.bowel_month_10,
        Res.string.bowel_month_11,
        Res.string.bowel_month_12,
    )
