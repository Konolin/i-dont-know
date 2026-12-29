package com.konolin.idontknow.domain

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.minus

/** A part of a day as people name it, with the same hours as in the bowel tracker (spec 001 AC-3). */
enum class PartOfDay { MORNING, AFTERNOON, EVENING, NIGHT }

private const val MORNING_FROM = 5
private const val AFTERNOON_FROM = 12
private const val EVENING_FROM = 17
private const val NIGHT_FROM = 22

/** Such as Monday evening. */
data class PartOfWeek(
    val day: DayOfWeek,
    val part: PartOfDay,
)

/** The night belongs to the day it started on: at two o'clock on Tuesday it is still Monday night (AC-66). */
fun LocalDateTime.partOfWeek(): PartOfWeek {
    val part =
        when (hour) {
            in MORNING_FROM..<AFTERNOON_FROM -> PartOfDay.MORNING
            in AFTERNOON_FROM..<EVENING_FROM -> PartOfDay.AFTERNOON
            in EVENING_FROM..<NIGHT_FROM -> PartOfDay.EVENING
            else -> PartOfDay.NIGHT
        }
    val day = if (hour < MORNING_FROM) date.minus(DatePeriod(days = 1)) else date
    return PartOfWeek(day.dayOfWeek, part)
}
