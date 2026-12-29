// The sizes are those of the mockup (docs/design/hall/screens/item-temperature.html).
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.leavinghome.ui.drawing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.domain.TEMPERATURES
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The dial starts at the lower left and goes three quarters of the way round. Angles are from 3 o'clock. */
private const val START = 135f
private const val SWEEP = 270f
private const val TICKS = 16

/** The number on the dial is this much larger than a title, as drawn. */
private const val NUMBER = 1.75f

/** The temperature to set, on the dial of a thermostat. There is no present temperature on it (AC-28). */
@Composable
internal fun TemperatureDial(
    temperature: Int,
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = hallColors
    val face = MaterialTheme.colorScheme.surfaceContainer
    val mark = MaterialTheme.colorScheme.onSurfaceVariant
    Box(modifier.widthIn(max = 208.dp).aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val unit = size.width / 208f

            fun point(
                degrees: Float,
                radius: Float,
            ): Offset {
                val angle = degrees * PI.toFloat() / 180f
                return center + Offset(cos(angle) * radius * unit, sin(angle) * radius * unit)
            }
            drawCircle(face, radius = 104 * unit)
            drawArc(
                colors.dialTrack,
                START,
                SWEEP,
                useCenter = false,
                topLeft = center - Offset(88 * unit, 88 * unit),
                size = Size(176 * unit, 176 * unit),
                style = Stroke(12 * unit, cap = StrokeCap.Round),
            )
            repeat(TICKS) {
                val degrees = START + SWEEP * it / (TICKS - 1)
                drawLine(mark, point(degrees, 72f), point(degrees, 64f), 2.5f * unit, StrokeCap.Round)
            }
            val share = (temperature - TEMPERATURES.first).toFloat() / (TEMPERATURES.last - TEMPERATURES.first)
            drawCircle(colors.dialKnob, radius = 13 * unit, center = point(START + SWEEP * share, 88f))
        }
        val title = MaterialTheme.typography.displayMedium
        // Part of the drawing, which doesn't grow with the text size: it is large already, and has to stay inside.
        val size = with(LocalDensity.current) { (title.fontSize.value * NUMBER).dp.toSp() }
        Text(text, style = title.copy(fontSize = size), fontWeight = FontWeight.SemiBold)
    }
}
