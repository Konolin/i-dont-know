package com.konolin.idontknow.addons.leavinghome.domain

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val LEFT_AT = Instant.parse("2026-12-29T12:56:00Z")

/** Enough draws that each stamp which can come does come. */
private const val DRAWS = 2_000

class StampTest {
    private fun drawn(lastGiven: List<Stamp>): Set<Stamp> {
        val random = Random(1)
        return List(DRAWS) { stampOfTheDay(lastGiven, random) }.toSet()
    }

    @Test
    fun `AC-58 with none given yet any of the 24 stamps can come`() {
        assertEquals(24, drawn(emptyList()).size)
    }

    @Test
    fun `AC-58 the stamps given last do not come again while there are five of them or fewer`() {
        val given = listOf(Stamp.HERON, Stamp.TEAPOT, Stamp.LIGHTHOUSE, Stamp.SNAIL, Stamp.CACTUS)

        assertEquals(Stamp.entries.toSet() - Stamp.HERON, drawn(given.take(1)))
        assertEquals(Stamp.entries.toSet() - given.toSet(), drawn(given))
    }

    @Test
    fun `AC-58 the sixth stamp back can come again`() {
        // The latest first.
        val given = listOf(Stamp.HERON, Stamp.TEAPOT, Stamp.LIGHTHOUSE, Stamp.SNAIL, Stamp.CACTUS, Stamp.MOON)

        val next = drawn(given)

        assertTrue(Stamp.MOON in next)
        assertEquals(19, next.size)
    }

    private fun left(isPutAway: Boolean) = LastLeft(Uuid.random(), LEFT_AT, isPutAway)

    @Test
    fun `AC-60 the summary shows by itself until 12 hours have passed`() {
        val summary = left(isPutAway = false)

        assertTrue(summary.showsSummaryAt(LEFT_AT))
        assertTrue(summary.showsSummaryAt(LEFT_AT + 12.hours - 1.milliseconds))
        assertFalse(summary.showsSummaryAt(LEFT_AT + 12.hours))
    }

    @Test
    fun `AC-62 a summary that was put away does not show by itself`() {
        assertFalse(left(isPutAway = true).showsSummaryAt(LEFT_AT))
    }
}
