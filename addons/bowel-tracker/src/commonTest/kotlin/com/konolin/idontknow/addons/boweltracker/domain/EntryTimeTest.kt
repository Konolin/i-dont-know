package com.konolin.idontknow.addons.boweltracker.domain

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.Uuid

class EntryTimeTest {
    private val berlin = TimeZoneContext.System.get("Europe/Berlin")
    private val tokyo = TimeZoneContext.System.get("Asia/Tokyo")

    @Test
    fun `AC-3 an entry at two in the morning belongs to the night of that date`() {
        val local = entry("2026-12-08T01:00:00Z", "Europe/Berlin").localDateTime(berlin)

        assertEquals(LocalDateTime(2026, 12, 8, 2, 0), local)
        assertEquals(TimeOfDay.NIGHT, TimeOfDay.of(local.time))
    }

    @Test
    fun `AC-3 an entry keeps its own time after the phone travelled`() {
        val entry = entry("2026-12-07T09:30:00Z", "Europe/Berlin")

        assertEquals(LocalDateTime(2026, 12, 7, 10, 30), entry.localDateTime(deviceTimeZone = tokyo))
        assertEquals(berlin, entry.timeZone(deviceTimeZone = tokyo))
    }

    @Test
    fun `AC-45 an entry with a time zone the phone doesn't know is shown in the phone's own`() {
        listOf("Mars/Olympus", "").forEach { unknown ->
            val entry = entry("2026-12-07T09:30:00Z", unknown)

            assertEquals(tokyo, entry.timeZone(deviceTimeZone = tokyo), unknown)
            assertEquals(LocalDateTime(2026, 12, 7, 18, 30), entry.localDateTime(deviceTimeZone = tokyo), unknown)
        }
    }

    @Test
    fun `AC-14 a picked time is the moment that clocks in its time zone show it`() {
        assertEquals(Instant.parse("2026-12-07T09:30:00Z"), entryTime(LocalDateTime(2026, 12, 7, 10, 30), berlin))
        assertEquals(Instant.parse("2026-12-07T10:30:00Z"), entryTime(LocalDateTime(2026, 12, 7, 10, 30), TimeZone.UTC))
    }

    @Test
    fun `AC-14 a time that the clocks skipped moves forward by the length of the gap`() {
        // 02:00 became 03:00.
        assertEquals(Instant.parse("2026-03-29T01:30:00Z"), entryTime(LocalDateTime(2026, 3, 29, 2, 30), berlin))
        assertEquals(Instant.parse("2026-03-29T00:59:00Z"), entryTime(LocalDateTime(2026, 3, 29, 1, 59), berlin))
        assertEquals(Instant.parse("2026-03-29T01:00:00Z"), entryTime(LocalDateTime(2026, 3, 29, 3, 0), berlin))
    }

    @Test
    fun `AC-14 of a time that came twice the first one counts`() {
        // 03:00 became 02:00.
        assertEquals(Instant.parse("2026-10-25T00:30:00Z"), entryTime(LocalDateTime(2026, 10, 25, 2, 30), berlin))
        assertEquals(Instant.parse("2026-10-25T02:00:00Z"), entryTime(LocalDateTime(2026, 10, 25, 3, 0), berlin))
    }

    private fun entry(
        occurredAt: String,
        timeZoneId: String,
    ): BowelEntry {
        val time = Instant.parse(occurredAt)
        return BowelEntry(
            id = Uuid.parse("00000000-0000-0000-0000-000000000001"),
            occurredAt = time,
            timeZoneId = timeZoneId,
            rating = checkNotNull(Rating.ofHalfPoints(6)),
            kinds = emptySet(),
            stoolType = null,
            minutes = null,
            place = null,
            pay = null,
            location = null,
            description = EntryDescription.EMPTY,
            createdAt = time,
            updatedAt = time,
        )
    }
}
