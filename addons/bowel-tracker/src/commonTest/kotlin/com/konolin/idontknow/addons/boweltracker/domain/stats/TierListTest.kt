package com.konolin.idontknow.addons.boweltracker.domain.stats

import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.EntryDescription
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Minutes
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceName
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.domain.TimeOfDay
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class TierListTest {
    private val home = Place.BuiltIn(PlaceTag.HOME)
    private val work = Place.BuiltIn(PlaceTag.WORK)
    private val friends = Place.BuiltIn(PlaceTag.FRIENDS_HOME)
    private val gym = own("Gym")
    private val station = own("Station")

    @Test
    fun `AC-112 a tier starts exactly at its average and nothing is rounded before`() {
        // The ratings in half points, just at a limit and half a point below it.
        val limits =
            listOf(
                listOf(9, 9, 9, 9) to Tier.S,
                listOf(9, 9, 9, 8) to Tier.A,
                listOf(8, 8, 7, 7) to Tier.A,
                listOf(8, 7, 7, 7) to Tier.B,
                listOf(6, 6, 6) to Tier.B,
                listOf(6, 6, 5) to Tier.C,
                listOf(4, 4, 4) to Tier.C,
                listOf(4, 4, 3) to Tier.D,
                listOf(2, 2, 2) to Tier.D,
                listOf(2, 2, 1) to Tier.F,
                listOf(0, 0, 0) to Tier.F,
                listOf(10, 10, 10) to Tier.S,
            )

        limits.forEach { (halves, tier) ->
            val list = tierList(halves.map { visit(home, halves = it) })
            assertEquals(listOf(home), list.tiers.getValue(tier).map { it.place }, "$halves")
        }
    }

    @Test
    fun `AC-112 compared before rounding so an average told as the next limit stays in the tier below`() {
        // Ten visits each: 4.45 is told as 4.5, 2.95 as 3.0, 1.95 as 2.0 and 0.95 as 1.0.
        val justBelow =
            listOf(
                Triple(List(9) { 9 } + 8, 45, Tier.A),
                Triple(List(9) { 6 } + 5, 30, Tier.C),
                Triple(List(9) { 4 } + 3, 20, Tier.D),
                Triple(List(9) { 2 } + 1, 10, Tier.F),
            )

        justBelow.forEach { (halves, told, tier) ->
            val place = tierList(halves.map { visit(home, halves = it) }).places.single()
            assertEquals(told, place.averageTenths, "$halves")
            assertEquals(tier, place.tier, "$halves")
        }
    }

    @Test
    fun `AC-112 the average is told with one decimal halves up`() {
        // 4.375 is told as 4.4 and 3.25 as 3.3.
        assertEquals(44, tierList(listOf(9, 9, 9, 8).map { visit(home, halves = it) }).shown(null)?.averageTenths)
        assertEquals(33, tierList(listOf(7, 6).map { visit(home, halves = it) }).shown(null)?.averageTenths)
    }

    @Test
    fun `AC-112 every tier stands even when empty and places without entries are left out`() {
        val list = tierList(emptyList(), own = listOf(gym))

        assertEquals(Tier.entries, list.tiers.keys.toList())
        assertEquals(emptyList(), list.places)
        assertNull(list.shown(home))
    }

    @Test
    fun `AC-112 an entry without a place counts for none`() {
        assertEquals(emptyList(), tierList(listOf(visit(place = null))).places)
    }

    @Test
    fun `AC-112 a tier lists the higher average first then more visits then the order of the places`() {
        val entries =
            visits(gym, 8, 8, 8) +
                visits(friends, 8, 8, 8) +
                visits(work, 8, 8, 8, 8) +
                visits(home, 8, 8, 8) +
                visits(station, 9, 8, 8)

        val list = tierList(entries, own = listOf(gym, station))

        assertEquals(listOf(station, work, home, friends, gym), list.tiers.getValue(Tier.A).map { it.place })
    }

    @Test
    fun `AC-112 fewer than three visits get no rank and two stand before one`() {
        val entries = visits(home, 10) + visits(work, 2, 2) + visits(friends, 10) + visits(gym, 6, 6)

        val list = tierList(entries, own = listOf(gym))

        assertEquals(listOf(work, gym, home, friends), list.unranked.map { it.place })
        assertEquals(listOf(null, null, null, null), list.unranked.map { it.tier })
        assertEquals(true, list.tiers.values.all { it.isEmpty() })
    }

    @Test
    fun `AC-112 equal own places keep the order they were added in with and without a rank`() {
        // Added against the order of their names, and the entries the other way round.
        val zoo = own("Zoo")
        val attic = own("Attic")
        val yard = own("Yard")
        val barn = own("Barn")
        val entries = visits(barn, 8) + visits(yard, 8) + visits(attic, 8, 8, 8) + visits(zoo, 8, 8, 8)

        val list = tierList(entries, own = listOf(zoo, attic, yard, barn))

        assertEquals(listOf(zoo, attic), list.tiers.getValue(Tier.A).map { it.place })
        assertEquals(listOf(yard, barn), list.unranked.map { it.place })
    }

    @Test
    fun `AC-113 what most visits were wins over what stands earlier in the order`() {
        val entries =
            listOf(
                visit(home, at = "2026-12-07T08:00", kinds = setOf(EntryKind.EASY)),
                visit(home, at = "2026-12-06T23:00", kinds = setOf(EntryKind.HARD)),
                visit(home, at = "2026-12-05T23:30", kinds = setOf(EntryKind.HARD)),
            )

        val place = tierList(entries).places.single()

        assertEquals(EntryKind.HARD, place.kind)
        assertEquals(TimeOfDay.NIGHT, place.time)
    }

    @Test
    fun `AC-113 the time of day is the one where the entry was made`() {
        // 23:00 in UTC, and 08:00 the next morning where it was made.
        val made = visit(home, at = "2026-12-07T23:00")
        val morning = LocalEntry(made.entry, LocalDateTime.parse("2026-12-08T08:00"))

        assertEquals(TimeOfDay.MORNING, tierList(listOf(morning)).places.single().time)
    }

    @Test
    fun `AC-113 a place tells its visits their average minutes and what most of them were`() {
        val entries =
            listOf(
                visit(home, at = "2026-12-07T08:00", minutes = 4, kinds = setOf(EntryKind.HARD, EntryKind.EASY)),
                visit(home, at = "2026-12-06T13:00", minutes = 5, kinds = setOf(EntryKind.HARD)),
                visit(home, at = "2026-12-05T19:00", kinds = setOf(EntryKind.EASY)),
                visit(home, at = "2026-12-04T19:30"),
            )

        val place = tierList(entries).places.single()

        assertEquals(4, place.visits)
        // 4.5 minutes, of the two visits that have them.
        assertEquals(5, place.minutes)
        // Easy and hard twice each: easy stands first.
        assertEquals(EntryKind.EASY, place.kind)
        assertEquals(TimeOfDay.EVENING, place.time)
    }

    @Test
    fun `AC-113 the earlier time of day wins and a place may have no minutes and no kind`() {
        val entries = listOf(visit(home, at = "2026-12-07T23:00"), visit(home, at = "2026-12-07T13:00"))

        val place = tierList(entries).places.single()

        assertNull(place.minutes)
        assertNull(place.kind)
        assertEquals(TimeOfDay.NOON, place.time)
    }

    @Test
    fun `AC-113 the first place is shown until another one is tapped`() {
        val list = tierList(visits(home, 4, 4, 4) + visits(work, 10, 10, 10) + visits(friends, 10))

        assertEquals(work, list.shown(null)?.place)
        assertEquals(friends, list.shown(friends)?.place)
        // A place that isn't listed any more.
        assertEquals(work, list.shown(gym)?.place)
    }

    @Test
    fun `AC-95 AC-112 an own place stays itself under a new name`() {
        val renamed = gym.copy(name = name("Pool"))
        val entries = visits(gym, 8, 8) + visits(renamed, 8)

        val list = tierList(entries, own = listOf(renamed))

        assertEquals(listOf(renamed), list.places.map { it.place })
        assertEquals(3, list.places.single().visits)
    }

    private fun tierList(
        entries: List<LocalEntry>,
        own: List<Place.Own> = emptyList(),
    ) = TierList.of(entries, own)

    private fun name(text: String) = checkNotNull(PlaceName.of(text))

    private fun own(text: String) = Place.Own(Uuid.random(), name(text))

    private fun visits(
        place: Place,
        vararg halves: Int,
    ) = halves.map { visit(place, halves = it) }

    private fun visit(
        place: Place?,
        halves: Int = 6,
        at: String = "2026-12-07T09:00",
        minutes: Int? = null,
        kinds: Set<EntryKind> = emptySet(),
    ): LocalEntry {
        val local = LocalDateTime.parse(at)
        val instant = local.toInstant(TimeZone.UTC)
        val entry =
            BowelEntry(
                id = Uuid.random(),
                occurredAt = instant,
                timeZoneId = "UTC",
                rating = checkNotNull(Rating.ofHalfPoints(halves)),
                kinds = kinds,
                stoolType = null,
                minutes = minutes?.let { checkNotNull(Minutes.of(it)) },
                place = place,
                pay = null,
                location = null,
                description = EntryDescription.EMPTY,
                createdAt = instant,
                updatedAt = instant,
            )
        return LocalEntry(entry, local)
    }
}
