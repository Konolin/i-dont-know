package com.konolin.idontknow

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.menu_rearrange
import com.konolin.idontknow.resources.rearrange_done
import com.konolin.idontknow.resources.rearrange_earlier
import com.konolin.idontknow.resources.rearrange_later
import org.jetbrains.compose.resources.getString

/** Opens the list of rooms from the menu. */
@OptIn(ExperimentalTestApi::class)
suspend fun ComposeUiTest.openRearranging() {
    openMenu()
    tap(Res.string.menu_rearrange)
    waitUntilMenuIsClosed()
    waitUntilShown(Res.string.rearrange_done)
    waitForIdle()
}

/** The button that moves the room of [addon] to the place before. */
@OptIn(ExperimentalTestApi::class)
suspend fun ComposeUiTest.earlier(addon: FakeAddon): SemanticsNodeInteraction =
    onNodeWithContentDescription(getString(Res.string.rearrange_earlier, getString(addon.displayName)))

/** The button that moves the room of [addon] to the place after. */
@OptIn(ExperimentalTestApi::class)
suspend fun ComposeUiTest.later(addon: FakeAddon): SemanticsNodeInteraction =
    onNodeWithContentDescription(getString(Res.string.rearrange_later, getString(addon.displayName)))

/** Storage works on real threads, so the list follows a moment after the tap. */
@OptIn(ExperimentalTestApi::class)
suspend fun ComposeUiTest.waitUntilOrderIs(vararg addons: FakeAddon) {
    val rows = addons.map { later(it) }
    waitUntil(timeoutMillis = 5_000) {
        val tops = rows.map { it.getBoundsInRoot().top }
        tops == tops.sorted()
    }
    waitForIdle()
}
