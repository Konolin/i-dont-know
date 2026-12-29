package com.konolin.idontknow.addons.boweltracker.domain

import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals

class TimeOfDayTest {
    @Test
    fun `AC-3 each time of day starts and ends at its boundary`() {
        val expected =
            mapOf(
                LocalTime(0, 0) to TimeOfDay.NIGHT,
                LocalTime(4, 59, 59) to TimeOfDay.NIGHT,
                LocalTime(5, 0) to TimeOfDay.MORNING,
                LocalTime(11, 59, 59) to TimeOfDay.MORNING,
                LocalTime(12, 0) to TimeOfDay.NOON,
                LocalTime(16, 59, 59) to TimeOfDay.NOON,
                LocalTime(17, 0) to TimeOfDay.EVENING,
                LocalTime(21, 59, 59) to TimeOfDay.EVENING,
                LocalTime(22, 0) to TimeOfDay.NIGHT,
                LocalTime(23, 59, 59) to TimeOfDay.NIGHT,
            )

        assertEquals(expected, expected.mapValues { (time, _) -> TimeOfDay.of(time) })
    }
}
