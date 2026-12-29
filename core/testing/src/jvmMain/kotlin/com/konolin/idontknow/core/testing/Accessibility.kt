package com.konolin.idontknow.core.testing

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.unit.dp
import kotlin.test.assertTrue

/**
 * Checks that a screen reader has something to say for everything on the screen that can be tapped, and that each is at
 * least 48 × 48 dp (spec 000 AC-37). Fails if nothing can be tapped.
 */
@OptIn(ExperimentalTestApi::class)
public fun ComposeUiTest.assertTapTargetsAreAccessible() {
    val targets = onAllNodes(hasClickAction()).fetchSemanticsNodes()
    assertTrue(targets.isNotEmpty(), "Nothing on this screen can be tapped")
    val smallest = with(density) { 48.dp.toPx() }
    targets.forEach { target ->
        val label = target.label()
        assertTrue(label.isNotBlank(), "Something that can be tapped at ${target.boundsInRoot} has no label")
        val area = target.touchBoundsInRoot
        assertTrue(area.width >= smallest && area.height >= smallest, "\"$label\" is only ${area.size}")
    }
}

private fun SemanticsNode.label(): String {
    val texts = config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
    return (config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + texts).joinToString()
}
