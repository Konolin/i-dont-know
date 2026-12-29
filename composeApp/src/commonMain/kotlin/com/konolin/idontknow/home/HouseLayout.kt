package com.konolin.idontknow.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.ui.houseColors
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.menu_floor
import com.konolin.idontknow.resources.menu_floor_ground
import org.jetbrains.compose.resources.stringResource

const val ROOMS_PER_FLOOR = 2

/** The widths of the two rooms on the ground floor, as in the mockup: a small one and a large one. */
private val groundFloorWidths = listOf(0.42f, 0.58f)

/** Upstairs the large room is on the left, so the walls between the rooms don't form one line. */
private val upstairsWidths = listOf(0.62f, 0.38f)

private val equalWidths = listOf(0.5f, 0.5f)

/** On a tablet or a phone on its side a wider house would be all roof. */
private val MAX_HOUSE_WIDTH = 480.dp

/** The eaves reach further than the walls. */
private val WALL_FROM_EDGE = 18.dp

/** Between the rooms and around them. */
private val WALL_THICKNESS = 6.dp

internal val ROOM_HEIGHT = 150.dp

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
    HouseFrame(modifier) {
        floors(addons, hasFreeRoom).withIndex().reversed().forEach { (number, places) ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(WALL_THICKNESS),
                modifier =
                    Modifier
                        .scrolledTo(isWanted = number == floorToShow, onFloorShown)
                        .padding(WALL_THICKNESS)
                        .height(IntrinsicSize.Min),
            ) {
                places.zip(roomWidths(number)).forEach { (place, width) ->
                    val inRow = Modifier.weight(width).fillMaxHeight().heightIn(min = ROOM_HEIGHT)
                    when (place) {
                        is Place.Room -> {
                            Room(place.addon, place.addon.id in doneToday, onClick = { onOpen(place.addon) }, inRow)
                        }

                        Place.Free -> {
                            FreeRoom(floorName(number), onAddRoom, inRow)
                        }

                        Place.Empty -> {
                            Box(inRow.freePlace())
                        }
                    }
                }
            }
        }
    }
}

/** The same house before anything is added: one floor without walls, with [content] in it (AC-9). */
@Composable
fun EmptyHouse(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    HouseFrame(modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier =
                Modifier
                    .padding(WALL_THICKNESS)
                    .fillMaxWidth()
                    .heightIn(min = ROOM_HEIGHT)
                    .freePlace(),
            content = content,
        )
    }
}

/** What the user reads for floor [number], which is 0 for the ground floor. */
@Composable
internal fun floorName(number: Int): String =
    if (number == 0) stringResource(Res.string.menu_floor_ground) else stringResource(Res.string.menu_floor, number)

/** The roof, the walls around [floors], and the ground under them. */
@Composable
private fun HouseFrame(
    modifier: Modifier = Modifier,
    floors: @Composable ColumnScope.() -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.widthIn(max = MAX_HOUSE_WIDTH)) {
            Roof()
            Column(
                // The ceiling and the floor above it are together as thick as in the mockup.
                verticalArrangement = Arrangement.spacedBy(WALL_THICKNESS),
                modifier =
                    Modifier
                        .padding(horizontal = WALL_FROM_EDGE)
                        .background(MaterialTheme.houseColors.wall),
                content = floors,
            )
        }
        Ground()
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

/** Larger text needs the space more than the drawing does, so then both rooms are as wide. */
@Composable
private fun roomWidths(floor: Int): List<Float> =
    when {
        LocalDensity.current.fontScale > 1f -> equalWidths
        floor == 0 -> groundFloorWidths
        else -> upstairsWidths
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
