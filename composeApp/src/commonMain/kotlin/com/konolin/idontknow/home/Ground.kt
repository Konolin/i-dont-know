package com.konolin.idontknow.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.core.ui.houseColors

private val HEIGHT = 28.dp
private val BUSH_RADIUS = 15.dp
private val BUSH_FROM_EDGE = 7.dp

/** The grass the house stands on, as wide as the screen, with a bush at each end that reaches up beside the wall. */
@Composable
internal fun Ground() {
    val colors = MaterialTheme.houseColors
    Canvas(Modifier.fillMaxWidth().height(HEIGHT)) {
        drawRect(colors.grass)
        listOf(BUSH_FROM_EDGE.toPx(), size.width - BUSH_FROM_EDGE.toPx()).forEach { x ->
            drawCircle(colors.bush, BUSH_RADIUS.toPx(), Offset(x, y = 0f))
        }
    }
}
