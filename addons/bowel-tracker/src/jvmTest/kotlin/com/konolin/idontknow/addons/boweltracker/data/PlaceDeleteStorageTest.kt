package com.konolin.idontknow.addons.boweltracker.data

import com.konolin.idontknow.addons.boweltracker.domain.BowelTrackerError
import com.konolin.idontknow.core.storage.DeletedRecordEntity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.Uuid

class PlaceDeleteStorageTest {
    @Test
    fun `AC-108 deleting a place takes it off its entries only and records its id`() =
        storageTest {
            val gym = addPlace("Test gym")
            val pool = addPlace("Test pool")
            val first = addEntry(draft(place = gym))
            val second = addEntry(draft(place = gym))
            val atPool = addEntry(draft(place = pool))
            val atHome = addEntry(draft(place = AT_HOME))
            val untouched = listOf(entry(atPool), entry(atHome))
            val before = listOf(entry(first), entry(second))
            clock.time = NOW + 1.hours

            assertNull(places.delete(gym.id))

            assertEquals(listOf(pool), listedPlaces())
            assertEquals(
                before.map { it.copy(place = null, updatedAt = NOW + 1.hours) },
                listOf(entry(first), entry(second)),
            )
            assertEquals(untouched, listOf(entry(atPool), entry(atHome)))
            assertEquals(listOf(DeletedRecordEntity(gym.id, NOW + 1.hours)), deletedRecords())
        }

    @Test
    fun `AC-108 with the clock set back each changed row is 1 ms later than it was`() =
        storageTest {
            val gym = addPlace("Test gym")
            clock.time = NOW + 1.hours
            val id = addEntry(draft(place = gym))
            clock.time = NOW - 1.hours

            assertNull(places.delete(gym.id))

            assertEquals(NOW + 1.hours + 1.milliseconds, entry(id).updatedAt)
            assertEquals(listOf(DeletedRecordEntity(gym.id, NOW + 1.milliseconds)), deletedRecords())
        }

    @Test
    fun `AC-108 a place without entries can be deleted and deleting one that is gone does nothing`() =
        storageTest {
            val gym = addPlace("Test gym")

            assertNull(places.delete(gym.id))
            assertNull(places.delete(gym.id))
            assertNull(places.delete(Uuid.random()))

            assertEquals(emptyList(), listedPlaces())
            assertEquals(listOf(gym.id), deletedRecords().map { it.id })
        }

    @Test
    fun `AC-108 a delete that fails at its last step changes nothing`() =
        storageTest {
            val gym = addPlace("Test gym")
            val id = addEntry(draft(place = gym))
            val before = entry(id)
            clock.time = NOW + 1.hours
            changeFile(
                "CREATE TRIGGER refuse BEFORE INSERT ON deleted_record BEGIN SELECT RAISE(ABORT, 'refused'); END",
            )

            assertEquals(BowelTrackerError.StorageFailed, places.delete(gym.id))

            assertEquals(listOf(gym), listedPlaces())
            assertEquals(before, entry(id))
            assertEquals(emptyList(), deletedRecords())
        }
}
