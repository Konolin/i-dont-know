package com.konolin.idontknow

import com.konolin.idontknow.domain.PartOfDay
import com.konolin.idontknow.domain.PartOfWeek
import com.konolin.idontknow.domain.partOfWeek
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

/** What the line under the title of Home says. */
class PartOfWeekTest {
    @Test
    fun `AC-66 each part of the day starts at its hour`() {
        // 29 December 2026 is a Tuesday.
        mapOf(
            "05:00" to PartOfDay.MORNING,
            "11:59" to PartOfDay.MORNING,
            "12:00" to PartOfDay.AFTERNOON,
            "16:59" to PartOfDay.AFTERNOON,
            "17:00" to PartOfDay.EVENING,
            "21:59" to PartOfDay.EVENING,
            "22:00" to PartOfDay.NIGHT,
            "23:59" to PartOfDay.NIGHT,
        ).forEach { (time, part) ->
            assertEquals(
                PartOfWeek(DayOfWeek.TUESDAY, part),
                LocalDateTime.parse("2026-12-29T$time").partOfWeek(),
                time,
            )
        }
    }

    @Test
    fun `AC-66 after midnight it is still the night of the day before`() =
        listOf("00:00", "04:59").forEach { time ->
            assertEquals(
                PartOfWeek(DayOfWeek.MONDAY, PartOfDay.NIGHT),
                LocalDateTime.parse("2026-12-29T$time").partOfWeek(),
                time,
            )
        }
}
