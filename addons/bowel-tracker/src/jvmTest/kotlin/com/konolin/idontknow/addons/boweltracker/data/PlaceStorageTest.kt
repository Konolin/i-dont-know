package com.konolin.idontknow.addons.boweltracker.data

import com.konolin.idontknow.addons.boweltracker.domain.BowelTrackerError
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.uuid.Uuid

/** AC-94 and AC-95: adding and renaming the user's own places. */
class PlaceStorageTest {
    @Test
    fun `AC-94 places are listed in the order they were added`() =
        storageTest {
            assertEquals(emptyList(), listedPlaces())
            val added =
                listOf("Test C", "Test A", "Test B").mapIndexed { index, name ->
                    clock.time = NOW + index.minutes
                    addPlace(name)
                }

            assertEquals(added, listedPlaces())
        }

    @Test
    fun `AC-19 a place added after the clock was set back is still listed last`() =
        storageTest {
            val first = addPlace("Test gym")
            clock.time = NOW - 1.hours
            val second = addPlace("Test pool")

            assertEquals(listOf(first, second), listedPlaces())
        }

    @Test
    fun `AC-95 a rename shows on the entries of the place`() =
        storageTest {
            val place = addPlace("Test gym")
            val id = addEntry(draft(place = place))

            assertNull(places.rename(place.id, placeName("Test pool"), BUILT_IN_NAMES))

            assertEquals(listOf(place.copy(name = placeName("Test pool"))), listedPlaces())
            assertEquals(place.copy(name = placeName("Test pool")), entry(id).place)
        }

    @Test
    fun `AC-95 a place can be renamed to its own name in other capitals`() =
        storageTest {
            val place = addPlace("test gym")

            assertNull(places.rename(place.id, placeName("Test GYM"), BUILT_IN_NAMES))

            assertEquals("Test GYM", listedPlaces().single().name.value)
        }

    @Test
    fun `AC-95 a rename keeps the creation time and counts as later even with the clock set back`() =
        storageTest {
            val place = addPlace("Test gym")
            clock.time = NOW - 1.hours

            assertNull(places.rename(place.id, placeName("Test pool"), BUILT_IN_NAMES))

            val stored = checkNotNull(database.read(null) { it.places().find(place.id) })
            assertEquals(NOW, stored.createdAt)
            assertEquals(NOW + 1.milliseconds, stored.updatedAt)
        }

    @Test
    fun `AC-95 a name of another place or a built-in one is taken, whatever its capitals`() =
        storageTest {
            val gym = addPlace("Test gym")
            val pool = addPlace("Test pool")
            val taken = Outcome.Failure(BowelTrackerError.NameTaken)

            listOf("TEST GYM", "  test gym  ", "home", "WORK", "friend's HOME").forEach { name ->
                assertEquals(taken, places.add(placeName(name), BUILT_IN_NAMES), name)
                assertEquals(
                    BowelTrackerError.NameTaken,
                    places.rename(pool.id, placeName(name), BUILT_IN_NAMES),
                    name,
                )
            }

            assertEquals(setOf(gym, pool), listedPlaces().toSet())
        }

    @Test
    fun `AC-95 after 30 places no more can be added, but they can be renamed and replaced`() =
        storageTest {
            val added = (1..30).map { addPlace("Test place $it") }

            assertEquals(
                Outcome.Failure(BowelTrackerError.TooManyPlaces),
                places.add(placeName("Test place 31"), BUILT_IN_NAMES),
            )
            assertEquals(30, listedPlaces().size)
            assertNull(places.rename(added.first().id, placeName("Test renamed"), BUILT_IN_NAMES))

            assertNull(places.delete(added.last().id))
            addPlace("Test place 31")
            assertEquals(30, listedPlaces().size)
        }

    @Test
    fun `AC-95 renaming a place that is gone is NotFound and adds nothing`() =
        storageTest {
            val error = places.rename(Uuid.random(), placeName("Test gym"), BUILT_IN_NAMES)

            assertEquals(BowelTrackerError.NotFound, error)
            assertEquals(emptyList(), listedPlaces())
        }

    @Test
    fun `AC-95 a place that can't be stored is a failure and is not listed`() =
        storageTest {
            val gym = addPlace("Test gym")
            changeFile("CREATE TRIGGER refuse BEFORE INSERT ON bowel_place BEGIN SELECT RAISE(ABORT, 'refused'); END")

            assertEquals(
                Outcome.Failure(BowelTrackerError.StorageFailed),
                places.add(placeName("Test pool"), BUILT_IN_NAMES),
            )

            assertEquals(listOf(gym), listedPlaces())
            assertNotEquals(emptySet(), files())
        }
}
