package com.konolin.idontknow.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.RoomColor
import com.konolin.idontknow.core.ui.AppTheme
import com.konolin.idontknow.core.ui.houseColors
import com.konolin.idontknow.core.ui.spacing
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.home_add_room
import com.konolin.idontknow.resources.home_done_today
import com.konolin.idontknow.resources.ic_add
import com.konolin.idontknow.resources.ic_done
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** The most that `Addon.roomArt` may be high. */
private val ART_HEIGHT = 72.dp

private val FLOOR_HEIGHT = 12.dp

/** The room of [addon]: its names, its furniture on a wooden floor, and a tick if something was done today. */
@Composable
internal fun Room(
    addon: Addon,
    isDoneToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppTheme(addon.roomColor) {
        Surface(
            onClick = onClick,
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = MaterialTheme.shapes.small,
            modifier = modifier.semantics { role = Role.Button },
        ) {
            Column {
                Header(
                    Modifier.padding(
                        start = MaterialTheme.spacing.medium,
                        top = MaterialTheme.spacing.small,
                        end = MaterialTheme.spacing.small,
                    ),
                ) {
                    Text(stringResource(addon.displayName), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(addon.roomName), style = MaterialTheme.typography.bodyMedium)
                    if (isDoneToday) DoneTick()
                }
                Spacer(Modifier.weight(1f))
                Image(
                    painterResource(addon.roomArt),
                    contentDescription = null,
                    // Only smaller, never larger, so that the furniture of all rooms has one scale.
                    contentScale = ContentScale.Inside,
                    alignment = Alignment.BottomEnd,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MaterialTheme.spacing.medium)
                            .height(ART_HEIGHT),
                )
                Box(Modifier.fillMaxWidth().height(FLOOR_HEIGHT).background(MaterialTheme.houseColors.floor))
            }
        }
    }
}

/**
 * The name of an addon, the name of its room under it, and perhaps a tick at the right end. The tick is beside the
 * first name, unless a word of that name would be cut in two there; then it is beside the second one.
 */
@Composable
private fun Header(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(content, modifier.fillMaxWidth()) { parts, constraints ->
        val (nameText, roomText) = parts
        val width = constraints.maxWidth
        val upTo = { space: Int -> Constraints(maxWidth = space.coerceAtLeast(0)) }
        // Asked for first, because it is also laid out to find the height of the floor, where nothing has a width yet.
        val tickWidth = parts.getOrNull(2)?.maxIntrinsicWidth(Constraints.Infinity) ?: 0
        val tick = parts.getOrNull(2)?.measure(Constraints.fixedWidth(tickWidth))
        val besideTick = width - tickWidth
        val isTickOnTop = nameText.minIntrinsicWidth(Constraints.Infinity) <= besideTick
        val name = nameText.measure(upTo(if (isTickOnTop) besideTick else width))
        val room = roomText.measure(upTo(if (isTickOnTop) width else besideTick))
        val tickTop = if (isTickOnTop) 0 else name.height
        layout(width, height = maxOf(name.height + room.height, tickTop + (tick?.height ?: 0))) {
            name.placeRelative(0, 0)
            room.placeRelative(0, name.height)
            tick?.placeRelative(besideTick, tickTop)
        }
    }
}

/** Says only that something was done, never what or how much: other people may see the house (AC-53). */
@Composable
private fun DoneTick() {
    // The house's own colour, so a tick looks the same in every room.
    AppTheme(RoomColor.SLATE) {
        Surface(
            color = MaterialTheme.colorScheme.primary,
            shape = CircleShape,
            modifier = Modifier.padding(start = MaterialTheme.spacing.tiny),
        ) {
            Icon(
                painterResource(Res.drawable.ic_done),
                contentDescription = stringResource(Res.string.home_done_today),
                modifier = Modifier.size(22.dp).padding(1.dp),
            )
        }
    }
}

/** The next free place of the house, on the floor called [floor]. It leads to the catalog (AC-51). */
@Composable
internal fun FreeRoom(
    floor: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny, Alignment.CenterVertically),
        modifier =
            modifier
                .clip(MaterialTheme.shapes.small)
                .clickable(role = Role.Button, onClick = onClick)
                .freePlace()
                .padding(MaterialTheme.spacing.medium),
    ) {
        Icon(painterResource(Res.drawable.ic_add), contentDescription = null)
        Text(
            stringResource(Res.string.home_add_room),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            floor,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** How a place without a room looks: a dashed outline on the bare wall. */
@Composable
internal fun Modifier.freePlace(): Modifier {
    val colors = MaterialTheme.houseColors
    return background(colors.freePlace, MaterialTheme.shapes.small).drawBehind {
        val line = 2.dp.toPx()
        val dash = 6.dp.toPx()
        drawRoundRect(
            colors.freePlaceOutline,
            topLeft = Offset(line / 2, line / 2),
            size = Size(size.width - line, size.height - line),
            cornerRadius = CornerRadius(8.dp.toPx() - line / 2),
            style = Stroke(line, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))),
        )
    }
}
