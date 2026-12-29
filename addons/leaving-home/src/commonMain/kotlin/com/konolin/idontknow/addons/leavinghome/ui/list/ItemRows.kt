package com.konolin.idontknow.addons.leavinghome.ui.list

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.konolin.idontknow.addons.leavinghome.domain.Item
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_handle
import com.konolin.idontknow.addons.leavinghome.resources.leaving_minus
import com.konolin.idontknow.addons.leavinghome.resources.leaving_move
import com.konolin.idontknow.addons.leavinghome.resources.leaving_move_down
import com.konolin.idontknow.addons.leavinghome.resources.leaving_move_up
import com.konolin.idontknow.addons.leavinghome.resources.leaving_remove
import com.konolin.idontknow.addons.leavinghome.ui.PictureTile
import com.konolin.idontknow.addons.leavinghome.ui.itemLine
import com.konolin.idontknow.addons.leavinghome.ui.itemName
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.uuid.Uuid

private val RowGap = 6.dp

/** The order of the rows on the screen, which follows the finger before it is stored. */
private class RowOrder(
    private val stored: List<Item>,
    private val gap: Float,
    private val store: (List<Uuid>) -> Unit,
) {
    var items by mutableStateOf(stored)
        private set

    /** The row that is dragged, and how far it is from its place. */
    var dragged by mutableStateOf<Uuid?>(null)
        private set
    var offset by mutableFloatStateOf(0f)
        private set

    val heights = mutableStateMapOf<Uuid, Int>()

    fun start(id: Uuid) {
        dragged = id
        offset = 0f
    }

    /** A row changes places with its neighbour once it is more than halfway over it. */
    fun dragBy(delta: Float) {
        offset += delta
        val index = items.indexOfFirst { it.id == dragged }
        if (index < 0) return
        val next = items.getOrNull(index + 1)?.let { heights[it.id] }
        val previous = items.getOrNull(index - 1)?.let { heights[it.id] }
        if (next != null && offset > next / 2f) {
            swap(index, index + 1)
            offset -= next + gap
        } else if (previous != null && offset < -previous / 2f) {
            swap(index, index - 1)
            offset += previous + gap
        }
    }

    fun stop() {
        dragged = null
        offset = 0f
        val ids = items.map { it.id }
        if (ids != stored.map { it.id }) store(ids)
    }

    /** One place up or down, for a screen reader. */
    fun move(
        id: Uuid,
        by: Int,
    ) {
        val index = items.indexOfFirst { it.id == id }
        if (index < 0 || index + by !in items.indices) return
        swap(index, index + by)
        store(items.map { it.id })
    }

    private fun swap(
        from: Int,
        to: Int,
    ) {
        items = items.toMutableList().apply { add(to, removeAt(from)) }
    }
}

/**
 * The things to check, in the order the user walks. A row is dragged by its handle and the new order is stored when it
 * is let go (AC-11). [failures] counts the changes that weren't stored: the stored order is shown again then.
 */
@Composable
internal fun CheckRows(
    items: List<Item>,
    failures: Int,
    onReorder: (List<Uuid>) -> Unit,
    onRemove: (Uuid) -> Unit,
) {
    val gap = with(LocalDensity.current) { RowGap.toPx() }
    val order = remember(items, failures) { RowOrder(items, gap, onReorder) }

    Column(verticalArrangement = Arrangement.spacedBy(RowGap)) {
        order.items.forEachIndexed { index, item ->
            // Keeps the finger and a screen reader on the row that moved.
            key(item.id) {
                val isDragged = order.dragged == item.id
                ItemRow(
                    item = item,
                    onRemove = { onRemove(item.id) },
                    handle =
                        Handle(
                            onStart = { order.start(item.id) },
                            onDrag = order::dragBy,
                            onStop = order::stop,
                            onUp = { order.move(item.id, -1) }.takeIf { index > 0 },
                            onDown = { order.move(item.id, 1) }.takeIf { index < order.items.lastIndex },
                        ),
                    modifier =
                        Modifier
                            .zIndex(if (isDragged) 1f else 0f)
                            .graphicsLayer { translationY = if (isDragged) order.offset else 0f }
                            .onSizeChanged { order.heights[item.id] = it.height },
                )
            }
        }
    }
}

/** What the handle of a row does. [onUp] and [onDown] are null where there is no further to go. */
private class Handle(
    val onStart: () -> Unit,
    val onDrag: (Float) -> Unit,
    val onStop: () -> Unit,
    val onUp: (() -> Unit)?,
    val onDown: (() -> Unit)?,
)

@Composable
private fun ItemRow(
    item: Item,
    handle: Handle,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val name = itemName(item)
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.heightIn(min = 62.dp).padding(vertical = MaterialTheme.spacing.small),
        ) {
            DragHandle(name, handle)
            PictureTile(item.picture, item.temperature, 44.dp)
            Column(Modifier.weight(1f).padding(start = MaterialTheme.spacing.medium)) {
                Text(name, fontWeight = FontWeight.Bold)
                Text(
                    itemLine(item),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    painterResource(Res.drawable.leaving_minus),
                    contentDescription = stringResource(Res.string.leaving_remove, name),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun DragHandle(
    name: String,
    handle: Handle,
) {
    val label = stringResource(Res.string.leaving_move, name)
    val up = stringResource(Res.string.leaving_move_up)
    val down = stringResource(Res.string.leaving_move_down)
    val actions =
        listOfNotNull(
            handle.onUp?.let { CustomAccessibilityAction(up) { it().let { true } } },
            handle.onDown?.let { CustomAccessibilityAction(down) { it().let { true } } },
        )
    // The gesture outlives a recomposition, so it has to call what is current.
    val current by rememberUpdatedState(handle)
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .size(width = 48.dp, height = 48.dp)
                .draggable(
                    rememberDraggableState { current.onDrag(it) },
                    Orientation.Vertical,
                    startDragImmediately = true,
                    onDragStarted = { current.onStart() },
                    onDragStopped = { current.onStop() },
                ).semantics(mergeDescendants = true) {
                    contentDescription = label
                    customActions = actions
                },
    ) {
        Icon(
            painterResource(Res.drawable.leaving_handle),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
