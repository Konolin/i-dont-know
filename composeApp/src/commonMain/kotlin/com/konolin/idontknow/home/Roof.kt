// The numbers are the proportions of a drawing.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

/** A mansard roof with two dormer windows. */
@Composable
internal fun Roof() {
    val slate = roofSlate()
    val window = MaterialTheme.colorScheme.primaryContainer
    Canvas(Modifier.fillMaxWidth().height(88.dp)) {
        val slope = size.width * 0.07f
        drawPath(
            Path().apply {
                moveTo(slope * 1.6f, 0f)
                lineTo(size.width - slope * 1.6f, 0f)
                lineTo(size.width - slope, size.height * 0.2f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                lineTo(slope, size.height * 0.2f)
                close()
            },
            slate,
        )
        listOf(0.3f, 0.7f).forEach { dormer(center = size.width * it, frame = slate, window) }
    }
}

/** The dark slate of the light theme, also at night: a pale roof would outshine the rooms. */
@Composable
internal fun roofSlate(): Color {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f
    return if (isDark) colors.inversePrimary else colors.primary
}

private fun DrawScope.dormer(
    center: Float,
    frame: Color,
    window: Color,
) {
    val width = 34.dp.toPx()
    val height = 40.dp.toPx()
    val top = size.height - height - 14.dp.toPx()
    drawRoundRect(
        window,
        topLeft = Offset(center - width / 2, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(width / 2),
    )
    drawRect(window, Offset(center - width / 2, top + height / 2), Size(width, height / 2))
    val bar = 2.dp.toPx()
    drawRect(frame, Offset(center - bar / 2, top), Size(bar, height))
    drawRect(frame, Offset(center - width / 2, top + height / 2), Size(width, bar))
}
