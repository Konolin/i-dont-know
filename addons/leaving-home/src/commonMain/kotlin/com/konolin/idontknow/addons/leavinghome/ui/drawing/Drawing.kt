// Coordinates are those of the drawing in the mockups (docs/design/hall), where one unit is one dp.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.leavinghome.ui.drawing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * A drawing [width] by [height] units, shown that many dp large. With another width in [modifier] it keeps its shape.
 * [label] is what a screen reader says for it; null for a drawing that only decorates.
 */
@Composable
internal fun Drawing(
    width: Float,
    height: Float,
    modifier: Modifier = Modifier,
    label: String? = null,
    draw: DrawScope.() -> Unit,
) {
    val described = if (label == null) Modifier else Modifier.semantics { contentDescription = label }
    Canvas(modifier.width(width.dp).aspectRatio(width / height).then(described)) {
        scale(size.width / width, pivot = Offset.Zero) { draw() }
    }
}

/** A path written as in the mockup's drawing. */
internal fun path(data: String): Path = PathParser().parsePathString(data).toPath()

@Suppress("LongParameterList") // A rectangle as the drawings write it.
internal fun DrawScope.box(
    color: Color,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    corner: Float = 0f,
) = drawRoundRect(color, Offset(left, top), Size(width, height), CornerRadius(corner))

/** A line with round ends and corners. */
internal fun line(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)
