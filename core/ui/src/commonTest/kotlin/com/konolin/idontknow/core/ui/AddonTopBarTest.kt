package com.konolin.idontknow.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.konolin.idontknow.core.ui.resources.Res
import com.konolin.idontknow.core.ui.resources.nav_back
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class AddonTopBarTest {
    @Test
    fun `AC-5 the bar shows the title and a labelled back button`() =
        runComposeUiTest {
            var backTaps = 0
            setContent { AppTheme { AddonTopBar("Test title", onBack = { backTaps++ }) } }

            onNode(isHeading()).assertTextEquals("Test title")
            onNodeWithContentDescription(getString(Res.string.nav_back)).assertIsDisplayed().performClick()

            assertEquals(1, backTaps)
        }

    @Test
    fun `a long title in the largest font makes the bar taller instead of being cut off`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = 2f)) {
                    AppTheme {
                        Box(Modifier.size(360.dp)) { AddonTopBar("A test title of several words", onBack = {}) }
                    }
                }
            }

            // Two lines of 28 sp at twice the size.
            assertTrue(onNode(isHeading()).getBoundsInRoot().height > 140.dp)
        }
}
