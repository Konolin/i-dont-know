package com.konolin.idontknow.addons.leavinghome.domain

/** The two lists the addon starts with (AC-8). The name of one is stored as its code until the user changes it. */
enum class StarterList(
    val things: List<StarterThing>,
) {
    EVERYDAY(
        listOf(
            StarterThing(ReadyThing.OVEN),
            StarterThing(ReadyThing.HOB),
            StarterThing(ReadyThing.WINDOW),
            StarterThing(ReadyThing.LIGHTS),
            StarterThing(ReadyThing.KEYS),
            StarterThing(ReadyThing.WALLET),
            StarterThing(ReadyThing.PHONE),
        ),
    ),
    AWAY(
        listOf(
            StarterThing(ReadyThing.FRIDGE),
            StarterThing(ReadyThing.WINDOW),
            StarterThing(ReadyThing.THERMOSTAT, temperature = 16),
            StarterThing(ReadyThing.MAIN),
            StarterThing(ReadyThing.PLANTS),
            StarterThing(ReadyThing.KEYS),
            StarterThing(ReadyThing.WALLET),
            StarterThing(ReadyThing.PHONE),
            StarterThing(ReadyThing.CHARGER),
            StarterThing(ReadyThing.ID),
        ),
    ),
}

/** A thing on a starter list, with its temperature where that differs from the ready-made one. */
data class StarterThing(
    val thing: ReadyThing,
    val temperature: Int? = null,
)
