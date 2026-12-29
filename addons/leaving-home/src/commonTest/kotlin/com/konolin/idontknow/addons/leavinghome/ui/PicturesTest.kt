package com.konolin.idontknow.addons.leavinghome.ui

import kotlin.test.Test
import kotlin.test.assertEquals

private val CHECK_SHOWN =
    "oven hob window balcony lights thermostat iron fish tap plants front fan".split(" ")

private val TAKE_SHOWN =
    "keys wallet phone charger medicine umbrella id headphones glasses bottle laptop lunch".split(" ")

class PicturesTest {
    @Test
    fun `AC-24 a check can have any picture of a check item and a thing to take any of a take item`() {
        val checks =
            "oven hob gas coffee kettle toaster dishwasher fridge window balcony front back garage gate blinds " +
                "thermostat ac heater fan lights iron straightener tv strip candles tap washer main pet bowl " +
                "plants alarm fish"
        val takes =
            "keys wallet phone charger medicine umbrella id headphones glasses bottle laptop lunch card backpack"

        assertEquals(checks.split(" "), picturesFor(isTake = false))
        assertEquals(takes.split(" "), picturesFor(isTake = true))
    }

    @Test
    fun `AC-25 twelve pictures are shown and a picked one among them stays in its place`() {
        assertEquals(CHECK_SHOWN, shownPictures(isTake = false, picked = "oven"))
        assertEquals(CHECK_SHOWN, shownPictures(isTake = false, picked = "fan"))
        assertEquals(TAKE_SHOWN, shownPictures(isTake = true, picked = "keys"))
        assertEquals(TAKE_SHOWN, shownPictures(isTake = true, picked = "lunch"))
    }

    @Test
    fun `AC-25 a picked picture that is not among the twelve takes the place of the last one`() {
        assertEquals(CHECK_SHOWN.dropLast(1) + "gas", shownPictures(isTake = false, picked = "gas"))
        assertEquals(TAKE_SHOWN.dropLast(1) + "backpack", shownPictures(isTake = true, picked = "backpack"))
    }
}
