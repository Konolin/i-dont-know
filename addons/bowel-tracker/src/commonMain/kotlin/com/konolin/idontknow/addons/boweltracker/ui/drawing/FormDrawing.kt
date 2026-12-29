// The measures of the drawings on the entry form, from docs/design/bathroom/screens/form-good.html.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.boweltracker.ui.drawing

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp

/** The toilet the duck sits on, at [scale] of the mockup. */
@Composable
internal fun Toilet(
    scale: Float,
    modifier: Modifier = Modifier,
) {
    val colors = bathroomColors
    Canvas(modifier) {
        scale(scale * 1.dp.toPx(), Offset.Zero) {
            translate(left = -22f, top = 98f) {
                scale(1.55f, Offset.Zero) { drawToilet(colors) }
            }
        }
    }
}

internal fun DrawScope.drawToilet(colors: BathroomColors) {
    box(colors.paper, Offset(8f, 0f), Size(50f, 106f), radius = 10f)
    box(colors.holder, Offset(20f, 16f), Size(26f, 8f), radius = 4f)
    box(colors.rollSide, Offset(58f, 14f), Size(12f, 74f), radius = 6f)
    box(colors.rollFold, Offset(54f, 82f), Size(98f, 10f), radius = 5f)
    val bowl =
        Path().apply {
            moveTo(8f, 92f)
            lineTo(150f, 92f)
            lineTo(150f, 100f)
            cubicTo(150f, 136f, 124f, 150f, 100f, 150f)
            lineTo(60f, 150f)
            cubicTo(28f, 150f, 8f, 132f, 8f, 100f)
            close()
            moveTo(54f, 146f)
            lineTo(102f, 146f)
            lineTo(114f, 190f)
            lineTo(44f, 190f)
            close()
        }
    drawPath(bowl, colors.paper)
}

internal fun DrawScope.box(
    color: Color,
    topLeft: Offset,
    size: Size,
    radius: Float = 0f,
) = drawRoundRect(color, topLeft, size, CornerRadius(radius))
