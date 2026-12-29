package com.konolin.idontknow.core.testing

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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

    @Test
    fun `what a menu covers doesn't count but what is in the menu does`() {
        assertAccessible { Menu(gap = 28) }
        assertFailsWith<AssertionError> { assertAccessible { Menu(gap = 20) } }
    }

    @Test
    fun `a large button over the others is no menu`() {
        assertFailsWith<AssertionError> {
            assertAccessible {
                Column {
                    Text("Test title")
                    Menu(gap = 28)
                }
            }
        }
    }

    @Test
    fun `a button that is half scrolled away under a bar passes`() =
        assertAccessible {
            Column {
                Column(Modifier.height(30.dp).verticalScroll(rememberScrollState())) {
                    Text("Test title", Modifier.size(20.dp))
                    Text("A", Modifier.size(20.dp).clickable {})
                }
                Text("B", Modifier.size(48.dp).clickable {})
            }
        }

    private fun assertAccessible(content: @Composable () -> Unit) =
        runComposeUiTest {
            setContent(content)
            assertTapTargetsAreAccessible()
        }

    /** Buttons that are too close, the scrim that closes the menu over them, and the menu with its own two buttons. */
    @Composable
    private fun Menu(gap: Int) {
        Box(Modifier.size(200.dp)) {
            TwoButtons(gap = 0)
            Box(Modifier.fillMaxSize().clickable {}.semantics { contentDescription = "Close" })
            TwoButtons(gap)
        }
    }

    @Composable
    private fun TwoButtons(gap: Int) {
        Row(horizontalArrangement = Arrangement.spacedBy(gap.dp)) {
            listOf("A", "B").forEach { Text(it, Modifier.size(20.dp).clickable {}) }
        }
    }
}
