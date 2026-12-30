package com.konolin.idontknow.addons.leavinghome.ui.check

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_im_leaving
import com.konolin.idontknow.addons.leavinghome.resources.leaving_slide
import com.konolin.idontknow.addons.leavinghome.ui.drawing.KeyLock
import com.konolin.idontknow.addons.leavinghome.ui.drawing.LeavingKey
import com.konolin.idontknow.addons.leavinghome.ui.drawing.SlideArrows
import com.konolin.idontknow.addons.leavinghome.ui.drawing.hallColors
import com.konolin.idontknow.core.ui.spacing
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/** The key leaves when it is let go at least this far along the way to the lock (AC-53). */
private const val FAR_ENOUGH = 0.88f

/** How far the keyhole turns with the key in it. */
private const val TURN_DEGREES = 90f

private const val GREYED = 0.4f

/** Above this size of text the arrows leave. */
private const val LARGE_TEXT = 1.3f

private val KeyWidth = 100.dp
private val TrackHeight = 60.dp
private val LockSize = 52.dp
private val WidestTrack = 390.dp

/**
 * The bar at the bottom of a check: the key that is slid into the lock to leave (AC-53 to AC-55). The key stays at the
 * lock until [returns] goes up.
 */
@Composable
internal fun KeyBar(
    message: String,
    isEnabled: Boolean,
    returns: Int,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = hallColors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        modifier =
            modifier
                .fillMaxWidth()
                .background(colors.door)
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
                ).padding(horizontal = MaterialTheme.spacing.screen, vertical = MaterialTheme.spacing.small),
    ) {
        Text(message, color = colors.white, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        KeyTrack(isEnabled, returns, onLeave, Modifier.widthIn(max = WidestTrack).fillMaxWidth())
    }
}

@Composable
private fun KeyTrack(
    isEnabled: Boolean,
    returns: Int,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = hallColors
    val leave by rememberUpdatedState(onLeave)
    val scope = rememberCoroutineScope()
    // With the phone set to reduce motion, Compose ends these animations at once (AC-128).
    val way = remember { Animatable(0f) }
    val turn = remember { Animatable(0f) }
    LaunchedEffect(returns) {
        turn.snapTo(0f)
        way.animateTo(0f)
    }

    suspend fun enter() {
        way.animateTo(1f)
        turn.animateTo(1f)
        leave()
    }
    val goByAction = { if (isEnabled) scope.launch { enter() } }
    val label = stringResource(Res.string.leaving_im_leaving)
    BoxWithConstraints(
        modifier
            .heightIn(min = TrackHeight)
            .alpha(if (isEnabled) 1f else GREYED)
            .background(colors.keyTrack, CircleShape)
            .onKeyEvent {
                val isPress = it.key == Key.Enter || it.key == Key.DirectionCenter || it.key == Key.Spacebar
                if (isPress && it.type == KeyEventType.KeyUp) goByAction()
                isPress
            }.focusable(isEnabled)
            // Screen readers get one button that does the same as the whole way (AC-54).
            .clearAndSetSemantics {
                contentDescription = label
                role = Role.Button
                if (!isEnabled) disabled()
                onClick(label) {
                    goByAction()
                    true
                }
            },
    ) {
        val travel = with(LocalDensity.current) { (maxWidth - KeyWidth).toPx() }
        val drag =
            rememberDraggableState { delta ->
                // At once, so that letting go finds the key where the finger left it.
                scope.launch(start = CoroutineStart.UNDISPATCHED) {
                    way.snapTo((way.value + delta / travel).coerceIn(0f, 1f))
                }
            }
        WayToTheLock(way = way.value, turn = turn.value)
        Box(
            contentAlignment = Alignment.Center,
            modifier =
                Modifier
                    .align(Alignment.CenterStart)
                    .offset { IntOffset((way.value * travel).roundToInt(), 0) }
                    .size(width = KeyWidth, height = TrackHeight)
                    .keptFromBackGesture()
                    .draggable(
                        drag,
                        Orientation.Horizontal,
                        enabled = isEnabled,
                        onDragStopped = { if (way.value >= FAR_ENOUGH) enter() else way.animateTo(0f) },
                    ).background(colors.door, CircleShape)
                    .border(3.dp, colors.keyTrack, CircleShape),
        ) {
            LeavingKey(Modifier.size(width = 84.dp, height = 40.dp))
        }
    }
}

/** What is on the track beside the key: the words, which fade as the key goes, and the lock. */
@Composable
private fun BoxScope.WayToTheLock(
    way: Float,
    turn: Float,
) {
    val colors = hallColors
    Row(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(start = KeyWidth, end = LockSize + MaterialTheme.spacing.small)
                .alpha(1f - way),
    ) {
        Text(
            stringResource(Res.string.leaving_slide),
            color = colors.white,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f, fill = false),
        )
        // With large text the words need the room.
        if (LocalDensity.current.fontScale <= LARGE_TEXT) SlideArrows(Modifier.size(width = 52.dp, height = 30.dp))
    }
    val atLock = Modifier.align(Alignment.CenterEnd).padding(end = MaterialTheme.spacing.tiny).size(LockSize)
    KeyLock(turn * TURN_DEGREES, atLock)
}
