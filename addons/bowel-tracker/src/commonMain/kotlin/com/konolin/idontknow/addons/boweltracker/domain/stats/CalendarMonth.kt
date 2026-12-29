package com.konolin.idontknow.addons.boweltracker.domain.stats

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

/** One day of the calendar, with the number of entries with that local date. */
data class CalendarDay(
    val date: LocalDate,
    val entries: Int,
    val afterToday: Boolean,
) {
    /** A later day has nothing to tell, unless an entry is already on it (AC-104). */
    val canBePicked: Boolean get() = !afterToday || entries > 0
}

/** The month the calendar shows (AC-103, AC-104). */
data class CalendarMonth(
    val month: YearMonth,
    val days: List<CalendarDay>,
    val hasBefore: Boolean,
    val hasAfter: Boolean,
    /** The marked day. */
    val picked: CalendarDay,
) {
    val entries: Int get() = days.sumOf { it.entries }

    val daysWithEntries: Int get() = days.count { it.entries > 0 }

    companion object {
        /**
         * The month that is [shown], or the current one while that is null. [dates] has the local date of every entry.
         * [picked] is the day the user tapped, if it is in this month.
         */
        fun of(
            dates: List<LocalDate>,
            today: LocalDate,
            shown: YearMonth? = null,
            picked: LocalDate? = null,
        ): CalendarMonth {
            val current = today.yearMonth
            val month = shown ?: current
            val first = dates.minOrNull()?.yearMonth
            // An entry can have a later date than today after travelling west.
            val last = dates.maxOrNull()?.yearMonth?.let { maxOf(it, current) }
            val perDay = dates.groupingBy { it }.eachCount()
            val days =
                (1..month.numberOfDays).map { day ->
                    val date = LocalDate(month.year, month.month, day)
                    CalendarDay(date, entries = perDay[date] ?: 0, afterToday = date > today)
                }
            val marked =
                days.find { it.date == picked && it.canBePicked }
                    ?: days.find { it.date == today }
                    ?: days.lastOrNull { it.entries > 0 }
                    ?: days.first()
            return CalendarMonth(
                month = month,
                days = days,
                hasBefore = first != null && month > first,
                hasAfter = last != null && month < last,
                picked = marked,
            )
        }
    }
}

/** The month [months] later, or earlier if negative. */
fun YearMonth.movedBy(months: Int): YearMonth = plus(months, DateTimeUnit.MONTH)
