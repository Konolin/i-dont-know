package com.konolin.idontknow.addons.boweltracker.ui.form

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_rating
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_value
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** A roll in a page that is scrolled a little, but shows all of it. With 1 px for every dp. */
@OptIn(ExperimentalTestApi::class)
class RollRatingInputTest {
    private var rating by mutableStateOf<Rating?>(null)
    private val scroll = ScrollState(initial = 50)

    @Test
    fun `AC-16 every 15 dp of paper is half a point and the page stays where it is`() =
        runComposeUiTest {
            showRoll()
            rating = Rating.ofHalfPoints(6)

            pull(29f)
            assertEquals(5, rating?.halfPoints)
            pull(30f)
            assertEquals(3, rating?.halfPoints)
            pull(-45f)
            assertEquals(6, rating?.halfPoints)
            assertEquals(50, scroll.value)
        }

    @Test
    fun `AC-16 the ends of the roll are the ends of the rating and turning round counts at once`() =
        runComposeUiTest {
            showRoll()
            rating = Rating.ofHalfPoints(2)

            pull(90f)
            assertEquals(0, rating?.halfPoints)
            pull(90f, -15f)
            assertEquals(1, rating?.halfPoints)
            pull(-300f)
            assertEquals(10, rating?.halfPoints)
        }

    @Test
    fun `AC-17 without a rating a tap picks a full roll and pulling counts down from it`() =
        runComposeUiTest {
            showRoll()

            pull(14f)
            assertNull(rating)
            roll().performClick()
            assertEquals(10, rating?.halfPoints)

            rating = null
            pull(15f)
            assertEquals(9, rating?.halfPoints)
            roll().performClick()
            assertEquals(9, rating?.halfPoints)
        }

    @Test
    fun `AC-16 and AC-18 a screen reader finds a slider that says its value`() =
        runComposeUiTest {
            showRoll()
            roll().assert(hasStateDescription(getString(Res.string.bowel_rating_none)))

            rating = Rating.ofHalfPoints(7)
            waitForIdle()
            roll().assert(hasStateDescription(getString(Res.string.bowel_rating_value, "3.5")))
            roll().assertRangeInfoEquals(ProgressBarRangeInfo(current = 3.5f, range = 0f..5f, steps = 9))

            roll().performSemanticsAction(SemanticsActions.SetProgress) { setProgress -> setProgress(3f) }
            roll().assert(hasStateDescription(getString(Res.string.bowel_rating_value, "3")))
        }

    private fun ComposeUiTest.showRoll() {
        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalViewConfiguration provides WithoutSlop(LocalViewConfiguration.current),
            ) {
                Column(Modifier.size(300.dp).verticalScroll(scroll)) {
                    Box(Modifier.height(80.dp))
                    RollRatingInput(rating, onRate = { rating = it }) { Box(Modifier.size(200.dp)) }
                    Box(Modifier.height(1000.dp))
                }
            }
        }
    }

    private suspend fun ComposeUiTest.roll() = onNodeWithContentDescription(getString(Res.string.bowel_detail_rating))

    /** Puts a finger on the roll, moves it down by each of [distances] (up if negative) and lifts it. */
    private suspend fun ComposeUiTest.pull(vararg distances: Float) {
        roll().performTouchInput {
            down(center)
            distances.forEach { moveBy(Offset(0f, it)) }
            up()
        }
        waitForIdle()
    }

    /** A phone ignores the first movement of a finger, because it may be a tap. Here every pixel counts. */
    private class WithoutSlop(
        real: ViewConfiguration,
    ) : ViewConfiguration by real {
        override val touchSlop = 0f
    }
}
