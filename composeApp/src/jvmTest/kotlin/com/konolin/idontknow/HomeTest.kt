package com.konolin.idontknow

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.core.addonapi.RoomColor
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.home.HomeContent
import com.konolin.idontknow.home.HomeUiState
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.home_add_room
import com.konolin.idontknow.resources.home_empty
import com.konolin.idontknow.resources.home_empty_action
import com.konolin.idontknow.resources.home_load_failed
import com.konolin.idontknow.resources.home_retry
import com.konolin.idontknow.resources.nav_addons
import okio.FileSystem
import okio.SYSTEM
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The house. */
@OptIn(ExperimentalTestApi::class)
class HomeTest {
    private val addons = List(5) { FakeAddon(number = it + 1) }

    @Test
    fun `AC-7 rooms fill two to a floor from the ground floor up in the order they were added`() =
        shellWithRooms(3, 1, 2) {
            val first = room(3)
            val second = room(1)
            val upstairs = room(2)

            assertTrue(second.left > first.right)
            assertEquals(first.top, second.top)
            assertEquals(first.left, upstairs.left)
            assertTrue(upstairs.bottom < first.top)
        }

    @Test
    fun `AC-7 a room shows the addon's name and the room's name`() =
        shellWithRooms(1) {
            val room = onNodeWithText(getString(addons[0].displayName))

            room.assertIsDisplayed()
            assertContains(room.fetchSemanticsNode().config.toString(), getString(addons[0].roomName))
        }

    @Test
    fun `AC-9 and AC-10 without addons Home invites the user to the catalog`() =
        runShellTest(*addons.toTypedArray()) {
            launchApp {
                waitUntilShown(Res.string.home_empty)
                onNodeWithText(getString(Res.string.home_add_room)).assertDoesNotExist()

                onNodeWithText(getString(Res.string.home_empty_action)).performClick()

                assertAddonsScreen()
            }
        }

    @Test
    fun `AC-24 an added addon that this version doesn't have gets no room`() =
        runShellTest(addons[0], addons[1]) {
            launchApp { koin ->
                koin.addToHouse(addons[2], addons[0])

                waitUntilShown(addons[0].displayName)

                // It takes no place either: the first room is on the left.
                assertTrue(room(1).right < onNodeWithText(getString(Res.string.home_add_room)).getBoundsInRoot().left)
            }
        }

    @Test
    fun `AC-44 a list that can't be read is not called empty and can be read again`() =
        runShellTest(*addons.toTypedArray()) {
            launchApp { koin -> koin.addToHouse(addons[0]) }
            val list = root / "added-addons.json"
            val stored = FileSystem.SYSTEM.read(list) { readByteString() }
            // Nobody can read a directory as a file, like a list on a locked iPhone.
            FileSystem.SYSTEM.delete(list)
            FileSystem.SYSTEM.createDirectory(list)

            launchApp {
                waitUntilShown(Res.string.home_load_failed)
                onNodeWithText(getString(Res.string.home_empty)).assertDoesNotExist()
                assertTapTargetsAreAccessible()

                FileSystem.SYSTEM.delete(list)
                FileSystem.SYSTEM.write(list) { write(stored) }
                onNodeWithText(getString(Res.string.home_retry)).performClick()

                waitUntilShown(addons[0].displayName)
                onNodeWithText(getString(Res.string.home_load_failed)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-50 a room has the tint and the accent of its colour`() {
        val lilac = FakeAddon(roomColor = RoomColor.LILAC)
        runShellTest(lilac) {
            launchApp { koin ->
                koin.addToHouse(lilac)
                waitUntilShown(lilac.displayName)
                waitForIdle()

                val pixels = onNodeWithText(getString(lilac.displayName)).captureToImage().toPixelMap()
                val colors = (0 until pixels.width).flatMap { x -> (0 until pixels.height).map { y -> pixels[x, y] } }

                // The light lilac of docs/design/direction.md.
                assertEquals(
                    0xFFE3DDEF,
                    colors
                        .groupingBy { it }
                        .eachCount()
                        .maxBy { it.value }
                        .key
                        .toHex(),
                )
                assertContains(colors.map { it.toHex() }, 0xFF5C4A85)
            }
        }
    }

    @Test
    fun `AC-51 the next free place leads to the catalog`() =
        shellWithRooms(1, 2) {
            val free = onNodeWithText(getString(Res.string.home_add_room))
            // Both places on the ground floor are taken, so it is on a floor of its own.
            assertTrue(free.getBoundsInRoot().bottom < room(1).top)
            assertEquals(room(1).left, free.getBoundsInRoot().left)

            free.performClick()

            assertAddonsScreen()
        }

    @Test
    fun `AC-51 there is no free place once every addon is added`() =
        shellWithRooms(1, 2, 3, 4, 5) {
            onNodeWithText(getString(Res.string.home_add_room)).assertDoesNotExist()
        }

    @Test
    fun `AC-52 a tall house opens at the ground floor and scrolls`() =
        runComposeUiTest {
            setContent {
                Box(Modifier.size(width = 360.dp, height = 300.dp)) {
                    HomeContent(
                        HomeUiState.Loaded(addons, doneToday = emptySet(), hasFreeRoom = false, wasReset = false),
                        {},
                        {},
                        {},
                    )
                }
            }
            val top = onNodeWithText(getString(addons[4].displayName))
            onNodeWithText(getString(addons[0].displayName)).assertIsDisplayed()
            top.assertIsNotDisplayed()

            top.performScrollTo()

            top.assertIsDisplayed()
        }

    @Test
    fun `AC-37 rooms and the free place have a label and are large enough`() =
        shellWithRooms(1) { assertTapTargetsAreAccessible() }

    /** Starts the app with these of the five [addons] added, in this order. */
    private fun shellWithRooms(
        vararg numbers: Int,
        test: suspend ComposeUiTest.() -> Unit,
    ) = runShellTest(*addons.toTypedArray()) {
        launchApp { koin ->
            koin.addToHouse(*numbers.map { addons[it - 1] }.toTypedArray())
            waitUntilShown(addons[numbers.last() - 1].displayName)
            waitForIdle()
            test()
        }
    }

    private suspend fun ComposeUiTest.room(number: Int) =
        onNodeWithText(getString(addons[number - 1].displayName)).getBoundsInRoot()

    private suspend fun ComposeUiTest.assertAddonsScreen() =
        onNode(isSelectable() and hasText(getString(Res.string.nav_addons))).assertIsSelected()
}

/** As written in docs/design/direction.md, opaque. */
fun Color.toHex(): Long = toArgb().toLong() and 0xFFFFFFFF
