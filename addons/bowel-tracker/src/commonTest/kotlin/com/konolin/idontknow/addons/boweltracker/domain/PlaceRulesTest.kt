package com.konolin.idontknow.addons.boweltracker.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

private const val EMOJI = "🚽"

class PlaceRulesTest {
    private val builtIn = listOf("Home", "Work", "Friend's home")

    @Test
    fun `AC-95 the spaces around a name are cut and a blank one is no name`() {
        assertEquals("Test gym", PlaceName.of("  Test gym \n")?.value)
        assertNull(PlaceName.of(""))
        assertNull(PlaceName.of("   "))
    }

    @Test
    fun `AC-95 a name holds up to 30 code points after the spaces are cut`() {
        assertEquals("a".repeat(30), PlaceName.of(" " + "a".repeat(30) + " ")?.value)
        assertEquals(EMOJI.repeat(30), PlaceName.of(EMOJI.repeat(30))?.value)
        assertNull(PlaceName.of("a".repeat(31)))
        assertNull(PlaceName.of(EMOJI.repeat(31)))
    }

    @Test
    fun `AC-95 a new name is free`() {
        assertNull(checkName(name("Test pool"), listOf(place("Test gym")), builtIn))
        assertNull(checkName(name("Home gym"), emptyList(), builtIn))
    }

    @Test
    fun `AC-95 a name of a built-in or own place is taken whatever its capitals`() {
        val own = listOf(place("Test gym"))

        listOf("test GYM", "HOME", "work", "Friend's Home").forEach {
            assertEquals(BowelTrackerError.NameTaken, checkName(name(it), own, builtIn), it)
        }
    }

    @Test
    fun `AC-95 a place can keep its own name in other capitals but not take another's`() {
        val gym = place("Test gym")
        val pool = place("Test pool")

        assertNull(checkName(name("TEST GYM"), listOf(gym, pool), builtIn, renamed = gym.id))
        assertEquals(
            BowelTrackerError.NameTaken,
            checkName(name("test pool"), listOf(gym, pool), builtIn, renamed = gym.id),
        )
    }

    @Test
    fun `AC-95 the 30th place is added and the 31st is not`() {
        val places = (1..30).map { place("Test place $it") }

        assertNull(checkName(name("Test new"), places.take(29), builtIn))
        assertEquals(BowelTrackerError.TooManyPlaces, checkName(name("Test new"), places, builtIn))
        assertEquals(
            BowelTrackerError.TooManyPlaces,
            checkName(name("Test new"), places + place("Test imported"), builtIn),
        )
    }

    @Test
    fun `AC-95 with 30 places one can still be renamed`() {
        val places = (1..30).map { place("Test place $it") }

        assertNull(checkName(name("Test new"), places, builtIn, renamed = places.first().id))
    }

    private fun name(text: String) = checkNotNull(PlaceName.of(text))

    private fun place(text: String) = Place.Own(Uuid.random(), name(text))
}
