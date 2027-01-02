package com.konolin.idontknow.core.location

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class LocationButtonTest {
    @Test
    fun `AC-27 where the system has no button of its own it says its label and a tap asks`() =
        runComposeUiTest {
            var asked = 0
            var answered = 0
            setContent {
                LocationButton("Use my location", onAsk = { asked++ }, onAnswered = { answered++ }, Modifier)
            }

            onNodeWithText("Use my location").assertHasClickAction().performClick()

            assertEquals(1 to 0, asked to answered)
        }
}
