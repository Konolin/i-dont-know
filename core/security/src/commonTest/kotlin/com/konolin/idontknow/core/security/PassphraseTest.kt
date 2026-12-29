package com.konolin.idontknow.core.security

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class PassphraseTest {
    @Test
    fun `AC-39 fourteen characters are too short and fifteen are enough`() {
        assertNull(Passphrase.of(""))
        assertNull(Passphrase.of("x".repeat(14)))
        assertNotNull(Passphrase.of("x".repeat(15)))
    }

    @Test
    fun `AC-42 characters are counted after normalising and not by their size in memory`() {
        // e and a combining accent are one character.
        assertNull(Passphrase.of("e\u0301".repeat(14)))
        assertNotNull(Passphrase.of("e\u0301".repeat(15)))
        // An emoji is two chars.
        assertNull(Passphrase.of("\uD83D\uDE00".repeat(14)))
        assertNotNull(Passphrase.of("\uD83D\uDE00".repeat(15)))
    }

    @Test
    fun `the same text in two Unicode forms is the same passphrase`() {
        assertEquals(Passphrase.of("\u00e9".repeat(15)), Passphrase.of("e\u0301".repeat(15)))
    }

    @Test
    fun `AC-42 a passphrase in a log message is hidden`() {
        assertFalse("secret" in "${Passphrase.of("a secret for the test")}")
    }
}
