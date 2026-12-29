package com.konolin.idontknow

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.ui.resources.nav_back
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.about_font_licence
import com.konolin.idontknow.resources.about_licence_title
import com.konolin.idontknow.resources.about_version
import com.konolin.idontknow.resources.app_title
import com.konolin.idontknow.resources.export_title
import com.konolin.idontknow.resources.home_load_failed
import com.konolin.idontknow.resources.home_retry
import com.konolin.idontknow.resources.menu_about
import com.konolin.idontknow.resources.menu_backup
import com.konolin.idontknow.resources.menu_close
import com.konolin.idontknow.resources.menu_floor
import com.konolin.idontknow.resources.menu_floor_ground
import com.konolin.idontknow.resources.menu_privacy
import com.konolin.idontknow.resources.menu_rearrange
import com.konolin.idontknow.resources.nav_home
import com.konolin.idontknow.resources.nav_settings
import com.konolin.idontknow.resources.privacy_text
import okio.FileSystem
import okio.SYSTEM
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import com.konolin.idontknow.core.ui.resources.Res as UiRes

/** The side menu and the screens that only it opens. */
@OptIn(ExperimentalTestApi::class)
class MenuTest {
    private val addons = List(5) { FakeAddon(number = it + 1) }

    @Test
    fun `AC-57 the menu lists the floors from the ground up with their rooms and then the rest`() =
        runShellTest(*addons.toTypedArray()) {
            launchApp { koin ->
                koin.addToHouse(addons[2], addons[0], addons[1], addons[3], addons[4])
                waitUntilShown(addons[4].displayName)
                openMenu()

                val rows =
                    listOf(
                        menuRow(Res.string.menu_floor_ground) and shows(addons[2], addons[0]),
                        menuRow(Res.string.menu_floor, 1) and shows(addons[1], addons[3]),
                        menuRow(Res.string.menu_floor, 2) and shows(addons[4]),
                        menuRow(Res.string.menu_rearrange),
                        menuRow(Res.string.menu_backup),
                        menuRow(Res.string.menu_privacy),
                        menuRow(Res.string.menu_about),
                    ).map { onNode(it).getBoundsInRoot().top }

                assertEquals(rows.sorted(), rows)
                onNode(menuRow(Res.string.menu_floor, 3)).assertDoesNotExist()
                assertTapTargetsAreAccessible()
            }
        }

    @Test
    fun `AC-57 there is something to rearrange only with two rooms`() =
        runShellTest(*addons.toTypedArray()) {
            launchApp { koin ->
                koin.addToHouse(addons[0])
                // Home names a floor too, in its free room.
                openTab(Res.string.nav_settings)
                openMenu()
                waitUntilShown(Res.string.menu_floor_ground)
                onNode(menuRow(Res.string.menu_rearrange)).assertDoesNotExist()

                koin.addToHouse(addons[1])
                waitUntilShown(Res.string.menu_rearrange)
                onNode(menuRow(Res.string.menu_floor, 1)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-57 an empty house still has its ground floor in the menu`() =
        runShellTest(addons[0]) {
            launchApp {
                openMenu()
                waitUntilShown(Res.string.menu_floor_ground)
                onNode(menuRow(Res.string.menu_floor, 1)).assertDoesNotExist()
                onNode(menuRow(Res.string.menu_rearrange)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-57 AC-6 the button, a tap outside and back only close the menu`() {
        val waysToClose =
            listOf<suspend FlowTest.(ComposeUiTest) -> Unit>(
                { it.onNodeWithContentDescription(getString(Res.string.menu_close)).performClick() },
                // The last item of the bottom bar is beside the menu.
                {
                    it
                        .onNode(
                            isSelectable() and hasText(getString(Res.string.nav_settings)),
                        ).performTouchInput { click() }
                },
                { pressBack() },
            )
        runShellTest(addons[0]) {
            launchApp { koin ->
                koin.addToHouse(addons[0])
                openTab(Res.string.nav_settings)
                waysToClose.forEach { close ->
                    openMenu()

                    close(this)

                    waitUntilMenuIsClosed()
                    onNode(isSelectable() and hasText(getString(Res.string.nav_settings))).assertIsSelected()
                    assertFalse(hasLeftApp)
                }
            }
        }
    }

    @Test
    fun `AC-58 a floor in the menu shows Home at that floor, each time it is tapped`() =
        // With large text the house is taller than the screen, which starts at the ground floor.
        runShellTest(*addons.toTypedArray(), fontScale = 2f) {
            launchApp { koin ->
                koin.addToHouse(*addons.toTypedArray())
                waitUntilShown(addons[4].displayName)
                waitForIdle()
                assertTrue(unclippedRoom(addons[4]).top < 64.dp)
                openTab(Res.string.nav_settings)

                openMenu()
                onNode(menuRow(Res.string.menu_floor, 2)).performClick()
                assertHomeShowsWhole(addons[4])

                repeat(2) {
                    openMenu()
                    onNode(menuRow(Res.string.menu_floor_ground)).performClick()
                    assertHomeShowsWhole(addons[0])

                    // Away from the floor by hand.
                    onNode(hasScrollAction()).performTouchInput { swipeDown() }
                    waitForIdle()
                    assertTrue(unclippedRoom(addons[0]).bottom > barTop)
                }
            }
        }

    @Test
    fun `AC-60 back up to a file opens the export and back returns to where the menu was opened`() =
        runShellTest(addons[0]) {
            launchApp {
                openTab(Res.string.nav_settings)
                openMenu()
                onNode(menuRow(Res.string.menu_backup)).performClick()

                assertScreen(Res.string.export_title)

                pressBack()
                onNode(isSelectable() and hasText(getString(Res.string.nav_settings))).assertIsSelected()
            }
        }

    @Test
    fun `AC-61 privacy says what happens to the data`() =
        runShellTest(addons[0]) {
            launchApp {
                openTab(Res.string.nav_settings)
                openMenu()
                onNode(menuRow(Res.string.menu_privacy)).performClick()

                assertScreen(Res.string.menu_privacy)
                waitUntilShown(Res.string.privacy_text)
                assertTapTargetsAreAccessible()

                onNodeWithContentDescription(getString(UiRes.string.nav_back)).performClick()
                onNode(isSelectable() and hasText(getString(Res.string.nav_settings))).assertIsSelected()
            }
        }

    @Test
    fun `AC-61 about shows the version and opens the whole licence of the font`() =
        runShellTest(addons[0]) {
            launchApp {
                openTab(Res.string.nav_settings)
                openMenu()
                onNode(menuRow(Res.string.menu_about)).performClick()
                assertScreen(Res.string.menu_about)
                waitUntilShown(Res.string.app_title)
                onNodeWithText(getString(Res.string.about_version, APP_VERSION)).assertExists()
                assertTapTargetsAreAccessible()

                tap(Res.string.about_font_licence)
                assertScreen(Res.string.about_licence_title)
                val shown = onNode(hasText("SIL OPEN FONT LICENSE", substring = true)).fetchSemanticsNode()
                val file = UiRes.readBytes("files/OFL.txt").decodeToString()
                assertEquals(
                    file.words(),
                    shown.config[SemanticsProperties.Text]
                        .single()
                        .text
                        .words(),
                )

                onNodeWithContentDescription(getString(UiRes.string.nav_back)).performClick()
                assertScreen(Res.string.menu_about)
                onNodeWithContentDescription(getString(UiRes.string.nav_back)).performClick()
                onNode(isSelectable() and hasText(getString(Res.string.nav_settings))).assertIsSelected()
            }
        }

    @Test
    fun `AC-65 while the list can't be read the menu says so instead of the floors`() =
        runShellTest(*addons.toTypedArray()) {
            val list = root / "added-addons.json"
            FileSystem.SYSTEM.createDirectories(list)
            launchApp {
                // Settings doesn't show the list, so the message is the menu's.
                openTab(Res.string.nav_settings)
                openMenu()
                waitUntilShown(Res.string.home_load_failed)
                onNode(menuRow(Res.string.menu_floor_ground)).assertDoesNotExist()
                onNode(menuRow(Res.string.menu_rearrange)).assertDoesNotExist()
                onNode(menuRow(Res.string.menu_backup)).assertExists()
                assertTapTargetsAreAccessible()

                FileSystem.SYSTEM.delete(list)
                tap(Res.string.home_retry)
                waitUntilShown(Res.string.menu_floor_ground)
            }
        }

    /** What the bars leave of the 640 dp high phone. */
    private val barTop = 640.dp - 72.dp

    private suspend fun ComposeUiTest.assertHomeShowsWhole(addon: FakeAddon) {
        waitUntilMenuIsClosed()
        waitForIdle()
        onNode(isSelectable() and hasText(getString(Res.string.nav_home))).assertIsSelected()
        val room = unclippedRoom(addon)
        assertTrue(room.top >= 64.dp && room.bottom <= barTop, "The room is at $room")
    }

    private suspend fun ComposeUiTest.unclippedRoom(addon: FakeAddon) =
        onNode(hasClickAction() and hasText(getString(addon.displayName))).getUnclippedBoundsInRoot()

    /** A screen of its own, titled [title], without the bottom bar (AC-5). */
    private suspend fun ComposeUiTest.assertScreen(title: StringResource) {
        waitUntilMenuIsClosed()
        waitForIdle()
        onNode(isHeading() and hasText(getString(title))).assertExists()
        onNode(isSelectable()).assertDoesNotExist()
    }

    /** The row of a floor names its rooms in room order. */
    private suspend fun shows(vararg addons: FakeAddon): SemanticsMatcher =
        hasText(addons.map { getString(it.roomName) }.joinToString())

    private fun String.words() = split(Regex("[\\s-]+")).filter { it.isNotEmpty() }
}
