package com.konolin.idontknow.addons.leavinghome.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ListNameTest {
    @Test
    fun `AC-16 the spaces around a name are removed and those inside stay`() {
        assertEquals("Test list", ListName.of("  Test list \n")?.value)
    }

    @Test
    fun `AC-16 a name has 1 to 30 characters once the spaces are gone`() {
        assertNull(ListName.of(""))
        assertNull(ListName.of("   "))
        assertEquals("a", ListName.of("a")?.value)
        assertEquals("a".repeat(30), ListName.of(" " + "a".repeat(30) + " ")?.value)
        assertNull(ListName.of("a".repeat(31)))
    }

    @Test
    fun `AC-16 a character of two UTF-16 units counts as one`() {
        // U+1F600 is written as two units.
        val face = "\uD83D\uDE00"

        assertEquals(face.repeat(30), ListName.of(face.repeat(30))?.value)
        assertNull(ListName.of(face.repeat(31)))
        assertNull(ListName.of("a".repeat(30) + face))
    }
}
