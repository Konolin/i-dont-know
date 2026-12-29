package com.konolin.idontknow.addons.boweltracker.ui.place

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.boweltracker.domain.BowelTrackerError
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceName
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_cancel
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_delete
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_exists
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_full
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_name
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_save
import com.konolin.idontknow.addons.boweltracker.ui.LengthLimit
import com.konolin.idontknow.addons.boweltracker.ui.label
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Asks for the name of a place (AC-94), or for another name of [editing], which can also be deleted from here (AC-107).
 */
@Composable
internal fun PlaceDialog(
    editing: Place.Own?,
    onStored: (Place.Own) -> Unit,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)? = null,
    viewModel: PlaceDialogViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val builtInNames = PlaceTag.entries.map { stringResource(it.label) }
    val field = rememberTextFieldState(editing?.name?.value.orEmpty())
    val typed = field.text.toString()
    LaunchedEffect(typed) { viewModel.forgetProblem() }
    state.stored?.let { stored ->
        LaunchedEffect(stored) {
            viewModel.clear()
            onStored(stored)
        }
    }
    val close = {
        viewModel.clear()
        onDismiss()
    }
    val name = PlaceName.of(typed)
    val title = stringResource(Res.string.bowel_place_name)
    AlertDialog(
        onDismissRequest = close,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                TextField(
                    state = field,
                    inputTransformation = LengthLimit(PlaceName.MAX_LENGTH, outerSpacesFree = true),
                    lineLimits = TextFieldLineLimits.SingleLine,
                    isError = state.problem != null,
                    supportingText = state.problem?.let { problem -> { Problem(problem) } },
                    // The dialog's title says what it is, also to a screen reader that is on the field.
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = title },
                )
                if (onDelete != null) {
                    TextButton(
                        onClick = {
                            viewModel.clear()
                            onDelete()
                        },
                    ) {
                        Text(stringResource(Res.string.bowel_place_delete), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { name?.let { viewModel.save(it, builtInNames, renamed = editing) } },
                enabled = name != null && !state.saving,
            ) { Text(stringResource(Res.string.bowel_place_save)) }
        },
        dismissButton = { TextButton(close) { Text(stringResource(Res.string.bowel_cancel)) } },
    )
}

@Composable
private fun Problem(problem: BowelTrackerError) {
    val text =
        when (problem) {
            BowelTrackerError.NameTaken -> Res.string.bowel_place_exists
            BowelTrackerError.TooManyPlaces -> Res.string.bowel_place_full
            BowelTrackerError.NotFound, BowelTrackerError.StorageFailed -> Res.string.bowel_place_failed
        }
    Text(stringResource(text))
}
