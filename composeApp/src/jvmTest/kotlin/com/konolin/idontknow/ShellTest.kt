package com.konolin.idontknow

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.navigation3.runtime.NavKey
import com.konolin.idontknow.core.addonapi.RoomColor
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.app_title
import com.konolin.idontknow.resources.menu_open
import com.konolin.idontknow.resources.nav_add
import com.konolin.idontknow.resources.nav_addons
import com.konolin.idontknow.resources.nav_home
import com.konolin.idontknow.resources.nav_settings
import com.konolin.idontknow.resources.nav_today
import com.konolin.idontknow.resources.quick_add_title
import com.konolin.idontknow.resources.today_title
import com.konolin.idontknow.shell.AddonRoute
import com.konolin.idontknow.shell.HomeRoute
import com.konolin.idontknow.shell.ShellViewModel
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The bars and moving between screens. */
@OptIn(ExperimentalTestApi::class)
class ShellTest {
    private val addon = FakeAddon()

    @Test
    fun `AC-1 each of the four screens has its title and the menu button`() =
        runShellTest {
            launchApp {
                mapOf(
                    Res.string.nav_home to Res.string.app_title,
                    Res.string.nav_today to Res.string.today_title,
                    Res.string.nav_addons to Res.string.app_title,
                    Res.string.nav_settings to Res.string.app_title,
                ).forEach { (item, title) ->
                    barItem(item).performClick()

                    onNode(isHeading()).assertIsDisplayed()
                    assertEquals(1, onAllNodes(isHeading() and hasText(getString(title))).fetchSemanticsNodes().size)
                    onNodeWithContentDescription(getString(Res.string.menu_open)).assertIsDisplayed()
                }
            }
        }

    @Test
    fun `AC-2 the bottom bar has its five items in order`() =
        runShellTest {
            launchApp {
                val items =
                    listOf(
                        barItem(Res.string.nav_home),
                        barItem(Res.string.nav_today),
                        onNodeWithContentDescription(getString(Res.string.nav_add)),
                        barItem(Res.string.nav_addons),
                        barItem(Res.string.nav_settings),
                    )

                items.forEach { item -> item.assertIsDisplayed() }
                val lefts = items.map { item -> item.getBoundsInRoot().left }
                assertEquals(lefts.sorted(), lefts)
            }
        }

    @Test
    fun `AC-62 a tap on the word under the Add button opens quick add too`() =
        runShellTest {
            launchApp {
                onNodeWithContentDescription(getString(Res.string.nav_add)).performTouchInput {
                    click(bottomCenter + Offset(0f, 14f))
                }

                waitUntilShown(Res.string.quick_add_title)
            }
        }

    @Test
    fun `AC-3 and AC-4 the app starts on Home and marks the item whose screen is shown`() =
        runShellTest(addon) {
            launchApp { koin ->
                koin.addToHouse(addon)
                barItem(Res.string.nav_home).assertIsSelected()
                // Only Home names the rooms.
                waitUntilShown(addon.roomName)

                listOf(Res.string.nav_settings, Res.string.nav_today, Res.string.nav_addons).forEach { item ->
                    barItem(item).performClick()

                    barItem(item).assertIsSelected()
                    barItem(Res.string.nav_home).assertIsNotSelected()
                    onNodeWithText(getString(addon.roomName)).assertDoesNotExist()
                }
                barItem(Res.string.nav_home).performClick()
                waitUntilShown(addon.roomName)

                // Home isn't open twice, so one step back leaves the app (AC-6).
                pressBack()
                assertTrue(hasLeftApp)
            }
        }

    @Test
    fun `AC-5 AC-6 and AC-8 a tap on a room opens the addon without the bottom bar and back closes one screen`() =
        runShellTest(addon) {
            launchApp { koin ->
                koin.addToHouse(addon)
                waitUntilShown(addon.displayName)

                onNodeWithText(getString(addon.displayName)).performClick()
                onNodeWithText(getString(FakeAddon.openDetailLabel)).performClick()
                onNodeWithText(getString(FakeAddon.detailTitle)).assertIsDisplayed()
                barItem(Res.string.nav_home).assertDoesNotExist()

                onNodeWithText(getString(FakeAddon.backLabel)).performClick()
                onNodeWithText(getString(FakeAddon.openDetailLabel)).assertIsDisplayed()
                barItem(Res.string.nav_home).assertDoesNotExist()

                pressBack()
                barItem(Res.string.nav_home).assertIsSelected()
                assertFalse(hasLeftApp)
            }
        }

    @Test
    fun `AC-6 a double tap opens a screen once, so one step back closes it`() {
        val shell = ShellViewModel()
        val room = AddonRoute(addon.id, addon.startRoute)

        shell.open(room)
        shell.open(room)
        assertEquals(listOf(HomeRoute, room), shell.backStack.value)

        shell.back()
        assertEquals(listOf<NavKey>(HomeRoute), shell.backStack.value)
    }

    @Test
    fun `AC-6 system back shows Home from every other tab and leaves the app from Home`() =
        runShellTest {
            listOf(Res.string.nav_today, Res.string.nav_addons, Res.string.nav_settings).forEach { item ->
                launchApp {
                    // Going through another tab first: back must not walk through every tab that was visited.
                    barItem(Res.string.nav_settings).performClick()
                    barItem(item).performClick()

                    pressBack()
                    barItem(Res.string.nav_home).assertIsSelected()
                    assertFalse(hasLeftApp)

                    pressBack()
                    assertTrue(hasLeftApp)
                }
            }
        }

    @Test
    fun `AC-50 an addon opens in its room colour`() {
        lateinit var inAddon: ColorScheme
        val amber =
            FakeAddon(roomColor = RoomColor.AMBER, startContent = { inAddon = MaterialTheme.colorScheme })
        runShellTest(amber) {
            launchApp { koin ->
                koin.addToHouse(amber)
                waitUntilShown(amber.displayName)
                onNodeWithText(getString(amber.displayName)).performClick()
                waitForIdle()

                // The light amber of docs/design/direction.md.
                assertEquals(0xFF805209, inAddon.primary.toHex())
                assertEquals(0xFFF6E3BC, inAddon.primaryContainer.toHex())
            }
        }
    }

    @Test
    fun `AC-8 a tap on a room opens that room's addon and no other`() {
        val first = FakeAddon(1)
        val second = FakeAddon(2)
        runShellTest(first, second) {
            launchApp { koin ->
                koin.addToHouse(first, second)
                waitUntilShown(second.displayName)

                onNodeWithText(getString(second.displayName)).performClick()
                waitForIdle()

                onNodeWithText(getString(FakeAddon.openDetailLabel)).assertIsDisplayed()
                onNodeWithText(getString(second.displayName)).assertIsDisplayed()
                onNodeWithText(getString(first.displayName)).assertDoesNotExist()
            }
        }
    }

    @Test
    fun `AC-50 an addon's second screen has its room colour too`() {
        val amber = FakeAddon(roomColor = RoomColor.AMBER)
        runShellTest(amber) {
            launchApp { koin ->
                koin.addToHouse(amber)
                waitUntilShown(amber.displayName)
                onNodeWithText(getString(amber.displayName)).performClick()
                onNodeWithText(getString(FakeAddon.openDetailLabel)).performClick()
                waitForIdle()

                val pixels = onNodeWithText(getString(FakeAddon.backLabel)).captureToImage().toPixelMap()
                val colors = (0 until pixels.width).flatMap { x -> (0 until pixels.height).map { y -> pixels[x, y] } }

                // The light amber of docs/design/direction.md, which fills the screen's button.
                assertContains(colors.map { it.toHex() }, 0xFF805209)
            }
        }
    }

    private suspend fun ComposeUiTest.barItem(label: StringResource): SemanticsNodeInteraction =
        onNode(isSelectable() and hasText(getString(label)))
}
