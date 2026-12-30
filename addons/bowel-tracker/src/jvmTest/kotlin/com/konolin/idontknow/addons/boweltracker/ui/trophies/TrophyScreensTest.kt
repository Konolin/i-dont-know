package com.konolin.idontknow.addons.boweltracker.ui.trophies

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.Cabinet
import com.konolin.idontknow.addons.boweltracker.domain.NewTrophies
import com.konolin.idontknow.addons.boweltracker.domain.Trophy
import com.konolin.idontknow.addons.boweltracker.ui.found.FoundScreen
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals

/** The smallest phone with text at twice its size (AC-60). */
@OptIn(ExperimentalTestApi::class)
class TrophyScreensTest {
    @Test
    fun `AC-60 with large text the card of the cabinet is at the end of the page and can be reached`() =
        runComposeUiTest {
            val nothing = Cabinet.of(emptyList(), TimeZone.UTC)
            showLarge { TrophiesContent(TrophiesUiState.Loaded(nothing, Trophy.COMPLETIONIST, 2026), {}, {}) }

            val hint = hasText("Eleven ratings exist.")
            waitUntilExactlyOneExists(hint, timeoutMillis = 5_000)
            onNode(hint).performScrollTo().assertIsDisplayed()
            onNode(hasText("0 of 11")).performScrollTo().assertIsDisplayed()
        }

    @Test
    fun `AC-60 with large text what was found can be read and left`() =
        runComposeUiTest {
            var done = 0
            val found = NewTrophies(Trophy.FREQUENT_FLYER, listOf(Trophy.SEQUEL, Trophy.SIDE_QUEST), 12)
            showLarge { FoundScreen(found, duckFailed = false, onUseDuck = {}, onDone = { done++ }) }

            val others = hasText("Also found: The sequel, Side quest")
            waitUntilExactlyOneExists(others, timeoutMillis = 5_000)
            onNode(others).performScrollTo().assertIsDisplayed()
            onNode(hasText("Put it in the cabinet") and hasClickAction()).performScrollTo().performClick()
            assertEquals(1, done)
        }

    private fun ComposeUiTest.showLarge(content: @Composable () -> Unit) =
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, fontScale = 2f)) {
                Box(Modifier.size(width = 360.dp, height = 640.dp)) { content() }
            }
        }
}
