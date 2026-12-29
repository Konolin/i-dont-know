package com.konolin.idontknow.addons.boweltracker.ui.drawing

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.DuckLine
import org.jetbrains.compose.resources.stringResource

private val Corner = 14.dp
private val TailTop = 20.dp
private val TailTip = 16.dp
private val TailHeight = 15.dp

/**
 * What the duck says, with a tail that hangs out of the bottom and points at it. The tail starts [tailStart] from the
 * left edge. It takes no room, so what is placed below the bubble has to leave 15 dp for it.
 */
@Composable
internal fun DuckBubble(
    line: DuckLine,
    tailStart: Dp,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
) {
    val paper = MaterialTheme.colorScheme.surfaceContainer
    Text(
        stringResource(line.text),
        color = MaterialTheme.colorScheme.onSurface,
        style = style,
        modifier =
            modifier
                .drawBehind {
                    drawRoundRect(paper, cornerRadius = CornerRadius(Corner.toPx()))
                    val tail =
                        Path().apply {
                            moveTo(tailStart.toPx(), size.height)
                            relativeLineTo(TailTop.toPx(), 0f)
                            lineTo((tailStart + TailTip).toPx(), size.height + TailHeight.toPx())
                            close()
                        }
                    drawPath(tail, paper)
                }.padding(horizontal = Corner, vertical = 10.dp),
    )
}
