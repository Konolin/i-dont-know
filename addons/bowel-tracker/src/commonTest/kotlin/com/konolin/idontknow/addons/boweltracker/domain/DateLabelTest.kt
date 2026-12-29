package com.konolin.idontknow.addons.boweltracker.domain

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class DateLabelTest {
    @Test
    fun `AC-47 today and yesterday have a name also across the end of a year`() {
        val newYear = LocalDate(2027, 1, 1)
        assertEquals(DateLabel.Today, DateLabel.of(newYear, newYear))
        assertEquals(DateLabel.Yesterday, DateLabel.of(LocalDate(2026, 12, 31), newYear))
        assertEquals(DateLabel.OtherYear(LocalDate(2026, 12, 30)), DateLabel.of(LocalDate(2026, 12, 30), newYear))
    }

    @Test
    fun `AC-47 a date without a name shows its year only if that is another one`() {
        val today = LocalDate(2026, 12, 9)
        assertEquals(DateLabel.ThisYear(LocalDate(2026, 12, 7)), DateLabel.of(LocalDate(2026, 12, 7), today))
        assertEquals(DateLabel.OtherYear(LocalDate(2025, 12, 9)), DateLabel.of(LocalDate(2025, 12, 9), today))
        // Logged in a time zone that is a day ahead.
        assertEquals(DateLabel.ThisYear(LocalDate(2026, 12, 10)), DateLabel.of(LocalDate(2026, 12, 10), today))
    }
}
