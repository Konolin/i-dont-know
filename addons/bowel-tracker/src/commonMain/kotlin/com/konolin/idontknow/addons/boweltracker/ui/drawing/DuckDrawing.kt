package com.konolin.idontknow.addons.boweltracker.ui.drawing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.painter.Painter
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.DuckMood
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_classic
import org.jetbrains.compose.resources.painterResource

/** The room that the duck itself takes. A costume may stand out of it, so that it never moves the duck. */
internal val DuckBody = Size(width = 124f, height = 132f)

/** The whole drawing, the same for every duck, and where the body starts in it. */
private val Frame = Size(width = 170f, height = 136f)
private val BodyInFrame = Offset(x = 22f, y = 2f)

private val EyeCenter = Offset(x = 90f, y = 60f)
private const val EYE_RADIUS = 4f
private const val EYE_WIDTH = 12f
private const val SMILE_HEIGHT = 7f

private val drawings = mapOf(Duck.CLASSIC to Res.drawable.bowel_duck_classic)

/**
 * A duck, looking to the right, or to the left if it [facesLeft], as it does when it turns to the wall. [modifier] sets
 * its width or height. It has no label: the control or the text beside it says what it is there for.
 */
@Composable
internal fun DuckDrawing(
    duck: Duck,
    modifier: Modifier = Modifier,
    mood: DuckMood = DuckMood.CALM,
    facesLeft: Boolean = false,
) {
    val painter = painterResource(drawings.getValue(duck))
    val eyeColor = bathroomColors.duckEye
    Canvas(modifier.aspectRatio(DuckBody.width / DuckBody.height)) {
        val unit = size.width / DuckBody.width
        scale(scaleX = if (facesLeft) -1f else 1f, scaleY = 1f) {
            drawDuckFrame(painter)
            withTransform({ scale(unit, unit, Offset.Zero) }) { drawEye(mood, eyeColor) }
        }
    }
}

/** Draws a duck so that its body fills the width. What it wears may stand out of it. */
internal fun DrawScope.drawDuckFrame(painter: Painter) {
    val unit = size.width / DuckBody.width
    translate(-BodyInFrame.x * unit, -BodyInFrame.y * unit) {
        with(painter) { draw(Frame * unit) }
    }
}

private fun DrawScope.drawEye(
    mood: DuckMood,
    color: Color,
) {
    val left = EyeCenter.x - EYE_WIDTH / 2
    val right = EyeCenter.x + EYE_WIDTH / 2
    when (mood) {
        DuckMood.CALM -> {
            drawCircle(color, EYE_RADIUS, EyeCenter)
        }

        DuckMood.UNIMPRESSED -> {
            val y = EyeCenter.y
            drawLine(color, Offset(left, y), Offset(right, y), EYE_RADIUS, StrokeCap.Round)
        }

        DuckMood.HAPPY -> {
            val y = EyeCenter.y + 1
            val smile =
                Path().apply {
                    moveTo(left, y)
                    quadraticTo(EyeCenter.x, y - SMILE_HEIGHT, right, y)
                }
            drawPath(smile, color, style = Stroke(EYE_RADIUS, cap = StrokeCap.Round))
        }
    }
}
