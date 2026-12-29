// The sizes are those of the mockup (docs/design/hall/screens/item-temperature.html).
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.leavinghome.ui.drawing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
    Box(modifier.size(208.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(208.dp)) {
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
        Text(text, style = title.copy(fontSize = title.fontSize * NUMBER), fontWeight = FontWeight.SemiBold)
    }
}
