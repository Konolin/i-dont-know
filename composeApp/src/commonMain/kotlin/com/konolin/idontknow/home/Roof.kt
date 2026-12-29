// The numbers are the coordinates of the drawing in the mockup (docs/design/home.png).
@file:Suppress("MagicNumber")

package com.konolin.idontknow.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import com.konolin.idontknow.core.ui.HouseColors
import com.konolin.idontknow.core.ui.houseColors

private const val WIDTH = 390f
private const val HEIGHT = 132f

/** A slate mansard with tiles, a chimney, a flag and two dormer windows, one of them lit. It grows with the house. */
@Composable
internal fun Roof() {
    val colors = MaterialTheme.houseColors
    Canvas(Modifier.fillMaxWidth().aspectRatio(WIDTH / HEIGHT)) {
        scale(size.width / WIDTH, pivot = Offset.Zero) {
            chimney(colors)
            tiledRoof(colors)
            dormer(center = 122f, glass = colors.litWindow, colors)
            dormer(center = 268f, glass = colors.darkWindow, colors)
            drawPath(flag, colors.roofTrim, style = line(2f))
            box(colors.roofTrim, Offset(10f, 116f), Size(370f, 12f), corner = 6f)
            box(colors.wallShade, Offset(22f, 128f), Size(346f, 4f))
        }
    }
}

private fun DrawScope.chimney(colors: HouseColors) {
    box(colors.chimney, Offset(282f, 8f), Size(26f, 50f), corner = 2f)
    listOf(22f, 34f, 46f).forEach { y ->
        drawLine(colors.chimneyJoint, Offset(282f, y), Offset(308f, y), strokeWidth = 1.5f)
    }
    box(colors.roofTrim, Offset(278f, 0f), Size(34f, 10f), corner = 3f)
}

private fun DrawScope.tiledRoof(colors: HouseColors) {
    drawPath(outline, colors.roof)
    clipPath(outline) { drawPath(tiles, colors.tile, style = line(1.5f)) }
    drawPath(ridge, colors.roofTrim, style = line(6f))
}

private fun DrawScope.dormer(
    center: Float,
    glass: Color,
    colors: HouseColors,
) {
    val hood =
        Path().apply {
            moveTo(center - 28f, 78f)
            quadraticTo(center, 40f, center + 28f, 78f)
            close()
        }
    val pane =
        Path().apply {
            moveTo(center - 15f, 112f)
            lineTo(center - 15f, 84f)
            quadraticTo(center, 66f, center + 15f, 84f)
            lineTo(center + 15f, 112f)
            close()
        }
    drawPath(hood, colors.roofTrim)
    box(colors.windowFrame, Offset(center - 21f, 74f), Size(42f, 38f))
    drawPath(pane, glass)
    drawLine(colors.windowFrame, Offset(center, 74f), Offset(center, 112f), strokeWidth = 2.5f)
    drawLine(colors.windowFrame, Offset(center - 15f, 96f), Offset(center + 15f, 96f), strokeWidth = 2.5f)
    box(colors.roofTrim, Offset(center - 25f, 110f), Size(50f, 6f), corner = 3f)
}

private fun DrawScope.box(
    color: Color,
    topLeft: Offset,
    size: Size,
    corner: Float = 0f,
) = drawRoundRect(color, topLeft, size, CornerRadius(corner))

private fun line(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)

private val outline =
    Path().apply {
        moveTo(16f, 120f)
        cubicTo(38f, 108f, 46f, 78f, 56f, 50f)
        lineTo(112f, 46f)
        lineTo(195f, 14f)
        lineTo(278f, 46f)
        lineTo(334f, 50f)
        cubicTo(344f, 78f, 352f, 108f, 374f, 120f)
        close()
    }

private val ridge =
    Path().apply {
        moveTo(56f, 50f)
        lineTo(112f, 46f)
        lineTo(195f, 14f)
        lineTo(278f, 46f)
        lineTo(334f, 50f)
    }

private val flag =
    Path().apply {
        moveTo(195f, 14f)
        lineTo(195f, 3f)
        moveTo(195f, 4f)
        lineTo(211f, 4f)
        lineTo(206f, 8f)
        lineTo(211f, 12f)
        lineTo(195f, 12f)
    }

/** The lower edge of every tile, each row shifted by half a tile. */
private val tiles =
    Path().apply {
        for (row in 0..8) {
            val top = 20f + row * 12f
            val shift = if (row % 2 == 0) 0f else -9f
            for (column in 0..22) {
                val left = shift + column * 18f
                addArc(Rect(left, top - 8f, left + 18f, top + 8f), startAngleDegrees = 0f, sweepAngleDegrees = 180f)
            }
        }
    }
