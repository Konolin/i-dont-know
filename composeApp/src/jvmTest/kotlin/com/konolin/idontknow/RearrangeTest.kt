package com.konolin.idontknow

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.addons_change_failed
import com.konolin.idontknow.resources.menu_rearrange
import com.konolin.idontknow.resources.nav_home
import com.konolin.idontknow.resources.nav_settings
import com.konolin.idontknow.resources.rearrange_done
import okio.FileSystem
import okio.SYSTEM
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** Changing the order of the rooms. */
@OptIn(ExperimentalTestApi::class)
class RearrangeTest {
    private val addons = List(5) { FakeAddon(number = it + 1) }

    @Test
    fun `AC-59 the rooms are a list in room order under their own title without the bottom bar`() =
        runShellTest(*addons.toTypedArray()) {
            launchApp { koin ->
                koin.addToHouse(addons[2], addons[0], addons[1], addons[4], addons[3])
                openTab(Res.string.nav_settings)
                openRearranging()

                onNode(isHeading() and hasText(getString(Res.string.menu_rearrange))).assertExists()
                onNode(isSelectable()).assertDoesNotExist()
                assertOrder(addons[2], addons[0], addons[1], addons[4], addons[3])
                // Only the ends of the list can't go further.
                earlier(addons[2]).assertIsNotEnabled()
                later(addons[2]).assertIsEnabled()
                earlier(addons[3]).assertIsEnabled()
                later(addons[3]).assertIsNotEnabled()
                assertTapTargetsAreAccessible()

                // Where the new order can be seen, not where the menu was opened.
                tap(Res.string.rearrange_done)
                onNode(isSelectable() and hasText(getString(Res.string.nav_home))).assertIsSelected()
            }
        }

    @Test
    fun `AC-59 with two rooms each can only go to the other's place`() =
        runShellTest(*addons.toTypedArray()) {
            launchApp { koin ->
                koin.addToHouse(addons[0], addons[1])
                openRearranging()

                later(addons[0]).performClick()

                waitUntilOrderIs(addons[1], addons[0])
                earlier(addons[1]).assertIsNotEnabled()
                later(addons[0]).assertIsNotEnabled()
            }
        }

    @Test
    fun `AC-59 an addon that this version doesn't have keeps its place in the stored list`() =
        runShellTest(addons[0], addons[1]) {
            val list = root / "added-addons.json"
            FileSystem.SYSTEM.write(list) { writeUtf8("""["fake-addon-1","from-a-later-version","fake-addon-2"]""") }
            launchApp {
                openRearranging()

                earlier(addons[1]).performClick()

                waitUntilOrderIs(addons[1], addons[0])
            }
            assertEquals(
                """["fake-addon-2","from-a-later-version","fake-addon-1"]""",
                FileSystem.SYSTEM.read(list) { readUtf8() },
            )
        }

    @Test
    fun `AC-59 when a move can't be saved the list keeps the stored order and says so`() =
        runShellTest(addons[0], addons[1]) {
            launchApp { koin ->
                koin.addToHouse(addons[0], addons[1])
                openRearranging()
                // DataStore writes to this file first. A directory in its place refuses that, like a full disk.
                FileSystem.SYSTEM.createDirectories(root / "added-addons.json.tmp" / "in-the-way")

                later(addons[0]).performClick()

                waitUntilShown(Res.string.addons_change_failed)
                assertOrder(addons[0], addons[1])
            }
        }

    @Test
    fun `AC-6 back only closes rearranging`() =
        runShellTest(addons[0], addons[1]) {
            launchApp { koin ->
                koin.addToHouse(addons[0], addons[1])
                openRearranging()

                pressBack()

                onNode(isSelectable() and hasText(getString(Res.string.nav_home))).assertIsSelected()
                onNodeWithText(getString(Res.string.rearrange_done)).assertDoesNotExist()
                assertFalse(hasLeftApp)
            }
        }

    private suspend fun ComposeUiTest.assertOrder(vararg addons: FakeAddon) {
        val tops = addons.map { later(it).getBoundsInRoot().top }
        assertEquals(tops.sorted(), tops)
    }
}
