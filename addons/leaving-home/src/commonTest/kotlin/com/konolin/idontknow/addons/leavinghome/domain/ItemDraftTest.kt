package com.konolin.idontknow.addons.leavinghome.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** U+1F600 is written as two UTF-16 units. */
private const val FACE = "\uD83D\uDE00"

class ItemDraftTest {
    @Test
    fun `AC-26 a thing's name has 1 to 40 characters once the spaces around it are gone`() {
        assertEquals("Test own thing", ItemName.of("  Test own thing \n")?.value)
        assertNull(ItemName.of(""))
        assertNull(ItemName.of("   "))
        assertEquals("a", ItemName.of("a")?.value)
        assertEquals("a".repeat(40), ItemName.of(" " + "a".repeat(40) + " ")?.value)
        assertNull(ItemName.of("a".repeat(41)))
        assertEquals(FACE.repeat(40), ItemName.of(FACE.repeat(40))?.value)
        assertNull(ItemName.of("a".repeat(40) + FACE))
    }

    @Test
    fun `AC-29 a word has 1 to 20 characters once the spaces around it are gone`() {
        assertEquals("test word", Word.of("  test word ")?.value)
        assertNull(Word.of(""))
        assertNull(Word.of("   "))
        assertEquals("a", Word.of("a")?.value)
        assertEquals("a".repeat(20), Word.of("a".repeat(20))?.value)
        assertNull(Word.of("a".repeat(21)))
        assertEquals(FACE.repeat(20), Word.of(FACE.repeat(20))?.value)
        assertNull(Word.of(FACE.repeat(21)))
    }

    @Test
    fun `AC-30 a typed room has 1 to 30 characters once the spaces around it are gone`() {
        assertEquals("Test room", RoomName.of("  Test room ")?.value)
        assertNull(RoomName.of(""))
        assertNull(RoomName.of("   "))
        assertEquals("a".repeat(30), RoomName.of("a".repeat(30))?.value)
        assertNull(RoomName.of("a".repeat(31)))
        assertEquals(FACE.repeat(30), RoomName.of(FACE.repeat(30))?.value)
        assertNull(RoomName.of(FACE.repeat(31)))
    }
}
