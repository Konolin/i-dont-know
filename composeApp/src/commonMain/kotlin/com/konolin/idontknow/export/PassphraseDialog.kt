package com.konolin.idontknow.export

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.window.DialogProperties
import com.konolin.idontknow.core.security.Passphrase
import com.konolin.idontknow.core.ui.spacing
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.export_continue
import com.konolin.idontknow.resources.export_passphrase
import com.konolin.idontknow.resources.export_passphrase_mismatch
import com.konolin.idontknow.resources.export_passphrase_repeat
import com.konolin.idontknow.resources.export_passphrase_title
import com.konolin.idontknow.resources.export_passphrase_too_short
import com.konolin.idontknow.resources.export_passphrase_warning
import com.konolin.idontknow.resources.export_working
import com.konolin.idontknow.resources.remove_cancel
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Asks for the passphrase that will lock the export (AC-38), and stays while the export is prepared (AC-47). */
@Composable
fun PassphraseDialog(
    state: PassphraseDialogState,
    isPreparing: Boolean,
    onConfirm: (Passphrase) -> Unit,
    onCancel: () -> Unit,
) {
    val confirmed = state.confirmed
    val scroll = rememberScrollState()
    // Large text can push the progress out of sight.
    LaunchedEffect(isPreparing) { if (isPreparing) scroll.animateScrollTo(0) }
    AlertDialog(
        onDismissRequest = { if (!isPreparing) onCancel() },
        // A tap beside the dialog would throw away a long passphrase, typed twice.
        properties = DialogProperties(dismissOnClickOutside = false),
        title = { Text(stringResource(Res.string.export_passphrase_title)) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                // The keyboard and large text can leave little room.
                modifier = Modifier.verticalScroll(scroll),
            ) {
                if (isPreparing) {
                    ExportProgress()
                } else {
                    Text(
                        stringResource(Res.string.export_passphrase_warning),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                PassphraseField(
                    state = state.passphrase,
                    label = Res.string.export_passphrase,
                    problem = Res.string.export_passphrase_too_short.takeIf { state.isTooShort },
                    imeAction = ImeAction.Next,
                    isEnabled = !isPreparing,
                )
                PassphraseField(
                    state = state.repeated,
                    label = Res.string.export_passphrase_repeat,
                    problem = Res.string.export_passphrase_mismatch.takeIf { state.isMismatch },
                    imeAction = ImeAction.Done,
                    isEnabled = !isPreparing,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { confirmed?.let(onConfirm) }, enabled = confirmed != null && !isPreparing) {
                Text(stringResource(Res.string.export_continue))
            }
        },
        dismissButton = {
            TextButton(onCancel, enabled = !isPreparing) { Text(stringResource(Res.string.remove_cancel)) }
        },
    )
}

@Composable
private fun PassphraseField(
    state: TextFieldState,
    label: StringResource,
    problem: StringResource?,
    imeAction: ImeAction,
    isEnabled: Boolean,
) {
    OutlinedSecureTextField(
        state = state,
        enabled = isEnabled,
        label = { Text(stringResource(label)) },
        isError = problem != null,
        supportingText = problem?.let { { Text(stringResource(it)) } },
        // A keyboard doesn't learn or suggest what is typed as a password.
        keyboardOptions =
            KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Password, imeAction = imeAction),
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Says that an export is running, to screen readers too (AC-47). */
@Composable
fun ExportProgress(modifier: Modifier = Modifier) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium), modifier = modifier) {
        Text(
            stringResource(Res.string.export_working),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        LinearProgressIndicator(Modifier.fillMaxWidth())
    }
}
