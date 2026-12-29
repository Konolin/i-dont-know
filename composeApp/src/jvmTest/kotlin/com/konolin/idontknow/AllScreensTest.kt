package com.konolin.idontknow

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.about_font_licence
import com.konolin.idontknow.resources.about_licence_title
import com.konolin.idontknow.resources.addons_add
import com.konolin.idontknow.resources.addons_remove
import com.konolin.idontknow.resources.export_passphrase_title
import com.konolin.idontknow.resources.export_title
import com.konolin.idontknow.resources.home_empty_action
import com.konolin.idontknow.resources.menu_about
import com.konolin.idontknow.resources.menu_backup
import com.konolin.idontknow.resources.menu_privacy
import com.konolin.idontknow.resources.nav_add
import com.konolin.idontknow.resources.nav_addons
import com.konolin.idontknow.resources.nav_home
import com.konolin.idontknow.resources.nav_settings
import com.konolin.idontknow.resources.nav_today
import com.konolin.idontknow.resources.privacy_text
import com.konolin.idontknow.resources.quick_add_title
import com.konolin.idontknow.resources.remove_dialog_body
import com.konolin.idontknow.resources.settings_export
import com.konolin.idontknow.resources.today_todo
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import kotlin.test.Test

/** Every screen of the shell, for somebody who uses a screen reader or the largest text of the phone. */
@OptIn(ExperimentalTestApi::class)
class AllScreensTest {
    private val addons = List(3) { FakeAddon(number = it + 1, quickAction = FakeAddon.quickAction()) }

    @Test
    fun `AC-37 everything that can be tapped has a label and 48 dp on every screen`() =
        assertEveryScreenIsAccessible(1f)

    @Test
    fun `AC-37 it still has with the text at twice its size`() = assertEveryScreenIsAccessible(2f)

    private fun assertEveryScreenIsAccessible(fontScale: Float) =
        runShellTest(*addons.toTypedArray(), fontScale = fontScale) {
            launchApp { koin ->
                assertAccessible(Res.string.home_empty_action)

                // The third one stays in the catalog, so Home has a free room and the catalog both kinds of button.
                addons[0].data.add()
                koin.addToHouse(addons[0], addons[1])
                assertAccessible(addons[1].roomName)

                openTab(Res.string.nav_today)
                assertAccessible(Res.string.today_todo)

                openTab(Res.string.nav_addons)
                assertAccessible(addons[0].displayName)
                onNode(hasScrollToIndexAction()).performScrollToIndex(addons.lastIndex)
                assertAccessible(Res.string.addons_add)
                onNode(hasScrollToIndexAction()).performScrollToIndex(0)
                onAllNodesWithText(getString(Res.string.addons_remove))[0].performScrollTo().performClick()
                assertAccessible(Res.string.remove_dialog_body)
                pressBack()

                onNodeWithContentDescription(getString(Res.string.nav_add)).performClick()
                assertAccessible(Res.string.quick_add_title)
                pressBack()

                openTab(Res.string.nav_settings)
                assertAccessible(Res.string.settings_export)

                tap(Res.string.settings_export)
                assertAccessible(Res.string.export_title)
                tap(addons[0].displayName)
                assertAccessible(Res.string.export_passphrase_title)
                pressBack()
                assertAccessible(Res.string.export_title)
                pressBack()

                openMenu()
                assertAccessible(Res.string.menu_backup)
                openFromMenu(Res.string.menu_privacy)
                assertAccessible(Res.string.privacy_text)
                pressBack()

                openMenu()
                openFromMenu(Res.string.menu_about)
                tap(Res.string.about_font_licence)
                assertAccessible(Res.string.about_licence_title)
                pressBack()
                assertAccessible(Res.string.about_font_licence)
                pressBack()

                openTab(Res.string.nav_home)
                openRearranging()
                assertTapTargetsAreAccessible()
            }
        }

    private suspend fun ComposeUiTest.openFromMenu(row: StringResource) {
        onNode(menuRow(row)).performScrollTo().performClick()
        waitUntilMenuIsClosed()
    }

    /** Checks the screen or the dialog that [text] is on. */
    private suspend fun ComposeUiTest.assertAccessible(text: StringResource) {
        waitUntilShown(text)
        waitForIdle()
        assertTapTargetsAreAccessible()
    }
}
