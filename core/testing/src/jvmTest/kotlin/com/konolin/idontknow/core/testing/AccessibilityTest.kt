package com.konolin.idontknow.core.testing

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertFailsWith

/** [assertTapTargetsAreAccessible] itself, because every screen relies on it to fail. */
@OptIn(ExperimentalTestApi::class)
class AccessibilityTest {
    @Test
    fun `small buttons with room around them pass`() = assertAccessible { TwoButtons(gap = 28) }

    @Test
    fun `small buttons that are too close fail`() {
        assertFailsWith<AssertionError> { assertAccessible { TwoButtons(gap = 20) } }
    }

    @Test
    fun `a button without a label fails`() {
        assertFailsWith<AssertionError> { assertAccessible { Box(Modifier.size(48.dp).clickable {}) } }
    }

    @Test
    fun `a screen without buttons fails`() {
        assertFailsWith<AssertionError> { assertAccessible { Text("Test text") } }
    }

    private fun assertAccessible(content: @Composable () -> Unit) =
        runComposeUiTest {
            setContent(content)
            assertTapTargetsAreAccessible()
        }

    @Composable
    private fun TwoButtons(gap: Int) {
        Row(horizontalArrangement = Arrangement.spacedBy(gap.dp)) {
            listOf("A", "B").forEach { Text(it, Modifier.size(20.dp).clickable {}) }
        }
    }
}
