package com.konolin.idontknow.addons.leavinghome.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class ThingsTest {
    @Test
    fun `AC-8 every ready-made thing has the state and room and temperature of the table`() {
        // Code, kind, state it should be in, room, "alone" for only when nobody is home, temperature.
        val table =
            listOf(
                "oven ON_OFF OFF KITCHEN",
                "hob ON_OFF OFF KITCHEN",
                "gas OPEN CLOSED KITCHEN",
                "coffee ON_OFF OFF KITCHEN",
                "kettle ON_OFF OFF KITCHEN",
                "toaster ON_OFF OFF KITCHEN",
                "dishwasher ON_OFF OFF KITCHEN",
                "fridge OPEN CLOSED KITCHEN",
                "window OPEN CLOSED - alone",
                "balcony OPEN CLOSED LIVING alone",
                "front LOCKED LOCKED HALL alone",
                "back LOCKED LOCKED - alone",
                "garage OPEN CLOSED OUTSIDE alone",
                "gate OPEN CLOSED OUTSIDE alone",
                "blinds OPEN CLOSED - alone",
                "thermostat TEMPERATURE TEMPERATURE LIVING alone 18",
                "ac ON_OFF OFF LIVING alone",
                "heater ON_OFF OFF -",
                "fan ON_OFF OFF - alone",
                "lights ON_OFF OFF - alone",
                "iron ON_OFF OFF -",
                "straightener ON_OFF OFF BATHROOM",
                "tv ON_OFF OFF LIVING alone",
                "strip ON_OFF OFF - alone",
                "candles ON_OFF OFF LIVING",
                "tap OPEN CLOSED -",
                "washer ON_OFF OFF BATHROOM",
                "main OPEN CLOSED - alone",
                "pet DONE DONE - alone",
                "bowl WORDS WORDS - alone",
                "plants DONE DONE -",
                "alarm ON_OFF ON HALL alone",
                "keys take",
                "wallet take",
                "phone take",
                "charger take",
                "medicine take",
                "umbrella take",
                "id take",
                "headphones take",
                "glasses take",
                "bottle take",
                "laptop take",
                "lunch take",
                "card take",
                "backpack take",
            )

        assertEquals(table, ReadyThing.entries.map(::line))
    }

    @Test
    fun `AC-8 the names that are stored in the database and the export don't change`() {
        assertEquals(listOf("EVERYDAY", "AWAY"), StarterList.entries.map { it.name })
        assertEquals(
            setOf("KITCHEN", "LIVING", "BEDROOM", "BATHROOM", "HALL", "OUTSIDE"),
            Room.entries.map { it.name }.toSet(),
        )
        assertEquals(
            setOf("ON_OFF", "OPEN", "LOCKED", "TEMPERATURE", "DONE", "WORDS"),
            Kind.entries.map { it.name }.toSet(),
        )
        assertEquals(
            setOf("OFF", "ON", "CLOSED", "OPEN", "LOCKED", "UNLOCKED", "TEMPERATURE", "DONE", "WORDS"),
            ItemState.entries.map { it.name }.toSet(),
        )
    }

    @Test
    fun `AC-58 the codes that stamps are stored by don't change`() {
        assertEquals(
            (
                "heron teapot lighthouse snail cactus moon sailboat mushroom pear whale balloon fox owl penguin " +
                    "octopus bee hedgehog lemon tent rocket snowman bicycle umbrella cat"
            ).split(" ").toSet(),
            Stamp.entries.map { it.code }.toSet(),
        )
        assertEquals("fish", FISH_PICTURE)
    }

    @Test
    fun `AC-27 each kind offers its states with the one picked first in front`() {
        assertEquals(
            listOf(
                "ON_OFF: OFF ON",
                "OPEN: CLOSED OPEN",
                "LOCKED: LOCKED UNLOCKED",
                "TEMPERATURE: TEMPERATURE",
                "DONE: DONE",
                "WORDS: WORDS",
            ),
            Kind.entries.map { kind -> "${kind.name}: ${kind.states.joinToString(" ") { it.name }}" },
        )
    }

    private fun line(thing: ReadyThing): String {
        val check = thing.check ?: return "${thing.code} take"
        return listOfNotNull(
            thing.code,
            check.kind.name,
            check.state.name,
            check.room?.name ?: "-",
            "alone".takeIf { check.onlyWhenEmpty },
            check.temperature?.toString(),
        ).joinToString(" ")
    }
}
