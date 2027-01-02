package com.konolin.idontknow.addons.leavinghome

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_add_items
import com.konolin.idontknow.addons.leavinghome.resources.leaving_back_home
import com.konolin.idontknow.addons.leavinghome.resources.leaving_done
import com.konolin.idontknow.addons.leavinghome.resources.leaving_im_leaving
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_new
import org.jetbrains.compose.resources.getString
import kotlin.test.assertEquals

// What the tests of leaving do on the check screen.

/** The width of the part of the key bar that is dragged. */
private val KEY_WIDTH = 100.dp

internal const val ENDED = "SELECT COUNT(*) FROM leaving_check WHERE endedAt IS NOT NULL"
internal const val CLOSED = "SELECT COUNT(*) FROM leaving_check WHERE isClosed = 1"
internal const val OPEN = "SELECT COUNT(*) FROM leaving_check WHERE endedAt IS NULL"
internal const val TICKED = "SELECT COUNT(*) FROM leaving_check_item WHERE tickedAt IS NOT NULL"
internal const val ONLY_TODAY = "SELECT COUNT(*) FROM leaving_item WHERE onlyToday = 1"

/** Refuses the end of a check, and nothing else that a check does. */
internal const val REFUSE_END =
    "CREATE TRIGGER refuse BEFORE UPDATE ON leaving_check WHEN NEW.endedAt IS NOT NULL " +
        "BEGIN SELECT RAISE(ABORT, 'no'); END"

/** The one control of the key bar, as a screen reader has it (AC-54). */
internal suspend fun theKey(): SemanticsMatcher = hasContentDescription(getString(Res.string.leaving_im_leaving))

/**
 * Takes the key where it lies at the start of the bar, moves it [share] of the way to the lock, holds it for a moment
 * and lets go. It moves nothing if the key is not at the start.
 */
internal suspend fun ComposeUiTest.slideKey(share: Float) {
    val key = theKey()
    waitUntilOne(key)
    onNode(key).performTouchInput { moveKey(share) }
    // The key has followed the finger before the finger lifts.
    waitForIdle()
    onNode(key).performTouchInput { up() }
    waitForIdle()
}

/** The same with a finger that lifts as soon as it has moved, as at the end of a quick flick. */
internal suspend fun ComposeUiTest.flickKey(share: Float) {
    val key = theKey()
    waitUntilOne(key)
    onNode(key).performTouchInput {
        moveKey(share)
        up()
    }
    waitForIdle()
}

private fun TouchInjectionScope.moveKey(share: Float) {
    val keyWidth = KEY_WIDTH.toPx()
    val start = Offset(keyWidth / 2, centerY)
    down(start)
    // The first part of a drag only tells it apart from a tap, and moves nothing.
    moveTo(start + Offset(viewConfiguration.touchSlop + (width - keyWidth) * share, 0f))
}

/** The same as a screen reader does it. */
@OptIn(ExperimentalTestApi::class)
internal suspend fun ComposeUiTest.useKeyAction() {
    val key = theKey()
    waitUntilOne(key)
    onNode(key).performSemanticsAction(SemanticsActions.OnClick)
    waitForIdle()
}

/** Something in the window on top, which the screen under it may also show. */
internal fun inDialog(text: String): SemanticsMatcher = hasText(text) and hasAnyAncestor(isDialog())

internal fun ComposeUiTest.howMany(matcher: SemanticsMatcher): Int = onAllNodes(matcher).fetchSemanticsNodes().size

internal fun ComposeUiTest.assertNoDialog() {
    waitForIdle()
    assertEquals(0, howMany(isDialog()), "A dialog is open")
}

/** The stamp of the day, its "Done", and the summary's "I'm back", which leads to the lists (AC-58, AC-62). */
internal suspend fun ComposeUiTest.comeBackHome() {
    tapText(Res.string.leaving_done)
    tapText(Res.string.leaving_back_home)
    waitUntilAtTheLists()
}

internal suspend fun ComposeUiTest.waitUntilAtTheLists() {
    waitUntilShown(Res.string.leaving_list_new)
    assertEquals(0, howMany(hasText(getString(Res.string.leaving_add_items))), "Still on a list")
}
