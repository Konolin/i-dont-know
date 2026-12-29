package com.konolin.idontknow.addons.leavinghome.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class ThingGroupTest {
    @Test
    fun `AC-19 the groups of the collection hold the things of the table in its order`() {
        val table =
            listOf(
                "KITCHEN: oven hob gas coffee kettle toaster dishwasher fridge",
                "DOORS: window balcony front back garage gate blinds",
                "POWER: thermostat ac heater fan lights iron straightener tv strip candles",
                "WATER: tap washer main",
                "PETS: pet bowl plants",
                "SECURITY: alarm",
                "TAKE: keys wallet phone charger medicine umbrella id headphones glasses bottle laptop lunch " +
                    "card backpack",
            )

        assertEquals(
            table,
            ThingGroup.entries.map { group -> "${group.name}: ${group.things.joinToString(" ") { it.code }}" },
        )
    }
}
