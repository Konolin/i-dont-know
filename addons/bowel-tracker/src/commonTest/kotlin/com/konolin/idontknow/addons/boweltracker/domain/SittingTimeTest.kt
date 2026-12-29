package com.konolin.idontknow.addons.boweltracker.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SittingTimeTest {
    private fun guess(vararg kinds: EntryKind) = guessMinutes(kinds.toList()).value

    @Test
    fun `AC-86 the guess of one kind is its own time and 8 without any`() {
        assertEquals(8, guess())
        assertEquals(
            listOf(7, 15, 20, 3, 8, 5, 4, 6),
            EntryKind.entries.map { guess(it) },
        )
    }

    @Test
    fun `AC-86 the guess of several kinds is their average with halves going up`() {
        assertEquals(11, guess(EntryKind.EASY, EntryKind.HARD))
        // 13.5 and 5.5.
        assertEquals(14, guess(EntryKind.EASY, EntryKind.LONG))
        assertEquals(6, guess(EntryKind.QUICK, EntryKind.SPICY))
        // 10 and a third.
        assertEquals(10, guess(EntryKind.EASY, EntryKind.LONG, EntryKind.FALSE_ALARM))
        // 8.5 from all eight: 68 / 8.
        assertEquals(9, guessMinutes(EntryKind.entries).value)
    }

    @Test
    fun `AC-83 a change goes by one from 8 without minutes and stays between none and 180`() {
        assertEquals(8, changedMinutes(null, 1)?.value)
        assertEquals(8, changedMinutes(null, -1)?.value)
        assertEquals(9, changedMinutes(Minutes.of(8), 1)?.value)
        assertEquals(1, changedMinutes(Minutes.of(2), -1)?.value)
        assertNull(changedMinutes(Minutes.of(1), -1))
        assertEquals(180, changedMinutes(Minutes.of(180), 1)?.value)
    }

    @Test
    fun `AC-85 one duck waits for every 3 minutes rounded between one and 11`() {
        assertEquals(0, queueLength(null))
        val expected = mapOf(1 to 1, 2 to 1, 4 to 1, 5 to 2, 7 to 2, 8 to 3, 19 to 6, 31 to 10, 32 to 11, 180 to 11)
        assertEquals(expected, expected.keys.associateWith { queueLength(Minutes.of(it)) })
    }
}
