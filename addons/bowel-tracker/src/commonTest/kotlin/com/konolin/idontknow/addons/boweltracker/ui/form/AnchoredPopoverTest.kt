package com.konolin.idontknow.addons.boweltracker.ui.form

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.core.ui.AppTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class AnchoredPopoverTest {
    private var closed = 0

    @Test
    fun `AC-89 the box ends where its button starts`() =
        runComposeUiTest {
            show(anchorTop = 500f)
            assertEquals(500f, box().boundsInRoot.bottom)
        }

    @Test
    fun `AC-89 without room above its button the box stands in the middle`() =
        runComposeUiTest {
            show(anchorTop = 99f)
            val screen = onNode(isDialog()).fetchSemanticsNode().boundsInRoot
            assertEquals(screen.center.y, box().boundsInRoot.center.y, absoluteTolerance = 1f)
        }

    @Test
    fun `AC-90 a tap beside the box closes it and a tap on it does not`() =
        runComposeUiTest {
            show(anchorTop = 500f)
            onNodeWithTag(BOX).performTouchInput { click() }
            assertEquals(0, closed)
            onNodeWithTag(BOX).performTouchInput { click(Offset(-20f, 50f)) }
            assertEquals(1, closed)
        }

    private fun ComposeUiTest.show(anchorTop: Float) =
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                AppTheme {
                    Box(Modifier.fillMaxSize())
                    AnchoredPopover(anchorTop, onDismiss = { closed++ }) {
                        Box(Modifier.size(100.dp).testTag(BOX).keepsTaps())
                    }
                }
            }
        }

    private fun ComposeUiTest.box() = onNodeWithTag(BOX).fetchSemanticsNode()

    private companion object {
        const val BOX = "box"
    }
}
