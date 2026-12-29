package com.konolin.idontknow.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.ui.AppTheme
import com.konolin.idontknow.core.ui.spacing
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.home_add_room
import com.konolin.idontknow.resources.home_done_today
import com.konolin.idontknow.resources.ic_add
import com.konolin.idontknow.resources.ic_done
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

const val ROOMS_PER_FLOOR = 2

/** What is in one place of the house. */
private sealed interface Place {
    data class Room(
        val addon: Addon,
    ) : Place

    /** Leads to the catalog. */
    data object Free : Place

    data object Empty : Place
}

/**
 * A house with a room for each of [addons], in order, from the ground floor up (AC-7), ticked if in [doneToday]. It
 * scrolls to [floorToShow] once, and then calls [onFloorShown].
 */
@Composable
fun House(
    addons: List<Addon>,
    doneToday: Set<AddonId>,
    hasFreeRoom: Boolean,
    onOpen: (Addon) -> Unit,
    onAddRoom: () -> Unit,
    floorToShow: Int?,
    onFloorShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Roof()
        floors(addons, hasFreeRoom).withIndex().reversed().forEach { (number, places) ->
            Floor(Modifier.scrolledTo(isWanted = number == floorToShow, onFloorShown)) {
                places.forEach { place ->
                    val inRow = Modifier.weight(1f).fillMaxHeight().heightIn(min = 132.dp)
                    when (place) {
                        is Place.Room -> {
                            Room(
                                place.addon,
                                place.addon.id in doneToday,
                                onClick = { onOpen(place.addon) },
                                inRow,
                            )
                        }

                        Place.Free -> {
                            FreeRoom(onAddRoom, inRow)
                        }

                        Place.Empty -> {
                            Box(inRow.dashedOutline(MaterialTheme.colorScheme.outline))
                        }
                    }
                }
            }
        }
    }
}

/** Ground floor first. There is always a ground floor, and every floor is full. */
private fun floors(
    addons: List<Addon>,
    hasFreeRoom: Boolean,
): List<List<Place>> {
    val places = addons.map { Place.Room(it) } + listOfNotNull(Place.Free.takeIf { hasFreeRoom })
    return places.ifEmpty { listOf(Place.Empty) }.chunked(ROOMS_PER_FLOOR) { floor ->
        List(ROOMS_PER_FLOOR) { floor.getOrElse(it) { Place.Empty } }
    }
}

@Composable
private fun Modifier.scrolledTo(
    isWanted: Boolean,
    onShown: () -> Unit,
): Modifier {
    val place = remember { BringIntoViewRequester() }
    LaunchedEffect(isWanted) {
        if (!isWanted) return@LaunchedEffect
        try {
            place.bringIntoView()
        } finally {
            // Also when the user scrolls away meanwhile, or Home would jump back later.
            onShown()
        }
    }
    return bringIntoViewRequester(place)
}

@Composable
private fun Floor(
    modifier: Modifier = Modifier,
    places: @Composable RowScope.() -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, modifier = modifier) {
        Column {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
                modifier = Modifier.padding(MaterialTheme.spacing.small).height(IntrinsicSize.Min),
                content = places,
            )
            HorizontalDivider(thickness = 6.dp, color = roofSlate())
        }
    }
}

@Composable
private fun Room(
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
            Column(
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny),
                modifier = Modifier.padding(MaterialTheme.spacing.medium),
            ) {
                Text(stringResource(addon.displayName), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(addon.roomName), style = MaterialTheme.typography.bodyMedium)
                Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.fillMaxWidth().weight(1f)) {
                    if (isDoneToday) DoneTick()
                    Spacer(Modifier.weight(1f))
                    Image(
                        painterResource(addon.roomArt),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.size(56.dp),
                    )
                }
            }
        }
    }
}

/** Says only that something was done, never what or how much: other people may see the house (AC-53). */
@Composable
private fun DoneTick() {
    Surface(color = MaterialTheme.colorScheme.primary, shape = CircleShape) {
        Icon(
            painterResource(Res.drawable.ic_done),
            contentDescription = stringResource(Res.string.home_done_today),
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun FreeRoom(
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
                .dashedOutline(MaterialTheme.colorScheme.outline)
                .padding(MaterialTheme.spacing.medium),
    ) {
        Icon(painterResource(Res.drawable.ic_add), contentDescription = null)
        Text(stringResource(Res.string.home_add_room), style = MaterialTheme.typography.labelMedium)
    }
}

private fun Modifier.dashedOutline(color: Color): Modifier =
    drawBehind {
        val line = 1.5.dp.toPx()
        val dash = 6.dp.toPx()
        drawRoundRect(
            color,
            topLeft = Offset(line / 2, line / 2),
            size = Size(size.width - line, size.height - line),
            cornerRadius = CornerRadius(8.dp.toPx()),
            style = Stroke(line, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))),
        )
    }
