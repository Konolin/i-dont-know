package com.konolin.idontknow.addons.leavinghome.domain

/** The groups of the collection with their ready-made things, in its order (spec 004, Text of the collection). */
enum class ThingGroup(
    first: ReadyThing,
    last: ReadyThing,
) {
    KITCHEN(ReadyThing.OVEN, ReadyThing.FRIDGE),
    DOORS(ReadyThing.WINDOW, ReadyThing.BLINDS),
    POWER(ReadyThing.THERMOSTAT, ReadyThing.CANDLES),
    WATER(ReadyThing.TAP, ReadyThing.MAIN),
    PETS(ReadyThing.PET, ReadyThing.PLANTS),
    SECURITY(ReadyThing.ALARM, ReadyThing.ALARM),
    TAKE(ReadyThing.KEYS, ReadyThing.BACKPACK),
    ;

    val things: List<ReadyThing> = ReadyThing.entries.subList(first.ordinal, last.ordinal + 1)
}
