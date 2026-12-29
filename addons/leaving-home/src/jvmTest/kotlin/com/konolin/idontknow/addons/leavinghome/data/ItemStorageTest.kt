package com.konolin.idontknow.addons.leavinghome.data

import com.konolin.idontknow.addons.leavinghome.LeavingHomeUnderTest
import com.konolin.idontknow.addons.leavinghome.domain.Item
import com.konolin.idontknow.addons.leavinghome.domain.ItemState
import com.konolin.idontknow.addons.leavinghome.domain.Kind
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
import com.konolin.idontknow.addons.leavinghome.domain.MAX_ITEMS
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
import com.konolin.idontknow.addons.leavinghome.domain.Removal
import com.konolin.idontknow.addons.leavinghome.domain.Room
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.Uuid

private val EVERYDAY = Uuid.parse("00000000-0000-4000-8000-000000001000")
private val AWAY = Uuid.parse("00000000-0000-4000-8000-000000002000")

class ItemStorageTest {
    @Test
    fun `AC-12 undo leaves every row and delete record as before, with the setup the removal replaced`() =
        storageTest {
            lists.ensureStarterLists()
            // A window removed earlier is remembered; removing the other one replaces that setup.
            removed(item(EVERYDAY, "window").id)
            val before = items() to deletedRecords()

            val removal = removed(item(AWAY, "window").id)
            assertNull(items.putBack(removal))

            assertEquals(before, items() to deletedRecords())
        }

    @Test
    fun `AC-12 a second undo of the same removal changes nothing`() =
        storageTest {
            lists.ensureStarterLists()
            val removal = removed(item(EVERYDAY, "oven").id)
            items.putBack(removal)
            val after = items() to deletedRecords()

            assertNull(items.putBack(removal))

            assertEquals(after, items() to deletedRecords())
        }

    @Test
    fun `AC-12 undo after the list was deleted brings no thing back without a list`() =
        storageTest {
            lists.ensureStarterLists()
            val removal = removed(item(EVERYDAY, "oven").id)
            lists.delete(EVERYDAY)
            val before = items() to deletedRecords()

            assertEquals(LeavingHomeError.NotFound, items.putBack(removal))

            assertEquals(before, items() to deletedRecords())
        }

    @Test
    fun `AC-13 undo after the thing was added again brings back no forgotten setup`() =
        storageTest {
            lists.ensureStarterLists()
            removed(item(EVERYDAY, "window").id)
            val removal = removed(item(AWAY, "window").id)
            items.addThing(EVERYDAY, ReadyThing.WINDOW)

            assertNull(items.putBack(removal))

            assertEquals(emptyList(), remembered())
        }

    @Test
    fun `AC-12 undo after a reorder puts the thing where it was`() =
        storageTest {
            lists.ensureStarterLists()
            val removal = removed(item(EVERYDAY, "window").id)
            val order = listOf("lights", "oven", "hob").map { item(EVERYDAY, it).id }
            items.reorder(EVERYDAY, order)

            assertNull(items.putBack(removal))

            assertEquals(listOf("lights", "oven", "window", "hob"), codes(EVERYDAY, take = false))
        }

    @Test
    fun `AC-17 undo doesn't take a full list past 100 things`() =
        storageTest {
            lists.ensureStarterLists()
            val removal = removed(item(EVERYDAY, "oven").id)
            val held = items().count { it.listId == EVERYDAY }
            repeat(MAX_ITEMS - held) { items.addThing(EVERYDAY, ReadyThing.KETTLE) }

            assertEquals(LeavingHomeError.ListFull, items.putBack(removal))

            assertEquals(MAX_ITEMS, items().count { it.listId == EVERYDAY })
        }

    @Test
    fun `AC-13 a thing added to another list is set up as when removed, and the setup is used up`() =
        storageTest {
            lists.ensureStarterLists()
            val changed =
                item(EVERYDAY, "oven").copy(
                    name = "Test oven",
                    state = "ON",
                    roomCode = null,
                    roomText = "Test room",
                    alwaysPhoto = true,
                    onlyWhenEmpty = true,
                    onlyToday = true,
                )
            database.write { it.items().updateItem(changed) }
            removed(changed.id)
            val setUp = remembered().single()
            assertEquals(false, setUp.onlyToday)
            assertNotEquals(changed.id, setUp.id)

            assertNull(items.addThing(AWAY, ReadyThing.OVEN))

            val added = item(AWAY, "oven")
            assertEquals(
                changed.copy(
                    id = added.id,
                    listId = AWAY,
                    onlyToday = false,
                    position = added.position,
                    createdAt = NOW,
                    updatedAt = NOW,
                ),
                added,
            )
            assertNotEquals(setUp.id, added.id)
            assertEquals(emptyList(), remembered())
            assertEquals(
                listOf(
                    ReadyThing.OVEN,
                    "Test oven",
                    "oven",
                    Kind.ON_OFF,
                    ItemState.ON,
                    null,
                    null,
                    null,
                    "Test room",
                    true,
                ),
                shown(AWAY, ReadyThing.OVEN).fields(),
            )

            // Used up: the next one is as the collection has it.
            items.addThing(EVERYDAY, ReadyThing.OVEN)
            val next = item(EVERYDAY, "oven")
            assertEquals(listOf(null, "OFF", "KITCHEN", null), next.run { listOf(name, state, roomCode, roomText) })
        }

    @Test
    fun `AC-13 only the latest setup of each thing is remembered`() =
        storageTest {
            lists.ensureStarterLists()
            val first = item(EVERYDAY, "window").copy(name = "Test window 1")
            val second = item(AWAY, "window").copy(name = "Test window 2")
            database.write {
                it.items().updateItem(first)
                it.items().updateItem(second)
            }

            removed(item(EVERYDAY, "oven").id)
            removed(first.id)
            removed(second.id)

            assertEquals(
                setOf("oven null", "window Test window 2"),
                remembered().map { "${it.catalogCode} ${it.name}" }.toSet(),
            )
        }

    @Test
    fun `AC-20 a thing with nothing remembered is set up as the collection has it`() =
        storageTest {
            lists.ensureStarterLists()

            items.addThing(EVERYDAY, ReadyThing.THERMOSTAT)
            items.addThing(EVERYDAY, ReadyThing.CHARGER)

            assertEquals(
                "check TEMPERATURE TEMPERATURE 18 LIVING alone=true today=false",
                item(EVERYDAY, "thermostat").setUp(),
            )
            assertEquals("take null null null null alone=false today=false", item(EVERYDAY, "charger").setUp())
            val thermostat = shown(EVERYDAY, ReadyThing.THERMOSTAT)
            assertEquals(
                listOf(null, "thermostat", Kind.TEMPERATURE, ItemState.TEMPERATURE, 18, null, Room.LIVING, null, false),
                thermostat.fields().drop(1),
            )
        }

    @Test
    fun `AC-20 a check goes after its room, else at the end, and a thing to take at the end`() =
        storageTest {
            lists.ensureStarterLists()

            items.addThing(EVERYDAY, ReadyThing.KETTLE) // Kitchen: after oven and hob.
            items.addThing(EVERYDAY, ReadyThing.CANDLES) // Living room: none there yet.
            items.addThing(EVERYDAY, ReadyThing.HEATER) // No room: the end, not after the other roomless ones.
            items.addThing(EVERYDAY, ReadyThing.CHARGER)

            assertEquals(
                listOf("oven", "hob", "kettle", "window", "lights", "candles", "heater"),
                codes(EVERYDAY, take = false),
            )
            assertEquals(listOf("keys", "wallet", "phone", "charger"), codes(EVERYDAY, take = true))
        }

    @Test
    fun `AC-17 a list takes its 100th thing and refuses the next without using up its setup`() =
        storageTest {
            lists.ensureStarterLists()
            removed(item(AWAY, "fridge").id)
            val oven = item(EVERYDAY, "oven")
            // 7 starter things and 92 more: checks and things to take count together.
            database.write { rows ->
                repeat(92) { rows.items().insertItem(oven.copy(id = testId(it), position = 10 + it)) }
            }
            assertNull(items.addThing(EVERYDAY, ReadyThing.HEATER))
            val before = items() to deletedRecords()

            assertEquals(LeavingHomeError.ListFull, items.addThing(EVERYDAY, ReadyThing.FRIDGE))
            assertEquals(LeavingHomeError.ListFull, items.addThing(EVERYDAY, ReadyThing.UMBRELLA))

            assertEquals(before, items() to deletedRecords())
            assertEquals(100, items().count { it.listId == EVERYDAY })
        }

    @Test
    fun `AC-121 removing records the thing and the setup it replaces, and using a setup records it`() =
        storageTest {
            lists.ensureStarterLists()
            val first = item(EVERYDAY, "window")
            val second = item(AWAY, "window")

            removed(first.id)
            val replaced = remembered().single()
            assertEquals(setOf(first.id), deletedRecords().keys)

            removed(second.id)
            val latest = remembered().single()
            assertEquals(setOf(first.id, second.id, replaced.id), deletedRecords().keys)

            items.addThing(EVERYDAY, ReadyThing.WINDOW)
            assertEquals(setOf(first.id, second.id, replaced.id, latest.id), deletedRecords().keys)
        }

    @Test
    fun `AC-121 with the clock set back a removal is still recorded after the thing's last change`() =
        storageTest {
            lists.ensureStarterLists()
            val oven = item(EVERYDAY, "oven").copy(updatedAt = NOW)
            database.write { it.items().updateItem(oven) }
            clock.time = NOW - 1.days

            removed(oven.id)

            assertEquals(NOW + 1.milliseconds, deletedRecords().getValue(oven.id))
        }

    @Test
    fun `AC-121 if the removal can't be recorded, the thing stays and nothing is remembered`() =
        storageTest {
            lists.ensureStarterLists()
            val before = items()
            sql("CREATE TRIGGER refuse BEFORE INSERT ON deleted_record BEGIN SELECT RAISE(ABORT, 'refused'); END")

            val outcome = items.remove(item(EVERYDAY, "oven").id)

            assertEquals(Outcome.Failure(LeavingHomeError.StorageFailed), outcome)
            assertEquals(before, items())
        }

    private suspend fun LeavingHomeUnderTest.removed(id: Uuid): Removal =
        assertIs<Outcome.Success<Removal>>(items.remove(id)).value

    private suspend fun LeavingHomeUnderTest.items(): List<ItemEntity> =
        database.read(emptyList()) { it.items().items() }

    private suspend fun LeavingHomeUnderTest.item(
        listId: Uuid,
        code: String,
    ): ItemEntity = items().single { it.listId == listId && it.catalogCode == code }

    /** The thing as a screen gets it. */
    private suspend fun LeavingHomeUnderTest.shown(
        listId: Uuid,
        thing: ReadyThing,
    ): Item {
        val read = assertIs<Outcome.Success<List<LeavingList>>>(lists.lists.first())
        val list = read.value.single { it.id == listId }
        return (list.checks + list.takes).single { it.thing == thing }
    }

    /** Each getter on its own: the equality of a data class reads the fields directly. */
    private fun Item.fields(): List<Any?> =
        listOf(thing, name, picture, kind, state, temperature, wordReady, room, roomText, alwaysPhoto)

    private suspend fun LeavingHomeUnderTest.remembered(): List<ItemEntity> = items().filter { it.listId == null }

    private suspend fun LeavingHomeUnderTest.codes(
        listId: Uuid,
        take: Boolean,
    ): List<String?> = items().filter { it.listId == listId && it.isTake == take }.map { it.catalogCode }

    private suspend fun LeavingHomeUnderTest.deletedRecords() =
        database.read(emptyList()) { it.deletedRecords().all() }.associate { it.id to it.deletedAt }

    private fun ItemEntity.setUp(): String =
        "${if (isTake) "take" else "check"} $kind $state $temperature $roomCode " +
            "alone=$onlyWhenEmpty today=$onlyToday"
}
