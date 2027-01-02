// Places and sizes are those of the mockup (docs/design/hall/screens/hall.html), 390 wide. A place counted from the
// bottom is counted from where the screen ends, which is 844 in the mockup.
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.leavinghome.ui.hall

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.konolin.idontknow.addons.leavinghome.ui.drawing.HallClock
import com.konolin.idontknow.addons.leavinghome.ui.drawing.HallWall
import com.konolin.idontknow.addons.leavinghome.ui.drawing.KeyRack
import com.konolin.idontknow.addons.leavinghome.ui.localTime
import com.konolin.idontknow.core.ui.spacing

private val RoomWidth = 390.dp

/** From under the top bar to the bottom of the mockup. A lower screen scrolls. */
private val RoomHeight = 748.dp

/**
 * The hall, drawn: the keys and the clock at the top, the frame and the table beside the door, and the latest check at
 * the bottom. On a screen narrower than the drawing the whole hall is shown smaller.
 */
@Composable
internal fun HallRoom(
    state: HallUiState.Loaded,
    navigation: HallNavigation,
    onNew: () -> Unit,
    width: Dp,
    height: Dp,
) {
    val density = LocalDensity.current
    val scale = (width / RoomWidth).coerceAtMost(1f)
    CompositionLocalProvider(LocalDensity provides Density(density.density * scale, density.fontScale)) {
        Box(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().height(max(height / scale, RoomHeight))) {
                HallWall(Modifier.matchParentSize())
                Box(Modifier.width(RoomWidth).height(max(height / scale, RoomHeight)).align(Alignment.TopCenter)) {
                    Things(state, navigation, onNew)
                }
            }
        }
    }
}

@Composable
private fun BoxScope.Things(
    state: HallUiState.Loaded,
    navigation: HallNavigation,
    onNew: () -> Unit,
) {
    Rack(state, navigation, onNew, Modifier.offset(18.dp, 26.dp).width(200.dp))
    val time = localTime(state.now, null).time
    HallClock(time.hour, time.minute, label = null, modifier = Modifier.offset(254.dp, 14.dp))
    Frame(
        state.stamps,
        navigation.onHistory,
        Modifier.align(Alignment.BottomStart).padding(start = 18.dp, bottom = 410.dp),
    )
    TableWithThings(
        { navigation.onTake(state.door.list.id) },
        Modifier.align(Alignment.BottomStart).padding(start = 14.dp, bottom = 130.dp),
    )
    Doorway(
        state.door,
        onSign = { navigation.open(state.door) },
        modifier = Modifier.align(Alignment.BottomStart).padding(start = 184.dp, bottom = 138.dp),
    )
    LatestCard(
        state.latest,
        state.now,
        navigation.onOpenCheck,
        Modifier
            .align(Alignment.BottomCenter)
            .padding(horizontal = MaterialTheme.spacing.screen)
            .padding(bottom = 26.dp),
    )
}

@Composable
private fun Rack(
    state: HallUiState.Loaded,
    navigation: HallNavigation,
    onNew: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        KeyRack()
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny),
            modifier = Modifier.padding(top = 8.dp).horizontalScroll(rememberScrollState()),
        ) {
            Keys(state, navigation.onOpenList, onNew)
        }
    }
}

/** What the tap on the sign does (AC-5). */
internal fun HallNavigation.open(door: Door) {
    if (door.sign == Sign.AddItems) onAddItems(door.list.id) else onCheck(door.list.id)
}
