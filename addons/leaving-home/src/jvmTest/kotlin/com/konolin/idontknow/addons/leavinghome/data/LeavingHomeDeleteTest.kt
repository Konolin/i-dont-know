package com.konolin.idontknow.addons.leavinghome.data

import com.konolin.idontknow.addons.leavinghome.LeavingHomeUnderTest
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.endedCheck
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val CHECK = testId(1)
private val ITEM = testId(2)
private val KEPT_CHECK = testId(4)
private val KEPT_ITEM = testId(5)

class LeavingHomeDeleteTest {
    @Test
    fun `AC-121 deleting a check removes it with its item and proof, and records the check and the item`() =
        storageTest {
            addCheck(CHECK, ITEM, proof = testId(3), checkChanged = NOW - 2.hours, itemChanged = NOW - 1.hours)
            addCheck(KEPT_CHECK, KEPT_ITEM, proof = testId(6), checkChanged = NOW, itemChanged = NOW)

            assertNull(history.delete(CHECK))

            assertEquals(listOf(KEPT_CHECK.toString()), column("SELECT id FROM leaving_check"))
            assertEquals(listOf(KEPT_ITEM.toString()), column("SELECT id FROM leaving_check_item"))
            assertEquals(listOf(testId(6).toString()), column("SELECT id FROM leaving_proof"))
            assertEquals(mapOf(CHECK to NOW, ITEM to NOW), deletedAt())
        }

    @Test
    fun `AC-121 with the clock set back each delete time is still after the record's last change`() =
        storageTest {
            // The item changed after the check, so its own change counts, not the check's.
            addCheck(CHECK, ITEM, proof = testId(3), checkChanged = NOW + 1.hours, itemChanged = NOW + 2.hours)
            clock.time = NOW - 1.days

            assertNull(history.delete(CHECK))

            val deleted = deletedAt()
            assertAfter(NOW + 1.hours, deleted.getValue(CHECK))
            assertAfter(NOW + 2.hours, deleted.getValue(ITEM))
        }

    @Test
    fun `AC-121 a delete in the millisecond of the last change is recorded one millisecond later`() =
        storageTest {
            addCheck(CHECK, ITEM, proof = testId(3), checkChanged = NOW, itemChanged = NOW)

            assertNull(history.delete(CHECK))

            assertEquals(mapOf(CHECK to NOW + 1.milliseconds, ITEM to NOW + 1.milliseconds), deletedAt())
        }

    @Test
    fun `AC-121 if the delete can't be recorded, the check, its item and its proof all stay`() =
        storageTest {
            addCheck(CHECK, ITEM, proof = testId(3), checkChanged = NOW, itemChanged = NOW)
            sql("CREATE TRIGGER refuse BEFORE INSERT ON deleted_record BEGIN SELECT RAISE(ABORT, 'refused'); END")

            assertEquals(LeavingHomeError.StorageFailed, history.delete(CHECK))

            assertEquals(listOf(CHECK.toString()), column("SELECT id FROM leaving_check"))
            assertEquals(listOf(ITEM.toString()), column("SELECT id FROM leaving_check_item"))
            assertEquals(listOf(testId(3).toString()), column("SELECT id FROM leaving_proof"))
        }
}

/** A finished check with one item, which has one photo. */
private suspend fun LeavingHomeUnderTest.addCheck(
    check: Uuid,
    item: Uuid,
    proof: Uuid,
    checkChanged: Instant,
    itemChanged: Instant,
) {
    database.write { rows ->
        rows.checks().insertCheck(endedCheck(checkChanged).copy(id = check))
        rows.checks().insertItem(
            CheckItemEntity(
                id = item,
                checkId = check,
                itemId = Uuid.random(),
                catalogCode = "oven",
                ownId = null,
                isTake = false,
                position = 0,
                tickedAt = itemChanged,
                tickedState = "OFF",
                skipped = false,
                note = "Test note",
                name = null,
                picture = "oven",
                kind = "ON_OFF",
                wordReady = null,
                wordOther = null,
                temperature = null,
                state = "OFF",
                roomCode = "KITCHEN",
                roomText = null,
                createdAt = itemChanged,
                updatedAt = itemChanged,
            ),
        )
    }
    sql(
        "INSERT INTO leaving_proof (id, checkItemId, type, fileName, takenAt, createdAt, updatedAt) " +
            "VALUES ('$proof', '$item', 'PHOTO', 'test-proof-file', 0, 0, 0)",
    )
}

private suspend fun LeavingHomeUnderTest.deletedAt(): Map<Uuid, Instant> =
    database.read(emptyList()) { it.deletedRecords().all() }.associate { it.id to it.deletedAt }

private fun assertAfter(
    lastChange: Instant,
    deletedAt: Instant,
) = assertTrue(deletedAt >= lastChange + 1.milliseconds, "Deleted at $deletedAt, last changed at $lastChange")
