package com.konolin.idontknow.addons.boweltracker.ui.form

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private const val DIMMING = 0.55f

/**
 * Shows [content] above the control whose upper edge is at [anchorTop] on the screen, over everything else, which is
 * dimmed. Without room for it there it stands in the middle. A tap beside it or going back closes it.
 *
 * It is a dialog, because that keeps back and screen readers inside it (AC-90). [content] scrolls by itself if it is
 * higher than the screen, and puts [keepsTaps] on what it paints: a tap anywhere else is beside it.
 */
@Composable
internal fun AnchoredPopover(
    anchorTop: Float,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(onDismiss, DialogProperties(usePlatformDefaultWidth = false)) {
        // The dialog is a window of its own, and may start lower on the screen than the app does.
        var windowTop by remember { mutableFloatStateOf(0f) }
        Box(
            Modifier
                .fillMaxSize()
                .onGloballyPositioned { windowTop = it.positionOnScreen().y }
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = DIMMING))
                .pointerInput(onDismiss) { detectTapGestures { onDismiss() } },
        ) {
            Box(
                Modifier
                    .layout { measurable, constraints ->
                        val box = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                        val above = (anchorTop - windowTop).toInt() - box.height
                        val middle = (constraints.maxHeight - box.height) / 2
                        layout(constraints.maxWidth, constraints.maxHeight) {
                            box.place((constraints.maxWidth - box.width) / 2, if (above >= 0) above else middle)
                        }
                    },
            ) { content() }
        }
    }
}

/** A tap on this part of a popover doesn't close it. */
internal fun Modifier.keepsTaps() = pointerInput(Unit) { detectTapGestures { } }
