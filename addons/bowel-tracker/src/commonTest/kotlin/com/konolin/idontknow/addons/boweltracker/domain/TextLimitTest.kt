package com.konolin.idontknow.addons.boweltracker.domain

import kotlin.test.Test
import kotlin.test.assertEquals

private const val DUCK = "\uD83E\uDD86"

/** The same first half as [DUCK]. */
private const val OWL = "\uD83E\uDD89"

/** The same second half as [DUCK]. */
private const val OTHER = "\uD83D\uDD86"

class TextLimitTest {
    @Test
    fun `AC-21 text that fits is not changed`() {
        assertEquals("", limitAddedText("abc", "", 5))
        assertEquals("abcde", limitAddedText("abcd", "abcde", 5))
        assertEquals(DUCK.repeat(5), limitAddedText("", DUCK.repeat(5), 5))
    }

    @Test
    fun `AC-21 nothing more can be typed into a full field wherever the cursor is`() {
        listOf("abcdeX", "Xabcde", "abXcde", "ab${DUCK}cde").forEach { typed ->
            assertEquals("abcde", limitAddedText("abcde", typed, 5), typed)
        }
    }

    @Test
    fun `AC-21 of pasted text only the end that doesn't fit is dropped`() {
        assertEquals("abc12", limitAddedText("abc", "abc1234", 5))
        assertEquals("a12bc", limitAddedText("abc", "a1234bc", 5))
        assertEquals("12abc", limitAddedText("abc", "1234abc", 5))
        assertEquals("12345", limitAddedText("", "1234567", 5))
    }

    @Test
    fun `AC-21 pasting over selected text keeps what was not selected`() {
        assertEquals("a123e", limitAddedText("abcde", "a12345e", 5))
        assertEquals("12345", limitAddedText("abcde", "1234567", 5))
    }

    @Test
    fun `AC-21 an emoji counts as one and is never cut in half`() {
        assertEquals("abc$DUCK$DUCK", limitAddedText("abc", "abc$DUCK$DUCK$DUCK", 5))
        assertEquals("a$DUCK", limitAddedText("a$DUCK", "a$OWL$DUCK", 2))
        assertEquals("a$DUCK", limitAddedText("a$DUCK", "a$DUCK$OWL", 2))
        assertEquals("a$DUCK", limitAddedText("a$DUCK", "a$OTHER$DUCK", 2))
        assertEquals("a$OWL", limitAddedText("a$DUCK", "a$OWL$OTHER", 2))
    }

    @Test
    fun `AC-21 text typed twice is dropped only as often as it doesn't fit`() {
        assertEquals("aaaaa", limitAddedText("aaaa", "aaaaaaaa", 5))
    }
}
