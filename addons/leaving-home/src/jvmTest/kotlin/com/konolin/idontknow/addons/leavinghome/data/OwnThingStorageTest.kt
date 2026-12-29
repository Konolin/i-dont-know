package com.konolin.idontknow.addons.leavinghome.data

import com.konolin.idontknow.addons.leavinghome.LeavingHomeUnderTest
import com.konolin.idontknow.addons.leavinghome.domain.CheckSetup
import com.konolin.idontknow.addons.leavinghome.domain.ItemDraft
import com.konolin.idontknow.addons.leavinghome.domain.ItemName
import com.konolin.idontknow.addons.leavinghome.domain.ItemRoom
import com.konolin.idontknow.addons.leavinghome.domain.ItemState
import com.konolin.idontknow.addons.leavinghome.domain.Kind
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.MAX_ITEMS
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.OwnThing
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
import com.konolin.idontknow.addons.leavinghome.domain.Removal
import com.konolin.idontknow.addons.leavinghome.domain.Room
import com.konolin.idontknow.addons.leavinghome.domain.RoomName
import com.konolin.idontknow.addons.leavinghome.domain.Word
import com.konolin.idontknow.addons.leavinghome.domain.Words
import com.konolin.idontknow.addons.leavinghome.endedCheck
import com.konolin.idontknow.core.addonapi.Exportable
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val EVERYDAY = Uuid.parse("00000000-0000-4000-8000-000000001000")
private val AWAY = Uuid.parse("00000000-0000-4000-8000-000000002000")

/** A thing of its own words in a typed room, and a temperature in a ready-made one: every column of a setup. */
private val WORDS_DRAFT =
    checkDraft(
        "Test thing",
        picture = "fish",
        kind = Kind.WORDS,
        state = ItemState.WORDS,
        words = Words(word("test ready"), word("test other")),
        room = typedRoom("Test room"),
        alwaysPhoto = true,
    )
private val WARM_DRAFT =
    checkDraft(
        "Test changed thing",
        picture = "heater",
        kind = Kind.TEMPERATURE,
        state = ItemState.TEMPERATURE,
        temperature = 21,
        room = ItemRoom.Ready(Room.BATHROOM),
        onlyWhenEmpty = true,
    )

private const val WORDS_SETUP =
    "check Test thing fish WORDS WORDS null test ready/test other null Test room photo=true alone=false"
private const val WARM_SETUP =
    "check Test changed thing heater TEMPERATURE TEMPERATURE 21 null/null BATHROOM null photo=false alone=true"

class OwnThingStorageTest {
    @Test
    fun `AC-32 a new thing goes into Yours and onto the list with everything the form set`() =
        storageTest {
            lists.ensureStarterLists()

            assertNull(ownThings.create(EVERYDAY, WORDS_DRAFT))

            val own = own().single()
            val item = items().single { it.ownId != null }
            assertEquals(WORDS_SETUP, own.setUp())
            assertEquals(WORDS_SETUP, item.setUp())
            assertEquals(
                listOf(own.id, EVERYDAY, null, false, NOW, NOW),
                listOf(item.ownId, item.listId, item.catalogCode, item.onlyToday, item.createdAt, item.updatedAt),
            )
            assertNotEquals(own.id, item.id)
            assertEquals(listOf(NOW, NOW), listOf(own.createdAt, own.updatedAt))
        }

    @Test
    fun `AC-24 a new thing to take is stored without anything a check has`() =
        storageTest {
            lists.ensureStarterLists()

            assertNull(ownThings.create(EVERYDAY, takeDraft("Test take thing")))

            val expected = "take Test take thing umbrella null null null null/null null null photo=false alone=false"
            assertEquals(expected, own().single().setUp())
            assertEquals(expected, items().single { it.ownId != null }.setUp())
        }

    @Test
    fun `AC-20 an own check goes after the things of its room and a thing to take at the end`() =
        storageTest {
            lists.ensureStarterLists()

            ownThings.create(EVERYDAY, checkDraft("Test kitchen", room = ItemRoom.Ready(Room.KITCHEN)))
            ownThings.create(EVERYDAY, checkDraft("Test study 1", room = typedRoom("Test study")))
            items.addThing(EVERYDAY, ReadyThing.HEATER)
            ownThings.create(EVERYDAY, checkDraft("Test study 2", room = typedRoom("Test study")))
            ownThings.create(EVERYDAY, checkDraft("Test no room"))
            ownThings.create(EVERYDAY, takeDraft("Test take thing"))

            assertEquals(
                listOf(
                    "oven",
                    "hob",
                    "Test kitchen",
                    "window",
                    "lights",
                    "Test study 1",
                    "Test study 2",
                    "heater",
                    "Test no room",
                ),
                shown(EVERYDAY, take = false),
            )
            assertEquals(listOf("keys", "wallet", "phone", "Test take thing"), shown(EVERYDAY, take = true))
        }

    @Test
    fun `AC-20 a thing from Yours is set up as there, and can be added more than once`() =
        storageTest {
            lists.ensureStarterLists()
            ownThings.create(EVERYDAY, WORDS_DRAFT)
            val id = own().single().id

            assertNull(ownThings.addToList(AWAY, id))
            assertNull(ownThings.addToList(AWAY, id))

            val copies = items().filter { it.ownId == id }
            assertEquals(List(3) { WORDS_SETUP }, copies.map { it.setUp() })
            assertEquals(3, copies.map { it.id }.toSet().size)
            assertEquals(2, copies.count { it.listId == AWAY })
            assertEquals(1, own().size)
        }

    @Test
    fun `AC-17 a full list takes no new own thing, and nothing is made under Yours`() =
        storageTest {
            lists.ensureStarterLists()
            fill(EVERYDAY, upTo = MAX_ITEMS - 1)
            assertNull(ownThings.create(EVERYDAY, checkDraft("Test hundredth")))
            val before = own() to items()

            assertEquals(LeavingHomeError.ListFull, ownThings.create(EVERYDAY, checkDraft("Test too many")))

            assertEquals(before, own() to items())
            assertEquals(100, items().count { it.listId == EVERYDAY })
        }

    @Test
    fun `AC-17 a full list refuses a thing from Yours without using up its setup`() =
        storageTest {
            lists.ensureStarterLists()
            ownThings.create(EVERYDAY, WORDS_DRAFT)
            val copy = items().single { it.ownId != null }
            removed(copy.id)
            fill(EVERYDAY, upTo = MAX_ITEMS)
            val before = items() to deletedRecords()

            assertEquals(LeavingHomeError.ListFull, ownThings.addToList(EVERYDAY, own().single().id))

            assertEquals(before, items() to deletedRecords())
        }

    @Test
    fun `AC-109 if the thing can't go onto the list, nothing is left under Yours`() =
        storageTest {
            lists.ensureStarterLists()
            sql("CREATE TRIGGER refuse BEFORE INSERT ON leaving_item BEGIN SELECT RAISE(ABORT, 'refused'); END")

            assertEquals(LeavingHomeError.StorageFailed, ownThings.create(EVERYDAY, WORDS_DRAFT))

            assertEquals(emptyList(), own())
        }

    @Test
    fun `AC-22 a change through Edit yours changes Yours and no list`() =
        storageTest {
            lists.ensureStarterLists()
            ownThings.create(EVERYDAY, WORDS_DRAFT)
            val own = own().single()
            val onLists = items()
            clock.time = NOW + 1.hours

            assertNull(ownThings.change(own.id, WARM_DRAFT))

            val changed = own().single()
            assertEquals(WARM_SETUP, changed.setUp())
            assertEquals(listOf(own.id, NOW, NOW + 1.hours), listOf(changed.id, changed.createdAt, changed.updatedAt))
            assertEquals(onLists, items())
        }

    @Test
    fun `AC-32 a change under Yours is there the next time, also when a setup was remembered before`() =
        storageTest {
            lists.ensureStarterLists()
            ownThings.create(EVERYDAY, WORDS_DRAFT)
            val id = own().single().id
            removed(items().single { it.ownId == id }.id)
            val remembered = remembered().single()

            ownThings.change(id, WARM_DRAFT)

            assertEquals(emptyList(), remembered())
            assertTrue(remembered.id in deletedRecords(), "AC-121 the forgotten setup is recorded")
            ownThings.addToList(AWAY, id)
            assertEquals(WARM_SETUP, items().single { it.ownId == id }.setUp())
        }

    @Test
    fun `AC-13 an own thing comes back as it was when last removed, then as Yours has it`() =
        storageTest {
            lists.ensureStarterLists()
            ownThings.create(EVERYDAY, WORDS_DRAFT)
            val id = own().single().id
            val old = items().single { it.ownId == id }
            // Yours changes while the list keeps the old setup, which is then removed.
            ownThings.change(id, WARM_DRAFT)
            removed(old.id)

            ownThings.addToList(AWAY, id)

            assertEquals(listOf(WORDS_SETUP), items().filter { it.ownId == id }.map { it.setUp() })
            assertEquals(emptyList(), remembered())

            ownThings.addToList(EVERYDAY, id)

            assertEquals(WARM_SETUP, items().single { it.ownId == id && it.listId == EVERYDAY }.setUp())
        }

    @Test
    fun `AC-13 only the latest setup of each own thing is remembered, apart from every other thing's`() =
        storageTest {
            lists.ensureStarterLists()
            ownThings.create(EVERYDAY, checkDraft("Test one, old"))
            ownThings.create(EVERYDAY, checkDraft("Test two"))
            val (one, two) = own().sortedBy { it.name }.map { it.id }
            ownThings.change(one, checkDraft("Test one, new"))
            ownThings.addToList(AWAY, one)
            removed(items().single { it.listId == EVERYDAY && it.ownId == one }.id)
            removed(items().single { it.listId == EVERYDAY && it.catalogCode == "window" }.id)
            removed(items().single { it.ownId == two }.id)
            val replaced = remembered().single { it.ownId == one }

            removed(items().single { it.ownId == one && it.listId == AWAY }.id)

            assertEquals(
                listOf("Test one, new", "Test two", "window"),
                remembered().map { it.name ?: it.catalogCode.orEmpty() }.sorted(),
            )
            assertTrue(replaced.id in deletedRecords(), "AC-121 the replaced setup is recorded")
        }

    @Test
    fun `AC-12 undo of an own thing leaves every row as before, with the setup the removal replaced`() =
        storageTest {
            lists.ensureStarterLists()
            ownThings.create(EVERYDAY, WORDS_DRAFT)
            val id = own().single().id
            ownThings.addToList(AWAY, id)
            removed(items().single { it.ownId == id && it.listId == EVERYDAY }.id)
            val before = items() to deletedRecords()

            val removal = removed(items().single { it.ownId == id && it.listId == AWAY }.id)
            assertNull(items.putBack(removal))

            assertEquals(before, items() to deletedRecords())
        }

    @Test
    fun `AC-32 a changed own item changes in this list only, and Yours takes the change over`() =
        storageTest {
            lists.ensureStarterLists()
            ownThings.create(EVERYDAY, WORDS_DRAFT)
            val id = own().single().id
            ownThings.addToList(AWAY, id)
            val item = items().single { it.ownId == id && it.listId == EVERYDAY }.copy(onlyToday = true)
            database.write { it.items().updateItem(item) }
            val other = items().single { it.ownId == id && it.listId == AWAY }
            clock.time = NOW + 1.hours

            assertNull(items.change(item.id, WARM_DRAFT))

            val changed = items().single { it.id == item.id }
            assertEquals(WARM_SETUP, changed.setUp())
            assertEquals(
                listOf(EVERYDAY, id, item.position, true, NOW, NOW + 1.hours),
                changed.run { listOf(listId, ownId, position, onlyToday, createdAt, updatedAt) },
            )
            assertEquals(other, items().single { it.id == other.id })
            assertEquals(WARM_SETUP, own().single().setUp())
            ownThings.addToList(EVERYDAY, id)
            assertEquals(2, items().count { it.ownId == id && it.setUp() == WARM_SETUP })
        }

    @Test
    fun `AC-22 AC-32 saving a copy unchanged touches neither it nor Yours`() =
        storageTest {
            val id = ownThingEverywhere()
            val item = items().single { it.ownId == id && it.listId == EVERYDAY }
            // Changed in Yours since that copy was made.
            ownThings.change(id, checkDraft("Test new name"))
            ownThings.addToList(AWAY, id)
            removed(items().last { it.ownId == id && it.listId == AWAY }.id)
            val before = Triple(own(), items(), deletedRecords())
            clock.time = NOW + 1.hours

            assertNull(items.change(item.id, WORDS_DRAFT))

            assertEquals(before, Triple(own(), items(), deletedRecords()))
        }

    @Test
    fun `AC-32 Yours takes over only what was changed on a copy`() =
        storageTest {
            lists.ensureStarterLists()
            ownThings.create(EVERYDAY, checkDraft("Test one"))
            val id = own().single().id
            val item = items().single { it.ownId == id }
            ownThings.change(id, checkDraft("Test new name", picture = "iron", alwaysPhoto = true))

            // On the older copy only the room is changed.
            assertNull(items.change(item.id, checkDraft("Test one", room = typedRoom("Test attic"))))

            val yours = own().single()
            assertEquals(
                listOf("Test new name", "iron", "Test attic", true),
                listOf(yours.name, yours.picture, yours.roomText, yours.alwaysPhoto),
            )
        }

    @Test
    fun `AC-22 saving a thing of Yours unchanged writes nothing and keeps its remembered setup`() =
        storageTest {
            val id = ownThingEverywhere()
            val before = Triple(own(), items(), deletedRecords())
            clock.time = NOW + 1.hours

            assertNull(ownThings.change(id, WORDS_DRAFT))

            assertEquals(before, Triple(own(), items(), deletedRecords()))
        }

    @Test
    fun `AC-32 a new thing for a list that is gone isn't left in Yours`() =
        storageTest {
            lists.ensureStarterLists()

            assertEquals(LeavingHomeError.NotFound, ownThings.create(testId(9), WORDS_DRAFT))

            assertEquals(emptyList(), own())
        }

    @Test
    fun `AC-119 saving a starter thing unchanged leaves nothing to export`() =
        storageTest {
            lists.ensureStarterLists()
            val oven = items().single { it.listId == EVERYDAY && it.catalogCode == "oven" }
            clock.time = NOW + 1.hours

            assertNull(
                items.change(
                    oven.id,
                    ItemDraft(
                        null,
                        oven.picture,
                        CheckSetup(Kind.ON_OFF, ItemState.OFF, null, null, ItemRoom.Ready(Room.KITCHEN), false, false),
                    ),
                ),
            )

            assertEquals(Exportable.NOTHING, data.exportable())
        }

    @Test
    fun `AC-32 a changed ready-made thing changes in this list only`() =
        storageTest {
            lists.ensureStarterLists()
            val before = items()
            val window = before.single { it.listId == EVERYDAY && it.catalogCode == "window" }

            assertNull(items.change(window.id, WARM_DRAFT))

            val after = items()
            assertEquals(WARM_SETUP, after.single { it.id == window.id }.setUp())
            assertEquals(before.filter { it.id != window.id }, after.filter { it.id != window.id })
            assertEquals(emptyList(), own())
        }

    @Test
    fun `AC-32 a change with the phone's clock set back still counts as newer`() =
        storageTest {
            lists.ensureStarterLists()
            ownThings.create(EVERYDAY, WORDS_DRAFT)
            val item = items().single { it.ownId != null }
            clock.time = NOW - 1.days

            items.change(item.id, WARM_DRAFT)

            assertEquals(NOW + 1.milliseconds, items().single { it.id == item.id }.updatedAt)
            assertEquals(NOW + 1.milliseconds, own().single().updatedAt)

            ownThings.change(own().single().id, WORDS_DRAFT)

            assertEquals(NOW + 2.milliseconds, own().single().updatedAt)
        }

    @Test
    fun `AC-109 if Yours can't take a change over, the item stays as it was`() =
        storageTest {
            lists.ensureStarterLists()
            ownThings.create(EVERYDAY, WORDS_DRAFT)
            val before = own() to items()
            sql("CREATE TRIGGER refuse BEFORE UPDATE ON leaving_own BEGIN SELECT RAISE(ABORT, 'refused'); END")

            val error = items.change(before.second.single { it.ownId != null }.id, WARM_DRAFT)

            assertEquals(LeavingHomeError.StorageFailed, error)
            assertEquals(before, own() to items())
        }

    @Test
    fun `AC-32 what is gone can't be changed or added, and nothing is stored`() =
        storageTest {
            lists.ensureStarterLists()
            removed(items().single { it.listId == EVERYDAY && it.catalogCode == "oven" }.id)
            val before = items() to deletedRecords()

            assertEquals(LeavingHomeError.NotFound, items.change(testId(1), WARM_DRAFT))
            // A remembered setup is on no list, so it isn't something to edit.
            assertEquals(LeavingHomeError.NotFound, items.change(remembered().single().id, WARM_DRAFT))
            assertEquals(LeavingHomeError.NotFound, ownThings.change(testId(2), WARM_DRAFT))
            assertEquals(LeavingHomeError.NotFound, ownThings.addToList(EVERYDAY, testId(2)))

            assertEquals(before, items() to deletedRecords())
            assertEquals(emptyList(), own())
        }

    @Test
    fun `AC-34 deleting from Yours takes the thing off every list and keeps everything else`() =
        storageTest {
            val id = ownThingEverywhere()
            ownThings.create(EVERYDAY, checkDraft("Test other"))
            val check = endedCheck(NOW)
            database.write { rows ->
                rows.checks().insertCheck(check)
                rows.checks().insertItem(checkItem(check.id, id))
            }
            val others = items().filter { it.ownId != id }

            assertNull(ownThings.delete(id))

            assertEquals(others, items())
            assertEquals(listOf("Test other"), own().map { it.name })
            // Earlier checks keep it.
            assertEquals(listOf(id.toString()), column("SELECT ownId FROM leaving_check_item"))
        }

    @Test
    fun `AC-121 deleting from Yours records the thing, every copy and the remembered setup`() =
        storageTest {
            val id = ownThingEverywhere()
            val rows = items().filter { it.ownId == id }
            assertEquals(3, rows.size)
            val recorded = deletedRecords().keys
            clock.time = NOW - 1.days

            assertNull(ownThings.delete(id))

            val deleted = deletedRecords()
            assertEquals(recorded + rows.map { it.id } + id, deleted.keys)
            // Recorded after each one's last change, although the clock was set back.
            assertEquals(
                List(4) { NOW + 1.milliseconds },
                (rows.map { it.id } + id).map { deleted.getValue(it) },
            )

            // Gone already: nothing more to say.
            assertNull(ownThings.delete(id))
            assertEquals(deleted, deletedRecords())
        }

    @Test
    fun `AC-110 if a delete can't be recorded, the thing stays in Yours and on every list`() =
        storageTest {
            val id = ownThingEverywhere()
            val before = own() to items()
            sql("CREATE TRIGGER refuse BEFORE INSERT ON deleted_record BEGIN SELECT RAISE(ABORT, 'refused'); END")

            assertEquals(LeavingHomeError.StorageFailed, ownThings.delete(id))

            assertEquals(before, own() to items())
        }

    @Test
    fun `AC-19 Yours holds the things in the order they were made, also after a change`() =
        storageTest {
            lists.ensureStarterLists()
            assertEquals(emptyList(), yours())

            listOf("Test C", "Test A", "Test B").forEachIndexed { index, name ->
                clock.time = NOW + index.hours
                ownThings.create(EVERYDAY, checkDraft(name))
            }
            ownThings.change(yours().first().id, checkDraft("Test D"))

            assertEquals(listOf("Test D", "Test A", "Test B"), yours().map { it.name })
        }

    @Test
    fun `AC-22 Yours gives the screens every value of each thing`() =
        storageTest {
            lists.ensureStarterLists()
            ownThings.create(EVERYDAY, WORDS_DRAFT)
            clock.time = NOW + 1.hours
            ownThings.create(EVERYDAY, WARM_DRAFT)
            clock.time = NOW + 2.hours
            ownThings.create(EVERYDAY, takeDraft("Test take thing"))

            // Each getter on its own: the equality of a data class reads the fields directly.
            val values =
                yours().map {
                    listOf(
                        it.isTake,
                        it.name,
                        it.picture,
                        it.kind,
                        it.state,
                        it.temperature,
                        it.wordReady,
                        it.wordOther,
                        it.room,
                        it.roomText,
                        it.alwaysPhoto,
                        it.onlyWhenEmpty,
                    )
                }

            assertEquals(
                listOf(
                    listOf(
                        false,
                        "Test thing",
                        "fish",
                        Kind.WORDS,
                        ItemState.WORDS,
                        null,
                        "test ready",
                        "test other",
                        null,
                        "Test room",
                        true,
                        false,
                    ),
                    listOf(
                        false,
                        "Test changed thing",
                        "heater",
                        Kind.TEMPERATURE,
                        ItemState.TEMPERATURE,
                        21,
                        null,
                        null,
                        Room.BATHROOM,
                        null,
                        false,
                        true,
                    ),
                    listOf(
                        true,
                        "Test take thing",
                        "umbrella",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        false,
                        false,
                    ),
                ),
                values,
            )
        }

    @Test
    fun `AC-108 Yours that can't be read says so instead of being empty`() =
        storageTest {
            lists.ensureStarterLists()
            sql("DROP TABLE leaving_own")

            assertEquals(Outcome.Failure(LeavingHomeError.StorageFailed), ownThings.ownThings.first())
        }
}

/** An own thing that is on both lists and has a remembered setup: two copies and one setup. */
private suspend fun LeavingHomeUnderTest.ownThingEverywhere(): Uuid {
    lists.ensureStarterLists()
    ownThings.create(EVERYDAY, WORDS_DRAFT)
    val id = own().single().id
    ownThings.addToList(AWAY, id)
    ownThings.addToList(AWAY, id)
    removed(items().first { it.ownId == id && it.listId == AWAY }.id)
    return id
}

private suspend fun LeavingHomeUnderTest.removed(id: Uuid): Removal =
    assertIs<Outcome.Success<Removal>>(items.remove(id)).value

private suspend fun LeavingHomeUnderTest.items(): List<ItemEntity> = database.read(emptyList()) { it.items().items() }

private suspend fun LeavingHomeUnderTest.remembered(): List<ItemEntity> = items().filter { it.listId == null }

private suspend fun LeavingHomeUnderTest.own(): List<OwnThingEntity> =
    database.read(emptyList()) { it.ownThings().all() }

private suspend fun LeavingHomeUnderTest.yours(): List<OwnThing> =
    assertIs<Outcome.Success<List<OwnThing>>>(ownThings.ownThings.first()).value

private suspend fun LeavingHomeUnderTest.deletedRecords(): Map<Uuid, Instant> =
    database.read(emptyList()) { it.deletedRecords().all() }.associate { it.id to it.deletedAt }

/** What is on a list, top to bottom, by code or own name. */
private suspend fun LeavingHomeUnderTest.shown(
    listId: Uuid,
    take: Boolean,
): List<String> =
    items().filter { it.listId == listId && it.isTake == take }.map { it.catalogCode ?: it.name.orEmpty() }

private suspend fun LeavingHomeUnderTest.fill(
    listId: Uuid,
    upTo: Int,
) {
    val present = items().count { it.listId == listId }
    repeat(upTo - present) { assertNull(items.addThing(listId, ReadyThing.KETTLE)) }
}

private fun ItemEntity.setUp(): String =
    "${if (isTake) "take" else "check"} $name $picture $kind $state $temperature $wordReady/$wordOther " +
        "$roomCode $roomText photo=$alwaysPhoto alone=$onlyWhenEmpty"

private fun OwnThingEntity.setUp(): String =
    "${if (isTake) "take" else "check"} $name $picture $kind $state $temperature $wordReady/$wordOther " +
        "$roomCode $roomText photo=$alwaysPhoto alone=$onlyWhenEmpty"

private fun checkDraft(
    name: String,
    picture: String = "fan",
    kind: Kind = Kind.ON_OFF,
    state: ItemState = ItemState.OFF,
    temperature: Int? = null,
    words: Words? = null,
    room: ItemRoom? = null,
    alwaysPhoto: Boolean = false,
    onlyWhenEmpty: Boolean = false,
) = ItemDraft(
    checkNotNull(ItemName.of(name)),
    picture,
    CheckSetup(kind, state, temperature, words, room, alwaysPhoto, onlyWhenEmpty),
)

private fun takeDraft(name: String) = ItemDraft(checkNotNull(ItemName.of(name)), "umbrella", null)

private fun word(text: String) = checkNotNull(Word.of(text))

private fun typedRoom(name: String) = ItemRoom.Typed(checkNotNull(RoomName.of(name)))

/** What an earlier check holds of a thing of the user's. */
private fun checkItem(
    checkId: Uuid,
    ownId: Uuid,
) = CheckItemEntity(
    id = testId(9),
    checkId = checkId,
    itemId = testId(8),
    catalogCode = null,
    ownId = ownId,
    isTake = false,
    position = 0,
    tickedAt = null,
    tickedState = null,
    skipped = false,
    note = null,
    name = "Test thing",
    picture = "fish",
    kind = "ON_OFF",
    wordReady = null,
    wordOther = null,
    temperature = null,
    state = "OFF",
    roomCode = null,
    roomText = null,
    createdAt = NOW,
    updatedAt = NOW,
)
