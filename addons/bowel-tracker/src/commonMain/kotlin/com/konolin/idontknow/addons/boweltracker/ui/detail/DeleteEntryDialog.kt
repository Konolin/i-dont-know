package com.konolin.idontknow.addons.boweltracker.ui.detail

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_cancel
import com.konolin.idontknow.addons.boweltracker.resources.bowel_delete_confirm
import com.konolin.idontknow.addons.boweltracker.resources.bowel_delete_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_delete_title
import org.jetbrains.compose.resources.stringResource

/** Asks before the entry is deleted (AC-39), and says when it is still there (AC-41). */
@Composable
internal fun DeleteEntryDialog(
    question: DeleteQuestion,
    onDelete: () -> Unit,
    onKeep: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onKeep,
        title = { Text(stringResource(Res.string.bowel_delete_title)) },
        text =
            if (question.failed) {
                { Text(stringResource(Res.string.bowel_delete_failed), color = MaterialTheme.colorScheme.error) }
            } else {
                null
            },
        confirmButton = {
            TextButton(onDelete, enabled = !question.deleting) {
                Text(stringResource(Res.string.bowel_delete_confirm), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onKeep, enabled = !question.deleting) { Text(stringResource(Res.string.bowel_cancel)) }
        },
    )
}
