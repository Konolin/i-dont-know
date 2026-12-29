package com.konolin.idontknow

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.menu_house
import com.konolin.idontknow.resources.menu_open
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

/** Opens the menu with the button in the top bar and waits until it stands still. */
@OptIn(ExperimentalTestApi::class)
suspend fun ComposeUiTest.openMenu() {
    onNodeWithContentDescription(getString(Res.string.menu_open)).performClick()
    waitUntilShown(Res.string.menu_house)
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
suspend fun ComposeUiTest.waitUntilMenuIsClosed() {
    val title = getString(Res.string.menu_house)
    waitUntil(timeoutMillis = 5_000) { onAllNodesWithText(title).fetchSemanticsNodes().isEmpty() }
}

/** A row of the menu. Its text can be the title of a screen too, so it is looked up as something to tap. */
suspend fun menuRow(
    text: StringResource,
    vararg arguments: Any,
) = hasClickAction() and hasText(getString(text, *arguments))
