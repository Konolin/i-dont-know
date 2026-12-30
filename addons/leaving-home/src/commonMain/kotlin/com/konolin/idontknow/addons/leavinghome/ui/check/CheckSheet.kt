// Sizes of the sheet are those of the mockup (docs/design/hall/screens/item-sheet.html).
package com.konolin.idontknow.addons.leavinghome.ui.check

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.domain.Checked
import com.konolin.idontknow.addons.leavinghome.domain.ItemState
import com.konolin.idontknow.addons.leavinghome.domain.isTurnedAround
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_chevron
import com.konolin.idontknow.addons.leavinghome.resources.leaving_close
import com.konolin.idontknow.addons.leavinghome.resources.leaving_close_sheet
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note_edit
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note_page
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_now_it
import com.konolin.idontknow.addons.leavinghome.resources.leaving_now_set_it
import com.konolin.idontknow.addons.leavinghome.resources.leaving_now_they
import com.konolin.idontknow.addons.leavinghome.resources.leaving_sheet_line
import com.konolin.idontknow.addons.leavinghome.resources.leaving_should
import com.konolin.idontknow.addons.leavinghome.resources.leaving_should_set
import com.konolin.idontknow.addons.leavinghome.resources.leaving_skip
import com.konolin.idontknow.addons.leavinghome.resources.leaving_skip_arrows
import com.konolin.idontknow.addons.leavinghome.resources.leaving_skip_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_unskip
import com.konolin.idontknow.addons.leavinghome.resources.leaving_untick
import com.konolin.idontknow.addons.leavinghome.ui.PictureTile
import com.konolin.idontknow.addons.leavinghome.ui.itemName
import com.konolin.idontknow.addons.leavinghome.ui.roomName
import com.konolin.idontknow.addons.leavinghome.ui.stateText
import com.konolin.idontknow.core.ui.AppButton
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Everything there is to do with one thing to check, besides ticking it (AC-44). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CheckSheet(
    thing: Checked,
    actions: SheetActions,
) {
    ModalBottomSheet(
        onDismissRequest = actions.onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = null,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(MaterialTheme.spacing.screen),
        ) {
            SheetTitle(thing, actions.onClose)
            Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.medium) {
                Column {
                    Action(
                        Res.drawable.leaving_note_page,
                        stringResource(
                            if (thing.note == null) Res.string.leaving_note else Res.string.leaving_note_edit,
                        ),
                        stringResource(Res.string.leaving_note_sub),
                        actions.onNote,
                    )
                    HorizontalDivider(
                        Modifier.padding(horizontal = MaterialTheme.spacing.large),
                        color = MaterialTheme.colorScheme.background,
                    )
                    Action(
                        Res.drawable.leaving_skip_arrows,
                        stringResource(if (thing.isSkipped) Res.string.leaving_unskip else Res.string.leaving_skip),
                        if (thing.isSkipped) null else stringResource(Res.string.leaving_skip_sub),
                    ) { actions.onSkip(!thing.isSkipped) }
                }
            }
            AppButton(tickText(thing), actions.onToggle, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun SheetTitle(
    thing: Checked,
    onClose: () -> Unit,
) {
    val item = thing.item
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
    ) {
        PictureTile(item.picture, item.temperature, 72.dp, isReady = thing.isTicked != item.isTurnedAround)
        Column(Modifier.weight(1f)) {
            Text(
                itemName(item),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            Text(shouldLine(thing), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onClose) {
            Icon(
                painterResource(Res.drawable.leaving_close),
                contentDescription = stringResource(Res.string.leaving_close_sheet),
            )
        }
    }
}

/** The room and the state a thing should be in, such as "Kitchen, should be off". */
@Composable
private fun shouldLine(thing: Checked): String {
    val state = stateText(thing.item)
    val room = roomName(thing.item)
    return when {
        room != null -> stringResource(Res.string.leaving_sheet_line, room, state)
        thing.item.state == ItemState.TEMPERATURE -> stringResource(Res.string.leaving_should_set, state)
        else -> stringResource(Res.string.leaving_should, state)
    }
}

/** What the button at the bottom of the sheet says. */
@Composable
private fun tickText(thing: Checked): String {
    val state = stateText(thing.item)
    return when {
        thing.isTicked -> stringResource(Res.string.leaving_untick)
        thing.item.state == ItemState.TEMPERATURE -> stringResource(Res.string.leaving_now_set_it, state)
        thing.item.thing?.isSeveral == true -> stringResource(Res.string.leaving_now_they, state)
        else -> stringResource(Res.string.leaving_now_it, state)
    }
}

@Composable
private fun Action(
    icon: DrawableResource,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .heightIn(min = 64.dp)
                .padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.small),
    ) {
        Icon(painterResource(icon), null, tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Icon(painterResource(Res.drawable.leaving_chevron), null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
