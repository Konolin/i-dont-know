package com.konolin.idontknow.addons.boweltracker.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid

class CabinetTest {
    private val work = Place.BuiltIn(PlaceTag.WORK)
    private val friends = Place.BuiltIn(PlaceTag.FRIENDS_HOME)

    private class Condition(
        val met: List<BowelEntry>,
        /** Each on its own just misses it. */
        vararg val missed: List<BowelEntry>,
    )

    private fun conditions(): Map<Trophy, Condition> =
        mapOf(
            Trophy.GHOST_WIPE to Condition(listOf(entry(halves = 10)), listOf(entry(halves = 9))),
            Trophy.PERFECTLY_MID to
                Condition(listOf(entry(halves = 5)), listOf(entry(halves = 4)), listOf(entry(halves = 6))),
            Trophy.COMEBACK to Condition(pair(2, 9), pair(3, 9), pair(2, 8)),
            Trophy.PLOT_TWIST to Condition(pair(9, 2), pair(8, 2), pair(9, 3)),
            Trophy.ROCK_BOTTOM to Condition(listOf(entry(halves = 0)), listOf(entry(halves = 1))),
            Trophy.COMPLETIONIST to Condition(ratings(0..10), ratings(0..9) + ratings(0..9)),
            Trophy.SPEEDRUN to Condition(times(5, EntryKind.QUICK), times(4, EntryKind.QUICK)),
            Trophy.SIDE_QUEST to Condition(times(1, EntryKind.LONG), times(1, EntryKind.QUICK)),
            Trophy.SEQUEL to Condition(times(1, EntryKind.ROUND_TWO), times(1, EntryKind.HARD)),
            Trophy.NOTHING_BURGER to Condition(times(1, EntryKind.FALSE_ALARM), times(1, EntryKind.EMERGENCY)),
            Trophy.SLOW_LEARNER to Condition(times(5, EntryKind.SPICY), times(4, EntryKind.SPICY)),
            Trophy.CLUTCH to
                Condition(
                    listOf(entry(halves = 8, kinds = setOf(EntryKind.EMERGENCY))),
                    listOf(entry(halves = 7, kinds = setOf(EntryKind.EMERGENCY))),
                    listOf(entry(halves = 8)),
                ),
            Trophy.AWAY_GAME to Condition(listOf(entry(place = friends)), listOf(entry(place = work))),
            Trophy.ON_THE_CLOCK to Condition(List(10) { entry(place = work) }, List(9) { entry(place = work) }),
            Trophy.QUICK_SYNC to
                Condition(
                    listOf(entry(kinds = setOf(EntryKind.LONG), place = work)),
                    listOf(entry(kinds = setOf(EntryKind.LONG), place = friends), entry(place = work)),
                ),
            Trophy.THREE_AM to
                Condition(
                    listOf(entry(at = "2026-12-07T02:00")),
                    listOf(entry(at = "2026-12-07T01:59")),
                    listOf(entry(at = "2026-12-07T04:00")),
                ),
            Trophy.FREQUENT_FLYER to
                Condition(
                    listOf(entry(zone = "UTC"), entry(zone = "Europe/Bucharest")),
                    listOf(entry(zone = "Europe/Bucharest"), entry(zone = "Europe/Bucharest")),
                ),
            Trophy.SAME_ME to
                Condition(
                    listOf(entry(at = "2027-01-01T12:00")),
                    listOf(entry(at = "2026-12-31T23:59")),
                    listOf(entry(at = "2027-01-02T00:00")),
                ),
        )

    @Test
    fun `AC-65 each trophy is found when its condition is just met and not when it is just missed`() {
        val conditions = conditions()
        assertEquals(Trophy.entries, conditions.keys.toList())

        conditions.forEach { (trophy, condition) ->
            assertContains(found(condition.met), trophy, "$trophy met")
            condition.missed.forEach { assertFalse(trophy in found(it), "$trophy missed") }
        }
    }

    @Test
    fun `AC-65 the last hour before four counts as the middle of the night`() {
        assertContains(found(listOf(entry(at = "2026-12-07T03:59"))), Trophy.THREE_AM)
    }

    @Test
    fun `AC-65 the date and the hour are those of the zone the entry was logged in`() {
        // 23:30 on 31 December in London is 01:30 on 1 January in Bucharest.
        val instant = LocalDateTime.parse("2026-12-31T23:30").toInstant(TimeZone.UTC)
        val inBucharest = entry().copy(occurredAt = instant, timeZoneId = "Europe/Bucharest")
        val inUtc = entry().copy(occurredAt = instant, timeZoneId = "UTC")

        assertContains(found(listOf(inBucharest)), Trophy.SAME_ME)
        assertFalse(Trophy.SAME_ME in found(listOf(inUtc)))
    }

    @Test
    fun `AC-65 and AC-68 a comeback needs the two ratings next to each other in entry time`() {
        val low = entry(at = "2026-12-05T09:00", halves = 2)
        val between = entry(at = "2026-12-06T09:00", halves = 6)
        val high = entry(at = "2026-12-07T09:00", halves = 9)

        // The order they are given in doesn't matter.
        assertContains(found(listOf(high, low)), Trophy.COMEBACK)
        assertFalse(Trophy.COMEBACK in found(listOf(high, low, between)))
        assertFalse(Trophy.PLOT_TWIST in found(listOf(high, low)))
    }

    @Test
    fun `AC-68 entries of the same time are taken in the order they were saved in`() {
        val at = "2026-12-07T09:00"
        val low = entry(at = at, halves = 2)
        val high = entry(at = at, halves = 9).let { it.copy(createdAt = it.createdAt + 1.seconds) }

        val cabinet = cabinet(listOf(high, low))

        assertEquals(high.id, cabinet.completion(Trophy.COMEBACK)?.entry)
        assertNull(cabinet.completion(Trophy.PLOT_TWIST))
    }

    @Test
    fun `AC-68 a trophy is completed by the entry at which its condition is first met`() {
        val quick = (1..7).map { entry(at = "2026-12-0${it}T09:00", kinds = setOf(EntryKind.QUICK)) }

        val completion = cabinet(quick.reversed()).completion(Trophy.SPEEDRUN)

        assertEquals(quick[4].id, completion?.entry)
        assertEquals(LocalDate(2026, 12, 5), completion?.at?.date)
    }

    @Test
    fun `AC-68 with its entry gone a trophy is gone`() {
        val rolled = entry(halves = 0)

        assertContains(found(listOf(rolled, entry())), Trophy.ROCK_BOTTOM)
        assertFalse(Trophy.ROCK_BOTTOM in found(listOf(entry())))
    }

    @Test
    fun `AC-67 the trophies that count say how far they are and stop at what they need`() {
        val entries =
            times(6, EntryKind.QUICK) +
                times(2, EntryKind.SPICY) +
                List(3) { entry(place = work) } +
                ratings(0..2)

        val progress = cabinet(entries).progress

        assertEquals(
            mapOf(
                // 6, 0, 1 and 2 half points: the entries of the kinds and of work are rated 3.
                Trophy.COMPLETIONIST to Progress(4, 11),
                Trophy.SPEEDRUN to Progress(5, 5),
                Trophy.SLOW_LEARNER to Progress(2, 5),
                Trophy.ON_THE_CLOCK to Progress(3, 10),
                Trophy.FREQUENT_FLYER to Progress(1, 2),
            ),
            progress,
        )
        assertEquals(Progress(0, 2), cabinet(emptyList()).progress[Trophy.FREQUENT_FLYER])
    }

    @Test
    fun `AC-73 the shelf has the four completed last with the latest at the end`() {
        val entries =
            listOf(
                entry(at = "2026-12-01T09:00", halves = 5),
                entry(at = "2026-12-02T09:00", halves = 0),
                // Two at once, in the order of the cabinet.
                entry(at = "2026-12-03T09:00", kinds = setOf(EntryKind.ROUND_TWO, EntryKind.LONG)),
                entry(at = "2026-12-04T09:00", place = friends),
            )

        assertEquals(
            listOf(Trophy.ROCK_BOTTOM, Trophy.SIDE_QUEST, Trophy.SEQUEL, Trophy.AWAY_GAME),
            cabinet(entries).shelf,
        )
        assertEquals(listOf(Trophy.PERFECTLY_MID), cabinet(entries.take(1)).shelf)
        assertEquals(emptyList(), cabinet(emptyList()).shelf)
    }

    @Test
    fun `AC-74 an entry brings the rarest of the new trophies first and the first of equals`() {
        val before = entry(at = "2026-12-06T09:00", halves = 9)
        // Common, common, cursed and rare: a false alarm, round two, the whole roll and a plot twist.
        val new =
            entry(halves = 0, kinds = setOf(EntryKind.FALSE_ALARM, EntryKind.ROUND_TWO))

        val brought = Cabinet.broughtBy(new.id, listOf(before, new), TimeZone.UTC) as? NewTrophies

        assertEquals(Trophy.ROCK_BOTTOM, brought?.best)
        assertEquals(listOf(Trophy.PLOT_TWIST, Trophy.SEQUEL, Trophy.NOTHING_BURGER), brought?.others)
        assertEquals(4, brought?.number)
    }

    @Test
    fun `AC-74 an entry that only completes what was found already brings nothing`() {
        val first = entry(at = "2026-12-06T09:00", halves = 0)
        // Saved later but earlier in time: the trophy is now completed by this one, and isn't new.
        val earlier = entry(at = "2026-12-05T09:00", halves = 0)

        assertNull(Cabinet.broughtBy(earlier.id, listOf(first, earlier), TimeZone.UTC))
    }

    @Test
    fun `AC-74 the number counts all trophies found after saving`() {
        val old = entry(at = "2026-12-05T09:00", halves = 10)
        val new = entry(halves = 5)

        val brought = Cabinet.broughtBy(new.id, listOf(old, new), TimeZone.UTC)

        assertEquals(NewTrophies(Trophy.PERFECTLY_MID, emptyList(), 2, listOf(Duck.ZEN)), brought)
    }

    @Test
    fun `AC-74 of all five rarities the cursed one is first and the common one last`() {
        // Rated 3, at home in no particular zone.
        val before = entry(at = "2026-12-06T09:00")
        val new =
            entry(
                at = "2027-01-01T02:00",
                halves = 0,
                kinds = setOf(EntryKind.LONG),
                place = work,
                zone = "Europe/Bucharest",
            )

        val brought = Cabinet.broughtBy(new.id, listOf(before, new), TimeZone.UTC) as? NewTrophies

        assertEquals(Trophy.ROCK_BOTTOM, brought?.best)
        // Of the two rare ones the one that comes first in the cabinet is first.
        assertEquals(
            listOf(Trophy.FREQUENT_FLYER, Trophy.SAME_ME, Trophy.QUICK_SYNC, Trophy.THREE_AM, Trophy.SIDE_QUEST),
            brought?.others,
        )
    }

    @Test
    fun `AC-68 what counts different values is completed by the entry that brings the last one needed`() {
        // Eleven ratings on the first eleven days of the month, then one that was there already.
        val rated = (0..10).map { entry(at = "2026-12-${day(it + 1)}T09:00", halves = it) }
        val again = entry(at = "2026-12-12T09:00", halves = 4)
        val away = entry(at = "2026-12-13T09:00", zone = "Europe/Bucharest")
        val further = entry(at = "2026-12-14T09:00", zone = "Europe/London")

        val cabinet = cabinet(rated + again + away + further)

        assertEquals(rated.last().id, cabinet.completion(Trophy.COMPLETIONIST)?.entry)
        assertEquals(away.id, cabinet.completion(Trophy.FREQUENT_FLYER)?.entry)
    }

    @Test
    fun `AC-68 a comeback is completed by the later entry of the first such pair`() {
        val entries =
            listOf(2, 9, 2, 9).mapIndexed { index, halves ->
                entry(at = "2026-12-0${index + 1}T09:00", halves = halves)
            }

        val completion = cabinet(entries).completion(Trophy.COMEBACK)

        assertEquals(entries[1].id, completion?.entry)
        assertEquals(LocalDate(2026, 12, 2), completion?.at?.date)
    }

    @Test
    fun `AC-68 the time of an entry orders it even when it was saved after a later one`() {
        val high = entry(at = "2026-12-06T09:00", halves = 9)
        // Saved two days after the other, and dated a day before it.
        val low =
            entry(at = "2026-12-05T09:00", halves = 2)
                .let { it.copy(createdAt = it.createdAt + 3.days) }

        val cabinet = cabinet(listOf(high, low))

        assertEquals(high.id, cabinet.completion(Trophy.COMEBACK)?.entry)
        assertNull(cabinet.completion(Trophy.PLOT_TWIST))
    }

    @Test
    fun `AC-73 the shelf goes by when each was completed rather than by its place in the cabinet`() {
        // Each day completes a trophy that stands earlier in the cabinet than the one of the day before.
        val entries =
            listOf(
                entry(at = "2026-12-01T09:00", place = friends),
                entry(at = "2026-12-02T09:00", kinds = setOf(EntryKind.FALSE_ALARM)),
                entry(at = "2026-12-03T09:00", kinds = setOf(EntryKind.ROUND_TWO)),
                entry(at = "2026-12-04T09:00", kinds = setOf(EntryKind.LONG)),
                entry(at = "2026-12-05T09:00", halves = 5),
            )

        assertEquals(
            listOf(Trophy.NOTHING_BURGER, Trophy.SEQUEL, Trophy.SIDE_QUEST, Trophy.PERFECTLY_MID),
            cabinet(entries.shuffled(Random(1))).shelf,
        )
    }

    private fun cabinet(entries: List<BowelEntry>) = Cabinet.of(entries, TimeZone.UTC)

    private fun found(entries: List<BowelEntry>) = cabinet(entries).completions.map { it.trophy }

    private fun times(
        count: Int,
        kind: EntryKind,
    ) = List(count) { entry(kinds = setOf(kind)) }

    private fun day(number: Int) = number.toString().padStart(2, '0')

    private fun ratings(halves: IntRange) = halves.map { entry(halves = it) }

    /** Two entries, one after the other. */
    private fun pair(
        first: Int,
        second: Int,
    ) = listOf(entry(at = "2026-12-05T09:00", halves = first), entry(at = "2026-12-06T09:00", halves = second))

    private fun entry(
        at: String = "2026-12-07T09:00",
        halves: Int = 6,
        kinds: Set<EntryKind> = emptySet(),
        place: Place? = null,
        zone: String = "UTC",
    ): BowelEntry {
        val instant = LocalDateTime.parse(at).toInstant(TimeZone.of(zone))
        return BowelEntry(
            id = Uuid.random(),
            occurredAt = instant,
            timeZoneId = zone,
            rating = checkNotNull(Rating.ofHalfPoints(halves)),
            kinds = kinds,
            stoolType = null,
            minutes = null,
            place = place,
            pay = null,
            location = null,
            description = EntryDescription.EMPTY,
            createdAt = instant,
            updatedAt = instant,
        )
    }
}
