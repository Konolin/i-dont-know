package com.konolin.idontknow.core.testing

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.unit.toSize
import kotlin.test.assertTrue

/** Less than a pixel is rounding, not an overlap. */
private const val ROUNDING = 0.5f

/**
 * Checks that a screen reader has something to say for everything on the screen that can be tapped, and that each has
 * 48 × 48 dp of its own to tap (spec 000 AC-37). Fails if nothing can be tapped.
 *
 * Compose already lets a smaller button answer to taps around it, up to that size. What a screen can get wrong is to
 * put two of them so close that these areas overlap, and that is what this looks for.
 */
@OptIn(ExperimentalTestApi::class)
public fun ComposeUiTest.assertTapTargetsAreAccessible() {
    // An open dialog or sheet is a window of its own, and only the top one can be tapped.
    val window = onAllNodes(isRoot()).fetchSemanticsNodes().last()
    val targets = onAllNodes(hasClickAction()).fetchSemanticsNodes().filter { it.window().id == window.id }
    assertTrue(targets.isNotEmpty(), "Nothing on this screen can be tapped")
    targets.forEach { target ->
        assertTrue(target.label().isNotBlank(), "What can be tapped at ${target.boundsInRoot} has no label")
    }
    // A tap beside a sheet or a menu closes it. What takes that tap covers all there is on the screen, so nothing under
    // it can be tapped.
    val screen = onAllNodes(!isRoot()).fetchSemanticsNodes().filter { it.window().id == window.id }
    val scrim = targets.indexOfLast { cover -> screen.all { cover.covers(it) } }
    val buttons = targets.drop(scrim + 1).filterNot { it.isPartlyScrolledAway() }
    buttons.forEachIndexed { index, target ->
        buttons.drop(index + 1).forEach { other ->
            val shared = target.touchBoundsInRoot.intersect(other.touchBoundsInRoot)
            assertTrue(
                shared.width <= ROUNDING || shared.height <= ROUNDING,
                "'${target.label()}' and '${other.label()}' are closer than 48 dp allows",
            )
        }
    }
}

/** Compose adds room to tap around what is left of it, also over the bar that covers the rest. */
private fun SemanticsNode.isPartlyScrolledAway(): Boolean =
    boundsInRoot.size != size.toSize() &&
        generateSequence(parent) { it.parent }.any { SemanticsProperties.VerticalScrollAxisRange in it.config }

private fun SemanticsNode.covers(other: SemanticsNode): Boolean =
    boundsInRoot.intersect(other.boundsInRoot) == other.boundsInRoot

private fun SemanticsNode.window(): SemanticsNode = generateSequence(this) { it.parent }.last()

private fun SemanticsNode.label(): String {
    val texts = config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
    return (config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + texts).joinToString()
}
