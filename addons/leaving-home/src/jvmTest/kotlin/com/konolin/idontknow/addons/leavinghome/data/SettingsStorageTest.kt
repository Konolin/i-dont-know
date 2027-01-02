package com.konolin.idontknow.addons.leavinghome.data

import com.konolin.idontknow.addons.leavinghome.LeavingHomeUnderTest
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.Settings
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** A thing of the starter lists, whose ids are the same on every phone (AC-8). */
private fun starter(number: Int): Uuid = Uuid.parse("00000000-0000-4000-8000-00000000$number")

private val EVERYDAY = starter(1000)
private val AWAY = starter(2000)
private val OVEN = starter(1001)
private val FRIDGE = starter(2001)

private const val SETTINGS_ROWS = "SELECT COUNT(*) FROM leaving_settings"

private suspend fun LeavingHomeUnderTest.stored(): Settings =
    assertIs<Outcome.Success<Settings>>(settings.settings.first()).value

private suspend fun LeavingHomeUnderTest.endedIds(): List<String> =
    column("SELECT id FROM leaving_check WHERE endedAt IS NOT NULL ORDER BY endedAt, id")

private suspend fun LeavingHomeUnderTest.itemIds(checkId: String): List<String> =
    column("SELECT id FROM leaving_check_item WHERE checkId = '$checkId'")

private suspend fun LeavingHomeUnderTest.deletedIds(): List<String> =
    column("SELECT id FROM deleted_record ORDER BY id")

/** Leaves with the Everyday list at [at], and says which check that made. */
private suspend fun LeavingHomeUnderTest.leftAt(at: Instant): String {
    clock.time = at
    val before = endedIds().toSet()
    assertNull(endings.leave(EVERYDAY))
    return (endedIds() - before).single()
}

private suspend fun LeavingHomeUnderTest.proofOn(checkId: String) =
    sql(
        "INSERT INTO leaving_proof (id, checkItemId, type, fileName, takenAt, createdAt, updatedAt) " +
            "SELECT lower(hex(randomblob(16))), id, 'PHOTO', 'test-file', 0, 0, 0 FROM leaving_check_item " +
            "WHERE checkId = '$checkId' AND itemId = '$OVEN'",
    )

private suspend fun LeavingHomeUnderTest.assertExportedSettings(
    historyDays: Int?,
    stamps: Boolean,
    createdAt: Instant,
    updatedAt: Instant,
) {
    // The nudge and the seven days of photos are what AC-103 says they are to begin with.
    val expected =
        """
        {"id": "00000000-0000-4000-8000-000000000400", "nudge": true, "proofDays": 7,
         "historyDays": $historyDays, "stamps": $stamps, "createdAt": ${createdAt.toEpochMilliseconds()},
         "updatedAt": ${updatedAt.toEpochMilliseconds()}}
        """
    assertEquals(Json.parseToJsonElement(expected), exported().getValue("settings"))
}

/** The settings and deleting checks by age, on a real database (004 T9). */
class SettingsStorageTest {
    @Test
    fun `AC-103 before any change checks are kept 90 days with stamps on and reading stores nothing`() =
        storageTest {
            lists.ensureStarterLists()

            assertEquals(Settings(historyDays = 90, stamps = true), stored())
            assertEquals(listOf("0"), column(SETTINGS_ROWS))
        }

    @Test
    fun `AC-103 the first switch of the stamps stores everything else as it is to begin with`() =
        storageTest {
            lists.ensureStarterLists()

            assertNull(settings.setStamps(false))

            assertEquals(Settings(historyDays = 90, stamps = false), stored())
            assertExportedSettings(historyDays = 90, stamps = false, createdAt = NOW, updatedAt = NOW)
        }

    @Test
    fun `AC-103 the first choice of Never stores everything else as it is to begin with`() =
        storageTest {
            lists.ensureStarterLists()

            assertNull(settings.setHistoryDays(null))

            assertEquals(Settings(historyDays = null, stamps = true), stored())
            assertExportedSettings(historyDays = null, stamps = true, createdAt = NOW, updatedAt = NOW)
        }

    @Test
    fun `AC-103 a later change keeps the other choice and counts as newer also with the clock set back`() =
        storageTest {
            lists.ensureStarterLists()
            assertNull(settings.setStamps(false))
            clock.time = NOW + 1.hours

            assertNull(settings.setHistoryDays(30))

            assertExportedSettings(historyDays = 30, stamps = false, createdAt = NOW, updatedAt = NOW + 1.hours)
            clock.time = NOW - 1.days

            assertNull(settings.setStamps(true))

            assertExportedSettings(
                historyDays = 30,
                stamps = true,
                createdAt = NOW,
                updatedAt = NOW + 1.hours + 1.milliseconds,
            )
        }

    @Test
    fun `AC-103 a change keeps what these two settings are not`() =
        storageTest {
            lists.ensureStarterLists()
            database.write {
                it.reminders().insertSettings(
                    SettingsEntity(
                        id = SETTINGS_ID,
                        nudge = false,
                        proofDays = 30,
                        historyDays = 90,
                        stamps = true,
                        exactExplained = true,
                        createdAt = NOW,
                        updatedAt = NOW,
                    ),
                )
            }

            assertNull(settings.setStamps(false))
            assertNull(settings.setHistoryDays(30))

            assertEquals(
                listOf("0 30 30 0 1"),
                column(
                    "SELECT nudge || ' ' || proofDays || ' ' || historyDays || ' ' || stamps || ' ' || " +
                        "exactExplained FROM leaving_settings",
                ),
            )
        }

    @Test
    fun `AC-105 unless the user says otherwise a check goes exactly 90 days after it ended`() =
        storageTest {
            lists.ensureStarterLists()
            val id = leftAt(NOW)
            clock.time = NOW + 90.days - 1.milliseconds

            assertNull(history.deleteOld())

            assertEquals(listOf(id), endedIds())
            assertEquals(emptyList(), deletedIds())
            clock.time = NOW + 90.days

            assertNull(history.deleteOld())

            assertEquals(emptyList(), endedIds())
        }

    @Test
    fun `AC-105 with 30 days a check goes exactly 30 days after it ended`() =
        storageTest {
            lists.ensureStarterLists()
            assertNull(settings.setHistoryDays(30))
            val id = leftAt(NOW)
            clock.time = NOW + 30.days - 1.milliseconds

            assertNull(history.deleteOld())

            assertEquals(listOf(id), endedIds())
            clock.time = NOW + 30.days

            assertNull(history.deleteOld())

            assertEquals(emptyList(), endedIds())
        }

    @Test
    fun `AC-105 with Never checks are still there after ten years`() =
        storageTest {
            lists.ensureStarterLists()
            assertNull(settings.setHistoryDays(null))
            val id = leftAt(NOW)
            clock.time = NOW + 3_650.days

            assertNull(history.deleteOld())

            assertEquals(listOf(id), endedIds())
            assertEquals(emptyList(), deletedIds())
        }

    @Test
    fun `AC-105 the days of a closed check count from when it ended which is 12 hours after its start`() =
        storageTest {
            lists.ensureStarterLists()
            assertNull(checks.tick(EVERYDAY, OVEN))
            clock.time = NOW + 20.hours
            assertNull(endings.closeOld())
            val id = endedIds().single()
            clock.time = NOW + 12.hours + 90.days - 1.milliseconds

            assertNull(history.deleteOld())

            assertEquals(listOf(id), endedIds())
            clock.time = NOW + 12.hours + 90.days

            assertNull(history.deleteOld())

            assertEquals(emptyList(), endedIds())
        }

    @Test
    fun `AC-105 AC-121 old checks go with their things and proof and record their ids and the rest stays`() =
        storageTest {
            lists.ensureStarterLists()
            val finished = leftAt(NOW)
            proofOn(finished)
            clock.time = NOW + 1.hours
            assertNull(checks.tick(EVERYDAY, OVEN))
            assertNull(endings.close(EVERYDAY))
            val closed = endedIds().last()
            val young = leftAt(NOW + 2.days)
            proofOn(young)
            // A check that hasn't ended has no age, however long ago it was started.
            assertNull(checks.tick(AWAY, FRIDGE))
            val gone = listOf(finished, closed) + itemIds(finished) + itemIds(closed)
            val youngThings = itemIds(young)
            assertEquals(16, gone.size)
            val now = NOW + 91.days
            clock.time = now

            assertNull(history.deleteOld())

            assertEquals(listOf(young), endedIds())
            assertEquals(emptyList(), itemIds(finished) + itemIds(closed))
            assertEquals(youngThings, itemIds(young))
            assertEquals(listOf("1"), column("SELECT COUNT(*) FROM leaving_proof"))
            assertEquals(listOf("1"), column("SELECT COUNT(*) FROM leaving_check WHERE endedAt IS NULL"))
            assertEquals(gone.sorted(), deletedIds())
            assertEquals(
                listOf(now.toEpochMilliseconds().toString()),
                column("SELECT DISTINCT deletedAt FROM deleted_record"),
            )
        }

    @Test
    fun `AC-106 choosing a shorter time deletes at once only what is older than it`() =
        storageTest {
            lists.ensureStarterLists()
            val older = leftAt(NOW)
            val younger = leftAt(NOW + 40.days)
            val gone = listOf(older) + itemIds(older)
            clock.time = NOW + 45.days

            assertNull(settings.setHistoryDays(30))

            assertEquals(listOf(younger), endedIds())
            assertEquals(gone.sorted(), deletedIds())
            assertEquals(Settings(historyDays = 30, stamps = true), stored())
        }

    @Test
    fun `AC-105 choosing Never keeps also a check that was already older than the time before`() =
        storageTest {
            lists.ensureStarterLists()
            val id = leftAt(NOW)
            clock.time = NOW + 100.days

            assertNull(settings.setHistoryDays(null))

            assertEquals(listOf(id), endedIds())
            assertEquals(emptyList(), deletedIds())
        }

    @Test
    fun `AC-110 old checks that can't all be deleted all stay and go the next time`() =
        storageTest {
            lists.ensureStarterLists()
            val first = leftAt(NOW)
            val second = leftAt(NOW + 1.hours)
            // The second one to go is refused, after the first already went.
            sql(
                "CREATE TRIGGER refuse BEFORE INSERT ON deleted_record WHEN NEW.id = '$second' " +
                    "BEGIN SELECT RAISE(ABORT, 'no'); END",
            )
            clock.time = NOW + 91.days

            assertEquals(LeavingHomeError.StorageFailed, history.deleteOld())

            assertEquals(listOf(first, second), endedIds())
            assertEquals(7, itemIds(first).size)
            assertEquals(emptyList(), deletedIds())
            sql("DROP TRIGGER refuse")

            assertNull(history.deleteOld())

            assertEquals(emptyList(), endedIds())
        }

    @Test
    fun `AC-110 AC-106 a shorter time that can't delete keeps the old time and every check`() =
        storageTest {
            lists.ensureStarterLists()
            val id = leftAt(NOW)
            sql("CREATE TRIGGER refuse BEFORE INSERT ON deleted_record BEGIN SELECT RAISE(ABORT, 'no'); END")
            clock.time = NOW + 45.days

            assertEquals(LeavingHomeError.StorageFailed, settings.setHistoryDays(30))

            assertEquals(Settings(historyDays = 90, stamps = true), stored())
            assertEquals(listOf(id), endedIds())
            assertEquals(7, itemIds(id).size)
        }
}
