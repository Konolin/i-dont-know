package com.konolin.idontknow.addons.leavinghome.domain

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

private val ENDED_AT = Instant.parse("2026-09-30T12:56:00Z")

/** How long an earlier check is kept (004 T9). */
class SettingsTest {
    @Test
    fun `AC-105 a check is to be deleted once exactly 30 or 90 days have passed and not a millisecond before`() {
        listOf(30, 90).forEach { days ->
            assertFalse(isKeptLongEnough(ENDED_AT, days, ENDED_AT + days.days - 1.milliseconds), "$days days")
            assertTrue(isKeptLongEnough(ENDED_AT, days, ENDED_AT + days.days), "$days days")
            assertTrue(isKeptLongEnough(ENDED_AT, days, ENDED_AT + days.days + 1.milliseconds), "$days days")
        }
    }

    @Test
    fun `AC-105 with Never a check is not deleted however old it is`() {
        assertFalse(isKeptLongEnough(ENDED_AT, null, ENDED_AT + 36_500.days))
    }

    @Test
    fun `AC-105 a check from a clock that was ahead is not old`() {
        assertFalse(isKeptLongEnough(ENDED_AT, 30, ENDED_AT - 365.days))
    }
}
