package com.konolin.idontknow.addons.leavinghome.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_plus
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.painterResource

/** Above this size of text the grids of things to take show fewer in a row. */
private const val LARGE_TEXT = 1.3f
private const val COLUMNS = 3

/** A dashed outline, around what stands for something that can be added. */
internal fun Modifier.dashedOutline(
    color: Color,
    corner: Dp,
): Modifier =
    drawBehind {
        val dash = 6.dp.toPx()
        drawRoundRect(
            color,
            cornerRadius = CornerRadius(corner.toPx()),
            style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))),
        )
    }

/**
 * Tiles in rows of three, two with large text so that names don't break inside a word. The [last] one follows the
 * [things]; those of a row are as high as the highest.
 */
@Composable
internal fun <T> TileGrid(
    things: List<T>,
    gap: Dp,
    last: @Composable (Modifier) -> Unit,
    tile: @Composable (T, Modifier) -> Unit,
) {
    val columns = if (LocalDensity.current.fontScale > LARGE_TEXT) COLUMNS - 1 else COLUMNS
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        // Null stands for the last one.
        (things.map { it as T? } + null).chunked(columns).forEach { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEach { thing ->
                    val modifier = Modifier.weight(1f).fillMaxHeight()
                    if (thing == null) last(modifier) else tile(thing, modifier)
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** The tile that adds a thing to take. A screen reader hears [label] in place of [text]. */
@Composable
internal fun AddTile(
    text: String,
    minHeight: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = text,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny, Alignment.CenterVertically),
        modifier =
            modifier
                .heightIn(min = minHeight)
                .dashedOutline(MaterialTheme.colorScheme.onSurfaceVariant, 14.dp)
                .clickable(onClickLabel = null, role = Role.Button, onClick = onClick)
                .semantics { contentDescription = label }
                .padding(MaterialTheme.spacing.small),
    ) {
        Icon(painterResource(Res.drawable.leaving_plus), null, tint = MaterialTheme.colorScheme.primary)
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
    }
}
