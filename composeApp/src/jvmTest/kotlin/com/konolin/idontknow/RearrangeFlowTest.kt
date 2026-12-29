package com.konolin.idontknow

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.rearrange_done
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class RearrangeFlowTest {
    private val addons = List(5) { FakeAddon(number = it + 1) }

    @Test
    fun `AC-23 and AC-59 a room moved up a floor is there on Home and after a restart`() {
        val (first, second, third, fourth, fifth) = addons
        runShellTest(*addons.toTypedArray()) {
            launchApp { koin ->
                koin.addToHouse(*addons.toTypedArray())
                openRearranging()
                later(first).performClick()
                waitUntilOrderIs(second, first, third, fourth, fifth)
                later(first).performClick()
                waitUntilOrderIs(second, third, first, fourth, fifth)
                tap(Res.string.rearrange_done)

                assertHouse(second, third, first, fourth, fifth)
            }

            launchApp {
                waitUntilShown(first.displayName)
                assertHouse(second, third, first, fourth, fifth)
            }
        }
    }

    /** Two rooms to a floor, from the ground floor up and from left to right (AC-7). */
    private suspend fun ComposeUiTest.assertHouse(vararg addons: FakeAddon) {
        waitForIdle()
        val floors = addons.map { onNodeWithText(getString(it.displayName)).getBoundsInRoot() }.chunked(2)
        floors.dropLast(1).forEach { (left, right) -> assertTrue(left.right < right.left) }
        floors.zipWithNext().forEach { (lower, upper) -> assertTrue(upper[0].bottom < lower[0].top) }
    }
}
