package com.konolin.idontknow.addons.leavinghome.data

import co.touchlab.kermit.Logger
import co.touchlab.kermit.StaticConfig
import com.konolin.idontknow.addons.leavinghome.LeavingHomeUnderTest
import com.konolin.idontknow.addons.leavinghome.domain.CheckBoard
import com.konolin.idontknow.addons.leavinghome.domain.CheckNote
import com.konolin.idontknow.addons.leavinghome.domain.CheckRepository
import com.konolin.idontknow.addons.leavinghome.domain.CheckSetup
import com.konolin.idontknow.addons.leavinghome.domain.ItemDraft
import com.konolin.idontknow.addons.leavinghome.domain.ItemRoom
import com.konolin.idontknow.addons.leavinghome.domain.ItemState
import com.konolin.idontknow.addons.leavinghome.domain.Kind
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
import com.konolin.idontknow.addons.leavinghome.domain.Mark
import com.konolin.idontknow.addons.leavinghome.domain.OpenCheck
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
import com.konolin.idontknow.addons.leavinghome.domain.Removal
import com.konolin.idontknow.addons.leavinghome.domain.Room
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.ProtectedFiles
import com.konolin.idontknow.core.storage.addonDatabaseBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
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
private val THERMOSTAT = starter(2003)

private val NOTE = checkNotNull(CheckNote.of("Test note"))

private fun thermostatAt(degrees: Int) =
    ItemDraft(
        null,
        "thermostat",
        CheckSetup(
            Kind.TEMPERATURE,
            ItemState.TEMPERATURE,
            degrees,
            null,
            ItemRoom.Ready(Room.LIVING),
            false,
            true,
        ),
    )

private fun ovenTo(state: ItemState) =
    ItemDraft(null, "oven", CheckSetup(Kind.ON_OFF, state, null, null, ItemRoom.Ready(Room.KITCHEN), false, false))

private suspend fun LeavingHomeUnderTest.openCheck(listId: Uuid = EVERYDAY): OpenCheck? =
    assertIs<Outcome.Success<OpenCheck?>>(checks.open(listId).first()).value

/** The check of a list as its screen would show it. */
private suspend fun LeavingHomeUnderTest.board(listId: Uuid = EVERYDAY): CheckBoard {
    val all =
        assertIs<Outcome.Success<List<LeavingList>>>(
            lists.lists.first { it is Outcome.Success && it.value.isNotEmpty() },
        ).value
    return CheckBoard.of(all.single { it.id == listId }, openCheck(listId))
}

private suspend fun LeavingHomeUnderTest.checkRows(listId: Uuid = EVERYDAY): List<CheckEntity> =
    database.read(emptyList()) { it.checks().openOf(listId) }

private suspend fun LeavingHomeUnderTest.itemRows(): List<CheckItemEntity> =
    database.read(emptyList()) { it.checks().items() }

private suspend fun LeavingHomeUnderTest.remove(itemId: Uuid): Removal =
    assertIs<Outcome.Success<Removal>>(items.remove(itemId)).value

/** The check as an app that was ended and started again reads it: a second database over the same file. */
private suspend fun <T> LeavingHomeUnderTest.reopened(use: suspend (CheckRepository) -> T): T {
    val files = ProtectedFiles(root, Dispatchers.IO)
    val holder =
        AddonDatabaseHolder<LeavingHomeDatabase>(addon.id, files) { path ->
            addonDatabaseBuilder(path, LeavingHomeDatabaseConstructor::initialize)
        }
    try {
        val log = Logger(StaticConfig(logWriterList = emptyList()))
        return use(RoomCheckRepository(holder, clock, { TimeZone.of("Asia/Tokyo") }, log))
    } finally {
        files.close()
    }
}

class CheckStorageTest {
    @Test
    fun `AC-38 looking at a check and changing nothing stores nothing`() =
        storageTest {
            lists.ensureStarterLists()

            assertNull(openCheck())
            assertNull(checks.untick(EVERYDAY, OVEN))
            assertNull(checks.setSkipped(EVERYDAY, OVEN, false))
            assertNull(checks.setNote(EVERYDAY, OVEN, null))
            assertNull(checks.setStayHome(EVERYDAY, false))
            assertNull(checks.tidy(EVERYDAY))

            assertNull(openCheck())
            assertEquals(emptyList(), checkRows())
            assertEquals(emptyList(), itemRows())
        }

    @Test
    fun `AC-38 the first tick or skip or note or stay at home stores the check`() =
        storageTest {
            lists.ensureStarterLists()
            val firstChanges: List<suspend () -> LeavingHomeError?> =
                listOf(
                    { checks.tick(EVERYDAY, OVEN) },
                    { checks.setSkipped(EVERYDAY, OVEN, true) },
                    { checks.setNote(EVERYDAY, OVEN, NOTE) },
                    { checks.setStayHome(EVERYDAY, true) },
                )

            firstChanges.forEach { change ->
                sql("DELETE FROM leaving_check_item")
                sql("DELETE FROM leaving_check")

                assertNull(change())

                val check = checkRows().single()
                assertEquals(
                    listOf(EVERYDAY, "EVERYDAY", null, NOW, null, false, NOW),
                    check.run { listOf(listId, listCode, listName, startedAt, endedAt, isClosed, createdAt) },
                )
            }
        }

    @Test
    fun `AC-38 AC-39 ticks and skips and notes and who stays home are there when the database is opened again`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, OVEN)
            clock.time = NOW + 1.minutes
            checks.tick(EVERYDAY, KEYS)
            checks.setSkipped(EVERYDAY, HOB, true)
            checks.setNote(EVERYDAY, WINDOW, NOTE)
            checks.setStayHome(EVERYDAY, true)
            val before = checkNotNull(openCheck())

            val after = reopened { it.open(EVERYDAY).first() }

            assertEquals(Outcome.Success(before), after)
            assertEquals(
                mapOf(
                    OVEN to Mark(tickedAt = NOW, tickedFor = before.marks[OVEN]?.tickedFor),
                    KEYS to Mark(tickedAt = NOW + 1.minutes, tickedFor = before.marks[KEYS]?.tickedFor),
                    HOB to Mark(isSkipped = true),
                    WINDOW to Mark(note = "Test note"),
                ),
                before.marks,
            )
            assertEquals(true, before.stayHome)
        }

    @Test
    fun `AC-68 a check keeps the time zone it was started in`() =
        storageTest {
            lists.ensureStarterLists()

            reopened { it.tick(EVERYDAY, OVEN) }

            assertEquals("Asia/Tokyo", openCheck()?.timeZoneId)
        }

    @Test
    fun `AC-38 every change is shown to who follows the check`() =
        storageTest {
            lists.ensureStarterLists()

            coroutineScope {
                val seen = Channel<Outcome<OpenCheck?>>(Channel.UNLIMITED)
                val follower = launch { checks.open(EVERYDAY).collect { seen.send(it) } }
                assertEquals(Outcome.Success(null), seen.receive())
                checks.tick(EVERYDAY, OVEN)
                // The check and its things are read apart, so one may arrive a moment before the other.
                val shown = seen.receiveAsFlow().first { !ticked(it).isNullOrEmpty() }
                assertEquals(setOf(OVEN), ticked(shown))
                follower.cancel()
            }
        }

    @Test
    fun `AC-42 a tick has the present time and a skipped thing can be ticked`() =
        storageTest {
            lists.ensureStarterLists()
            checks.setSkipped(EVERYDAY, OVEN, true)
            clock.time = NOW + 1.hours

            assertNull(checks.tick(EVERYDAY, OVEN))

            val oven = board().checks.first()
            assertEquals(NOW + 1.hours, oven.tickedAt)
            assertEquals(false, oven.isSkipped)
        }

    @Test
    fun `AC-42 taking a tick away keeps the note and the proof`() =
        storageTest {
            lists.ensureStarterLists()
            checks.setNote(EVERYDAY, OVEN, NOTE)
            checks.tick(EVERYDAY, OVEN)
            proof(itemRows().single().id)

            assertNull(checks.untick(EVERYDAY, OVEN))

            val oven = board().checks.first()
            assertEquals(null to "Test note", oven.tickedAt to oven.note)
            assertEquals(listOf("test-file"), column("SELECT fileName FROM leaving_proof"))
        }

    @Test
    fun `AC-45 skipping takes the tick away and taking the mark away does not bring it back`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, OVEN)

            assertNull(checks.setSkipped(EVERYDAY, OVEN, true))
            val skipped = board().checks.first()
            assertNull(checks.setSkipped(EVERYDAY, OVEN, false))
            val unskipped = board().checks.first()

            assertEquals(null to true, skipped.tickedAt to skipped.isSkipped)
            assertEquals(null to false, unskipped.tickedAt to unskipped.isSkipped)
        }

    @Test
    fun `AC-46 a note is stored for one thing of this check and removed by an empty one`() =
        storageTest {
            lists.ensureStarterLists()

            assertNull(checks.setNote(EVERYDAY, OVEN, NOTE))
            assertEquals(listOf("Test note", null, null, null), board().checks.map { it.note })
            assertNull(board(AWAY).checks.firstNotNullOfOrNull { it.note })

            assertNull(checks.setNote(EVERYDAY, OVEN, CheckNote.of("")))

            assertNull(board().checks.first().note)
        }

    @Test
    fun `AC-39 a change with the phone's clock set back still counts as newer`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, OVEN)
            val item = itemRows().single().updatedAt
            val check = checkRows().single().updatedAt
            clock.time = NOW - 1.hours

            assertNull(checks.untick(EVERYDAY, OVEN))

            assertEquals(item + 1.milliseconds, itemRows().single().updatedAt)
            assertEquals(check + 1.milliseconds, checkRows().single().updatedAt)
        }

    @Test
    fun `AC-51 a thing whose state was changed is no longer ticked until it is ticked again`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, OVEN)

            assertNull(items.change(OVEN, ovenTo(ItemState.ON)))

            assertNull(board().checks.first().tickedAt)
            assertEquals(listOf(7, 0), board().run { listOf(left, litWindows) })

            clock.time = NOW + 1.hours
            checks.tick(EVERYDAY, OVEN)

            assertEquals(NOW + 1.hours, board().checks.first().tickedAt)

            // The same with other degrees.
            checks.tick(AWAY, THERMOSTAT)

            assertNull(items.change(THERMOSTAT, thermostatAt(19)))

            assertNull(board(AWAY).checks.single { it.item.id == THERMOSTAT }.tickedAt)
        }

    @Test
    fun `AC-51 a tick does not come back when a state is changed and changed back`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, OVEN)
            checks.setNote(EVERYDAY, OVEN, NOTE)

            assertNull(items.change(OVEN, ovenTo(ItemState.ON)))
            assertNull(items.change(OVEN, ovenTo(ItemState.OFF)))

            assertNull(board().checks.first().tickedAt)
            assertEquals(NOTE.value, board().checks.first().note)
        }

    @Test
    fun `AC-51 a thing added to the list of an open check is not ticked`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, OVEN)

            items.addThing(EVERYDAY, ReadyThing.OVEN)

            assertEquals(
                listOf(NOW, null),
                board().checks.filter { it.item.thing == ReadyThing.OVEN }.map { it.tickedAt },
            )
        }

    @Test
    fun `AC-52 a removed thing put back has its tick and note again`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, OVEN)
            checks.setNote(EVERYDAY, OVEN, NOTE)
            checks.setSkipped(EVERYDAY, HOB, true)

            val oven = remove(OVEN)
            val hob = remove(HOB)
            assertEquals(5, board().total)
            assertNull(items.putBack(hob))
            assertNull(items.putBack(oven))

            val back = board().checks
            assertEquals(NOW to "Test note", back.first().tickedAt to back.first().note)
            assertEquals(true, back[1].isSkipped)
        }

    @Test
    fun `AC-52 tidying deletes what the check holds about removed things and their proof`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, OVEN)
            checks.tick(EVERYDAY, HOB)
            val oven = itemRows().single { it.itemId == OVEN }
            val hob = itemRows().single { it.itemId == HOB }
            proof(oven.id, number = 1)
            proof(hob.id, number = 2)
            remove(OVEN)

            // Only this list's check is tidied.
            assertNull(checks.tidy(AWAY))
            assertEquals(setOf(OVEN, HOB), itemRows().map { it.itemId }.toSet())
            assertNull(checks.tidy(EVERYDAY))

            assertEquals(setOf(HOB), itemRows().map { it.itemId }.toSet())
            assertEquals(listOf(hob.id.toString()), column("SELECT checkItemId FROM leaving_proof"))
            assertEquals(setOf(HOB), openCheck()?.marks?.keys)
        }

    @Test
    fun `AC-38 a thing that is not on the list can't be changed in its check`() =
        storageTest {
            lists.ensureStarterLists()
            remove(OVEN)
            val remembered = column("SELECT id FROM leaving_item WHERE listId IS NULL").single()

            listOf(OVEN, THERMOSTAT, Uuid.parse(remembered), testId(1)).forEach { item ->
                assertEquals(LeavingHomeError.NotFound, checks.tick(EVERYDAY, item))
                assertEquals(LeavingHomeError.NotFound, checks.setNote(EVERYDAY, item, NOTE))
            }
            assertEquals(LeavingHomeError.NotFound, checks.tick(testId(2), HOB))
            assertEquals(LeavingHomeError.NotFound, checks.setStayHome(testId(2), true))

            assertEquals(emptyList(), checkRows())
            assertEquals(emptyList(), itemRows())
        }

    @Test
    fun `AC-109 a first change that can't be stored says so and leaves no half of a check`() =
        storageTest {
            lists.ensureStarterLists()
            // The last statement of a first tick: the two before it must be undone with it.
            sql("CREATE TRIGGER refuse BEFORE UPDATE ON leaving_check BEGIN SELECT RAISE(ABORT, 'no'); END")

            assertEquals(LeavingHomeError.StorageFailed, checks.tick(EVERYDAY, OVEN))
            assertEquals(LeavingHomeError.StorageFailed, checks.setSkipped(EVERYDAY, OVEN, true))
            assertEquals(LeavingHomeError.StorageFailed, checks.setNote(EVERYDAY, OVEN, NOTE))
            assertEquals(LeavingHomeError.StorageFailed, checks.setStayHome(EVERYDAY, true))

            assertEquals(emptyList(), checkRows())
            assertEquals(emptyList(), itemRows())
        }

    @Test
    fun `AC-109 a later change that can't be stored says so and keeps what was there`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, OVEN)
            val before = openCheck()
            sql("CREATE TRIGGER refuse BEFORE UPDATE ON leaving_check_item BEGIN SELECT RAISE(ABORT, 'no'); END")

            assertEquals(LeavingHomeError.StorageFailed, checks.untick(EVERYDAY, OVEN))

            assertEquals(before, openCheck())
        }

    @Test
    fun `AC-108 a check that can't be read is a failure and not an empty check`() =
        storageTest {
            lists.ensureStarterLists()
            sql("DROP TABLE leaving_check_item")

            assertEquals(Outcome.Failure(LeavingHomeError.StorageFailed), checks.open(EVERYDAY).first())
        }

    private fun ticked(read: Outcome<OpenCheck?>): Set<Uuid>? =
        assertIs<Outcome.Success<OpenCheck?>>(read)
            .value
            ?.marks
            ?.filterValues { it.tickedAt != null }
            ?.keys

    /** A proof record of a made-up file. No screen can write one before 004 T16. */
    private suspend fun LeavingHomeUnderTest.proof(
        checkItemId: Uuid,
        number: Int = 1,
    ) = sql(
        "INSERT INTO leaving_proof (id, checkItemId, type, fileName, takenAt, createdAt, updatedAt) " +
            "VALUES ('${testId(number)}', '$checkItemId', 'PHOTO', 'test-file', 0, 0, 0)",
    )
}
