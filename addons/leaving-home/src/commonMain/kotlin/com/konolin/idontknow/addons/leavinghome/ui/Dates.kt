package com.konolin.idontknow.addons.leavinghome.ui

import androidx.compose.runtime.Composable
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_1
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_10
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_11
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_12
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_2
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_3
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_4
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_5
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_6
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_7
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_8
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_9
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_short_1
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_short_10
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_short_11
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_short_12
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_short_2
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_short_3
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_short_4
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_short_5
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_short_6
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_short_7
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_short_8
import com.konolin.idontknow.addons.leavinghome.resources.leaving_month_short_9
import com.konolin.idontknow.addons.leavinghome.resources.leaving_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_weekday_short_1
import com.konolin.idontknow.addons.leavinghome.resources.leaving_weekday_short_2
import com.konolin.idontknow.addons.leavinghome.resources.leaving_weekday_short_3
import com.konolin.idontknow.addons.leavinghome.resources.leaving_weekday_short_4
import com.konolin.idontknow.addons.leavinghome.resources.leaving_weekday_short_5
import com.konolin.idontknow.addons.leavinghome.resources.leaving_weekday_short_6
import com.konolin.idontknow.addons.leavinghome.resources.leaving_weekday_short_7
import com.konolin.idontknow.addons.leavinghome.resources.leaving_yesterday
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.IllegalTimeZoneException
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

// Days and times as AC-68 writes them.

/** The day and time that [instant] was in the time zone of a check, or in the phone's if that one is unknown. */
internal fun localTime(
    instant: Instant,
    timeZoneId: String?,
): LocalDateTime = instant.toLocalDateTime(timeZoneId?.let(::zoneOf) ?: TimeZone.currentSystemDefault())

/** Hours and minutes on a 24-hour clock. */
internal fun clockTime(
    instant: Instant,
    timeZoneId: String?,
): String {
    val time = localTime(instant, timeZoneId).time
    return "${time.hour.twoDigits()}:${time.minute.twoDigits()}"
}

/** "29 Dec", as a postmark has it. */
@Composable
internal fun shortDate(date: LocalDate): String = "${date.day} ${stringResource(monthNames[date.month.number - 1])}"

/** "Mon 28 Dec" in the year of [today], and "28 Dec 2025" otherwise. */
@Composable
internal fun longDate(
    date: LocalDate,
    today: LocalDate,
): String =
    if (date.year == today.year) {
        "${stringResource(weekdayNames[date.dayOfWeek.isoDayNumber - 1])} ${shortDate(date)}"
    } else {
        "${shortDate(date)} ${date.year}"
    }

private val weekdayNames =
    listOf(
        Res.string.leaving_weekday_short_1,
        Res.string.leaving_weekday_short_2,
        Res.string.leaving_weekday_short_3,
        Res.string.leaving_weekday_short_4,
        Res.string.leaving_weekday_short_5,
        Res.string.leaving_weekday_short_6,
        Res.string.leaving_weekday_short_7,
    )

private val monthNames =
    listOf(
        Res.string.leaving_month_short_1,
        Res.string.leaving_month_short_2,
        Res.string.leaving_month_short_3,
        Res.string.leaving_month_short_4,
        Res.string.leaving_month_short_5,
        Res.string.leaving_month_short_6,
        Res.string.leaving_month_short_7,
        Res.string.leaving_month_short_8,
        Res.string.leaving_month_short_9,
        Res.string.leaving_month_short_10,
        Res.string.leaving_month_short_11,
        Res.string.leaving_month_short_12,
    )

private fun zoneOf(id: String): TimeZone =
    try {
        TimeZone.of(id)
    } catch (expected: IllegalTimeZoneException) {
        TimeZone.currentSystemDefault()
    }

private fun Int.twoDigits() = toString().padStart(2, '0')

/** "Today", "Yesterday", or the day as [longDate] writes it (AC-68). */
@Composable
internal fun dayName(
    date: LocalDate,
    today: LocalDate,
): String =
    when (date) {
        today -> stringResource(Res.string.leaving_today)
        today.minus(1, DateTimeUnit.DAY) -> stringResource(Res.string.leaving_yesterday)
        else -> longDate(date, today)
    }

/** "December 2026", as a month of the earlier checks is headed (AC-63). */
@Composable
internal fun monthName(date: LocalDate): String =
    "${stringResource(fullMonthNames[date.month.number - 1])} ${date.year}"

/** "3 November", with the year if it isn't that of [today] (AC-63). */
@Composable
internal fun sinceDate(
    date: LocalDate,
    today: LocalDate,
): String {
    val day = "${date.day} ${stringResource(fullMonthNames[date.month.number - 1])}"
    return if (date.year == today.year) day else "$day ${date.year}"
}

private val fullMonthNames =
    listOf(
        Res.string.leaving_month_1,
        Res.string.leaving_month_2,
        Res.string.leaving_month_3,
        Res.string.leaving_month_4,
        Res.string.leaving_month_5,
        Res.string.leaving_month_6,
        Res.string.leaving_month_7,
        Res.string.leaving_month_8,
        Res.string.leaving_month_9,
        Res.string.leaving_month_10,
        Res.string.leaving_month_11,
        Res.string.leaving_month_12,
    )
