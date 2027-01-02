package com.konolin.idontknow.addons.leavinghome

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.konolin.idontknow.addons.leavinghome.domain.CheckEndingRepository
import com.konolin.idontknow.addons.leavinghome.domain.CheckHistoryRepository
import com.konolin.idontknow.addons.leavinghome.domain.CheckRepository
import com.konolin.idontknow.addons.leavinghome.domain.ItemRepository
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_history
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_everyday
import com.konolin.idontknow.core.testing.FakeClock
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlin.uuid.Uuid

// What the tests of the hall and of the earlier checks do on a screen, and the checks of other days they need.

/** A thing of the starter lists, whose ids are the same on every phone (AC-8). */
private fun starter(number: Int): Uuid = Uuid.parse("00000000-0000-4000-8000-00000000$number")

internal val EVERYDAY_LIST = starter(1000)
internal val AWAY_LIST = starter(2000)

/** Oven, hob, window, lights, keys, wallet and phone: all of the Everyday list, the oven first. */
internal val EVERYDAY_THINGS = (1001..1007).map(::starter)

internal const val DELETED = "SELECT COUNT(*) FROM deleted_record"

/** Waits for the hall of a new user, which stands once the starter lists are made. */
internal suspend fun ComposeUiTest.waitUntilStarted() = waitUntilOne(keyOf(getString(Res.string.leaving_list_everyday)))

/**
 * A check of the Everyday list that the user left with at [at], with its first [ticked] things ticked. Only the clock
 * is moved; the check goes through the app's own repositories. Its summary is put away, so that the hall shows itself.
 */
internal suspend fun ComposeUiTest.leftAt(
    koin: Koin,
    clock: FakeClock,
    at: Instant,
    ticked: Int = 0,
) {
    waitUntilStarted()
    val before = clock.time
    clock.time = at
    EVERYDAY_THINGS.take(ticked).forEach { assertNull(koin.get<CheckRepository>().tick(EVERYDAY_LIST, it)) }
    assertIs<Outcome.Success<Uuid?>>(koin.get<CheckEndingRepository>().finish(EVERYDAY_LIST))
    assertNull(koin.get<CheckHistoryRepository>().putSummariesAway())
    clock.time = before
    waitForIdle()
}

/** A check of the Everyday list that was started at [at] with the oven ticked, and closed by the app later. */
internal suspend fun ComposeUiTest.closedSince(
    koin: Koin,
    clock: FakeClock,
    at: Instant,
) {
    waitUntilStarted()
    val before = clock.time
    clock.time = at
    assertNull(koin.get<CheckRepository>().tick(EVERYDAY_LIST, EVERYDAY_THINGS.first()))
    assertNull(koin.get<CheckEndingRepository>().close(EVERYDAY_LIST))
    clock.time = before
    waitForIdle()
}

/** Takes everything off the Everyday list, which is the first. */
internal suspend fun ComposeUiTest.emptyEveryday(koin: Koin) {
    waitUntilStarted()
    EVERYDAY_THINGS.forEach { koin.get<ItemRepository>().remove(it) }
    waitForIdle()
}

/** The sign on the door, or anything else that can be tapped and shows [text]. */
internal fun tappable(text: String): SemanticsMatcher = hasText(text) and hasClickAction()

/** The frame on the wall, which opens the earlier checks. */
internal suspend fun frame(): SemanticsMatcher = tappable(getString(Res.string.leaving_history))

internal suspend fun ComposeUiTest.openHistory() = tap(frame())

/** The picture of what [matcher] finds, as it is drawn once it is scrolled into sight. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.pictureOf(matcher: SemanticsMatcher): List<Int> {
    waitUntilOne(matcher)
    val node = onNode(matcher)
    if (generateSequence(node.fetchSemanticsNode().parent) { it.parent }.any { hasScrollAction().matches(it) }) {
        node.performScrollTo()
    }
    waitForIdle()
    val image = node.captureToImage().toPixelMap()
    return (0 until image.height).flatMap { y -> (0 until image.width).map { x -> image[x, y].hashCode() } }
}

/** The picture of the whole screen. */
internal fun ComposeUiTest.screenPicture(): List<Int> = pictureOf(isRoot())

/** Less than a pixel is rounding. */
private const val ROUNDING = 0.5f

/**
 * Checks that everything that can be tapped is at least 48 x 48 dp of the phone (AC-126). The shared check only looks
 * for targets that overlap, and a screen drawn smaller than it is laid out makes each of them smaller too.
 */
internal fun ComposeUiTest.assertTapTargetsAreBigEnough() {
    waitForIdle()
    val smallest = with(density) { 48.dp.toPx() } - ROUNDING
    val targets =
        onAllNodes(hasClickAction())
            .fetchSemanticsNodes()
            // What is partly scrolled away is not at its full size.
            .filter { it.boundsInRoot.size == it.size.toSize() }
    assertTrue(targets.isNotEmpty(), "Nothing on this screen can be tapped")
    val small =
        targets.filter { it.touchBoundsInRoot.width < smallest || it.touchBoundsInRoot.height < smallest }
    assertTrue(
        small.isEmpty(),
        "Smaller than 48 x 48 dp: " +
            small.joinToString { node ->
                val text = node.config.getOrElse(SemanticsProperties.Text) { emptyList() }.joinToString { it.text }
                "'$text' ${node.touchBoundsInRoot.width} x ${node.touchBoundsInRoot.height}"
            },
    )
}
