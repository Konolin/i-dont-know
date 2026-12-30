package com.konolin.idontknow.addons.leavinghome.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_discard
import com.konolin.idontknow.addons.leavinghome.resources.leaving_discard_title
import com.konolin.idontknow.addons.leavinghome.resources.leaving_keep_editing
import org.jetbrains.compose.resources.stringResource

/** Asks before something typed or chosen is thrown away (AC-33). */
@Composable
internal fun DiscardDialog(
    onDiscard: () -> Unit,
    onKeep: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onKeep,
        title = { Text(stringResource(Res.string.leaving_discard_title)) },
        confirmButton = { TextButton(onDiscard) { Text(stringResource(Res.string.leaving_discard)) } },
        dismissButton = { TextButton(onKeep) { Text(stringResource(Res.string.leaving_keep_editing)) } },
    )
}
