package com.konolin.idontknow.addons.leavinghome.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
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
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.ListName
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cancel
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_name_taken
import com.konolin.idontknow.addons.leavinghome.resources.leaving_name_label
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save_failed
import org.jetbrains.compose.resources.stringResource

/** Typing stops at the longest name there may be, so that Save isn't disabled for no visible reason (AC-16). */
private val KeepToNameLength =
    InputTransformation {
        val typed = asCharSequence().toString()
        if (typed.isNotBlank() && ListName.of(typed) == null) revertAllChanges()
    }

/**
 * Asks for a list's name (AC-15). It stays open with what was typed until the name is stored; [error] says why it
 * isn't.
 */
@Composable
internal fun NameDialog(
    title: String,
    initial: String,
    error: LeavingHomeError?,
    onSave: (ListName) -> Unit,
    onCancel: () -> Unit,
) {
    val field = rememberTextFieldState(initial)
    val name = ListName.of(field.text.toString())
    var askDiscard by rememberSaveable { mutableStateOf(false) }
    // What was typed isn't thrown away without asking (AC-33).
    val leave = { if (field.text.toString() == initial) onCancel() else askDiscard = true }
    AlertDialog(
        onDismissRequest = leave,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                state = field,
                label = { Text(stringResource(Res.string.leaving_name_label)) },
                lineLimits = TextFieldLineLimits.SingleLine,
                inputTransformation = KeepToNameLength,
                isError = error != null,
                supportingText =
                    error?.let {
                        {
                            val text =
                                if (it == LeavingHomeError.NameTaken) {
                                    Res.string.leaving_list_name_taken
                                } else {
                                    Res.string.leaving_save_failed
                                }
                            Text(stringResource(text))
                        }
                    },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { name?.let(onSave) }, enabled = name != null) {
                Text(stringResource(Res.string.leaving_save))
            }
        },
        dismissButton = { TextButton(leave) { Text(stringResource(Res.string.leaving_cancel)) } },
    )
    if (askDiscard) DiscardDialog(onDiscard = onCancel, onKeep = { askDiscard = false })
}
