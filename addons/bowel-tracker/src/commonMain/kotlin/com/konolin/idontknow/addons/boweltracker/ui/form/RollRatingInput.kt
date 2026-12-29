package com.konolin.idontknow.addons.boweltracker.ui.form

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.domain.changedBy
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_rating
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_value
import com.konolin.idontknow.addons.boweltracker.ui.asNumber
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/** How far the paper is pulled for half a point (AC-16). */
private val HalfPointPull = 15.dp

/** The full points between 0 and 5 and the halves, without the two ends. */
private const val VALUES_BETWEEN = 9

/**
 * The roll as a control for the rating: pulling its paper down lowers the rating, pushing it up raises it, and a tap
 * picks a full roll while there is no rating (AC-16, AC-17). It takes the drag for itself, so a form around it doesn't
 * scroll. For a screen reader it is a slider.
 *
 * [roll] draws it. It gets how far the paper has been pulled by the finger that is on it, 0 when there is none.
 */
@Composable
internal fun RollRatingInput(
    rating: Rating?,
    onRate: (Rating) -> Unit,
    modifier: Modifier = Modifier,
    roll: @Composable (pulled: Dp) -> Unit,
) {
    val label = stringResource(Res.string.bowel_detail_rating)
    val value =
        if (rating == null) {
            stringResource(Res.string.bowel_rating_none)
        } else {
            stringResource(Res.string.bowel_rating_value, rating.asNumber())
        }
    val density = LocalDensity.current
    val step = with(density) { HalfPointPull.toPx() }
    val currentRating by rememberUpdatedState(rating)
    var halfPointsAtStart by remember { mutableIntStateOf(0) }
    var pulled by remember { mutableFloatStateOf(0f) }
    val drag =
        rememberDraggableState { delta ->
            // Pulling beyond an end isn't counted, so turning round changes the rating at once.
            val up = halfPointsAtStart - Rating.FULL.halfPoints
            pulled = (pulled + delta).coerceIn(up * step, halfPointsAtStart * step)
            val new = Rating.closestTo(halfPointsAtStart - (pulled / step).toInt())
            if (new != (currentRating ?: Rating.FULL)) onRate(new)
        }
    Box(
        modifier
            .semantics {
                contentDescription = label
                stateDescription = value
                progressBarRangeInfo =
                    ProgressBarRangeInfo(
                        current = (rating ?: Rating.FULL).halfPoints / 2f,
                        range = 0f..Rating.FULL.halfPoints / 2f,
                        steps = VALUES_BETWEEN,
                    )
                setProgress { points ->
                    onRate(Rating.closestTo((points * 2).roundToInt()))
                    true
                }
            }.draggable(
                drag,
                Orientation.Vertical,
                onDragStarted = {
                    halfPointsAtStart = (currentRating ?: Rating.FULL).halfPoints
                    pulled = 0f
                },
                onDragStopped = { pulled = 0f },
            ).clickable(interactionSource = null, indication = null) {
                if (currentRating == null) onRate(currentRating.changedBy(0))
            },
    ) {
        roll(with(density) { pulled.toDp() })
    }
}
