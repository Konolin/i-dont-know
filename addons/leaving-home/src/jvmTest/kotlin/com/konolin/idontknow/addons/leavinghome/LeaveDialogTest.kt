package com.konolin.idontknow.addons.leavinghome

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import com.konolin.idontknow.addons.leavinghome.domain.ListName
import com.konolin.idontknow.addons.leavinghome.ui.check.OtherCheckDialog
import kotlin.test.Test
import kotlin.test.assertTrue

/** The questions around leaving on the screen of a small phone, which a flow test doesn't give a dialog. */
@OptIn(ExperimentalTestApi::class)
class LeaveDialogTest {
    @Test
    fun `AC-40 AC-127 two long list names keep their two answers apart at twice the text size`() =
        runDesktopComposeUiTest(width = 360, height = 640) {
            val open = "W".repeat(ListName.MAX_LENGTH)
            val other = "M".repeat(ListName.MAX_LENGTH)
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(1f, 2f)) {
                    OtherCheckDialog(open, other, onContinue = {}, onStart = {}, onDismiss = {})
                }
            }

            val goOn = onNode(hasText("Continue", substring = true)).fetchSemanticsNode()
            val start = onNode(hasText("Start", substring = true))
            // Where the two lie, also where the screen is too low to show both.
            val below = start.fetchSemanticsNode().positionInRoot.y
            val end = goOn.positionInRoot.y + goOn.size.height
            assertTrue(end <= below, "The answers lie on each other: one ends at $end and the next starts at $below")
            start.performScrollTo().assertIsDisplayed()
        }
}
