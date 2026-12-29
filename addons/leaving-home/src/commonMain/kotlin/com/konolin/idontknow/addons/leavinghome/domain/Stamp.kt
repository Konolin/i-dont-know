package com.konolin.idontknow.addons.leavinghome.domain

/** The 24 stamps of the day. A check stores the [code] of its stamp. */
enum class Stamp {
    HERON,
    TEAPOT,
    LIGHTHOUSE,
    SNAIL,
    CACTUS,
    MOON,
    SAILBOAT,
    MUSHROOM,
    PEAR,
    WHALE,
    BALLOON,
    FOX,
    OWL,
    PENGUIN,
    OCTOPUS,
    BEE,
    HEDGEHOG,
    LEMON,
    TENT,
    ROCKET,
    SNOWMAN,
    BICYCLE,
    UMBRELLA,
    CAT,
    ;

    val code: String get() = name.lowercase()
}
