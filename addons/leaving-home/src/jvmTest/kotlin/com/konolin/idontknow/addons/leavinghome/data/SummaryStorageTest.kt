package com.konolin.idontknow.addons.leavinghome.data

import com.konolin.idontknow.addons.leavinghome.LeavingHomeUnderTest
import com.konolin.idontknow.addons.leavinghome.domain.CheckNote
import com.konolin.idontknow.addons.leavinghome.domain.EndedCheck
import com.konolin.idontknow.addons.leavinghome.domain.LastLeft
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.ListName
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.Stamp
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.uuid.Uuid

/** A thing of the starter lists, whose ids are the same on every phone (AC-8). */
private fun starter(number: Int): Uuid = Uuid.parse("00000000-0000-4000-8000-00000000$number")

private val EVERYDAY = starter(1000)
private val OVEN = starter(1001)
private val HOB = starter(1002)
private val WINDOW = starter(1003)
private val KEYS = starter(1005)
private val AWAY = starter(2000)

/** Leaves with the list and gives the id of the check if there is a stamp to show. */
private suspend fun LeavingHomeUnderTest.stamped(listId: Uuid = EVERYDAY): Uuid? =
    assertIs<Outcome.Success<Uuid?>>(endings.finish(listId)).value

private suspend fun LeavingHomeUnderTest.stored(id: Uuid): CheckEntity =
    checkNotNull(database.read(null) { it.checks().find(id) })

private suspend fun LeavingHomeUnderTest.endedIds(): List<CheckEntity> =
    database.read(emptyList()) { it.checks().ended() }

private suspend fun LeavingHomeUnderTest.last(): LastLeft? =
    assertIs<Outcome.Success<LastLeft?>>(history.lastLeft.first()).value

private suspend fun LeavingHomeUnderTest.stampsOff() =
    database.write {
        it.reminders().insertSettings(
            SettingsEntity(
                SETTINGS_ID,
                nudge = true,
                proofDays = 7,
                historyDays = 90,
                stamps = false,
                exactExplained = false,
                createdAt = NOW,
                updatedAt = NOW,
            ),
        )
    }

/** The stamp of the day and what keeps the summary in front, on a real database (004 T7). */
class SummaryStorageTest {
    @Test
    fun `AC-58 a finished check gets a stamp and finishing says which check it was`() =
        storageTest {
            lists.ensureStarterLists()

            val id = assertNotNull(stamped())

            val check = endedIds().single()
            assertEquals(check.id, id)
            assertContains(Stamp.entries.map { it.code }, check.stamp)
        }

    @Test
    fun `AC-58 no check gets one of the five stamps given last`() =
        storageTest {
            lists.ensureStarterLists()
            val given = mutableListOf<String>()

            // Without the rule a stamp would repeat within five nearly every fifth time.
            repeat(60) {
                clock.time += 1.minutes
                val stamp = checkNotNull(stored(checkNotNull(stamped())).stamp)
                assertFalse(stamp in given.takeLast(5), "'$stamp' came again after ${given.takeLast(5)}")
                given += stamp
            }
        }

    @Test
    fun `AC-58 with the stamp setting off a check gets none and finishing says there is nothing to show`() =
        storageTest {
            lists.ensureStarterLists()
            stampsOff()

            assertNull(stamped())

            val check = endedIds().single()
            assertNull(check.stamp)
            assertEquals(LastLeft(check.id, NOW, isPutAway = false), last())
        }

    @Test
    fun `AC-60 a summary put away while the clock was ahead does not hide a newer one`() =
        storageTest {
            lists.ensureStarterLists()
            clock.time = NOW + 24.hours
            stamped()
            assertNull(history.putSummariesAway())
            clock.time = NOW

            val newer = assertNotNull(stamped())

            assertEquals(LastLeft(newer, NOW, isPutAway = false), last())
        }

    @Test
    fun `AC-49 AC-58 a check of nothing gets no stamp`() =
        storageTest {
            lists.ensureStarterLists()
            val empty = assertIs<Outcome.Success<Uuid>>(lists.add(checkNotNull(ListName.of("Test list")), emptyMap()))

            assertNull(stamped(empty.value))

            assertNull(last())
        }

    @Test
    fun `AC-109 AC-58 a finish that can't be stored says so and gives no check to show`() =
        storageTest {
            lists.ensureStarterLists()
            sql("CREATE TRIGGER refuse BEFORE UPDATE ON leaving_check BEGIN SELECT RAISE(ABORT, 'no'); END")

            assertEquals(Outcome.Failure(LeavingHomeError.StorageFailed), endings.finish(EVERYDAY))

            assertNull(last())
        }

    @Test
    fun `AC-59 AC-58 a check that the app closes gets no stamp`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, OVEN)
            clock.time = NOW + 12.hours

            endings.closeOld()

            assertNull(endedIds().single().stamp)
        }

    @Test
    fun `AC-60 the summary is of the check the user left with last`() =
        storageTest {
            lists.ensureStarterLists()
            assertNull(last())

            val first = assertNotNull(stamped())
            assertEquals(LastLeft(first, NOW, isPutAway = false), last())

            clock.time = NOW + 1.hours
            val second = assertNotNull(stamped(AWAY))
            assertEquals(LastLeft(second, NOW + 1.hours, isPutAway = false), last())
            // The one before has been seen.
            assertEquals(true, stored(first).summaryDismissed)
        }

    @Test
    fun `AC-60 starting another check puts the summary away`() =
        storageTest {
            lists.ensureStarterLists()
            val id = assertNotNull(stamped())
            clock.time = NOW + 1.hours

            checks.tick(AWAY, starter(2003))

            assertEquals(LastLeft(id, NOW, isPutAway = true), last())
            assertEquals(NOW + 1.hours, stored(id).updatedAt)
        }

    @Test
    fun `AC-60 starting a check of the same list with a switch puts the summary away too`() =
        storageTest {
            lists.ensureStarterLists()
            val id = assertNotNull(stamped())

            checks.setStayHome(EVERYDAY, true)

            assertEquals(LastLeft(id, NOW, isPutAway = true), last())
        }

    @Test
    fun `AC-60 AC-59 a check that the app closed has no summary of its own`() =
        storageTest {
            lists.ensureStarterLists()
            val id = assertNotNull(stamped())
            clock.time = NOW + 1.hours
            checks.tick(EVERYDAY, OVEN)
            clock.time = NOW + 13.hours

            endings.closeOld()

            assertEquals(2, endedIds().size)
            assertEquals(LastLeft(id, NOW, isPutAway = true), last())
        }

    @Test
    fun `AC-62 a summary that is put away stays so and one that can't be put away says so`() =
        storageTest {
            lists.ensureStarterLists()
            val id = assertNotNull(stamped())
            sql("CREATE TRIGGER refuse BEFORE UPDATE ON leaving_check BEGIN SELECT RAISE(ABORT, 'no'); END")

            assertEquals(LeavingHomeError.StorageFailed, history.putSummariesAway())
            assertEquals(false, last()?.isPutAway)

            sql("DROP TRIGGER refuse")
            clock.time = NOW + 1.minutes
            assertNull(history.putSummariesAway())

            assertEquals(LastLeft(id, NOW, isPutAway = true), last())
        }

    @Test
    fun `AC-61 an ended check has its things in walking order with ticks and skip and note`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, KEYS)
            clock.time = NOW + 1.minutes
            checks.tick(EVERYDAY, OVEN)
            checks.setSkipped(EVERYDAY, HOB, true)
            checks.setNote(EVERYDAY, WINDOW, checkNotNull(CheckNote.of("Test note")))
            clock.time = NOW + 5.minutes
            val id = assertNotNull(stamped())

            val ended = assertNotNull(assertIs<Outcome.Success<EndedCheck?>>(history.ended(id).first()).value)

            assertEquals(listOf("oven", "hob", "window", "lights"), ended.checks.map { it.item.thing?.code })
            assertEquals(listOf("keys", "wallet", "phone"), ended.takes.map { it.item.thing?.code })
            assertEquals(listOf(NOW + 1.minutes, null, null, null), ended.checks.map { it.tickedAt })
            assertEquals(listOf(false, true, false, false), ended.checks.map { it.isSkipped })
            assertEquals(listOf(null, null, "Test note", null), ended.checks.map { it.note })
            assertEquals(listOf(NOW, null, null), ended.takes.map { it.tickedAt })
            assertEquals(listOf(2, 7, 1), listOf(ended.ticked, ended.total, ended.skipped))
            assertEquals(NOW + 5.minutes, ended.endedAt)
            assertFalse(ended.isClosed)
        }

    @Test
    fun `AC-61 there is nothing to show for a check that has not ended`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, OVEN)
            val open = database.read(emptyList()) { it.openChecks().open() }.single()

            assertEquals(Outcome.Success(null), history.ended(open.id).first())
        }

    @Test
    fun `AC-117 the stamp and that the summary was put away are in the export`() =
        storageTest {
            lists.ensureStarterLists()
            val id = assertNotNull(stamped())
            history.putSummariesAway()

            val check =
                exported()
                    .getValue("checks")
                    .jsonArray
                    .single()
                    .jsonObject

            assertEquals(stored(id).stamp, check.getValue("stamp").jsonPrimitive.content)
            assertEquals("true", check.getValue("summaryDismissed").jsonPrimitive.content)
        }
}
