package com.konolin.idontknow.addons.leavinghome.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val TICKED_AT = Instant.parse("2026-12-29T12:56:00Z")

private fun id(number: Int): Uuid = Uuid.parse("00000000-0000-4000-9000-${number.toString().padStart(12, '0')}")

/** A made-up thing to check that should be off. */
private fun check(
    number: Int,
    onlyWhenEmpty: Boolean = false,
    state: ItemState = ItemState.OFF,
    temperature: Int? = null,
    wordReady: String? = null,
) = Item(
    id = id(number),
    thing = null,
    ownId = null,
    isTake = false,
    name = "Test thing $number",
    picture = "fish",
    kind = Kind.ON_OFF,
    state = state,
    temperature = temperature,
    wordReady = wordReady,
    wordOther = null,
    room = null,
    roomText = null,
    alwaysPhoto = false,
    onlyWhenEmpty = onlyWhenEmpty,
    onlyToday = false,
)

private fun take(number: Int) = check(number).copy(isTake = true, kind = null, state = null)

private fun list(
    checks: List<Item> = emptyList(),
    takes: List<Item> = emptyList(),
) = LeavingList(id(900), "Test list", null, checks, takes)

private fun ticked(item: Item) = item.id to Mark(tickedAt = TICKED_AT, tickedFor = item.shouldBe)

private fun skipped(item: Item) = item.id to Mark(isSkipped = true)

private fun noted(item: Item) = item.id to Mark(note = "Test note")

private fun open(
    vararg marks: Pair<Uuid, Mark>,
    stayHome: Boolean = false,
) = OpenCheck("Europe/Berlin", stayHome, marks.toMap())

/** The numbers a board shows: what is counted then what is left and skipped and how many windows are lit. */
private fun CheckBoard.counts() = listOf(total, left, skipped, litWindows)

class CheckBoardTest {
    @Test
    fun `AC-47 everything on the list is left while there is no check`() {
        val board = CheckBoard.of(list(listOf(check(1), check(2)), listOf(take(3))), null)

        assertEquals(listOf(3, 3, 0, 0), board.counts())
        assertEquals(0, board.hidden)
        assertFalse(board.checks.any { it.isTicked || it.isSkipped })
    }

    @Test
    fun `AC-49 a list with nothing on it counts nothing and lights no window`() {
        val board = CheckBoard.of(list(), open(stayHome = true))

        assertEquals(listOf(0, 0, 0, 0), board.counts())
        assertEquals(0, board.hidden)
    }

    @Test
    fun `AC-42 a ticked thing has the time of its tick and is not left`() {
        val oven = check(1)
        val keys = take(2)

        val board = CheckBoard.of(list(listOf(oven, check(3)), listOf(keys)), open(ticked(oven), ticked(keys)))

        assertEquals(listOf(3, 1, 0, 4), board.counts())
        assertEquals(TICKED_AT, board.checks.first().tickedAt)
        assertTrue(board.takes.single().isTicked)
    }

    @Test
    fun `AC-45 a skipped thing is counted but neither left nor ticked`() {
        val oven = check(1)

        val board = CheckBoard.of(list(listOf(oven, check(2))), open(skipped(oven)))

        assertEquals(listOf(2, 1, 1, 0), board.counts())
        assertTrue(board.checks.first().isSkipped)
        assertFalse(board.checks.first().isTicked)
    }

    @Test
    fun `AC-45 only a thing to check can be skipped`() {
        val keys = take(1)

        val board = CheckBoard.of(list(takes = listOf(keys)), open(skipped(keys)))

        assertFalse(board.takes.single().isSkipped)
        assertEquals(listOf(1, 1, 0, 0), board.counts())
    }

    @Test
    fun `AC-48 the windows follow the ticked share rounded up and are all lit only when everything is ticked`() {
        // Ticked things out of counted things to lit windows.
        val expected =
            mapOf(
                (0 to 1) to 0,
                (1 to 1) to 5,
                (1 to 2) to 3,
                (1 to 3) to 2,
                (2 to 3) to 4,
                (1 to 5) to 1,
                (2 to 5) to 2,
                (3 to 5) to 3,
                (4 to 5) to 4,
                (1 to 10) to 1,
                (2 to 10) to 1,
                (3 to 10) to 2,
                (9 to 10) to 4,
                (1 to 100) to 1,
                (20 to 100) to 1,
                (21 to 100) to 2,
                (40 to 100) to 2,
                (41 to 100) to 3,
                (60 to 100) to 3,
                (61 to 100) to 4,
                (99 to 100) to 4,
                (100 to 100) to 5,
            )

        val lit =
            expected.keys.associateWith { (ticks, counted) ->
                val things = List(counted) { check(it + 1) }
                CheckBoard.of(list(things), open(*things.take(ticks).map(::ticked).toTypedArray())).litWindows
            }

        assertEquals(expected, lit)
    }

    @Test
    fun `AC-48 a skipped thing keeps the fifth window dark`() {
        val things = List(10) { check(it + 1) }
        val marks = things.dropLast(1).map(::ticked) + skipped(things.last())

        val board = CheckBoard.of(list(things), open(*marks.toTypedArray()))

        assertEquals(listOf(10, 0, 1, 4), board.counts())
    }

    @Test
    fun `AC-50 someone staying home hides what only matters in an empty home and leaves it out of the counts`() {
        val oven = check(1)
        val window = check(2, onlyWhenEmpty = true)
        val lights = check(3, onlyWhenEmpty = true)
        val hob = check(4)
        val list = list(listOf(oven, window, lights, hob), listOf(take(5)))

        val home = CheckBoard.of(list, open(ticked(oven), stayHome = true))
        val away = CheckBoard.of(list, open(ticked(oven), stayHome = false))

        assertEquals(listOf(oven, hob), home.checks.map { it.item })
        assertEquals(2, home.hidden)
        assertEquals(listOf(3, 2, 0, 2), home.counts())
        assertEquals(listOf(oven, window, lights, hob), away.checks.map { it.item })
        assertEquals(0, away.hidden)
        assertEquals(listOf(5, 4, 0, 1), away.counts())
    }

    @Test
    fun `AC-50 a thing that is ticked or skipped or has a note stays in sight`() {
        val things = List(4) { check(it + 1, onlyWhenEmpty = true) }
        val check = open(ticked(things[0]), skipped(things[1]), noted(things[2]), stayHome = true)

        val board = CheckBoard.of(list(things), check)

        assertEquals(things.take(3), board.checks.map { it.item })
        assertEquals(1, board.hidden)
        assertEquals(listOf(3, 1, 1, 2), board.counts())
    }

    @Test
    fun `AC-49 AC-50 nothing is counted when everything is hidden`() {
        val board = CheckBoard.of(list(listOf(check(1, onlyWhenEmpty = true))), open(stayHome = true))

        assertEquals(listOf(0, 0, 0, 0), board.counts())
        assertEquals(1, board.hidden)
    }

    @Test
    fun `AC-50 a thing to take is never hidden`() {
        val keys = take(1).copy(onlyWhenEmpty = true)

        val board = CheckBoard.of(list(takes = listOf(keys)), open(stayHome = true))

        assertEquals(listOf(keys), board.takes.map { it.item })
        assertEquals(0, board.hidden)
    }

    @Test
    fun `AC-51 a thing whose state was changed is no longer ticked and keeps its note`() {
        val off = check(1)
        val warm = check(2, state = ItemState.TEMPERATURE, temperature = 18)
        val words = check(3, state = ItemState.WORDS, wordReady = "test ready")
        val marks =
            listOf(off, warm, words).map { it.id to Mark(TICKED_AT, it.shouldBe, note = "Test note") }
        val changed =
            listOf(off.copy(state = ItemState.ON), warm.copy(temperature = 19), words.copy(wordReady = "test new"))

        val board = CheckBoard.of(list(changed), open(*marks.toTypedArray()))

        assertEquals(listOf(3, 3, 0, 0), board.counts())
        assertEquals(listOf(null, null, null), board.checks.map { it.tickedAt })
        assertEquals(List(3) { "Test note" }, board.checks.map { it.note })
    }

    @Test
    fun `AC-51 a change of anything but the state keeps the tick`() {
        val warm = check(1, state = ItemState.TEMPERATURE, temperature = 18)
        val words = check(2, state = ItemState.WORDS, wordReady = "test ready")
        val off = check(3)
        val changed =
            listOf(
                warm.copy(name = "Test new name", roomText = "Test room"),
                words.copy(wordOther = "test other", onlyWhenEmpty = true),
                // Left over from before the kind was changed: it says nothing about how the thing should be.
                off.copy(temperature = 20, wordReady = "test ready"),
            )

        val board = CheckBoard.of(list(changed), open(ticked(warm), ticked(words), ticked(off)))

        assertEquals(listOf(3, 0, 0, 5), board.counts())
    }

    @Test
    fun `AC-51 a new thing is not ticked and a removed one is gone from the counts`() {
        val kept = check(1)
        val removed = check(2)

        val board = CheckBoard.of(list(listOf(kept, check(3))), open(ticked(kept), ticked(removed)))

        assertEquals(listOf(kept.id, id(3)), board.checks.map { it.item.id })
        assertEquals(listOf(2, 1, 0, 3), board.counts())
    }

    @Test
    fun `AC-46 a note has the spaces around it removed and an empty one is none`() {
        assertEquals("Test note\nsecond line", CheckNote.of("  Test note\nsecond line \n")?.value)
        assertNull(CheckNote.of(""))
        assertNull(CheckNote.of("  \n "))
    }

    @Test
    fun `AC-46 a note has at most 200 characters and an emoji counts as one`() {
        // U+1F600 is written as two units.
        val face = "\uD83D\uDE00"

        assertEquals("a".repeat(200), CheckNote.of(" " + "a".repeat(200) + " ")?.value)
        assertNull(CheckNote.of("a".repeat(201)))
        assertEquals(face.repeat(200), CheckNote.of(face.repeat(200))?.value)
        assertNull(CheckNote.of("a".repeat(200) + face))
    }

    @Test
    fun `AC-41 a thing that should be left the other way round has its drawings the other way round`() {
        fun turned(
            picture: String,
            kind: Kind,
            state: ItemState,
        ) = check(1).copy(picture = picture, kind = kind, state = state).isTurnedAround

        assertFalse(turned("window", Kind.OPEN, ItemState.CLOSED))
        assertTrue(turned("window", Kind.OPEN, ItemState.OPEN))
        assertFalse(turned("alarm", Kind.ON_OFF, ItemState.ON))
        assertTrue(turned("alarm", Kind.ON_OFF, ItemState.OFF))
        // A state of another kind says nothing about the drawing and a picture of its own has no usual state.
        assertFalse(turned("window", Kind.DONE, ItemState.DONE))
        assertFalse(turned("fish", Kind.ON_OFF, ItemState.ON))
    }
}
