package com.konolin.idontknow.addons.boweltracker.domain

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * These codes are in users' databases and export files. A failure here means old data can no longer be read: don't
 * change the expected list to match, except to add a code.
 */
class StoredCodesTest {
    @Test
    fun `AC-42 the codes of the kinds are fixed in the order of AC-62`() {
        assertEquals(
            listOf("EASY", "HARD", "LONG", "QUICK", "SPICY", "EMERGENCY", "FALSE_ALARM", "ROUND_TWO"),
            EntryKind.entries.map { it.name },
        )
    }

    @Test
    fun `AC-42 the codes of the built-in places are fixed`() {
        assertEquals(listOf("HOME", "WORK", "FRIENDS_HOME"), PlaceTag.entries.map { it.name })
    }

    @Test
    fun `AC-42 the codes of the ducks are fixed in the order of the spec's table`() {
        assertEquals(
            listOf(
                "CLASSIC",
                "REGULAR",
                "VIP",
                "VETERAN",
                "GOLDEN",
                "FINAL_BOSS",
                "KING",
                "ZEN",
                "ZOMBIE",
                "CLOWN",
                "MUMMY",
                "WIZARD",
                "SPEEDRUNNER",
                "KNIGHT",
                "SEQUEL",
                "GHOST",
                "DRAGON",
                "FIREFIGHTER",
                "BURGLAR",
                "MANAGER",
                "PHILOSOPHER",
                "NIGHT_OWL",
                "TOURIST",
                "ROCKET",
            ),
            Duck.entries.map { it.name },
        )
    }

    @Test
    fun `AC-42 the codes of the currencies and pay periods are fixed`() {
        assertEquals(
            (
                "EUR USD GBP RON AUD BRL CAD CHF CNY CZK DKK HUF INR ISK JPY KRW MDL MXN NOK NZD PLN RSD SEK SGD " +
                    "TRY UAH ZAR"
            ).split(" "),
            Currency.entries.map { it.name },
        )
        assertEquals(listOf("HOUR", "MONTH"), PayPeriod.entries.map { it.name })
    }

    @Test
    fun `AC-42 the stool types are stored as 1 to 7`() {
        assertEquals(
            listOf(
                StoolType.GRAVEL to 1,
                StoolType.TRAIL_MIX to 2,
                StoolType.BAGUETTE to 3,
                StoolType.SOFT_SERVE to 4,
                StoolType.NUGGETS to 5,
                StoolType.PORRIDGE to 6,
                StoolType.SOUP to 7,
            ),
            StoolType.entries.map { it to it.number },
        )
    }
}
