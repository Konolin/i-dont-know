package com.konolin.idontknow.addons.boweltracker.domain

import kotlinx.datetime.LocalTime

private const val MORNING_HOUR = 5
private const val NOON_HOUR = 12
private const val EVENING_HOUR = 17
private const val NIGHT_HOUR = 22

/** The part of the day an entry belongs to, in the order the stats count them (AC-3). */
enum class TimeOfDay {
    MORNING,
    NOON,
    EVENING,

    /** Until 04:59 of the next date. */
    NIGHT,
    ;

    companion object {
        fun of(time: LocalTime): TimeOfDay =
            when (time.hour) {
                in MORNING_HOUR..<NOON_HOUR -> MORNING
                in NOON_HOUR..<EVENING_HOUR -> NOON
                in EVENING_HOUR..<NIGHT_HOUR -> EVENING
                else -> NIGHT
            }
    }
}
