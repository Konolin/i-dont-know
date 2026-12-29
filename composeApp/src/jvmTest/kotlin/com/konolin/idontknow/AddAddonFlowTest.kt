package com.konolin.idontknow

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.waitUntilDoesNotExist
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.addons_add
import com.konolin.idontknow.resources.addons_added
import com.konolin.idontknow.resources.nav_addons
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class AddAddonFlowTest {
    private val first = FakeAddon(1)
    private val second = FakeAddon(2)

    @Test
    fun `AC-7 AC-14 and AC-23 two added addons have their rooms after a restart in the order they were added`() =
        runShellTest(first, second) {
            launchApp {
                openTab(Res.string.nav_addons)
                waitUntilShown(second.displayName)
                // The second one of the catalog first.
                onAllNodesWithText(getString(Res.string.addons_add))[1].performClick()
                waitUntilShown(Res.string.addons_added)
                onNodeWithText(getString(Res.string.addons_add)).performClick()
                waitUntilDoesNotExist(hasText(getString(Res.string.addons_add)), timeoutMillis = 5_000)
            }

            launchApp {
                waitUntilShown(first.displayName)

                val left = onNodeWithText(getString(second.displayName)).getBoundsInRoot()
                val right = onNodeWithText(getString(first.displayName)).getBoundsInRoot()
                assertTrue(left.right < right.left)
            }
        }
}
