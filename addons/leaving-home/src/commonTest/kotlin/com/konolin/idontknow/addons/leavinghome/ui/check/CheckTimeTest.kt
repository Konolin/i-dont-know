package com.konolin.idontknow.addons.leavinghome.ui.check

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

private val TICKED_AT = Instant.parse("2026-12-29T12:56:00Z")

class CheckTimeTest {
    @Test
    fun `AC-68 a time is shown in the zone of the check`() {
        assertEquals("21:56", clockTime(TICKED_AT, "Asia/Tokyo"))
    }

    @Test
    fun `AC-68 a zone this phone does not know falls back to the zone of the phone`() {
        assertEquals(clockTime(TICKED_AT, null), clockTime(TICKED_AT, "Nowhere/Unknown"))
    }
}
