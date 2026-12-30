package com.konolin.idontknow.addons.leavinghome.data

import com.konolin.idontknow.addons.leavinghome.LeavingHomeUnderTest
import com.konolin.idontknow.addons.leavinghome.domain.CheckNote
import com.konolin.idontknow.addons.leavinghome.domain.CheckSetup
import com.konolin.idontknow.addons.leavinghome.domain.ItemDraft
import com.konolin.idontknow.addons.leavinghome.domain.ItemName
import com.konolin.idontknow.addons.leavinghome.domain.ItemRoom
import com.konolin.idontknow.addons.leavinghome.domain.ItemState
import com.konolin.idontknow.addons.leavinghome.domain.Kind
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.ListName
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
import com.konolin.idontknow.addons.leavinghome.domain.RoomName
import com.konolin.idontknow.addons.leavinghome.domain.Word
import com.konolin.idontknow.addons.leavinghome.domain.Words
import com.konolin.idontknow.addons.leavinghome.inZone
import com.konolin.idontknow.core.addonapi.TodayStatus
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** A thing of the starter lists, whose ids are the same on every phone (AC-8). */
private fun starter(number: Int): Uuid = Uuid.parse("00000000-0000-4000-8000-00000000$number")

private val EVERYDAY = starter(1000)
private val OVEN = starter(1001)
private val HOB = starter(1002)
private val WINDOW = starter(1003)
private val LIGHTS = starter(1004)
private val KEYS = starter(1005)
private val WALLET = starter(1006)
private val PHONE = starter(1007)
private val AWAY = starter(2000)

private fun note(text: String) = checkNotNull(CheckNote.of(text))

private fun ownCheck(name: String) =
    ItemDraft(
        checkNotNull(ItemName.of(name)),
        "fish",
        CheckSetup(
            Kind.WORDS,
            ItemState.WORDS,
            null,
            Words(checkNotNull(Word.of("Test ready")), checkNotNull(Word.of("Test other"))),
            ItemRoom.Typed(checkNotNull(RoomName.of("Test room"))),
            false,
            false,
        ),
    )

private val OWN_TAKE = ItemDraft(checkNotNull(ItemName.of("Test take thing")), "umbrella", null)

private suspend fun LeavingHomeUnderTest.allChecks(): List<CheckEntity> =
    database.read(emptyList()) { rows -> rows.openChecks().open() + rows.checks().ended() }

private suspend fun LeavingHomeUnderTest.openChecks(): List<CheckEntity> =
    database.read(emptyList()) { it.openChecks().open() }

private suspend fun LeavingHomeUnderTest.endedChecks(): List<CheckEntity> =
    database.read(emptyList()) { it.checks().ended() }

private suspend fun LeavingHomeUnderTest.checkItems(): List<CheckItemEntity> =
    database.read(emptyList()) { it.checks().items() }

private suspend fun LeavingHomeUnderTest.listItems(listId: Uuid = EVERYDAY): List<ItemEntity> =
    database.read(emptyList()) { it.items().itemsOf(listId) }

private suspend fun LeavingHomeUnderTest.openList(): Outcome<Uuid?> = endings.openList.first()

private suspend fun LeavingHomeUnderTest.proofOn(checkItemId: Uuid) =
    sql(
        "INSERT INTO leaving_proof (id, checkItemId, type, fileName, takenAt, createdAt, updatedAt) " +
            "VALUES ('${testId(1)}', '$checkItemId', 'PHOTO', 'test-file', 0, 0, 0)",
    )

private fun JsonElement.text(key: String): String = jsonObject.getValue(key).jsonPrimitive.content

/** The one check in the export. */
private suspend fun LeavingHomeUnderTest.exportedCheck() =
    exported()
        .getValue("checks")
        .jsonArray
        .single()
        .jsonObject

/** Leaving, and checks that the app closes, on a real database (004 T6). */
class CheckEndingStorageTest {
    @Test
    fun `AC-57 finishing keeps a copy of everything counted with the ticks and the skip and the note`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, OVEN)
            checks.setSkipped(EVERYDAY, HOB, true)
            checks.setNote(EVERYDAY, WINDOW, note("Test note"))
            clock.time = NOW + 1.minutes
            checks.tick(EVERYDAY, KEYS)
            clock.time = NOW + 5.minutes

            assertNull(endings.finish(EVERYDAY))

            val check = endedChecks().single()
            assertEquals(
                listOf(EVERYDAY, "EVERYDAY", null, NOW, NOW + 5.minutes, false, null),
                check.run { listOf(listId, listCode, listName, startedAt, endedAt, isClosed, stamp) },
            )
            assertEquals(Outcome.Success(null), openList())
            val rows = checkItems().associateBy { it.itemId }
            assertEquals(setOf(OVEN, HOB, WINDOW, LIGHTS, KEYS, WALLET, PHONE), rows.keys)
            assertEquals(
                listOf("oven", "oven", "ON_OFF", "OFF", "KITCHEN", null, false),
                rows.getValue(OVEN).run { listOf(catalogCode, picture, kind, state, roomCode, roomText, isTake) },
            )
            assertEquals(
                listOf("window", "OPEN", "CLOSED", null),
                rows.getValue(WINDOW).run { listOf(picture, kind, state, roomCode) },
            )
            assertEquals(listOf("keys", true, null), rows.getValue(KEYS).run { listOf(picture, isTake, state) })
            assertEquals(
                mapOf(OVEN to NOW, KEYS to NOW + 1.minutes),
                rows.values.mapNotNull { row -> row.tickedAt?.let { row.itemId to it } }.toMap(),
            )
            assertEquals(listOf(HOB), rows.values.filter { it.skipped }.map { it.itemId })
            val notes = rows.values.mapNotNull { row -> row.note?.let { row.itemId to it } }
            assertEquals(listOf(WINDOW to "Test note"), notes)
            // What a tick was made for is only of use while the check is open.
            assertTrue(rows.values.all { it.tickedState == null })
        }

    @Test
    fun `AC-57 the copy has names and words and rooms and degrees as they are at the time of leaving`() =
        storageTest {
            lists.ensureStarterLists()
            ownThings.create(EVERYDAY, ownCheck("Test thing"))
            val own = listItems().single { it.name == "Test thing" }
            checks.tick(EVERYDAY, own.id)
            // Changed after the first change of the check, before leaving.
            items.change(own.id, ownCheck("Test thing renamed"))
            lists.rename(EVERYDAY, checkNotNull(ListName.of("Test list")), emptyMap())
            items.reorder(EVERYDAY, listOf(own.id, OVEN, HOB, WINDOW, LIGHTS))

            assertNull(endings.finish(EVERYDAY))

            val check = endedChecks().single()
            assertEquals("Test list", check.listName)
            val row = checkItems().single { it.itemId == own.id }
            assertEquals(
                listOf("Test thing renamed", "fish", "WORDS", "WORDS", "Test ready", "Test other", "Test room", 0),
                row.run { listOf(name, picture, kind, state, wordReady, wordOther, roomText, position) },
            )
            assertEquals(own.ownId, row.ownId)

            endings.finish(AWAY)
            val thermostat = checkItems().single { it.catalogCode == "thermostat" }
            assertEquals(
                listOf("TEMPERATURE", 16, "LIVING"),
                thermostat.run { listOf(state, temperature, roomCode) },
            )
        }

    @Test
    fun `AC-57 what is changed or deleted afterwards changes nothing in the finished check`() =
        storageTest {
            lists.ensureStarterLists()
            ownThings.create(EVERYDAY, ownCheck("Test thing"))
            val own = listItems().single { it.name == "Test thing" }
            checks.tick(EVERYDAY, OVEN)
            checks.tick(EVERYDAY, own.id)
            endings.finish(EVERYDAY)
            val check = endedChecks()
            val rows = checkItems()
            val inExport = exportedCheck()

            items.change(own.id, ownCheck("Test thing renamed"))
            ownThings.delete(checkNotNull(own.ownId))
            items.remove(OVEN)
            items.addThing(EVERYDAY, ReadyThing.KETTLE)
            lists.rename(EVERYDAY, checkNotNull(ListName.of("Test list")), emptyMap())

            assertEquals(check to rows, endedChecks() to checkItems())
            assertEquals(inExport, exportedCheck())

            assertNull(lists.delete(EVERYDAY))

            assertEquals(check to rows, endedChecks() to checkItems())
            assertEquals(inExport, exportedCheck())
        }

    @Test
    fun `AC-57 nothing of a thing that was removed from the list is kept also not its note`() =
        storageTest {
            lists.ensureStarterLists()
            checks.setNote(EVERYDAY, OVEN, note("Test removed note"))
            checks.tick(EVERYDAY, HOB)
            checks.setNote(EVERYDAY, WINDOW, note("Test kept note"))
            // Removed with Undo still offered, so the check has not been tidied.
            items.remove(OVEN)
            items.remove(HOB)
            assertEquals(3, checkItems().size)

            assertNull(endings.finish(EVERYDAY))

            assertEquals(setOf(WINDOW, LIGHTS, KEYS, WALLET, PHONE), checkItems().map { it.itemId }.toSet())
            val export = exported().toString()
            assertTrue("Test kept note" in export)
            assertFalse("Test removed note" in export)
            val inExport = exportedCheck().getValue("items").jsonArray
            val kept = listOf(WINDOW, LIGHTS, KEYS, WALLET, PHONE).map { it.toString() }
            val exportedIds = inExport.map { it.text("itemId") }
            assertEquals(kept.toSet(), exportedIds.toSet())
        }

    @Test
    fun `AC-57 AC-50 nothing of a hidden thing is kept and what was recorded stays in sight`() =
        storageTest {
            lists.ensureStarterLists()
            // Both only matter in an empty home. The lights keep an empty row, the window a tick.
            checks.tick(EVERYDAY, LIGHTS)
            checks.untick(EVERYDAY, LIGHTS)
            checks.tick(EVERYDAY, WINDOW)
            checks.setStayHome(EVERYDAY, true)
            assertEquals(setOf(LIGHTS, WINDOW), checkItems().map { it.itemId }.toSet())

            assertNull(endings.finish(EVERYDAY))

            assertEquals(setOf(OVEN, HOB, WINDOW, KEYS, WALLET, PHONE), checkItems().map { it.itemId }.toSet())
            assertFalse(LIGHTS.toString() in exportedCheck().toString())
        }

    @Test
    fun `AC-57 AC-114 leaving with nothing ticked stores a finished check of everything`() =
        inZone("Asia/Tokyo") {
            storageTest {
                lists.ensureStarterLists()

                assertNull(endings.finish(EVERYDAY))

                val check = endedChecks().single()
                assertEquals(
                    listOf(NOW, NOW, false, "Asia/Tokyo"),
                    check.run { listOf(startedAt, endedAt, isClosed, timeZoneId) },
                )
                val rows = checkItems()
                assertEquals(7, rows.size)
                assertTrue(rows.all { it.tickedAt == null && !it.skipped && it.note == null && it.picture != null })
                assertEquals(emptyList(), openChecks())
                assertEquals(TodayStatus.Done(NOW), data.today())
                assertEquals("false", exportedCheck().getValue("isClosed").toString())
            }
        }

    @Test
    fun `AC-49 a check of nothing is not finished`() =
        storageTest {
            lists.ensureStarterLists()
            val empty = (lists.add(checkNotNull(ListName.of("Test list")), emptyMap()) as Outcome.Success).value

            assertNull(endings.finish(empty))

            assertEquals(emptyList(), allChecks())

            // Everything hidden is nothing too.
            items.addThing(empty, ReadyThing.WINDOW)
            checks.setStayHome(empty, true)

            assertNull(endings.finish(empty))

            assertEquals(emptyList(), endedChecks())
            assertEquals(listOf(empty), openChecks().map { it.listId })
        }

    @Test
    fun `AC-36 AC-121 finishing takes what is only today off that list and records the ids`() =
        storageTest {
            lists.ensureStarterLists()
            items.addThing(EVERYDAY, ReadyThing.UMBRELLA, onlyToday = true)
            ownThings.create(EVERYDAY, OWN_TAKE, onlyToday = true)
            items.addThing(AWAY, ReadyThing.LAPTOP, onlyToday = true)
            val today = listItems().filter { it.onlyToday }.map { it.id }
            checks.tick(EVERYDAY, today.first())
            clock.time = NOW + 1.minutes

            assertNull(endings.finish(EVERYDAY))

            assertEquals(
                setOf(OVEN, HOB, WINDOW, LIGHTS, KEYS, WALLET, PHONE),
                listItems().map { it.id }.toSet(),
            )
            assertEquals(listOf("laptop"), listItems(AWAY).filter { it.onlyToday }.map { it.catalogCode })
            assertEquals(
                today.map { it.toString() }.toSet(),
                column("SELECT id FROM deleted_record").toSet(),
            )
            assertEquals(
                List(2) { (NOW + 1.minutes).toEpochMilliseconds().toString() },
                column("SELECT deletedAt FROM deleted_record"),
            )
            // Still under Yours, and part of what was checked.
            assertEquals(listOf("Test take thing"), column("SELECT name FROM leaving_own"))
            assertEquals(9, checkItems().size)
            assertEquals(today.first(), checkItems().single { it.tickedAt != null }.itemId)
        }

    @Test
    fun `AC-13 AC-36 a thing that was only today comes back as it was set up`() =
        storageTest {
            lists.ensureStarterLists()
            items.addThing(EVERYDAY, ReadyThing.UMBRELLA, onlyToday = true)
            val umbrella = listItems().single { it.onlyToday }
            assertNull(items.change(umbrella.id, ItemDraft(checkNotNull(ItemName.of("Test name")), "fish", null)))

            assertNull(endings.finish(EVERYDAY))
            items.addThing(EVERYDAY, ReadyThing.UMBRELLA, onlyToday = false)

            val again = listItems().single { it.catalogCode == "umbrella" }
            assertEquals("Test name" to false, again.name to again.onlyToday)
        }

    @Test
    fun `AC-40 AC-59 a check of 12 hours ago is not asked about any more`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, OVEN)

            clock.time = NOW + 12.hours - 1.milliseconds
            assertEquals(Outcome.Success(EVERYDAY), openList())
            clock.time = NOW + 12.hours
            assertEquals(Outcome.Success(null), openList())
        }

    @Test
    fun `AC-36 AC-59 a closed check leaves what is only today on the list`() =
        storageTest {
            lists.ensureStarterLists()
            items.addThing(EVERYDAY, ReadyThing.UMBRELLA, onlyToday = true)
            checks.tick(EVERYDAY, OVEN)

            assertNull(endings.close(EVERYDAY))
            checks.tick(EVERYDAY, OVEN)
            clock.time = NOW + 12.hours
            assertNull(endings.closeOld())

            assertEquals(2, endedChecks().size)
            assertEquals(listOf("umbrella"), listItems().filter { it.onlyToday }.map { it.catalogCode })
            assertEquals(emptyList(), column("SELECT id FROM deleted_record"))
        }

    @Test
    fun `AC-109 a finish that can't be stored leaves the check open and the list as it was`() =
        storageTest {
            lists.ensureStarterLists()
            items.addThing(EVERYDAY, ReadyThing.UMBRELLA, onlyToday = true)
            checks.tick(EVERYDAY, OVEN)
            val checksBefore = allChecks()
            val rowsBefore = checkItems()
            val listBefore = listItems()
            // The last step of a finish: the copy and the end of the check must be undone with it.
            sql("CREATE TRIGGER refuse BEFORE INSERT ON deleted_record BEGIN SELECT RAISE(ABORT, 'no'); END")

            assertEquals(LeavingHomeError.StorageFailed, endings.finish(EVERYDAY))

            assertEquals(checksBefore, allChecks())
            assertEquals(rowsBefore, checkItems())
            assertEquals(listBefore, listItems())
            assertEquals(Outcome.Success(EVERYDAY), openList())
        }

    @Test
    fun `AC-109 a finish with nothing ticked that can't be stored leaves no check`() =
        storageTest {
            lists.ensureStarterLists()
            sql("CREATE TRIGGER refuse BEFORE UPDATE ON leaving_check BEGIN SELECT RAISE(ABORT, 'no'); END")

            assertEquals(LeavingHomeError.StorageFailed, endings.finish(EVERYDAY))

            assertEquals(emptyList(), allChecks())
            assertEquals(emptyList(), checkItems())
        }

    @Test
    fun `AC-59 a check is closed 12 hours after its first change and not a moment before`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, OVEN)
            // A later change does not give it more time.
            clock.time = NOW + 11.hours
            checks.tick(EVERYDAY, HOB)

            clock.time = NOW + 12.hours - 1.milliseconds
            assertNull(endings.closeOld())

            assertEquals(Outcome.Success(EVERYDAY), openList())
            assertEquals(emptyList(), endedChecks())

            clock.time = NOW + 12.hours
            assertNull(endings.closeOld())

            val check = endedChecks().single()
            assertEquals(
                listOf(NOW + 12.hours, true, null),
                check.run { listOf(endedAt, isClosed, stamp) },
            )
            assertEquals(Outcome.Success(null), openList())
            val rows = checkItems()
            assertEquals(7, rows.size)
            assertEquals(setOf(OVEN, HOB), rows.filter { it.tickedAt != null }.map { it.itemId }.toSet())
            assertTrue(rows.all { it.picture != null && it.tickedState == null })
            // A closed check is not something done today, and it is in the export.
            assertEquals(TodayStatus.NotYet, data.today())
            assertEquals("true", exportedCheck().getValue("isClosed").toString())
        }

    @Test
    fun `AC-59 a check that is closed days later counts as ended 12 hours after its start`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, OVEN)
            clock.time = NOW + 3.days

            assertNull(endings.closeOld())

            assertEquals(NOW + 12.hours, endedChecks().single().endedAt)
        }

    @Test
    fun `AC-59 12 hours are 12 hours also over the change to summer time`() =
        inZone("Europe/Berlin") {
            storageTest {
                lists.ensureStarterLists()
                // Half past midnight before the night in which an hour is skipped.
                val start = Instant.parse("2027-03-27T23:30:00Z")
                clock.time = start
                checks.tick(EVERYDAY, OVEN)

                clock.time = start + 11.hours
                endings.closeOld()
                assertEquals(emptyList(), endedChecks())

                clock.time = start + 12.hours
                endings.closeOld()
                assertEquals(start + 12.hours, endedChecks().single().endedAt)
            }
        }

    @Test
    fun `AC-59 a check in which nothing is ticked or skipped or noted is removed`() =
        storageTest {
            lists.ensureStarterLists()
            val nothing: List<Pair<String, suspend () -> Unit>> =
                listOf(
                    "only someone staying home" to suspend { checks.setStayHome(EVERYDAY, true) }.ignoring(),
                    "a tick taken away" to {
                        checks.tick(EVERYDAY, OVEN)
                        checks.untick(EVERYDAY, OVEN)
                    },
                    "a skip taken away" to {
                        checks.setSkipped(EVERYDAY, OVEN, true)
                        checks.setSkipped(EVERYDAY, OVEN, false)
                    },
                    "a note removed" to {
                        checks.setNote(EVERYDAY, OVEN, note("Test note"))
                        checks.setNote(EVERYDAY, OVEN, null)
                    },
                    "a tick on a thing that is gone" to {
                        checks.tick(EVERYDAY, LIGHTS)
                        items.remove(LIGHTS)
                    },
                )

            nothing.forEach { (what, change) ->
                change()
                assertEquals(1, openChecks().size, what)
                clock.time += 12.hours

                assertNull(endings.closeOld())

                assertEquals(emptyList(), allChecks(), what)
                assertEquals(emptyList(), checkItems(), what)
            }
        }

    @Test
    fun `AC-59 a skip or a note or a proof alone keeps the check`() =
        storageTest {
            lists.ensureStarterLists()
            checks.setSkipped(EVERYDAY, OVEN, true)
            clock.time += 12.hours
            endings.closeOld()
            assertEquals(1, endedChecks().size, "skipped")

            checks.setNote(EVERYDAY, OVEN, note("Test note"))
            clock.time += 12.hours
            endings.closeOld()
            assertEquals(2, endedChecks().size, "noted")

            checks.tick(EVERYDAY, OVEN)
            checks.untick(EVERYDAY, OVEN)
            val open = openChecks().single()
            proofOn(checkItems().single { it.checkId == open.id }.id)
            clock.time += 12.hours
            endings.closeOld()

            assertEquals(3, endedChecks().size, "proven")
            assertEquals(listOf("test-file"), column("SELECT fileName FROM leaving_proof"))
        }

    @Test
    fun `AC-40 the first change of another list's check closes the open one`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, OVEN)
            clock.time = NOW + 1.hours
            val thermostat = starter(2003)

            assertNull(checks.tick(AWAY, thermostat))

            assertEquals(listOf(AWAY), openChecks().map { it.listId })
            assertEquals(
                listOf(EVERYDAY, NOW + 1.hours, true),
                endedChecks().single().run { listOf(listId, endedAt, isClosed) },
            )
            assertEquals(Outcome.Success(AWAY), openList())

            // And the other way round, with a switch as the first change.
            assertNull(checks.setStayHome(EVERYDAY, true))

            assertEquals(listOf(EVERYDAY), openChecks().map { it.listId })
            assertEquals(2, endedChecks().size)

            // That one has nothing in it, so it is removed and not kept as closed.
            assertNull(checks.tick(AWAY, thermostat))

            assertEquals(listOf(AWAY), openChecks().map { it.listId })
            assertEquals(2, endedChecks().size)

            // Leaving with a list that has no check yet closes the open one too.
            assertNull(endings.finish(EVERYDAY))

            assertEquals(emptyList(), openChecks())
            assertEquals(4, endedChecks().size)
        }

    @Test
    fun `AC-40 AC-109 the open check stays open if the other one can't be stored`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, OVEN)
            val before = allChecks()
            sql("CREATE TRIGGER refuse BEFORE INSERT ON leaving_check BEGIN SELECT RAISE(ABORT, 'no'); END")

            assertEquals(LeavingHomeError.StorageFailed, checks.tick(AWAY, starter(2003)))

            assertEquals(before, allChecks())
        }

    @Test
    fun `AC-40 closing a list's check leaves the others and does nothing without one`() =
        storageTest {
            lists.ensureStarterLists()
            checks.tick(EVERYDAY, OVEN)

            assertNull(endings.close(AWAY))

            assertEquals(Outcome.Success(EVERYDAY), openList())
            assertEquals(emptyList(), endedChecks())
        }

    @Test
    fun `AC-108 an open check that can't be looked for is a failure`() =
        storageTest {
            lists.ensureStarterLists()
            sql("DROP TABLE leaving_check")

            assertEquals(Outcome.Failure(LeavingHomeError.StorageFailed), openList())
        }
}

private fun (suspend () -> LeavingHomeError?).ignoring(): suspend () -> Unit = { this() }
