package com.konolin.idontknow.addons.leavinghome.ui.form

import com.konolin.idontknow.addons.leavinghome.LeavingHomeUnderTest
import com.konolin.idontknow.addons.leavinghome.data.ItemEntity
import com.konolin.idontknow.addons.leavinghome.data.NOW
import com.konolin.idontknow.addons.leavinghome.data.storageTest
import com.konolin.idontknow.addons.leavinghome.data.testId
import com.konolin.idontknow.addons.leavinghome.domain.CheckSetup
import com.konolin.idontknow.addons.leavinghome.domain.ItemDraft
import com.konolin.idontknow.addons.leavinghome.domain.ItemName
import com.konolin.idontknow.addons.leavinghome.domain.ItemRoom
import com.konolin.idontknow.addons.leavinghome.domain.ItemState
import com.konolin.idontknow.addons.leavinghome.domain.Kind
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
import com.konolin.idontknow.addons.leavinghome.domain.Room
import com.konolin.idontknow.addons.leavinghome.domain.RoomName
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_oven
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_empty
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_full
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.uuid.Uuid

private val EVERYDAY = Uuid.parse("00000000-0000-4000-8000-000000001000")
private val AWAY = Uuid.parse("00000000-0000-4000-8000-000000002000")

/** What the form opens with, and what saving it unchanged does. */
class FormOpeningTest {
    @Test
    fun `AC-23 a new thing starts with no name, the first picture, on or off and off, no room, no switch on`() =
        storageTest {
            lists.ensureStarterLists()

            val opened = open(FormTarget.New(isTake = false))

            val editing = opened.editing()
            assertEquals(
                FormChoices("oven", Kind.ON_OFF, ItemState.OFF, 18, null, alwaysPhoto = false, onlyWhenEmpty = false),
                editing.choices,
            )
            assertEquals(Texts("", "", ""), opened.texts)
            assertEquals(listOf(false, null, EVERYDAY), listOf(editing.isTake, editing.ownId, editing.list?.id))

            val take = open(FormTarget.New(isTake = true)).editing()
            assertEquals(true to "keys", take.isTake to take.choices.picture)
        }

    @Test
    fun `AC-14 a ready-made thing opens with its values, and can't be deleted from Yours`() =
        storageTest {
            lists.ensureStarterLists()
            val oven = rows().single { it.listId == EVERYDAY && it.catalogCode == "oven" }

            val opened = open(FormTarget.OnList(oven.id))

            val editing = opened.editing()
            assertEquals(
                FormChoices("oven", Kind.ON_OFF, ItemState.OFF, room = ItemRoom.Ready(Room.KITCHEN)),
                editing.choices,
            )
            assertEquals(getString(Res.string.leaving_thing_oven), opened.texts.name)
            assertNull(editing.ownId)
        }

    @Test
    fun `AC-32 saving a starter or ready-made thing without a change keeps every value`() =
        storageTest {
            lists.ensureStarterLists()
            // With words that are in the phone's language until the user changes them.
            items.addThing(EVERYDAY, ReadyThing.BOWL)
            val before = rows()
            clock.time = NOW + 1.hours

            before.forEach { item ->
                val opened = open(FormTarget.OnList(item.id), checkNotNull(item.listId))
                val draft = checkNotNull(draftOf(opened.editing(), opened.texts, opened.defaults))
                assertNull(items.change(item.id, draft))
            }

            assertEquals(before.map { it.copy(updatedAt = NOW) }, rows().map { it.copy(updatedAt = NOW) })
        }

    @Test
    fun `AC-29 a ready-made thing with words opens with them filled in`() =
        storageTest {
            lists.ensureStarterLists()
            items.addThing(EVERYDAY, ReadyThing.BOWL)

            val opened = open(FormTarget.OnList(rows().single { it.catalogCode == "bowl" }.id))

            assertEquals(Kind.WORDS, opened.editing().choices.kind)
            assertEquals(
                getString(Res.string.leaving_word_full) to getString(Res.string.leaving_word_empty),
                opened.texts.ready to opened.texts.other,
            )
        }

    @Test
    fun `AC-22 a thing under Yours opens with its values, and saving it unchanged keeps them`() =
        storageTest {
            lists.ensureStarterLists()
            val new = open(FormTarget.New(isTake = false))
            val choices =
                new.editing().choices.copy(
                    picture = "fish",
                    kind = Kind.WORDS,
                    state = ItemState.WORDS,
                    room = ItemRoom.Typed(checkNotNull(RoomName.of("Test room"))),
                    alwaysPhoto = true,
                    onlyWhenEmpty = true,
                )
            val typed = Texts("Test thing", "test ready", "test other")
            val draft = checkNotNull(draftOf(new.editing().copy(choices = choices), typed, new.defaults))
            assertNull(ownThings.create(EVERYDAY, draft))
            val own = database.read(emptyList()) { it.ownThings().all() }.single()
            val copy = rows().single { it.ownId == own.id }

            val opened = open(FormTarget.Own(own.id))

            val editing = opened.editing()
            assertEquals(choices, editing.choices)
            assertEquals(typed, opened.texts)
            assertEquals(own.id to null, editing.ownId to editing.list)
            val unchanged = checkNotNull(draftOf(editing, opened.texts, opened.defaults))
            assertNull(ownThings.change(own.id, unchanged))
            val saved = database.read(emptyList()) { it.ownThings().all() }.single()
            assertEquals(own.copy(updatedAt = NOW), saved.copy(updatedAt = NOW))
            // AC-34: the copy on a list is the user's own too.
            assertEquals(own.id, open(FormTarget.OnList(copy.id)).editing().ownId)
        }

    @Test
    fun `AC-30 the rooms the user typed for the things on any list are offered, each once`() =
        storageTest {
            lists.ensureStarterLists()
            val (first, second, third) = rows().filter { it.listId == EVERYDAY && !it.isTake }
            val other = rows().first { it.listId == AWAY && !it.isTake }
            database.write {
                it.items().updateItem(first.copy(roomCode = null, roomText = "Test study"))
                it.items().updateItem(second.copy(roomCode = null, roomText = "Test study"))
                it.items().updateItem(third.copy(roomCode = null, roomText = "Test attic"))
                it.items().updateItem(other.copy(roomCode = null, roomText = "Test cellar"))
            }

            // Also one that only a thing under Yours has, and one typed with other capitals.
            ownThings.create(EVERYDAY, inRoom("Test loft"))
            ownThings.create(EVERYDAY, inRoom("test STUDY"))
            database.write { rows ->
                rows
                    .items()
                    .items()
                    .filter { it.ownId != null }
                    .forEach { rows.items().deleteItem(it.id) }
            }

            val rooms = open(FormTarget.New(isTake = false)).editing().typedRooms

            assertEquals(listOf("Test attic", "Test cellar", "Test loft", "Test study"), rooms.sorted())
        }

    @Test
    fun `AC-14 a thing that is gone leaves nothing to edit`() =
        storageTest {
            lists.ensureStarterLists()

            assertEquals(ItemFormUiState.Done, open(FormTarget.OnList(testId(1))).state)
            assertEquals(ItemFormUiState.Done, open(FormTarget.Own(testId(2))).state)
            assertEquals(ItemFormUiState.Done, open(FormTarget.New(isTake = false), testId(3)).state)
        }

    @Test
    fun `AC-108 what can't be read is said instead of an empty form`() =
        storageTest {
            val failed = Outcome.Failure(LeavingHomeError.StorageFailed)
            val none = Outcome.Success(emptyList<Nothing>())
            val target = FormTarget.New(isTake = false)

            assertEquals(ItemFormUiState.Failed, openForm(EVERYDAY, target, failed, none).state)
            assertEquals(ItemFormUiState.Failed, openForm(EVERYDAY, target, none, failed).state)
        }

    private suspend fun LeavingHomeUnderTest.open(
        target: FormTarget,
        listId: Uuid = EVERYDAY,
    ): Opened = openForm(listId, target, lists.lists.first(), ownThings.ownThings.first())

    private fun Opened.editing(): ItemFormUiState.Editing = assertIs<ItemFormUiState.Editing>(state)

    private suspend fun LeavingHomeUnderTest.rows(): List<ItemEntity> =
        database.read(emptyList()) { it.items().items() }
}

private fun inRoom(room: String) =
    ItemDraft(
        checkNotNull(ItemName.of("Test thing")),
        "fan",
        CheckSetup(
            Kind.ON_OFF,
            ItemState.OFF,
            null,
            null,
            ItemRoom.Typed(checkNotNull(RoomName.of(room))),
            false,
            false,
        ),
    )
