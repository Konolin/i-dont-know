package com.konolin.idontknow.addons.boweltracker.ui.form

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.DuckLine
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.domain.duckMood
import com.konolin.idontknow.addons.boweltracker.domain.turnsDuckToWall
import com.konolin.idontknow.addons.boweltracker.ui.drawing.DuckBubble
import com.konolin.idontknow.addons.boweltracker.ui.drawing.DuckDrawing
import com.konolin.idontknow.addons.boweltracker.ui.drawing.HangingRoll
import com.konolin.idontknow.addons.boweltracker.ui.drawing.Toilet
import com.konolin.idontknow.addons.boweltracker.ui.hasLargeText

/** The mockup is 390 wide. A narrower phone gets the whole drawing smaller. */
private val DrawnWidth = 390.dp
private val DrawnHeight = 266.dp

/** The roll's drawing starts a little above the wall, under the bar. */
private val RollTop = (-10).dp

/** How high the drawing is on a screen this wide. */
internal fun headerHeight(width: Dp): Dp = DrawnHeight * (min(width, DrawnWidth) / DrawnWidth)

/** The duck on the toilet with what it says, and beside it the roll that sets the rating. */
@Composable
internal fun FormHeader(
    rating: Rating?,
    duck: Duck,
    line: DuckLine,
    onRate: (Rating) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Large text doesn't fit into the drawing: what the duck says stands above it then.
    val bubbleAbove = hasLargeText()
    BoxWithConstraints(modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer)) {
        val scale = min(maxWidth, DrawnWidth) / DrawnWidth
        Column(Modifier.width(DrawnWidth * scale).align(Alignment.Center)) {
            if (bubbleAbove) {
                DuckBubble(
                    line,
                    tailStart = 116.dp * scale,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp * scale),
                )
            }
            Box(Modifier.fillMaxWidth().height(DrawnHeight * scale).clipToBounds()) {
                Toilet(scale, Modifier.matchParentSize())
                DuckDrawing(
                    duck,
                    Modifier.offset(76.dp * scale, 92.dp * scale).width(124.dp * scale),
                    mood = rating.duckMood,
                    facesLeft = rating.turnsDuckToWall,
                )
                if (!bubbleAbove) {
                    DuckBubble(
                        line,
                        tailStart = 116.dp * scale,
                        modifier =
                            Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 18.dp * scale, bottom = 178.dp * scale)
                                .width(182.dp * scale),
                    )
                }
                RollRatingInput(
                    rating,
                    onRate,
                    Modifier.offset(206.dp * scale, RollTop * scale).size(170.dp * scale, 260.dp * scale),
                ) { pulled ->
                    HangingRoll(rating, pulled, Modifier.size(170.dp * scale, 260.dp * scale))
                }
            }
        }
    }
}
