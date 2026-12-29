package com.konolin.idontknow.addons.addontemplate.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NoteTextTest {
    @Test
    fun `text is kept without the spaces around it`() {
        assertEquals("Test note 1", NoteText.of("  Test note 1\n")?.value)
    }

    @Test
    fun `blank text can't be saved`() {
        assertNull(NoteText.of(""))
        assertNull(NoteText.of(" \n"))
    }

    @Test
    fun `200 characters can be saved and 201 can't`() {
        assertEquals("x".repeat(200), NoteText.of("x".repeat(200) + " ")?.value)
        assertNull(NoteText.of("x".repeat(201)))
    }
}
