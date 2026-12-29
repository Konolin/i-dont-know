package com.konolin.idontknow.addons.boweltracker.data

import com.konolin.idontknow.addons.boweltracker.BowelTrackerUnderTest
import com.konolin.idontknow.core.addonapi.TodayStatus
import kotlinx.datetime.TimeZoneContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

/** AC-53: only the day of the phone's own time zone counts. */
class TodayStorageTest {
    @Test
    fun `AC-53 west of UTC the day starts and ends at local midnight`() =
        assertDayBoundaries(
            zone = "America/New_York",
            now = "2026-01-15T17:00:00Z",
            start = "2026-01-15T05:00:00Z",
            end = "2026-01-16T05:00:00Z",
        )

    @Test
    fun `AC-53 east of UTC the day starts and ends at local midnight`() =
        assertDayBoundaries(
            zone = "Asia/Tokyo",
            now = "2026-01-15T03:00:00Z",
            start = "2026-01-14T15:00:00Z",
            end = "2026-01-15T15:00:00Z",
        )

    @Test
    fun `AC-53 the day the clocks go forward has 23 hours`() =
        assertDayBoundaries(
            zone = "Europe/Berlin",
            now = "2026-03-29T10:00:00Z",
            start = "2026-03-28T23:00:00Z",
            end = "2026-03-29T22:00:00Z",
        )

    @Test
    fun `AC-53 the day the clocks go back has 25 hours`() =
        assertDayBoundaries(
            zone = "Europe/Berlin",
            now = "2026-10-25T10:00:00Z",
            start = "2026-10-24T22:00:00Z",
            end = "2026-10-25T23:00:00Z",
        )

    @Test
    fun `AC-53 asking about an unused addon answers not yet and makes no file`() =
        storageTest {
            assertEquals(TodayStatus.NotYet, today("Asia/Tokyo"))
            assertEquals(emptySet(), files())
        }

    private fun assertDayBoundaries(
        zone: String,
        now: String,
        start: String,
        end: String,
    ) = storageTest {
        val first = Instant.parse(start)
        val last = Instant.parse(end) - 1.milliseconds
        clock.time = Instant.parse(now)

        addEntry(draft(occurredAt = first - 1.milliseconds))
        addEntry(draft(occurredAt = Instant.parse(end)))
        assertEquals(TodayStatus.NotYet, today(zone), "both neighbours of the day")

        addEntry(draft(occurredAt = first))
        assertEquals(TodayStatus.Done(first), today(zone), "the first moment of the day")

        addEntry(draft(occurredAt = last))
        assertEquals(TodayStatus.Done(last), today(zone), "the last moment of the day is the latest")
    }

    private suspend fun BowelTrackerUnderTest.today(zone: String): TodayStatus =
        BowelTrackerAddonData(database, clock, { TimeZoneContext.System.get(zone) }, log).today()
}
