package com.konolin.idontknow.addons.boweltracker.domain.stats

import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private val today = LocalDate(2026, 12, 7)

class CalendarMonthTest {
    @Test
    fun `AC-103 without entries the current month is shown and nothing can be turned`() {
        val calendar = CalendarMonth.of(emptyList(), today)

        assertEquals(YearMonth(2026, 12), calendar.month)
        assertEquals(31, calendar.days.size)
        assertEquals(0 to 0, calendar.entries to calendar.daysWithEntries)
        assertFalse(calendar.hasBefore)
        assertFalse(calendar.hasAfter)
        assertEquals(today, calendar.picked.date)
    }

    @Test
    fun `AC-103 each day has the number of its entries and later days are marked as later`() {
        val dates = listOf(day(12, 1), day(12, 1), day(12, 7), day(11, 30))

        val calendar = CalendarMonth.of(dates, today)

        assertEquals(3 to 2, calendar.entries to calendar.daysWithEntries)
        assertEquals(2, calendar.days[0].entries)
        assertFalse(calendar.days[6].afterToday)
        assertTrue(calendar.days[7].afterToday)
        assertTrue(calendar.hasBefore)
        assertFalse(calendar.hasAfter)
    }

    @Test
    fun `AC-103 the first month with an entry is the earliest that can be shown`() {
        val dates = listOf(day(10, 20), day(12, 1))

        assertTrue(CalendarMonth.of(dates, today, YearMonth(2026, 11)).hasBefore)
        val first = CalendarMonth.of(dates, today, YearMonth(2026, 10))
        assertFalse(first.hasBefore)
        assertTrue(first.hasAfter)
    }

    @Test
    fun `AC-103 an entry in a later month than the current one can be turned to`() {
        // Logged east of here and looked at after travelling west.
        val dates = listOf(day(12, 1), LocalDate(2027, 1, 1))

        assertTrue(CalendarMonth.of(dates, today).hasAfter)
        assertFalse(CalendarMonth.of(dates, today, YearMonth(2027, 1)).hasAfter)
    }

    @Test
    fun `AC-104 another month starts with its last day with an entry or else its first day`() {
        val dates = listOf(day(10, 3), day(10, 20), day(12, 1))

        assertEquals(day(10, 20), CalendarMonth.of(dates, today, YearMonth(2026, 10)).picked.date)
        assertEquals(day(11, 1), CalendarMonth.of(dates, today, YearMonth(2026, 11)).picked.date)
    }

    @Test
    fun `AC-104 a tapped day is marked unless it is a later one without an entry`() {
        val dates = listOf(day(12, 20))

        assertEquals(day(12, 3), CalendarMonth.of(dates, today, picked = day(12, 3)).picked.date)
        assertEquals(day(12, 20), CalendarMonth.of(dates, today, picked = day(12, 20)).picked.date)
        assertEquals(today, CalendarMonth.of(dates, today, picked = day(12, 21)).picked.date)
    }

    private fun day(
        month: Int,
        day: Int,
    ) = LocalDate(2026, month, day)
}
