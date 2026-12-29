package com.konolin.idontknow.addons.boweltracker.data

import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.BowelTrackerError
import com.konolin.idontknow.addons.boweltracker.domain.EntryDescription
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.EntryLocation
import com.konolin.idontknow.addons.boweltracker.domain.Minutes
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.StoolType
import com.konolin.idontknow.core.storage.DeletedRecordEntity
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

class EntryStorageTest {
    @Test
    fun `AC-1 entries are newest first by entry time and then by creation time`() =
        storageTest {
            // Added so that neither the order of adding nor the order of creation is the expected one.
            clock.time = NOW + 3.minutes
            val older = addEntry(draft(occurredAt = NOW - 1.hours))
            clock.time = NOW + 1.minutes
            val createdFirst = addEntry(draft(occurredAt = NOW))
            clock.time = NOW + 2.minutes
            val createdSecond = addEntry(draft(occurredAt = NOW))
            clock.time = NOW
            val newer = addEntry(draft(occurredAt = NOW + 1.hours))

            assertEquals(listOf(newer, createdSecond, createdFirst, older), listed().map { it.id })
        }

    @Test
    fun `AC-1 entries of the same time are listed by creation time whatever their ids`() =
        storageTest {
            // The ids are random, so with this many the right order can't be luck.
            val created =
                (1..8).map { minute ->
                    clock.time = NOW + minute.minutes
                    addEntry(draft(occurredAt = NOW))
                }

            assertEquals(created.reversed(), listed().map { it.id })
        }

    @Test
    fun `AC-1 without entries the list is empty and listing creates no file`() =
        storageTest {
            assertEquals(emptyList(), listed())
            assertEquals(emptySet(), files())
        }

    @Test
    fun `an entry with every field filled in comes back unchanged`() =
        storageTest {
            val gym = addPlace("Test gym")
            val full =
                EntryDraft(
                    occurredAt = NOW - 2.hours,
                    rating = rating(7),
                    kinds = setOf(EntryKind.ROUND_TWO, EntryKind.HARD),
                    stoolType = StoolType.SOUP,
                    minutes = Minutes.of(180),
                    place = gym,
                    location = EntryLocation.of(latitude = -10.5, longitude = 20.25, accuracyMeters = 5.0),
                    description = checkNotNull(EntryDescription.of("Test note 💩,\nsecond line 'quoted'")),
                )

            val id = addEntry(full)

            assertEquals(
                BowelEntry(
                    id = id,
                    occurredAt = NOW - 2.hours,
                    timeZoneId = "Europe/Berlin",
                    rating = rating(7),
                    kinds = setOf(EntryKind.HARD, EntryKind.ROUND_TWO),
                    stoolType = StoolType.SOUP,
                    minutes = Minutes.of(180),
                    place = gym,
                    pay = null,
                    location = EntryLocation.of(-10.5, 20.25, 5.0),
                    description = checkNotNull(EntryDescription.of("Test note 💩,\nsecond line 'quoted'")),
                    createdAt = NOW,
                    updatedAt = NOW,
                ),
                entry(id),
            )
        }

    @Test
    fun `AC-25 an edit keeps the time zone, the creation time and the id`() =
        storageTest {
            val id = addEntry(draft(place = AT_HOME))
            clock.time = NOW + 1.hours

            val changed = draft(occurredAt = NOW - 3.hours, place = AT_WORK, halfPoints = 1)
            assertNull(entries.update(id, changed))

            val stored = listed().single()
            assertEquals(id, stored.id)
            assertEquals("Europe/Berlin", stored.timeZoneId)
            assertEquals(NOW, stored.createdAt)
            assertEquals(NOW + 1.hours, stored.updatedAt)
            assertEquals(NOW - 3.hours, stored.occurredAt)
            assertEquals(rating(1), stored.rating)
            assertEquals(AT_WORK, stored.place)
        }

    @Test
    fun `AC-25 an edit after the clock was set back is 1 ms later than the one before`() =
        storageTest {
            val id = addEntry()
            clock.time = NOW - 5.hours

            assertNull(entries.update(id, draft(halfPoints = 2)))
            assertEquals(NOW + 1.milliseconds, entry(id).updatedAt)
            assertNull(entries.update(id, draft(halfPoints = 3)))
            assertEquals(NOW + 2.milliseconds, entry(id).updatedAt)
        }

    @Test
    fun `AC-25 updating a deleted entry is NotFound and doesn't bring it back`() =
        storageTest {
            val id = addEntry()
            assertNull(entries.delete(id))

            assertEquals(BowelTrackerError.NotFound, entries.update(id, draft(halfPoints = 2)))
            assertEquals(emptyList(), listed())
        }

    @Test
    fun `AC-40 a delete leaves only the id and the time of the delete`() =
        storageTest {
            val id = addEntry()
            val kept = addEntry()
            clock.time = NOW + 1.hours

            assertNull(entries.delete(id))

            assertEquals(listOf(kept), listed().map { it.id })
            assertEquals(listOf(DeletedRecordEntity(id, NOW + 1.hours)), deletedRecords())
        }

    @Test
    fun `AC-40 a delete after the clock was set back is 1 ms later than the last change`() =
        storageTest {
            val id = addEntry()
            clock.time = NOW + 1.hours
            assertNull(entries.update(id, draft(halfPoints = 2)))
            clock.time = NOW - 1.hours

            assertNull(entries.delete(id))

            assertEquals(listOf(DeletedRecordEntity(id, NOW + 1.hours + 1.milliseconds)), deletedRecords())
        }

    @Test
    fun `AC-40 deleting an entry that is gone does nothing`() =
        storageTest {
            val id = addEntry()
            assertNull(entries.delete(id))
            clock.time = NOW + 1.hours

            assertNull(entries.delete(id))

            // 1 ms after the entry's last change, which was at this same moment.
            assertEquals(listOf(DeletedRecordEntity(id, NOW + 1.milliseconds)), deletedRecords())
        }

    @Test
    fun `AC-40 a delete that can't record the id leaves the entry`() =
        storageTest {
            val id = addEntry()
            changeFile(
                "CREATE TRIGGER refuse BEFORE INSERT ON deleted_record BEGIN SELECT RAISE(ABORT, 'refused'); END",
            )

            assertEquals(BowelTrackerError.StorageFailed, entries.delete(id))

            assertEquals(listOf(id), listed().map { it.id })
            assertEquals(emptyList(), deletedRecords())
        }

    @Test
    fun `an entry can't be added with an own place that was deleted`() =
        storageTest {
            val gone = addPlace("Test gym")
            assertNull(places.delete(gone.id))

            val result = entries.add(draft(place = gone), TimeZone.UTC)

            assertEquals(Outcome.Failure(BowelTrackerError.NotFound), result)
            assertEquals(emptyList(), listed())
        }

    @Test
    fun `AC-25 an entry can't be moved to an own place that was deleted`() =
        storageTest {
            val gone = addPlace("Test gym")
            assertNull(places.delete(gone.id))
            val id = addEntry(draft(place = AT_HOME))
            val before = entry(id)

            assertEquals(BowelTrackerError.NotFound, entries.update(id, draft(place = gone, halfPoints = 2)))

            assertEquals(before, entry(id))
        }
}
