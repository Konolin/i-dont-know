package com.konolin.idontknow

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.konolin.idontknow.core.addonapi.AddonDataFailure
import com.konolin.idontknow.core.addonapi.DeleteResult
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.addons_add
import com.konolin.idontknow.resources.addons_added
import com.konolin.idontknow.resources.addons_change_failed
import com.konolin.idontknow.resources.addons_no_permissions
import com.konolin.idontknow.resources.addons_remove
import com.konolin.idontknow.resources.home_empty
import com.konolin.idontknow.resources.home_load_failed
import com.konolin.idontknow.resources.home_retry
import com.konolin.idontknow.resources.nav_addons
import com.konolin.idontknow.resources.nav_home
import com.konolin.idontknow.resources.remove_cancel
import com.konolin.idontknow.resources.remove_delete
import com.konolin.idontknow.resources.remove_delete_failed
import com.konolin.idontknow.resources.remove_dialog_body
import com.konolin.idontknow.resources.remove_dialog_title
import com.konolin.idontknow.resources.remove_keep
import kotlinx.coroutines.CompletableDeferred
import okio.FileSystem
import okio.SYSTEM
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The catalog, on the whole app. */
@OptIn(ExperimentalTestApi::class)
class AddonsTest {
    private val addon = FakeAddon(capabilities = listOf(FakeAddon.capability))
    private val other = FakeAddon(2)

    @Test
    fun `AC-11 AC-12 and AC-13 every addon is listed with its description, permissions and an add button`() =
        runShellTest(addon, other) {
            launchApp {
                openTab(Res.string.nav_addons)
                waitUntilShown(addon.displayName)

                onNodeWithText(getString(other.displayName)).assertIsDisplayed()
                onAllNodesWithText(getString(addon.description)).assertCountEquals(2)
                onNodeWithText(getString(FakeAddon.capability.label)).assertIsDisplayed()
                onNodeWithText(getString(Res.string.addons_no_permissions)).assertIsDisplayed()
                onAllNodesWithText(getString(Res.string.addons_add)).assertCountEquals(2)
                onNodeWithText(getString(Res.string.addons_added)).assertDoesNotExist()
                assertTapTargetsAreAccessible()
            }
        }

    @Test
    fun `AC-15 AC-16 and AC-22 removing an added addon asks first and cancel changes nothing`() =
        catalogWithAddedAddon {
            onNodeWithText(getString(Res.string.addons_added)).assertIsDisplayed()
            onNodeWithText(getString(Res.string.addons_add)).assertDoesNotExist()
            assertTapTargetsAreAccessible()

            tap(Res.string.addons_remove)
            onNodeWithText(getString(Res.string.remove_dialog_title, getString(addon.displayName))).assertIsDisplayed()
            onNodeWithText(getString(Res.string.remove_dialog_body)).assertIsDisplayed()
            onNodeWithText(getString(Res.string.remove_keep)).assertIsDisplayed()
            onNodeWithText(getString(Res.string.remove_delete)).assertIsDisplayed()
            tap(Res.string.remove_cancel)

            onNodeWithText(getString(Res.string.remove_dialog_body)).assertDoesNotExist()
            onNodeWithText(getString(Res.string.addons_added)).assertIsDisplayed()
            assertTrue(addon.data.hasFile)
        }

    @Test
    fun `AC-17 and AC-18 keeping the data removes only the room and adding the addon again finds the data`() =
        catalogWithAddedAddon {
            tap(Res.string.addons_remove)
            tap(Res.string.remove_keep)

            waitUntilShown(Res.string.addons_add)
            openTab(Res.string.nav_home)
            waitUntilShown(Res.string.home_empty)
            assertTrue(addon.data.hasFile)

            openTab(Res.string.nav_addons)
            waitUntilShown(Res.string.addons_add)
            tap(Res.string.addons_add)
            waitUntilShown(Res.string.addons_added)
            assertTrue(addon.data.hasFile)
        }

    @Test
    fun `AC-19 deleting the data removes the room and the data`() =
        catalogWithAddedAddon {
            tap(Res.string.addons_remove)
            tap(Res.string.remove_delete)

            waitUntilShown(Res.string.addons_add)
            openTab(Res.string.nav_home)
            waitUntilShown(Res.string.home_empty)
            assertFalse(addon.data.hasFile)
        }

    @Test
    fun `AC-19 deleting one addon leaves the other one's room and data`() =
        runShellTest(addon, other) {
            launchApp { koin ->
                listOf(addon, other).forEach {
                    it.data.add()
                    koin.addToHouse(it)
                }
                openTab(Res.string.nav_addons)
                waitUntilShown(other.displayName)

                // The second one in the catalog.
                onAllNodesWithText(getString(Res.string.addons_remove))[1].performClick()
                tap(Res.string.remove_delete)

                waitUntilShown(Res.string.addons_add)
                openTab(Res.string.nav_home)
                waitUntilShown(addon.displayName)
                onNodeWithText(getString(other.displayName)).assertDoesNotExist()
                assertTrue(addon.data.hasFile)
                assertFalse(other.data.hasFile)
            }
        }

    @Test
    fun `AC-19 a delete that takes long is finished after leaving the screen`() =
        catalogWithAddedAddon {
            val deleting = CompletableDeferred<Unit>()
            addon.data.onDelete = { deleting.await() }
            tap(Res.string.addons_remove)
            tap(Res.string.remove_delete)
            onNodeWithText(getString(Res.string.addons_remove)).assertIsNotEnabled()

            openTab(Res.string.nav_home)
            waitUntilShown(addon.displayName)
            deleting.complete(Unit)

            waitUntilShown(Res.string.home_empty)
            assertFalse(addon.data.hasFile)
        }

    @Test
    fun `AC-21 when the data can't be deleted the addon stays added and trying again works`() =
        catalogWithAddedAddon {
            addon.data.deleteAnswer = DeleteResult.Failure(AddonDataFailure.STORAGE)
            tap(Res.string.addons_remove)
            tap(Res.string.remove_delete)

            waitUntilShown(Res.string.remove_delete_failed)
            onNodeWithText(getString(Res.string.addons_added)).assertIsDisplayed()

            addon.data.deleteAnswer = null
            tap(Res.string.addons_remove)
            tap(Res.string.remove_delete)
            waitUntilShown(Res.string.addons_add)
        }

    @Test
    fun `AC-21 a delete that fails after leaving the screen is told on coming back`() =
        catalogWithAddedAddon {
            val deleting = CompletableDeferred<Unit>()
            addon.data.onDelete = { deleting.await() }
            addon.data.deleteAnswer = DeleteResult.Failure(AddonDataFailure.STORAGE)
            tap(Res.string.addons_remove)
            tap(Res.string.remove_delete)
            openTab(Res.string.nav_home)
            waitUntilShown(addon.displayName)

            // Still busy: a second change now could take the room away from an addon that was just added again.
            openTab(Res.string.nav_addons)
            waitUntilShown(Res.string.addons_remove)
            onNodeWithText(getString(Res.string.addons_remove)).assertIsNotEnabled()

            openTab(Res.string.nav_home)
            waitUntilShown(addon.displayName)
            deleting.complete(Unit)
            openTab(Res.string.nav_addons)
            waitUntilShown(Res.string.remove_delete_failed)
        }

    @Test
    fun `AC-45 when the list can't be saved the screen keeps what is stored and says so`() =
        catalogWithAddedAddon {
            // DataStore writes to this file first. A directory in its place refuses that, like a full disk.
            FileSystem.SYSTEM.createDirectories(root / "added-addons.json.tmp" / "in-the-way")

            tap(Res.string.addons_remove)
            tap(Res.string.remove_keep)

            waitUntilShown(Res.string.addons_change_failed)
            onNodeWithText(getString(Res.string.addons_added)).assertIsDisplayed()
        }

    @Test
    fun `AC-45 when the list can't be saved after deleting the data the addon stays added and says so`() =
        catalogWithAddedAddon {
            FileSystem.SYSTEM.createDirectories(root / "added-addons.json.tmp" / "in-the-way")

            tap(Res.string.addons_remove)
            tap(Res.string.remove_delete)

            waitUntilShown(Res.string.addons_change_failed)
            onNodeWithText(getString(Res.string.addons_added)).assertIsDisplayed()
        }

    @Test
    fun `AC-44 while the list can't be read the catalog doesn't guess what is added`() =
        runShellTest(addon) {
            val list = root / "added-addons.json"
            FileSystem.SYSTEM.createDirectories(list)
            launchApp {
                openTab(Res.string.nav_addons)
                waitUntilShown(Res.string.home_load_failed)
                onNodeWithText(getString(Res.string.addons_add)).assertDoesNotExist()

                FileSystem.SYSTEM.delete(list)
                tap(Res.string.home_retry)

                waitUntilShown(Res.string.addons_add)
            }
        }

    @Test
    fun `AC-24 an added addon that this version doesn't have is not in the catalog`() =
        runShellTest(addon) {
            launchApp { koin ->
                koin.addToHouse(other)
                openTab(Res.string.nav_addons)
                waitUntilShown(addon.displayName)

                onAllNodesWithText(getString(Res.string.addons_add)).assertCountEquals(1)
                onNodeWithText(getString(Res.string.addons_added)).assertDoesNotExist()
            }
        }

    /** The catalog of an app whose one addon is added and has a record. */
    private fun catalogWithAddedAddon(test: suspend FlowTestScreen.() -> Unit) =
        runShellTest(addon) {
            launchApp { koin ->
                addon.data.add()
                koin.addToHouse(addon)
                openTab(Res.string.nav_addons)
                waitUntilShown(Res.string.addons_added)
                FlowTestScreen(this@runShellTest, this).test()
            }
        }
}

/** A running app together with its files. */
@OptIn(ExperimentalTestApi::class)
class FlowTestScreen(
    private val flow: FlowTest,
    screen: ComposeUiTest,
) : ComposeUiTest by screen {
    val root = flow.root

    fun pressBack() = flow.pressBack()
}
