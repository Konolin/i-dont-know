package com.konolin.idontknow.addons.leavinghome.data

import com.konolin.idontknow.addons.leavinghome.LeavingHomeUnderTest
import com.konolin.idontknow.addons.leavinghome.domain.EndedCheck
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.listedAt
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.uuid.Uuid

/** A thing of the starter lists, whose ids are the same on every phone (AC-8). */
private fun starter(number: Int): Uuid = Uuid.parse("00000000-0000-4000-8000-00000000$number")

private val EVERYDAY = starter(1000)
private val AWAY = starter(2000)
private val OVEN = starter(1001)
private val FRIDGE = starter(2001)

private suspend fun LeavingHomeUnderTest.all(): List<EndedCheck> =
    assertIs<Outcome.Success<List<EndedCheck>>>(history.all.first()).value

/** Leaves with the Everyday list, with the oven ticked and proof of it. */
private suspend fun LeavingHomeUnderTest.leftWithProof(): Uuid {
    assertNull(checks.tick(EVERYDAY, OVEN))
    assertNull(endings.leave(EVERYDAY))
    val id = all().first().id
    // No screen takes photos yet, so the row is written as the entity has it.
    sql(
        "INSERT INTO leaving_proof (id, checkItemId, type, fileName, takenAt, createdAt, updatedAt) " +
            "SELECT lower(hex(randomblob(16))), id, 'photo', 'test-file', 0, 0, 0 FROM leaving_check_item " +
            "WHERE checkId = '$id' AND itemId = '$OVEN'",
    )
    return id
}

private suspend fun LeavingHomeUnderTest.deletedIds(): List<String> =
    column("SELECT id FROM deleted_record ORDER BY id")

private suspend fun LeavingHomeUnderTest.deletions(): List<String> =
    column("SELECT id || ' ' || deletedAt FROM deleted_record ORDER BY id")

private suspend fun LeavingHomeUnderTest.itemIds(checkId: Uuid): List<String> =
    column("SELECT id FROM leaving_check_item WHERE checkId = '$checkId'")

private suspend fun LeavingHomeUnderTest.exportedCheckIds(): List<String> =
    exported().getValue("checks").jsonArray.map {
        it.jsonObject
            .getValue("id")
            .jsonPrimitive.content
    }

/** The earlier checks and deleting one, on a real database (004 T8). */
class HistoryStorageTest {
    @Test
    fun `AC-63 the history has the finished and closed checks newest first and no open one`() =
        storageTest {
            lists.ensureStarterLists()
            assertEquals(emptyList(), all())
            checks.tick(AWAY, FRIDGE)
            clock.time = NOW + 1.hours
            // Leaving with another list closes the check that was open (AC-40).
            assertNull(endings.leave(EVERYDAY))
            clock.time = NOW + 2.hours
            assertNull(endings.leave(EVERYDAY))
            clock.time = NOW + 3.hours
            checks.tick(EVERYDAY, OVEN)

            val all = all()

            assertEquals(listOf(NOW + 2.hours, NOW + 1.hours, NOW), all.map { it.listedAt })
            assertEquals(listOf(false, false, true), all.map { it.isClosed })
        }

    @Test
    fun `AC-67 AC-121 deleting a check removes it with its things and proof and records their ids`() =
        storageTest {
            lists.ensureStarterLists()
            val kept = leftWithProof()
            clock.time = NOW + 1.hours
            val gone = leftWithProof()
            val things = itemIds(gone)
            val keptThings = itemIds(kept)
            assertEquals(7, things.size)

            assertNull(history.delete(gone))

            assertEquals(listOf(kept), all().map { it.id })
            assertEquals(keptThings, itemIds(kept))
            assertEquals(emptyList(), itemIds(gone))
            assertEquals(listOf("1"), column("SELECT COUNT(*) FROM leaving_proof"))
            assertEquals((things + gone.toString()).sorted(), deletedIds())
            assertEquals(listOf(kept.toString()), exportedCheckIds())
        }

    @Test
    fun `AC-110 AC-121 a delete that can't be stored whole removes nothing and says so`() =
        storageTest {
            lists.ensureStarterLists()
            val id = leftWithProof()
            val things = itemIds(id)
            sql("CREATE TRIGGER refuse BEFORE INSERT ON deleted_record BEGIN SELECT RAISE(ABORT, 'no'); END")

            assertEquals(LeavingHomeError.StorageFailed, history.delete(id))

            assertEquals(listOf(id), all().map { it.id })
            assertEquals(things, itemIds(id))
            assertEquals(listOf("1"), column("SELECT COUNT(*) FROM leaving_proof"))
            assertEquals(emptyList(), deletedIds())
        }

    @Test
    fun `AC-121 deleting a check that is gone records nothing`() =
        storageTest {
            lists.ensureStarterLists()
            assertNull(endings.leave(EVERYDAY))
            val id = all().single().id
            assertNull(history.delete(id))
            val recorded = deletions()
            clock.time = NOW + 1.hours

            assertNull(history.delete(id))

            // Also not the same ids again with a later time.
            assertEquals(recorded, deletions())
        }
}
