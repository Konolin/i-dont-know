package com.konolin.idontknow.addons.boweltracker.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

private const val EMOJI = "💩"

class EntryValuesTest {
    @Test
    fun `a rating is 0 to 10 half points`() {
        assertEquals(0, Rating.ofHalfPoints(0)?.halfPoints)
        assertEquals(10, Rating.ofHalfPoints(10)?.halfPoints)
        assertNull(Rating.ofHalfPoints(-1))
        assertNull(Rating.ofHalfPoints(11))
    }

    @Test
    fun `minutes are 1 to 180`() {
        assertEquals(1, Minutes.of(1)?.value)
        assertEquals(180, Minutes.of(180)?.value)
        assertNull(Minutes.of(0))
        assertNull(Minutes.of(181))
    }

    @Test
    fun `hours in a day are 1 to 16 and 8 to begin with`() {
        assertEquals(1, HoursPerDay.of(1)?.value)
        assertEquals(16, HoursPerDay.of(16)?.value)
        assertEquals(8, HoursPerDay.DEFAULT.value)
        assertNull(HoursPerDay.of(0))
        assertNull(HoursPerDay.of(17))
    }

    @Test
    fun `AC-97 an amount is more than 0 and at most 999999999 and 99 hundredths`() {
        assertEquals(1, PayAmount.ofHundredths(1)?.hundredths)
        assertEquals(99_999_999_999, PayAmount.ofHundredths(99_999_999_999)?.hundredths)
        assertNull(PayAmount.ofHundredths(0))
        assertNull(PayAmount.ofHundredths(-1))
        assertNull(PayAmount.ofHundredths(100_000_000_000))
    }

    @Test
    fun `a stool type is 1 to 7`() {
        assertEquals(StoolType.GRAVEL, StoolType.ofNumber(1))
        assertEquals(StoolType.SOUP, StoolType.ofNumber(7))
        assertNull(StoolType.ofNumber(0))
        assertNull(StoolType.ofNumber(8))
    }

    @Test
    fun `an emoji counts as one code point`() {
        assertEquals(0, "".codePointCount())
        assertEquals(3, "abc".codePointCount())
        assertEquals(1, EMOJI.codePointCount())
        assertEquals(4, "a$EMOJI${EMOJI}b".codePointCount())
    }

    @Test
    fun `half an emoji counts as one code point`() {
        assertEquals(1, "\uD83D".codePointCount())
        assertEquals(1, "\uDCA9".codePointCount())
        assertEquals(2, "\uDCA9\uD83D".codePointCount())
    }

    @Test
    fun `a description holds up to 500 code points and may be empty`() {
        assertEquals("", EntryDescription.EMPTY.value)
        assertEquals(EntryDescription.EMPTY, EntryDescription.of(""))
        assertNotNull(EntryDescription.of("a".repeat(500)))
        assertEquals(EMOJI.repeat(500), EntryDescription.of(EMOJI.repeat(500))?.value)
        assertNull(EntryDescription.of("a".repeat(501)))
        assertNull(EntryDescription.of(EMOJI.repeat(501)))
    }

    @Test
    fun `a location is a place on earth with a valid accuracy`() {
        assertNotNull(EntryLocation.of(90.0, 180.0, 0.0))
        assertNotNull(EntryLocation.of(-90.0, -180.0, 5_000.0))
        val invalid =
            listOf(
                Triple(90.1, 0.0, 5.0),
                Triple(-90.1, 0.0, 5.0),
                Triple(0.0, 180.1, 5.0),
                Triple(0.0, -180.1, 5.0),
                Triple(0.0, 0.0, -1.0),
                Triple(Double.NaN, 0.0, 5.0),
                Triple(0.0, Double.NaN, 5.0),
                Triple(0.0, 0.0, Double.NaN),
                Triple(0.0, 0.0, Double.POSITIVE_INFINITY),
            )
        invalid.forEach { (latitude, longitude, accuracy) ->
            assertNull(EntryLocation.of(latitude, longitude, accuracy), "$latitude, $longitude, $accuracy")
        }
    }

    @Test
    fun `AC-16 and AC-17 a rating changes by half points between its ends and starts from a full roll`() {
        assertEquals(Rating.ofHalfPoints(7), Rating.ofHalfPoints(6).changedBy(1))
        assertEquals(Rating.ofHalfPoints(0), Rating.ofHalfPoints(1).changedBy(-2))
        assertEquals(Rating.FULL, Rating.FULL.changedBy(1))
        assertEquals(Rating.FULL, null.changedBy(1))
        assertEquals(Rating.ofHalfPoints(9), null.changedBy(-1))
    }
}
