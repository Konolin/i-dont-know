package com.konolin.idontknow.addons.leavinghome.ui.form

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import com.konolin.idontknow.addons.leavinghome.domain.ItemRoom
import com.konolin.idontknow.addons.leavinghome.domain.Room
import com.konolin.idontknow.addons.leavinghome.domain.RoomName
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cancel
import com.konolin.idontknow.addons.leavinghome.resources.leaving_discard
import com.konolin.idontknow.addons.leavinghome.resources.leaving_discard_title
import com.konolin.idontknow.addons.leavinghome.resources.leaving_keep_editing
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_bathroom
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_none
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_other
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save
import com.konolin.idontknow.core.ui.AppTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals

private const val TYPED = "Test room"

/** The room of a check item and its dialog, as the item form shows them. */
@OptIn(ExperimentalTestApi::class)
class RoomDialogTest {
    private var choices by mutableStateOf(FormChoices("oven"))

    @Test
    fun `AC-30 no room, a ready-made one and one another thing has can be picked`() =
        roomTest {
            openRooms()
            tap(Res.string.leaving_room_bathroom)
            assertPicked(ItemRoom.Ready(Room.BATHROOM))

            openRooms()
            tap(TYPED)
            assertPicked(typedRoom(TYPED))

            openRooms()
            tap(Res.string.leaving_room_none)
            assertPicked(null)
        }

    @Test
    fun `AC-30 a typed room that is offered, whatever its capitals, counts as that one`() =
        roomTest {
            openRooms()
            field().performTextReplacement("  kITCHEN ")
            tap(Res.string.leaving_save)
            assertPicked(ItemRoom.Ready(Room.KITCHEN))

            openRooms()
            field().performTextReplacement("test ROOM")
            tap(Res.string.leaving_save)
            assertPicked(typedRoom(TYPED))

            openRooms()
            field().performTextReplacement("  Test attic ")
            tap(Res.string.leaving_save)
            assertPicked(typedRoom("Test attic"))
        }

    @Test
    fun `AC-30 typing No room counts as no room, and a room just typed is offered again as picked`() =
        roomTest {
            openRooms()
            field().performTextReplacement("Test attic")
            tap(Res.string.leaving_save)

            openRooms()
            onNode(hasText("Test attic") and isSelectable()).assertIsSelected()
            field().performTextReplacement("no ROOM")
            tap(Res.string.leaving_save)

            assertPicked(null)
        }

    @Test
    fun `AC-30 a typed room has 1 to 30 characters`() =
        roomTest {
            openRooms()
            save().assertIsNotEnabled()
            field().performTextReplacement("   ")
            save().assertIsNotEnabled()

            field().performTextReplacement("a".repeat(30))
            field().performTextInput("b")
            tap(Res.string.leaving_save)

            assertPicked(typedRoom("a".repeat(30)))
        }

    @Test
    fun `AC-33 the room dialog asks before it drops what was typed`() =
        roomTest {
            openRooms()
            // Nothing typed: it closes at once.
            tap(Res.string.leaving_cancel)
            onNode(isField()).assertDoesNotExist()

            openRooms()
            field().performTextInput("Test attic")
            tap(Res.string.leaving_cancel)
            onNode(hasText(getString(Res.string.leaving_discard_title))).assertExists()
            tap(Res.string.leaving_keep_editing)
            field().assertTextContains("Test attic")

            tap(Res.string.leaving_cancel)
            tap(Res.string.leaving_discard)
            onNode(isField()).assertDoesNotExist()
            assertPicked(null)
        }

    private fun roomTest(test: suspend ComposeUiTest.() -> Unit) =
        runComposeUiTest {
            setContent {
                AppTheme { CheckSettings(choices, listOf(TYPED)) { choices = it } }
            }
            test()
        }

    private fun assertPicked(room: ItemRoom?) = assertEquals(room, choices.room)

    private suspend fun ComposeUiTest.openRooms() = tap(Res.string.leaving_room)

    private suspend fun ComposeUiTest.tap(label: StringResource) = tap(getString(label))

    private fun ComposeUiTest.tap(label: String) {
        onNode(hasText(label) and hasClickAction()).performClick()
        waitForIdle()
    }

    private suspend fun ComposeUiTest.save() = onNode(hasText(getString(Res.string.leaving_save)) and hasClickAction())

    private suspend fun isField() =
        hasSetTextAction() and hasContentDescription(getString(Res.string.leaving_room_other), substring = true)

    private suspend fun ComposeUiTest.field() = onNode(isField()).also { it.performScrollTo() }

    private fun typedRoom(name: String) = ItemRoom.Typed(checkNotNull(RoomName.of(name)))
}
