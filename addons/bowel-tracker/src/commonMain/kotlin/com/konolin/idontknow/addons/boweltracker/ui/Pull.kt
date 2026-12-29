package com.konolin.idontknow.addons.boweltracker.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** How far paper has to be pulled to open the form (AC-55). */
private val PullToOpen = 60.dp

/** Paper that is tapped or pulled to add an entry: [modifier] goes on it, and it is [pulled] longer while held. */
internal class Pull(
    val pulled: Dp,
    val modifier: Modifier,
)

@Composable
internal fun rememberPull(onAdd: () -> Unit): Pull {
    // How far the paper is pulled down now. It goes back up when it is let go.
    var pulled by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val enough = with(density) { PullToOpen.toPx() }
    val drag = rememberDraggableState { pulled = (pulled + it).coerceAtLeast(0f) }
    val modifier =
        Modifier
            .draggable(
                drag,
                Orientation.Vertical,
                onDragStopped = {
                    if (pulled >= enough) onAdd()
                    pulled = 0f
                },
            ).clickable(role = Role.Button, onClick = onAdd)
    return Pull(with(density) { pulled.toDp() }, modifier)
}
