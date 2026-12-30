package com.konolin.idontknow.addons.leavinghome

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.waitUntilDoesNotExist
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.domain.WINDOWS
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_add_items
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_everyday
import com.konolin.idontknow.addons.leavinghome.resources.leaving_more
import com.konolin.idontknow.addons.leavinghome.resources.leaving_start
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// What the flow tests of the check and of the things to take do on a screen.

private const val WAIT = 5_000L

/** The width of the phone a flow test shows the app on. */
private val SCREEN_WIDTH = 360.dp

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.waitUntilShown(text: String) = waitUntilExactlyOneExists(hasText(text), WAIT)

@OptIn(ExperimentalTestApi::class)
internal suspend fun ComposeUiTest.waitUntilShown(text: StringResource) = waitUntilShown(getString(text))

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.waitUntilGone(text: String) = waitUntilDoesNotExist(hasText(text), WAIT)

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.waitUntilOne(matcher: SemanticsMatcher) = waitUntilExactlyOneExists(matcher, WAIT)

internal fun ComposeUiTest.tap(matcher: SemanticsMatcher) {
    waitUntilOne(matcher)
    val node = onNode(matcher)
    // Only what is in a scrolling part of the screen can be scrolled to.
    if (generateSequence(node.fetchSemanticsNode().parent) { it.parent }.any { hasScrollAction().matches(it) }) {
        node.performScrollTo()
    }
    node.performClick()
}

internal fun ComposeUiTest.tapText(text: String) = tap(hasText(text) and hasClickAction())

internal suspend fun ComposeUiTest.tapText(text: StringResource) = tapText(getString(text))

internal fun ComposeUiTest.tapDescription(label: String) = tap(hasContentDescription(label) and hasClickAction())

internal fun ComposeUiTest.typeIntoTheField(text: String) {
    waitUntilOne(hasSetTextAction())
    onNode(hasSetTextAction()).performTextReplacement(text)
}

/** A row of a thing to check, or the tile of a thing to take: what a tap ticks. */
internal fun thingCalled(name: String): SemanticsMatcher = hasText(name) and isToggleable()

internal fun ComposeUiTest.tapThing(name: String) = tap(thingCalled(name))

/** Waits until the row of [name] shows [line] under it. */
internal fun ComposeUiTest.waitUntilRow(
    name: String,
    line: String,
) = waitUntilOne(thingCalled(name) and hasText(line))

internal suspend fun ComposeUiTest.openEveryday() {
    tapText(Res.string.leaving_list_everyday)
    waitUntilShown(Res.string.leaving_add_items)
}

/** From the list on the screen to its check. */
internal suspend fun ComposeUiTest.startCheck() {
    tapText(Res.string.leaving_start)
    waitUntilShown(Res.string.leaving_stay)
}

/** Opens the sheet of a thing: [named] is its name and room, such as "Oven, Kitchen". */
internal suspend fun ComposeUiTest.openSheet(named: String) = tapDescription(getString(Res.string.leaving_more, named))

internal suspend fun left(
    left: Int,
    of: Int,
): String = getString(Res.string.leaving_left, left, of)

/** The switch for someone who stays home, which is the only one that can be toggled under that name. */
internal suspend fun staySwitch(): SemanticsMatcher = thingCalled(getString(Res.string.leaving_stay))

/** The colour of the glass of each window of the house, which says [label] to a screen reader. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.glass(label: String): List<Int> {
    waitUntilOne(hasContentDescription(label))
    val image = onNode(hasContentDescription(label)).captureToImage().toPixelMap()
    // The drawing is 390 units wide; the point is in a pane, beside the bars of the window.
    val unit = image.width / 390f
    return List(WINDOWS) { image[((33 + it * 60) * unit).toInt(), (55 * unit).toInt()].hashCode() }
}

/** Checks that the first [lit] windows of the house are lit and the others have the [dark] glass. */
internal fun ComposeUiTest.assertLitWindows(
    lit: Int,
    label: String,
    dark: Int,
) {
    waitForIdle()
    assertEquals(List(WINDOWS) { it < lit }, glass(label).map { it != dark }, "lit windows at '$label'")
}

/** The tops of what is on the screen, to see in which order things stand. Also of what is scrolled away. */
internal fun ComposeUiTest.topOf(matcher: SemanticsMatcher): Float {
    waitUntilOne(matcher)
    return onNode(matcher).fetchSemanticsNode().positionInRoot.y
}

/**
 * Checks that every text of the screen lies within its width, which large text could push it out of (AC-127). It
 * can't tell whether a text is cut off inside its own box: what Compose reports for that doesn't match what it draws.
 */
internal fun ComposeUiTest.assertTextsStayOnScreen() {
    val texts =
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes()
    assertTrue(texts.isNotEmpty(), "There is no text on this screen")
    texts.forEach { node ->
        val text = node.config[SemanticsProperties.Text].joinToString { it.text }
        val left = node.positionInRoot.x
        val width = with(density) { SCREEN_WIDTH.toPx() }
        assertTrue(left >= 0f && left + node.size.width <= width, "'$text' ends beside the screen")
    }
}
