package com.konolin.idontknow.addons.leavinghome.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ENDED_AT = Instant.parse("2026-12-29T12:56:00Z")

private fun thing(
    isTake: Boolean = false,
    ticked: Boolean = false,
    skipped: Boolean = false,
): Checked {
    val item =
        Item(
            id = Uuid.random(),
            thing = null,
            ownId = null,
            isTake = isTake,
            name = "Test thing",
            picture = "oven",
            kind = null,
            state = null,
            temperature = null,
            wordReady = null,
            wordOther = null,
            room = null,
            roomText = null,
            alwaysPhoto = false,
            onlyWhenEmpty = false,
            onlyToday = false,
        )
    val tickedAt = ENDED_AT.takeIf { ticked }
    return Checked(item, Mark(tickedAt = tickedAt, tickedFor = item.shouldBe, isSkipped = skipped))
}

private fun ended(
    checks: List<Checked>,
    takes: List<Checked> = emptyList(),
) = EndedCheck(
    Uuid.random(),
    Uuid.random(),
    "Europe/Berlin",
    ENDED_AT,
    ENDED_AT,
    isClosed = false,
    Stamp.TEAPOT,
    checks,
    takes,
)

/** The numbers of the result of a check. */
class EndedCheckTest {
    @Test
    fun `AC-65 the things to check and to take are counted together`() {
        val check =
            ended(
                checks = listOf(thing(ticked = true), thing(skipped = true), thing()),
                takes = listOf(thing(isTake = true, ticked = true), thing(isTake = true)),
            )

        assertEquals(listOf(2, 5, 1), listOf(check.ticked, check.total, check.skipped))
    }

    @Test
    fun `AC-65 one thing and all ticked and none ticked`() {
        val one = ended(listOf(thing(ticked = true)))
        val none = ended(listOf(thing(), thing()))

        assertEquals(listOf(1, 1, 0), listOf(one.ticked, one.total, one.skipped))
        assertEquals(listOf(0, 2, 0), listOf(none.ticked, none.total, none.skipped))
    }

    @Test
    fun `AC-63 a finished check is listed under when it was left and a closed one under its start`() {
        val left = ended(listOf(thing())).copy(startedAt = ENDED_AT - 10.minutes)
        val closed = left.copy(isClosed = true)

        assertEquals(listOf(ENDED_AT, ENDED_AT - 10.minutes), listOf(left.listedAt, closed.listedAt))
    }
}
