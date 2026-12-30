package com.konolin.idontknow.addons.boweltracker.ui.drawing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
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
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_burglar
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_classic
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_clown
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_dragon
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_final_boss
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_firefighter
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_ghost
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_golden
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_king
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_knight
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_manager
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_mummy
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_night_owl
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_philosopher
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_regular
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_rocket
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_sequel
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_speedrunner
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_tourist
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_veteran
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_vip
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_wizard
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_zen
import com.konolin.idontknow.addons.boweltracker.resources.bowel_duck_zombie
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** The room that the duck itself takes. A costume may stand out of it, so that it never moves the duck. */
internal val DuckBody = Size(width = 124f, height = 132f)

/** The size of a drawing, which may be higher as the king's is, and where the body starts in it. */
private val Frame = Size(width = 170f, height = 136f)
private val BodyInFrame = Offset(x = 22f, y = 2f)

private val EyeCenter = Offset(x = 90f, y = 60f)
private const val EYE_RADIUS = 4f
private const val EYE_WIDTH = 12f
private const val SMILE_HEIGHT = 7f

/** These have eyes of their own in their drawing, which no mood changes (AC-70). */
private val OwnEyes =
    setOf(
        Duck.VIP,
        Duck.VETERAN,
        Duck.FINAL_BOSS,
        Duck.ZEN,
        Duck.ZOMBIE,
        Duck.MUMMY,
        Duck.KNIGHT,
        Duck.GHOST,
        Duck.BURGLAR,
        Duck.NIGHT_OWL,
    )

/**
 * A duck, looking to the right, or to the left if it [facesLeft], as it does when it turns to the wall. One that is not
 * [unlocked] is only its outline (AC-78). [modifier] sets its width or height. It has no label: the control or the text
 * beside it says what it is there for.
 */
@Composable
internal fun DuckDrawing(
    duck: Duck,
    modifier: Modifier = Modifier,
    mood: DuckMood = DuckMood.CALM,
    facesLeft: Boolean = false,
    unlocked: Boolean = true,
) {
    val painter = painterResource(duck.drawing)
    val eyeColor = bathroomColors.duckEye
    val filter = if (unlocked) null else ColorFilter.tint(bathroomColors.notFound)
    Canvas(modifier.aspectRatio(DuckBody.width / DuckBody.height)) {
        val unit = size.width / DuckBody.width
        scale(scaleX = if (facesLeft) -1f else 1f, scaleY = 1f) {
            drawDuckFrame(painter, filter)
            if (unlocked && duck !in OwnEyes) {
                withTransform({ scale(unit, unit, Offset.Zero) }) { drawEye(mood, eyeColor) }
            }
        }
    }
}

/** Draws a duck so that its body fills the width. What it wears may stand out of it. */
internal fun DrawScope.drawDuckFrame(
    painter: Painter,
    colorFilter: ColorFilter? = null,
) {
    val unit = size.width / DuckBody.width
    // A higher one reaches below the frame. Until it is read the painter is an empty square, which shows nothing.
    val source = painter.intrinsicSize
    val height = if (source.isSpecified) Frame.width * source.height / source.width else Frame.height
    translate(-BodyInFrame.x * unit, -BodyInFrame.y * unit) {
        with(painter) { draw(Size(Frame.width, height) * unit, colorFilter = colorFilter) }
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

private val Duck.drawing: DrawableResource
    get() =
        when (this) {
            Duck.CLASSIC -> Res.drawable.bowel_duck_classic
            Duck.REGULAR -> Res.drawable.bowel_duck_regular
            Duck.VIP -> Res.drawable.bowel_duck_vip
            Duck.VETERAN -> Res.drawable.bowel_duck_veteran
            Duck.GOLDEN -> Res.drawable.bowel_duck_golden
            Duck.FINAL_BOSS -> Res.drawable.bowel_duck_final_boss
            Duck.KING -> Res.drawable.bowel_duck_king
            Duck.ZEN -> Res.drawable.bowel_duck_zen
            Duck.ZOMBIE -> Res.drawable.bowel_duck_zombie
            Duck.CLOWN -> Res.drawable.bowel_duck_clown
            Duck.MUMMY -> Res.drawable.bowel_duck_mummy
            Duck.WIZARD -> Res.drawable.bowel_duck_wizard
            Duck.SPEEDRUNNER -> Res.drawable.bowel_duck_speedrunner
            Duck.KNIGHT -> Res.drawable.bowel_duck_knight
            Duck.SEQUEL -> Res.drawable.bowel_duck_sequel
            Duck.GHOST -> Res.drawable.bowel_duck_ghost
            Duck.DRAGON -> Res.drawable.bowel_duck_dragon
            Duck.FIREFIGHTER -> Res.drawable.bowel_duck_firefighter
            Duck.BURGLAR -> Res.drawable.bowel_duck_burglar
            Duck.MANAGER -> Res.drawable.bowel_duck_manager
            Duck.PHILOSOPHER -> Res.drawable.bowel_duck_philosopher
            Duck.NIGHT_OWL -> Res.drawable.bowel_duck_night_owl
            Duck.TOURIST -> Res.drawable.bowel_duck_tourist
            Duck.ROCKET -> Res.drawable.bowel_duck_rocket
        }
