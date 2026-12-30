package com.konolin.idontknow.addons.leavinghome.ui.check

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.konolin.idontknow.addons.leavinghome.domain.CheckNote
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cancel
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note_edit
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save_failed
import com.konolin.idontknow.addons.leavinghome.ui.DiscardDialog
import org.jetbrains.compose.resources.stringResource

/** Typing stops at the longest note there may be (AC-46). */
private val KeepToNoteLength =
    InputTransformation {
        val typed = asCharSequence().toString()
        if (typed.isNotBlank() && CheckNote.of(typed) == null) revertAllChanges()
    }

/** Writes the note of a thing for this check. Saving an empty one removes it (AC-46). */
@Composable
internal fun NoteDialog(
    initial: String?,
    failed: Boolean,
    onSave: (CheckNote?) -> Unit,
    onCancel: () -> Unit,
) {
    val field = rememberTextFieldState(initial.orEmpty())
    var askDiscard by rememberSaveable { mutableStateOf(false) }
    // What was typed isn't thrown away without asking, as in the addon's other dialogs.
    val leave = { if (field.text.toString() == initial.orEmpty()) onCancel() else askDiscard = true }
    val title = if (initial == null) Res.string.leaving_note else Res.string.leaving_note_edit
    AlertDialog(
        onDismissRequest = leave,
        title = { Text(stringResource(title)) },
        text = {
            OutlinedTextField(
                state = field,
                label = { Text(stringResource(Res.string.leaving_note_sub)) },
                inputTransformation = KeepToNoteLength,
                isError = failed,
                supportingText =
                    if (failed) {
                        { Text(stringResource(Res.string.leaving_save_failed)) }
                    } else {
                        null
                    },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(CheckNote.of(field.text.toString())) }) {
                Text(stringResource(Res.string.leaving_save))
            }
        },
        dismissButton = { TextButton(leave) { Text(stringResource(Res.string.leaving_cancel)) } },
    )
    if (askDiscard) DiscardDialog(onDiscard = onCancel, onKeep = { askDiscard = false })
}
