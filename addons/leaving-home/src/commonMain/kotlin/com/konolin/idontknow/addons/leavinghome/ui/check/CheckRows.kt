// Sizes of the rows and tiles are those of the mockup (docs/design/hall/screens/check-half.html).
package com.konolin.idontknow.addons.leavinghome.ui.check

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.domain.Checked
import com.konolin.idontknow.addons.leavinghome.domain.isTurnedAround
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_line
import com.konolin.idontknow.addons.leavinghome.resources.leaving_more
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_today_mark
import com.konolin.idontknow.addons.leavinghome.resources.leaving_tick
import com.konolin.idontknow.addons.leavinghome.ui.PictureTile
import com.konolin.idontknow.addons.leavinghome.ui.drawing.ThingImage
import com.konolin.idontknow.addons.leavinghome.ui.drawing.hallColors
import com.konolin.idontknow.addons.leavinghome.ui.itemName
import com.konolin.idontknow.addons.leavinghome.ui.roomName
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Above this size of text the words of a row stand under its picture. */
private const val LARGE_TEXT = 1.3f

/** A thing to check: a tap ticks it, the dots open its sheet. It is green once ticked and yellow while skipped. */
@Composable
internal fun CheckRow(
    thing: Checked,
    timeZoneId: String?,
    onToggle: () -> Unit,
    onMore: () -> Unit,
) {
    val item = thing.item
    val colors = hallColors
    val name = itemName(item)
    val (row, tile) =
        when {
            thing.isTicked -> colors.tickedRow to colors.tickedTile
            thing.isSkipped -> colors.skippedRow to colors.skippedTile
            else -> MaterialTheme.colorScheme.surfaceContainer to colors.tile
        }
    Surface(color = row, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val open =
                Modifier
                    .weight(1f)
                    .toggleable(thing.isTicked, role = Role.Checkbox) { onToggle() }
                    .heightIn(min = 68.dp)
                    .padding(MaterialTheme.spacing.small)
            val picture = @Composable {
                val asLeft = thing.isTicked != item.isTurnedAround
                PictureTile(item.picture, item.temperature, 52.dp, isReady = asLeft, color = tile)
            }
            if (LocalDensity.current.fontScale > LARGE_TEXT) {
                // With large text the words get the whole width, under the picture and the circle.
                Column(open, verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        picture()
                        Mark(thing)
                    }
                    Words(thing, timeZoneId)
                }
            } else {
                Row(open, Arrangement.spacedBy(MaterialTheme.spacing.medium), Alignment.CenterVertically) {
                    picture()
                    Column(Modifier.weight(1f)) { Words(thing, timeZoneId) }
                    Mark(thing)
                }
            }
            val room = roomName(item)
            val named = if (room == null) name else stringResource(Res.string.leaving_item_line, name, room)
            IconButton(onClick = onMore) {
                Icon(
                    painterResource(Res.drawable.leaving_more),
                    contentDescription = stringResource(Res.string.leaving_more, named),
                )
            }
        }
    }
}

/** A thing's name, how it stands and its note. */
@Composable
private fun Words(
    thing: Checked,
    timeZoneId: String?,
) {
    Column {
        Text(itemName(thing.item), fontWeight = FontWeight.SemiBold)
        Text(
            checkLine(thing, timeZoneId),
            color = if (thing.isSkipped) hallColors.skippedText else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        thing.note?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
    }
}

/** The circle at the end of a row: empty, with a tick, or yellow with an exclamation mark (AC-45). */
@Composable
private fun Mark(thing: Checked) {
    val colors = MaterialTheme.colorScheme
    val circle = Modifier.size(36.dp)
    when {
        thing.isTicked -> {
            Box(circle.background(colors.primary, CircleShape), Alignment.Center) {
                Icon(painterResource(Res.drawable.leaving_tick), null, Modifier.size(22.dp), tint = colors.onPrimary)
            }
        }

        thing.isSkipped -> {
            Box(circle.background(hallColors.gold, CircleShape), Alignment.Center) {
                // The row says in words that it is skipped.
                Box(Modifier.size(width = 3.dp, height = 10.dp).offset(y = (-3).dp).background(hallColors.ink))
                Box(Modifier.size(3.dp).offset(y = 6.dp).background(hallColors.ink))
            }
        }

        else -> {
            Box(circle.border(2.5.dp, colors.onSurfaceVariant, CircleShape))
        }
    }
}

private const val UNTICKED_ALPHA = 0.4f

/** A thing to take, as a tile. A tap ticks it. */
@Composable
internal fun TakeTile(
    thing: Checked,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = if (thing.isTicked) colors.primaryContainer else colors.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.toggleable(thing.isTicked, role = Role.Checkbox) { onToggle() },
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny, Alignment.CenterVertically),
            modifier = Modifier.defaultMinSize(minHeight = 98.dp).padding(MaterialTheme.spacing.small),
        ) {
            Box {
                // Pale until it is tapped.
                val shade = if (thing.isTicked) 1f else UNTICKED_ALPHA
                ThingImage(thing.item.picture, isReady = true, null, Modifier.size(44.dp).alpha(shade))
                if (thing.isTicked) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 14.dp, y = (-8).dp)
                            .size(24.dp)
                            .background(colors.primary, CircleShape),
                        Alignment.Center,
                    ) {
                        Icon(
                            painterResource(Res.drawable.leaving_tick),
                            null,
                            Modifier.size(16.dp),
                            tint = colors.onPrimary,
                        )
                    }
                }
            }
            Text(
                itemName(thing.item),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            if (thing.item.onlyToday) {
                Text(
                    stringResource(Res.string.leaving_take_today_mark),
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
