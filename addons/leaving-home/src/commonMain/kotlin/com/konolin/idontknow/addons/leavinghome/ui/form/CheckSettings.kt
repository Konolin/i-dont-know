package com.konolin.idontknow.addons.leavinghome.ui.form

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.domain.ItemRoom
import com.konolin.idontknow.addons.leavinghome.domain.Room
import com.konolin.idontknow.addons.leavinghome.domain.RoomName
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_always_photo
import com.konolin.idontknow.addons.leavinghome.resources.leaving_always_photo_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cancel
import com.konolin.idontknow.addons.leavinghome.resources.leaving_chevron
import com.konolin.idontknow.addons.leavinghome.resources.leaving_only_empty
import com.konolin.idontknow.addons.leavinghome.resources.leaving_only_empty_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_none
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_other
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save
import com.konolin.idontknow.addons.leavinghome.ui.DiscardDialog
import com.konolin.idontknow.addons.leavinghome.ui.nameResource
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** The room and the two switches of a check item (AC-30, AC-31). */
@Composable
internal fun CheckSettings(
    choices: FormChoices,
    typedRooms: List<String>,
    onChoose: (FormChoices) -> Unit,
) {
    var isPickingRoom by rememberSaveable { mutableStateOf(false) }
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.medium) {
        Column(Modifier.padding(horizontal = MaterialTheme.spacing.medium)) {
            Setting(
                stringResource(Res.string.leaving_room),
                roomName(choices.room),
                Modifier.clickable(role = Role.Button) { isPickingRoom = true },
            ) {
                Icon(
                    painterResource(Res.drawable.leaving_chevron),
                    null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Line()
            Toggle(
                stringResource(Res.string.leaving_always_photo),
                stringResource(Res.string.leaving_always_photo_sub),
                choices.alwaysPhoto,
            ) { onChoose(choices.copy(alwaysPhoto = it)) }
            Line()
            Toggle(
                stringResource(Res.string.leaving_only_empty),
                stringResource(Res.string.leaving_only_empty_sub),
                choices.onlyWhenEmpty,
            ) { onChoose(choices.copy(onlyWhenEmpty = it)) }
        }
    }
    if (isPickingRoom) {
        RoomDialog(choices.room, typedRooms, onClose = { isPickingRoom = false }) {
            isPickingRoom = false
            onChoose(choices.copy(room = it))
        }
    }
}

/** A faint line between two settings. */
@Composable
private fun Line() {
    HorizontalDivider(color = MaterialTheme.colorScheme.background)
}

@Composable
private fun roomName(room: ItemRoom?): String =
    when (room) {
        null -> stringResource(Res.string.leaving_room_none)
        is ItemRoom.Ready -> stringResource(room.room.nameResource)
        is ItemRoom.Typed -> room.name.value
    }

@Composable
private fun Setting(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    end: @Composable () -> Unit = {},
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        modifier = modifier.fillMaxWidth().heightIn(min = 64.dp).padding(vertical = MaterialTheme.spacing.small),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        end()
    }
}

/** The whole row switches, so that a screen reader reads the text with the switch. */
@Composable
private fun Toggle(
    title: String,
    subtitle: String,
    isOn: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Setting(title, subtitle, Modifier.toggleable(isOn, role = Role.Switch, onValueChange = onChange)) {
        val colors = MaterialTheme.colorScheme
        Switch(
            checked = isOn,
            onCheckedChange = null,
            colors =
                SwitchDefaults.colors(
                    uncheckedThumbColor = colors.surfaceContainer,
                    uncheckedTrackColor = colors.outline,
                    uncheckedBorderColor = colors.outline,
                ),
        )
    }
}

/**
 * No room, a ready-made one, one another thing has, or a typed one. A typed name that is one of those offered counts as
 * that one (AC-30).
 */
@Composable
private fun RoomDialog(
    picked: ItemRoom?,
    typedRooms: List<String>,
    onClose: () -> Unit,
    onPick: (ItemRoom?) -> Unit,
) {
    val field = rememberTextFieldState()
    var askDiscard by rememberSaveable { mutableStateOf(false) }
    val offered: List<Pair<String, ItemRoom?>> =
        listOf(stringResource(Res.string.leaving_room_none) to null) +
            Room.entries.map { stringResource(it.nameResource) to ItemRoom.Ready(it) } +
            // With the one picked here, which no thing has until the form is saved.
            (typedRooms + listOfNotNull((picked as? ItemRoom.Typed)?.name?.value))
                .distinct()
                .mapNotNull { name -> RoomName.of(name)?.let { name to ItemRoom.Typed(it) } }
    val typed = RoomName.of(field.text.toString())
    val leave = { if (field.text.isNotBlank()) askDiscard = true else onClose() }
    AlertDialog(
        onDismissRequest = leave,
        title = { Text(stringResource(Res.string.leaving_room)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Column(Modifier.selectableGroup()) {
                    offered.forEach { (name, room) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .selectable(room == picked, role = Role.RadioButton) { onPick(room) }
                                    .heightIn(min = 48.dp),
                        ) {
                            RadioButton(selected = room == picked, onClick = null)
                            Text(name)
                        }
                    }
                }
                FormTextField(
                    field,
                    stringResource(Res.string.leaving_room_other),
                    { RoomName.of(it) != null },
                    Modifier.padding(top = MaterialTheme.spacing.small),
                    // The dialog is white itself.
                    container = MaterialTheme.colorScheme.background,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val name = typed ?: return@TextButton
                    val same = offered.find { it.first.equals(name.value, ignoreCase = true) }
                    onPick(if (same != null) same.second else ItemRoom.Typed(name))
                },
                enabled = typed != null,
            ) { Text(stringResource(Res.string.leaving_save)) }
        },
        dismissButton = { TextButton(onClick = leave) { Text(stringResource(Res.string.leaving_cancel)) } },
    )
    if (askDiscard) DiscardDialog(onDiscard = onClose, onKeep = { askDiscard = false })
}
