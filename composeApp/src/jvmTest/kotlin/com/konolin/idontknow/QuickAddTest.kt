package com.konolin.idontknow

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.addonapi.QuickAction
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.core.testing.FakeQuickAddRoute
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.home_empty_action
import com.konolin.idontknow.resources.home_load_failed
import com.konolin.idontknow.resources.home_retry
import com.konolin.idontknow.resources.nav_add
import com.konolin.idontknow.resources.nav_addons
import com.konolin.idontknow.resources.nav_settings
import com.konolin.idontknow.resources.quick_add_empty
import com.konolin.idontknow.resources.quick_add_title
import okio.FileSystem
import okio.SYSTEM
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** The sheet with the quick actions, opened from the bottom bar. */
@OptIn(ExperimentalTestApi::class)
class QuickAddTest {
    private val first = addonWithAction(1)
    private val without = FakeAddon(2)
    private val third = addonWithAction(3)
    private val notAdded = addonWithAction(4)

    @Test
    fun `AC-62 every added addon with a quick action has a button, in room order`() =
        runShellTest(first, without, third, notAdded) {
            launchApp { koin ->
                koin.addToHouse(third, without, first)
                waitUntilShown(first.displayName)

                openQuickAdd()

                val buttons = onAllNodes(isActionButton()).fetchSemanticsNodes()
                assertEquals(
                    listOf(getString(third.displayName), getString(first.displayName)),
                    buttons.sortedBy { it.positionInRoot.y }.map { it.config[SemanticsProperties.Text].last().text },
                )
                assertTapTargetsAreAccessible()
            }
        }

    @Test
    fun `AC-4 AC-63 a quick action opens its screen and back shows the screen the sheet was opened on`() =
        runShellTest(first) {
            launchApp { koin ->
                koin.addToHouse(first)
                openTab(Res.string.nav_settings)
                openQuickAdd()
                onNode(isActionButton()).performClick()

                waitUntilShown(FakeAddon.backLabel)
                onNode(isHeading() and hasText(getString(Res.string.quick_add_title))).assertDoesNotExist()
                onNodeWithText(getString(checkNotNull(first.quickAction).label)).assertIsDisplayed()

                // The way an addon closes its screen once the record is saved.
                tap(FakeAddon.backLabel)
                assertTabIsSelected(Res.string.nav_settings)
                onNode(isHeading() and hasText(getString(Res.string.quick_add_title))).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-6 back only closes the sheet`() =
        runShellTest(first) {
            launchApp { koin ->
                koin.addToHouse(first)
                openTab(Res.string.nav_settings)
                openQuickAdd()

                pressBack()

                waitUntilSheetIsClosed()
                assertTabIsSelected(Res.string.nav_settings)
                assertFalse(hasLeftApp)
            }
        }

    @Test
    fun `AC-64 without a quick action the sheet leads to the catalog`() =
        runShellTest(without) {
            launchApp { koin ->
                koin.addToHouse(without)
                waitUntilShown(without.displayName)
                openQuickAdd()
                waitUntilShown(Res.string.quick_add_empty)
                assertTapTargetsAreAccessible()

                tap(Res.string.home_empty_action)

                waitUntilSheetIsClosed()
                assertTabIsSelected(Res.string.nav_addons)
            }
        }

    @Test
    fun `AC-65 while the list can't be read the sheet says so and can try again`() =
        runShellTest(first) {
            val list = root / "added-addons.json"
            FileSystem.SYSTEM.createDirectories(list)
            launchApp {
                // Settings doesn't show the list, so the message is the sheet's.
                openTab(Res.string.nav_settings)
                openQuickAdd()
                waitUntilShown(Res.string.home_load_failed)
                onNodeWithText(getString(Res.string.quick_add_empty)).assertDoesNotExist()

                FileSystem.SYSTEM.delete(list)
                tap(Res.string.home_retry)
                waitUntilShown(Res.string.quick_add_empty)
            }
        }

    @Test
    fun `AC-63 each button opens its own addon's action`() {
        // The quick-add screen of a fake addon is titled with the action's label.
        val other =
            FakeAddon(2, quickAction = QuickAction(FakeAddon.detailTitle, FakeQuickAddRoute(AddonId("fake-addon-2"))))
        runShellTest(first, other) {
            launchApp { koin ->
                koin.addToHouse(first, other)
                waitUntilShown(first.displayName)
                openQuickAdd()

                tap(FakeAddon.detailTitle)

                waitUntilShown(FakeAddon.backLabel)
                onNodeWithText(getString(FakeAddon.detailTitle)).assertIsDisplayed()
            }
        }
    }

    private fun addonWithAction(number: Int) =
        FakeAddon(number, quickAction = FakeAddon.quickAction(AddonId("fake-addon-$number")))

    private suspend fun isActionButton() = hasClickAction() and hasText(getString(FakeAddon.quickAction().label))

    private suspend fun ComposeUiTest.openQuickAdd() {
        onNodeWithContentDescription(getString(Res.string.nav_add)).performClick()
        waitUntilShown(Res.string.quick_add_title)
        waitForIdle()
    }

    private suspend fun ComposeUiTest.waitUntilSheetIsClosed() {
        val title = getString(Res.string.quick_add_title)
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText(title)).fetchSemanticsNodes().isEmpty() }
    }

    private suspend fun ComposeUiTest.assertTabIsSelected(label: StringResource) =
        onNode(isSelectable() and hasText(getString(label))).assertIsSelected()
}
