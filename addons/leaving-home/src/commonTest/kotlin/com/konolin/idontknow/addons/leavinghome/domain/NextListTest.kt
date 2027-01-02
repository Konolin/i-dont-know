package com.konolin.idontknow.addons.leavinghome.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

private fun list(number: Int) = LeavingList(Uuid.random(), "Test list $number", null, emptyList(), emptyList())

/** Which list the door and the quick action are about, as long as there are no reminders. */
class NextListTest {
    private val first = list(1)
    private val second = list(2)

    @Test
    fun `AC-4 without an open check the next list is the first`() {
        assertEquals(first, nextList(listOf(first, second), null))
    }

    @Test
    fun `AC-4 the list of the open check is the next one`() {
        assertEquals(second, nextList(listOf(first, second), second.id))
    }

    @Test
    fun `AC-4 an open check of a list that is gone leaves the first`() {
        assertEquals(first, nextList(listOf(first, second), Uuid.random()))
    }

    @Test
    fun `AC-4 while there is no list there is no next one`() {
        assertEquals(null, nextList(emptyList(), null))
    }
}
