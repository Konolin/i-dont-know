package com.konolin.idontknow.addons.boweltracker.domain

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

/** Which ducks have moved in, and which of them sits on the toilet. */
class FlockTest {
    private val nothing = Cabinet(completions = emptyList(), progress = emptyMap())

    @Test
    fun `AC-77 the ducks of the entries move in at their numbers`() {
        val atNumber =
            mapOf(
                Duck.REGULAR to 10,
                Duck.VIP to 25,
                Duck.VETERAN to 50,
                Duck.GOLDEN to 100,
                Duck.FINAL_BOSS to 250,
            )

        assertEquals(setOf(Duck.CLASSIC), unlockedDucks(0, nothing))
        atNumber.forEach { (duck, number) ->
            assertEquals(false, duck in unlockedDucks(number - 1, nothing), duck.name)
            assertEquals(true, duck in unlockedDucks(number, nothing), duck.name)
        }
    }

    @Test
    fun `AC-77 each other duck moves in with its trophy and no other`() {
        // The column "Its duck" of the table in AC-65, in its order.
        val ducks =
            listOf(
                Duck.KING,
                Duck.ZEN,
                Duck.ZOMBIE,
                Duck.CLOWN,
                Duck.MUMMY,
                Duck.WIZARD,
                Duck.SPEEDRUNNER,
                Duck.KNIGHT,
                Duck.SEQUEL,
                Duck.GHOST,
                Duck.DRAGON,
                Duck.FIREFIGHTER,
                Duck.BURGLAR,
                Duck.MANAGER,
                Duck.PHILOSOPHER,
                Duck.NIGHT_OWL,
                Duck.TOURIST,
                Duck.ROCKET,
            )
        val at = entry(at = "2026-12-06T09:00")

        Trophy.entries.zip(ducks).forEach { (trophy, duck) ->
            val found = Cabinet(listOf(Completion(trophy, at.id, at.localDateTime(TimeZone.UTC))), emptyMap())

            assertEquals(setOf(Duck.CLASSIC, duck), unlockedDucks(1, found), trophy.name)
        }
    }

    @Test
    fun `AC-81 Classic sits there while the chosen duck is locked`() {
        assertEquals(Duck.KING, shownDuck(Duck.KING, setOf(Duck.CLASSIC, Duck.KING)))
        assertEquals(Duck.CLASSIC, shownDuck(Duck.KING, setOf(Duck.CLASSIC)))
        assertEquals(Duck.CLASSIC, shownDuck(null, setOf(Duck.CLASSIC, Duck.KING)))
    }

    @Test
    fun `AC-75 the tenth entry brings Regular and no other entry does`() {
        // Each rated 3, which makes no trophy.
        val nine = (1..9).map { entry(at = "2026-12-0${it}T09:00") }
        val tenth = entry(at = "2026-12-10T09:00")

        assertEquals(NewDuck(Duck.REGULAR, 10), broughtBy(tenth, nine))
        assertNull(broughtBy(nine.last(), nine.dropLast(1)))
        assertNull(broughtBy(entry(at = "2026-12-11T09:00"), nine + tenth))
    }

    @Test
    fun `AC-74 the ducks of a new trophy and of the number come with it in their order`() {
        val nine = (1..9).map { entry(at = "2026-12-0${it}T09:00") }
        // The whole roll and a long one on the tenth.
        val tenth = entry(at = "2026-12-10T09:00", halves = 10, kinds = setOf(EntryKind.LONG))

        val brought = broughtBy(tenth, nine) as NewTrophies

        assertEquals(listOf(Duck.REGULAR, Duck.KING, Duck.KNIGHT), brought.ducks)
    }

    private fun broughtBy(
        new: BowelEntry,
        before: List<BowelEntry>,
    ) = Cabinet.broughtBy(new.id, before + new, TimeZone.UTC)

    private fun entry(
        at: String,
        halves: Int = 6,
        kinds: Set<EntryKind> = emptySet(),
    ): BowelEntry {
        val instant = LocalDateTime.parse(at).toInstant(TimeZone.UTC)
        return BowelEntry(
            id = Uuid.random(),
            occurredAt = instant,
            timeZoneId = "UTC",
            rating = checkNotNull(Rating.ofHalfPoints(halves)),
            kinds = kinds,
            stoolType = null,
            minutes = null,
            place = null,
            pay = null,
            location = null,
            description = EntryDescription.EMPTY,
            createdAt = instant,
            updatedAt = instant,
        )
    }
}
