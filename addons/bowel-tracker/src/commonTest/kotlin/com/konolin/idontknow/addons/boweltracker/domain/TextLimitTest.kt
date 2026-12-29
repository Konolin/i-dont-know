package com.konolin.idontknow.addons.boweltracker.domain

import kotlin.test.Test
import kotlin.test.assertEquals

private const val DUCK = "\uD83E\uDD86"

class TextLimitTest {
    @Test
    fun `AC-21 text that fits is not changed`() {
        assertEquals("abcde", paste("e", before = "abcd"))
        assertEquals(DUCK.repeat(5), paste(DUCK.repeat(5)))
        // Deleting adds nothing.
        assertEquals("ab", paste("", before = "a", after = "b"))
    }

    @Test
    fun `AC-21 nothing more can be typed into a full field wherever the cursor is`() {
        assertEquals("abcde", paste("X", before = "abcde"))
        assertEquals("abcde", paste("X", after = "abcde"))
        assertEquals("abcde", paste(DUCK, before = "ab", after = "cde"))
    }

    @Test
    fun `AC-21 of pasted text only the end that doesn't fit is dropped`() {
        assertEquals("abc12", paste("1234", before = "abc"))
        assertEquals("a12bc", paste("1234", before = "a", after = "bc"))
        assertEquals("12abc", paste("1234", after = "abc"))
        assertEquals("12345", paste("1234567"))
    }

    @Test
    fun `AC-21 pasted text that looks like the text around it is still what is cut`() {
        assertEquals("ababc", paste("abXY", after = "abc"))
        assertEquals("abab" + "c", paste("abab", before = "ab", after = "c"))
    }

    @Test
    fun `AC-21 an emoji counts as one and is never cut in half`() {
        assertEquals("abc$DUCK$DUCK", paste(DUCK.repeat(3), before = "abc"))
        assertEquals("abc${DUCK}e", paste("$DUCK$DUCK", before = "abc", after = "e"))
    }

    /** Pastes [text] into a field for five characters, between [before] and [after]. */
    private fun paste(
        text: String,
        before: String = "",
        after: String = "",
    ): String = limitAddedText(before + text + after, before.length..<before.length + text.length, maxLength = 5)
}
