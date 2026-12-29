package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_all_entries
import org.jetbrains.compose.resources.getString

/** From the room, where the addon opens, to the list of all entries. */
@OptIn(ExperimentalTestApi::class)
suspend fun ComposeUiTest.openList() {
    val title = getString(Res.string.bowel_all_entries)
    val way = hasText(title) and hasClickAction()
    waitUntilExactlyOneExists(way, timeoutMillis = 5_000)
    onNode(way).performClick()
    waitUntilExactlyOneExists(hasText(title) and isHeading(), timeoutMillis = 5_000)
}
