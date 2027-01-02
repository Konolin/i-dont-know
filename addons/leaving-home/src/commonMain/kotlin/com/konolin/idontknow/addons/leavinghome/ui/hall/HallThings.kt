// Sizes are those of the mockup (docs/design/hall/screens/hall.html).
@file:Suppress("MagicNumber")

package com.konolin.idontknow.addons.leavinghome.ui.hall

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.domain.Stamp
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_add_items
import com.konolin.idontknow.addons.leavinghome.resources.leaving_continue
import com.konolin.idontknow.addons.leavinghome.resources.leaving_history
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_new
import com.konolin.idontknow.addons.leavinghome.resources.leaving_rack_key
import com.konolin.idontknow.addons.leavinghome.resources.leaving_start
import com.konolin.idontknow.addons.leavinghome.resources.leaving_start_count
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take
import com.konolin.idontknow.addons.leavinghome.ui.drawing.FrontDoor
import com.konolin.idontknow.addons.leavinghome.ui.drawing.HallTable
import com.konolin.idontknow.addons.leavinghome.ui.drawing.RackKey
import com.konolin.idontknow.addons.leavinghome.ui.drawing.RackKeyStyle
import com.konolin.idontknow.addons.leavinghome.ui.drawing.SignStrings
import com.konolin.idontknow.addons.leavinghome.ui.drawing.StampFrame
import com.konolin.idontknow.addons.leavinghome.ui.drawing.StampImage
import com.konolin.idontknow.addons.leavinghome.ui.drawing.ThingImage
import com.konolin.idontknow.addons.leavinghome.ui.listName
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.stringResource
import kotlin.uuid.Uuid

/** One key for each list, and one for a new list while there is room for it (AC-2). */
@Composable
internal fun Keys(
    state: HallUiState.Loaded,
    onOpen: (Uuid) -> Unit,
    onNew: () -> Unit,
) {
    state.lists.forEachIndexed { index, list ->
        val style = if (index % 2 == 0) RackKeyStyle.BRASS else RackKeyStyle.RED
        val name = listName(list.name, list.starter)
        val label = stringResource(Res.string.leaving_rack_key, name, list.checks.size)
        Key(style, name, Modifier.semantics { contentDescription = label }) { onOpen(list.id) }
    }
    if (state.canAdd) Key(RackKeyStyle.NEW, stringResource(Res.string.leaving_list_new), onClick = onNew)
}

@Composable
private fun Key(
    style: RackKeyStyle,
    name: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    // A key is 64 wide, and wider with large text.
    val color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0f)
    Surface(onClick = onClick, color = color, modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny),
            modifier = Modifier.width(64.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)),
        ) {
            RackKey(style)
            Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.small) {
                Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                    Text(
                        name,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        // Only above and below: a name as long as "Everyday" needs the whole width of its key.
                        modifier = Modifier.padding(vertical = MaterialTheme.spacing.tiny),
                    )
                }
            }
        }
    }
}

/** The front door with its sign. */
@Composable
internal fun Doorway(
    door: Door,
    onSign: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        FrontDoor()
        SignStrings(Modifier.offset(22.dp, 156.dp))
        SignCard(door, onSign, Modifier.offset(24.dp, 200.dp).width(146.dp))
    }
}

/** What the sign says about the next list (AC-4, AC-5). */
@Composable
internal fun SignCard(
    door: Door,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny, Alignment.CenterVertically),
            modifier = Modifier.heightIn(min = 96.dp).padding(MaterialTheme.spacing.small),
        ) {
            val sign = door.sign
            val title =
                when (sign) {
                    is Sign.Start -> Res.string.leaving_start
                    is Sign.Continue -> Res.string.leaving_continue
                    Sign.AddItems -> Res.string.leaving_add_items
                }
            Text(
                stringResource(title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
            val count =
                when (sign) {
                    is Sign.Start -> stringResource(Res.string.leaving_start_count, sign.checks, sign.takes)
                    is Sign.Continue -> stringResource(Res.string.leaving_left, sign.left, sign.total)
                    Sign.AddItems -> null
                }
            val name = if (door.isNamed) listName(door.list.name, door.list.starter) else null
            listOfNotNull(name, count).forEach {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** The table by the door with a few things on it. It opens what to take. */
@Composable
internal fun TableWithThings(
    onTake: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.size(166.dp, 190.dp)) {
        HallTable(Modifier.align(Alignment.BottomStart))
        ThingImage("plants", isReady = true, contentDescription = null, modifier = Modifier.offset(10.dp).size(66.dp))
        ThingImage("headphones", true, null, Modifier.offset(72.dp, 20.dp).size(46.dp))
        ThingImage("wallet", true, null, Modifier.offset(116.dp, 23.dp).size(42.dp))
        TakeCard(onTake, Modifier.offset(16.dp, 82.dp).width(134.dp))
    }
}

/** A touch target of 48 also where the drawn hall is shown smaller, down to 320 wide. */
private val TakeHeight = 60.dp

@Composable
internal fun TakeCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier,
    ) {
        Box(
            Modifier.heightIn(min = TakeHeight).padding(MaterialTheme.spacing.small),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                stringResource(Res.string.leaving_take),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** The stamps of the latest finished checks, framed. It opens the earlier checks (AC-6). */
@Composable
internal fun Frame(
    stamps: List<Stamp?>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0f),
        modifier = modifier,
    ) {
        Box {
            StampFrame()
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.offset(15.dp, 18.dp),
            ) {
                stamps.forEach { StampImage(it, label = null, modifier = Modifier.width(36.dp)) }
            }
            Text(
                stringResource(Res.string.leaving_history),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.BottomCenter).width(136.dp).padding(bottom = 22.dp),
            )
        }
    }
}

/** The frame as a card, where the hall isn't drawn. */
@Composable
internal fun FrameCard(
    stamps: List<Stamp?>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            modifier = Modifier.heightIn(min = 48.dp).padding(MaterialTheme.spacing.medium),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
                stamps.forEach { StampImage(it, label = null, modifier = Modifier.width(48.dp)) }
            }
            Text(
                stringResource(Res.string.leaving_history),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
        }
    }
}
