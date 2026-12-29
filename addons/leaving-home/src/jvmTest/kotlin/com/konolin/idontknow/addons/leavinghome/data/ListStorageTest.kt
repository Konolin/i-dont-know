package com.konolin.idontknow.addons.leavinghome.data

import com.konolin.idontknow.addons.leavinghome.LeavingHomeUnderTest
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
import com.konolin.idontknow.addons.leavinghome.domain.ListName
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.StarterList
import com.konolin.idontknow.addons.leavinghome.endedCheck
import com.konolin.idontknow.core.addonapi.Exportable
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.Uuid

private val EVERYDAY = Uuid.parse("00000000-0000-4000-8000-000000001000")
private val AWAY = Uuid.parse("00000000-0000-4000-8000-000000002000")
private val NAMES = mapOf(StarterList.EVERYDAY to "Test everyday", StarterList.AWAY to "Test away")

private val REMINDER = testId(11)
private val OTHER_REMINDER = testId(12)
private val OPEN_CHECK = testId(13)
private val OPEN_ITEM = testId(14)
private val ENDED_CHECK = testId(15)
private val ENDED_ITEM = testId(16)

class ListStorageTest {
    @Test
    fun `AC-16 a new list can't have the name another list shows, whatever its capitals`() =
        storageTest {
            lists.ensureStarterLists()
            assertIs<Outcome.Success<Uuid>>(lists.add(name("Test gym"), NAMES))

            for (taken in listOf("TEST GYM", "test EVERYDAY", "  Test away ")) {
                assertEquals(Outcome.Failure(LeavingHomeError.NameTaken), lists.add(name(taken), NAMES), taken)
            }

            assertEquals(listOf(null, null, "Test gym"), stored().map { it.name })
        }

    @Test
    fun `AC-16 a list may be renamed to its own name, and a renamed starter list frees its name`() =
        storageTest {
            lists.ensureStarterLists()

            assertNull(lists.rename(EVERYDAY, name("TEST EVERYDAY"), NAMES))
            assertEquals(LeavingHomeError.NameTaken, lists.rename(AWAY, name("test everyday"), NAMES))
            assertNull(lists.rename(EVERYDAY, name("Test work"), NAMES))
            assertNull(lists.rename(AWAY, name("Test everyday"), NAMES))

            assertEquals(listOf("Test work", "Test everyday"), stored().map { it.name })
            // A renamed starter list is still that starter list.
            val shown = assertIs<Outcome.Success<List<LeavingList>>>(lists.lists.first()).value
            assertEquals(
                listOf("Test work" to StarterList.EVERYDAY, "Test everyday" to StarterList.AWAY),
                shown.map { it.name to it.starter },
            )
        }

    @Test
    fun `AC-119 a starter list renamed to the name it has stays untouched`() =
        storageTest {
            lists.ensureStarterLists()

            assertNull(lists.rename(EVERYDAY, name("Test everyday"), NAMES))

            assertEquals(Exportable.NOTHING, data.exportable())
        }

    @Test
    fun `AC-17 the tenth list is added and the eleventh isn't`() =
        storageTest {
            lists.ensureStarterLists()
            repeat(8) { assertIs<Outcome.Success<Uuid>>(lists.add(name("Test list $it"), NAMES)) }

            assertEquals(Outcome.Failure(LeavingHomeError.TooManyLists), lists.add(name("Test list 8"), NAMES))

            assertEquals(10, stored().size)
        }

    @Test
    fun `AC-18 deleting a list takes its things, reminders and open check, and keeps earlier checks`() =
        storageTest {
            fill()

            assertNull(lists.delete(EVERYDAY))

            assertEquals(listOf(AWAY), stored().map { it.id })
            assertEquals(listOf("$AWAY"), column("SELECT DISTINCT listId FROM leaving_item WHERE listId IS NOT NULL"))
            // The remembered setup belongs to no list.
            assertEquals(listOf("hob"), column("SELECT catalogCode FROM leaving_item WHERE listId IS NULL"))
            assertEquals(listOf("$OTHER_REMINDER"), column("SELECT id FROM leaving_reminder"))
            assertEquals(listOf("$ENDED_CHECK"), column("SELECT id FROM leaving_check"))
            assertEquals(listOf("$ENDED_ITEM"), column("SELECT id FROM leaving_check_item"))
            assertEquals(listOf("$ENDED_ITEM"), column("SELECT checkItemId FROM leaving_proof"))
        }

    @Test
    fun `AC-121 deleting a list records the list, its things and reminders, and nothing unexported`() =
        storageTest {
            fill()
            val things = column("SELECT id FROM leaving_item WHERE listId = '$EVERYDAY'").map(Uuid::parse)
            val alreadyRecorded = deletedRecords().keys

            lists.delete(EVERYDAY)

            // Neither the open check nor its item: they were never exported.
            assertEquals(
                alreadyRecorded + things + EVERYDAY + REMINDER,
                deletedRecords().keys,
            )
        }

    @Test
    fun `AC-121 with the clock set back each delete of a list is recorded after that record's last change`() =
        storageTest {
            fill()
            // Each changed at its own time: the list, a thing on it and its reminder.
            val oven = column("SELECT id FROM leaving_item WHERE listId = '$EVERYDAY' AND catalogCode = 'oven'")
            sql("UPDATE leaving_list SET updatedAt = ${(NOW + 1.days).toEpochMilliseconds()}")
            sql("UPDATE leaving_item SET updatedAt = ${(NOW + 2.days).toEpochMilliseconds()}")
            sql("UPDATE leaving_reminder SET updatedAt = ${(NOW + 3.days).toEpochMilliseconds()}")
            clock.time = NOW - 1.days

            lists.delete(EVERYDAY)

            val deleted = deletedRecords()
            assertEquals(NOW + 1.days + 1.milliseconds, deleted.getValue(EVERYDAY))
            assertEquals(NOW + 2.days + 1.milliseconds, deleted.getValue(Uuid.parse(oven.single())))
            assertEquals(NOW + 3.days + 1.milliseconds, deleted.getValue(REMINDER))
        }

    @Test
    fun `AC-18 if the list itself can't be deleted, its things, reminders and open check all stay`() =
        storageTest {
            fill()
            val tables =
                listOf("leaving_list", "leaving_item", "leaving_reminder", "leaving_check", "leaving_check_item")

            suspend fun ids() = (tables + "leaving_proof" + "deleted_record").map { column("SELECT id FROM $it") }
            val before = ids()
            sql("CREATE TRIGGER refuse BEFORE DELETE ON leaving_list BEGIN SELECT RAISE(ABORT, 'refused'); END")

            assertEquals(LeavingHomeError.StorageFailed, lists.delete(EVERYDAY))

            assertEquals(before, ids())
        }

    /**
     * The starter lists with a remembered setup, a reminder for each list, and for everyday an open check and an ended
     * one, each with one item and a photo.
     */
    private suspend fun LeavingHomeUnderTest.fill() {
        lists.ensureStarterLists()
        val hob = column("SELECT id FROM leaving_item WHERE listId = '$EVERYDAY' AND catalogCode = 'hob'")
        items.remove(Uuid.parse(hob.single()))
        database.write { rows ->
            rows.reminders().insert(reminder(REMINDER, EVERYDAY))
            rows.reminders().insert(reminder(OTHER_REMINDER, AWAY))
            rows.checks().insertCheck(endedCheck(NOW).copy(id = OPEN_CHECK, listId = EVERYDAY, endedAt = null))
            rows.checks().insertCheck(endedCheck(NOW).copy(id = ENDED_CHECK, listId = EVERYDAY))
            rows.checks().insertItem(checkItem(OPEN_ITEM, OPEN_CHECK))
            rows.checks().insertItem(checkItem(ENDED_ITEM, ENDED_CHECK))
        }
        listOf(testId(17) to OPEN_ITEM, testId(18) to ENDED_ITEM).forEach { (proof, item) ->
            sql(
                "INSERT INTO leaving_proof (id, checkItemId, type, fileName, takenAt, createdAt, updatedAt) " +
                    "VALUES ('$proof', '$item', 'PHOTO', 'test-proof-file', 0, 0, 0)",
            )
        }
    }

    private suspend fun LeavingHomeUnderTest.stored(): List<ListEntity> =
        database.read(emptyList()) { it.lists().lists() }

    private suspend fun LeavingHomeUnderTest.deletedRecords() =
        database.read(emptyList()) { it.deletedRecords().all() }.associate { it.id to it.deletedAt }

    private fun name(text: String): ListName = checkNotNull(ListName.of(text))

    private fun reminder(
        id: Uuid,
        listId: Uuid,
    ) = ReminderEntity(
        id = id,
        isWeekly = true,
        date = null,
        days = 1,
        leavingMinute = 480,
        minutesBefore = 10,
        listId = listId,
        enabled = true,
        lastShownOn = null,
        putOffUntil = null,
        createdAt = NOW,
        updatedAt = NOW,
    )

    private fun checkItem(
        id: Uuid,
        checkId: Uuid,
    ) = CheckItemEntity(
        id = id,
        checkId = checkId,
        itemId = testId(19),
        catalogCode = "oven",
        ownId = null,
        isTake = false,
        position = 0,
        tickedAt = null,
        tickedState = null,
        skipped = false,
        note = null,
        name = null,
        picture = null,
        kind = null,
        wordReady = null,
        wordOther = null,
        temperature = null,
        state = null,
        roomCode = null,
        roomText = null,
        createdAt = NOW,
        updatedAt = NOW,
    )
}
