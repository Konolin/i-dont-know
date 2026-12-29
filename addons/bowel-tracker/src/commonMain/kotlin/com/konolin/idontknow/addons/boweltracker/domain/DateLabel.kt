package com.konolin.idontknow.addons.boweltracker.domain

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

/** How a date is called today (AC-47). */
sealed interface DateLabel {
    data object Today : DateLabel

    data object Yesterday : DateLabel

    /** Another date of this year, shown with its weekday. */
    data class ThisYear(
        val date: LocalDate,
    ) : DateLabel

    /** Shown with its year. */
    data class OtherYear(
        val date: LocalDate,
    ) : DateLabel

    companion object {
        fun of(
            date: LocalDate,
            today: LocalDate,
        ): DateLabel =
            when {
                date == today -> Today
                date == today.minus(1, DateTimeUnit.DAY) -> Yesterday
                date.year == today.year -> ThisYear(date)
                else -> OtherYear(date)
            }
    }
}
