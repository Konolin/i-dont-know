package com.konolin.idontknow.addons.boweltracker.domain.stats

import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.EntryDescription
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Minutes
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.domain.StoolType
import com.konolin.idontknow.addons.boweltracker.domain.TimeOfDay
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** A Monday morning. */
private const val MONDAY = "2026-12-07T08:00"

@OptIn(ExperimentalUuidApi::class)
class AllTimeStatsTest {
    @Test
    fun `AC-105 there are no cards without entries`() {
        assertNull(AllTimeStats.of(emptyList()))
    }

    @Test
    fun `AC-105 one entry without minutes or kinds or a type shows no card for them`() {
        val stats = stats(entry(rating = 10))

        assertNull(stats.timeSat)
        assertNull(stats.paper)
        assertNull(stats.kinds)
        assertNull(stats.types)
        assertNull(stats.records.longest)
        assertNull(stats.records.fastest)
        assertEquals(DayOfWeek.MONDAY, stats.weekdays.busiest)
    }

    @Test
    fun `AC-105 the line about the time changes at 2 and 4 and 10 and 24 hours`() {
        fun line(minutes: Int): Int {
            val entries = List(minutes / 180) { entry(minutes = 180) }
            val rest = listOfNotNull((minutes % 180).takeIf { it > 0 }?.let { entry(minutes = it) })
            val time = assertNotNull(stats(*(entries + rest).toTypedArray()).timeSat)
            assertEquals(minutes, time.minutes)
            return time.line
        }

        assertEquals(listOf(1, 2), listOf(line(119), line(120)))
        assertEquals(listOf(2, 3), listOf(line(239), line(240)))
        assertEquals(listOf(3, 4), listOf(line(599), line(600)))
        assertEquals(listOf(4, 5), listOf(line(1439), line(1440)))
    }

    @Test
    fun `AC-105 the paper card starts at half a roll and counts metres and ducks`() {
        assertNull(stats(entry(rating = 6)).paper)
        assertEquals(PaperUsed(5), stats(entry(rating = 5)).paper)

        // Ten and six tenths of a roll are 106 cm.
        val paper = assertNotNull(stats(*Array(10) { entry(rating = 0) }, entry(rating = 4)).paper)
        assertEquals(106, paper.tenthsOfARoll)
        assertEquals(11, paper.tenthsOfAMetre)
        assertEquals(13, paper.ducks)
        // Halves go up.
        assertEquals(1 to 1, PaperUsed(5).tenthsOfAMetre to PaperUsed(5).ducks)
        assertEquals(2, PaperUsed(12).ducks)
    }

    @Test
    fun `AC-105 of two equal times of day the earlier one is named`() {
        val times = stats(entry("2026-12-07T23:00"), entry("2026-12-07T13:00")).timesOfDay

        assertEquals(TimeOfDay.NOON, times.largest)
        assertEquals(listOf(0, 1, 0, 1), TimeOfDay.entries.map { times.counts[it] })
    }

    @Test
    fun `AC-105 no weekday is named if two are equal`() {
        val weekdays = stats(entry(MONDAY), entry("2026-12-08T08:00")).weekdays

        assertNull(weekdays.busiest)
        assertEquals(listOf(1, 1, 0, 0, 0, 0, 0), weekdays.counts)
    }

    @Test
    fun `AC-105 no stack of rolls is higher than eight`() {
        val eight = stats(*Array(8) { entry(MONDAY) }).weekdays
        assertEquals(1, eight.visitsPerRoll)

        val nine = stats(*Array(9) { entry(MONDAY) }, entry("2026-12-08T08:00")).weekdays
        assertEquals(2, nine.visitsPerRoll)
        // A started roll counts as a whole one.
        assertEquals(listOf(5, 1, 0, 0, 0, 0, 0), nine.rolls)

        assertEquals(3, stats(*Array(17) { entry(MONDAY) }).weekdays.visitsPerRoll)
    }

    @Test
    fun `AC-105 the five kinds picked most are listed and equal ones in the order of the app`() {
        val kinds =
            assertNotNull(
                stats(
                    entry(kinds = EntryKind.entries.toSet()),
                    entry(kinds = setOf(EntryKind.ROUND_TWO)),
                ).kinds,
            )

        assertEquals(
            listOf(EntryKind.ROUND_TWO, EntryKind.EASY, EntryKind.HARD, EntryKind.LONG, EntryKind.QUICK),
            kinds.top.map { it.kind },
        )
        assertEquals(listOf(2, 1, 1, 1, 1), kinds.top.map { it.entries })
    }

    @Test
    fun `AC-105 the signature move needs two entries with the same pair and only those two kinds`() {
        val pair = setOf(EntryKind.QUICK, EntryKind.EASY)
        assertNull(stats(entry(kinds = pair), entry(kinds = pair + EntryKind.HARD)).kinds?.signature)

        val later = setOf(EntryKind.SPICY, EntryKind.HARD)
        val entries = arrayOf(entry(kinds = later), entry(kinds = later), entry(kinds = pair), entry(kinds = pair))
        val kinds = assertNotNull(stats(*entries).kinds)
        assertEquals(Signature(EntryKind.EASY, EntryKind.QUICK, 2), kinds.signature)
    }

    @Test
    fun `AC-105 of two types picked as often the lower number is named`() {
        val types =
            assertNotNull(
                stats(entry(type = StoolType.SOUP), entry(type = StoolType.BAGUETTE), entry()).types,
            )

        assertEquals(StoolType.BAGUETTE, types.most)
        assertEquals(1 to 2, types.mostCount to types.looked)
        assertEquals(7, types.counts.size)
    }

    @Test
    fun `AC-105 the newest of equal records wins`() {
        // Newest first as the repository lists them.
        val records =
            stats(
                entry("2026-12-07T09:00", minutes = 5),
                entry("2026-12-06T09:00", minutes = 30),
                entry("2026-12-05T09:00", minutes = 5),
                entry("2026-12-04T09:00", minutes = 30),
            ).records

        assertEquals(
            6,
            records.longest
                ?.at
                ?.date
                ?.day,
        )
        assertEquals(
            7,
            records.fastest
                ?.at
                ?.date
                ?.day,
        )
    }

    @Test
    fun `AC-105 the strangest hour is the one closest to 3 between midnight and 5`() {
        assertNull(stats(entry("2026-12-07T05:00"), entry("2026-12-06T23:59")).records.strangestHour)

        val records = stats(entry("2026-12-07T04:59"), entry("2026-12-06T01:30"), entry("2026-12-05T00:00")).records
        assertEquals(
            6,
            records.strangestHour
                ?.at
                ?.date
                ?.day,
        )
    }

    @Test
    fun `AC-105 the strangest hour counts the minutes and lasts until 4 59`() {
        assertEquals(59, strangest("2026-12-07T04:59")?.minute)
        // Ten minutes from 3 is stranger than half an hour from it.
        assertEquals(6, strangest("2026-12-07T03:30", "2026-12-06T02:50")?.day)
        assertEquals(6, strangest("2026-12-07T02:30", "2026-12-06T03:05")?.day)
        // Also when the closer one is the newer one.
        assertEquals(7, strangest("2026-12-07T03:05", "2026-12-06T02:30")?.day)
        assertEquals(6, strangest("2026-12-07T00:30", "2026-12-06T04:20")?.day)
    }

    private fun strangest(vararg newestFirst: String): LocalDateTime? =
        stats(*newestFirst.map { entry(it) }.toTypedArray()).records.strangestHour?.at

    @Test
    fun `AC-105 the average rating is rounded halves up to a decimal and to a half point`() {
        // 3 and 3 and 3 and 3 and 3 and 2 and a half.
        val records = stats(*Array(5) { entry(rating = 6) }, entry(rating = 5)).records
        assertEquals(29, records.averageTenths)
        assertEquals(Rating.ofHalfPoints(6), records.averageRating)

        // 1 and a half and 1 average 1.25 which shows as 1.3 and counts as 1 and a half.
        val halves = stats(entry(rating = 3), entry(rating = 2)).records
        assertEquals(13, halves.averageTenths)
        assertEquals(Rating.ofHalfPoints(3), halves.averageRating)
    }

    private fun stats(vararg entries: LocalEntry) = assertNotNull(AllTimeStats.of(entries.toList()))

    private fun entry(
        at: String = MONDAY,
        rating: Int = 6,
        kinds: Set<EntryKind> = emptySet(),
        type: StoolType? = null,
        minutes: Int? = null,
    ): LocalEntry {
        val local = LocalDateTime.parse(at)
        val instant = local.toInstant(TimeZone.UTC)
        val entry =
            BowelEntry(
                id = Uuid.random(),
                occurredAt = instant,
                timeZoneId = "UTC",
                rating = checkNotNull(Rating.ofHalfPoints(rating)),
                kinds = kinds,
                stoolType = type,
                minutes = minutes?.let { checkNotNull(Minutes.of(it)) },
                place = null,
                pay = null,
                location = null,
                description = EntryDescription.EMPTY,
                createdAt = instant,
                updatedAt = instant,
            )
        return LocalEntry(entry, local)
    }
}
