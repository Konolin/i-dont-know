package com.konolin.idontknow.addons.boweltracker.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.domain.isSameAs
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_cancel
import com.konolin.idontknow.addons.boweltracker.resources.bowel_delete_confirm
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_name
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_private
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_company
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_delete_text
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_delete_text_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_delete_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_edit
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_entries
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_full
import com.konolin.idontknow.addons.boweltracker.resources.bowel_place_new
import com.konolin.idontknow.addons.boweltracker.resources.bowel_places
import com.konolin.idontknow.addons.boweltracker.resources.bowel_settings
import com.konolin.idontknow.addons.boweltracker.resources.bowel_settings_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_settings_guess
import com.konolin.idontknow.addons.boweltracker.resources.bowel_settings_guess_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_staff_accountant
import com.konolin.idontknow.addons.boweltracker.ui.drawing.WallScreen
import com.konolin.idontknow.addons.boweltracker.ui.place.PlaceDialog
import com.konolin.idontknow.addons.boweltracker.ui.text
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

// Measured in docs/design/bathroom/screens/settings.html.
private val PageMaxWidth = 440.dp
private val CardShape = RoundedCornerShape(20.dp)
private val AccountantWidth = 120.dp
private val AccountantHeight = 96.dp
private val RowHeight = 52.dp
private val TailWidth = 13.dp
private val TailHalf = 8.dp
private const val SEPARATOR = 0.2f

@Composable
internal fun BowelSettingsScreen(
    onBack: () -> Unit,
    viewModel: BowelSettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pay =
        PayActions(
            currency = viewModel::setCurrency,
            pickCurrency = { viewModel.ask(SettingsDialog.PickCurrency) },
            period = viewModel::setPeriod,
            amount = viewModel::setAmount,
            hours = viewModel::changeHours,
        )
    BowelSettingsContent(state, onBack, onGuess = viewModel::setGuess, onAsk = viewModel::ask, pay = pay)
    val loaded = state as? BowelSettingsUiState.Loaded ?: return
    when (val dialog = loaded.dialog) {
        SettingsDialog.NewPlace -> {
            PlaceDialog(editing = null, onStored = { viewModel.ask(null) }, onDismiss = { viewModel.ask(null) })
        }

        is SettingsDialog.EditPlace -> {
            val entries = loaded.places.find { it.place.isSameAs(dialog.place) }?.entries ?: 0
            PlaceDialog(
                editing = dialog.place,
                onStored = { viewModel.ask(null) },
                onDismiss = { viewModel.ask(null) },
                onDelete = { viewModel.ask(SettingsDialog.DeletePlace(dialog.place, entries)) },
            )
        }

        is SettingsDialog.DeletePlace -> {
            DeleteDialog(dialog, onDelete = viewModel::delete, onDismiss = { viewModel.ask(null) })
        }

        SettingsDialog.PickCurrency -> {
            CurrencyDialog(
                picked = loaded.pay.currency,
                onPick = {
                    viewModel.setCurrency(it)
                    viewModel.ask(null)
                },
                onDismiss = { viewModel.ask(null) },
            )
        }

        null -> {}
    }
}

@Composable
internal fun BowelSettingsContent(
    state: BowelSettingsUiState,
    onBack: () -> Unit,
    onGuess: (Boolean) -> Unit,
    onAsk: (SettingsDialog) -> Unit,
    pay: PayActions,
) {
    WallScreen(stringResource(Res.string.bowel_settings), onBack, stringResource(Res.string.bowel_name)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            modifier =
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(MaterialTheme.spacing.screen)
                    .widthIn(max = PageMaxWidth),
        ) {
            when (state) {
                BowelSettingsUiState.Loading -> {}

                BowelSettingsUiState.Failed -> {
                    Card { Text(stringResource(Res.string.bowel_load_failed)) }
                }

                is BowelSettingsUiState.Loaded -> {
                    // Without a gap, so that the duck stands on the edge of the card.
                    Column {
                        Accountant()
                        PayCard(state.pay, state.saveFailed == Setting.PAY, state.payFailures, pay)
                    }
                    Guess(state, onGuess)
                    Places(state, onAsk)
                    Text(
                        stringResource(Res.string.bowel_pay_private),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

/** The duck that counts the pay, standing on the edge of the first card. */
@Composable
private fun Accountant() {
    val paper = MaterialTheme.colorScheme.surfaceContainer
    Row(horizontalArrangement = Arrangement.spacedBy(TailWidth)) {
        Image(
            painterResource(Res.drawable.bowel_staff_accountant),
            contentDescription = null,
            modifier = Modifier.size(AccountantWidth, AccountantHeight),
        )
        Text(
            stringResource(Res.string.bowel_pay_line),
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            modifier =
                Modifier
                    .background(paper, MaterialTheme.shapes.medium)
                    .drawBehind {
                        // The point of the bubble, towards the duck.
                        val tail =
                            Path().apply {
                                moveTo(0f, size.height / 2 - TailHalf.toPx())
                                lineTo(-TailWidth.toPx(), size.height / 2 + TailHalf.toPx())
                                lineTo(0f, size.height / 2 + TailHalf.toPx())
                                close()
                            }
                        drawPath(tail, paper)
                    }.padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.medium),
        )
    }
}

@Composable
internal fun Card(
    modifier: Modifier = Modifier,
    /** The space beside the content. */
    inside: Dp = MaterialTheme.spacing.large,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(shape = CardShape, color = MaterialTheme.colorScheme.background, modifier = modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            modifier = Modifier.padding(horizontal = inside, vertical = MaterialTheme.spacing.large),
            content = content,
        )
    }
}

@Composable
internal fun Title(
    text: String,
    modifier: Modifier = Modifier,
) = Text(
    text,
    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    modifier = modifier,
)

/** A change of a setting wasn't stored (AC-96). */
@Composable
internal fun SaveFailed() =
    Text(stringResource(Res.string.bowel_settings_failed), color = MaterialTheme.colorScheme.error)

@Composable
private fun Guess(
    state: BowelSettingsUiState.Loaded,
    onGuess: (Boolean) -> Unit,
) {
    Card {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            modifier = Modifier.toggleable(value = state.guessMinutes, role = Role.Switch, onValueChange = onGuess),
        ) {
            Column(Modifier.weight(1f)) {
                Title(stringResource(Res.string.bowel_settings_guess))
                Text(
                    stringResource(Res.string.bowel_settings_guess_hint),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Switch(checked = state.guessMinutes, onCheckedChange = null)
        }
        if (state.saveFailed == Setting.GUESS) SaveFailed()
    }
}

@Composable
private fun Places(
    state: BowelSettingsUiState.Loaded,
    onAsk: (SettingsDialog) -> Unit,
) {
    Card {
        Title(stringResource(Res.string.bowel_places), Modifier.semantics { heading() })
        Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer) {
            Column {
                state.places.forEach { row ->
                    PlaceLine(row) { onAsk(SettingsDialog.EditPlace(it)) }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = SEPARATOR))
                }
                NewPlaceLine(state.placesFull) { onAsk(SettingsDialog.NewPlace) }
            }
        }
    }
}

@Composable
private fun PlaceLine(
    row: PlaceRow,
    onEdit: (Place.Own) -> Unit,
) {
    val name = row.place.text()
    val count = pluralStringResource(Res.plurals.bowel_place_entries, row.entries, row.entries)
    val isWork = row.place == Place.BuiltIn(PlaceTag.WORK)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = RowHeight)
                .padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.tiny),
    ) {
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
            Text(name)
            Text(
                if (isWork) stringResource(Res.string.bowel_place_company, count) else count,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        val own = row.place as? Place.Own
        if (own != null) {
            val edit = stringResource(Res.string.bowel_place_edit)
            // A screen reader says which place it edits.
            TextButton(onClick = { onEdit(own) }, Modifier.semantics { contentDescription = "$edit $name" }) {
                Text(edit, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun NewPlaceLine(
    full: Boolean,
    onNew: () -> Unit,
) {
    val padding = Modifier.padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.large)
    if (full) {
        Text(
            stringResource(Res.string.bowel_place_full),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = padding,
        )
    } else {
        Text(
            stringResource(Res.string.bowel_place_new),
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClick = onNew)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .then(padding),
        )
    }
}

@Composable
private fun DeleteDialog(
    dialog: SettingsDialog.DeletePlace,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val count = dialog.entries
    AlertDialog(
        onDismissRequest = { if (!dialog.deleting) onDismiss() },
        title = { Text(stringResource(Res.string.bowel_place_delete_title, dialog.place.name.value)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
                Text(
                    if (count == 0) {
                        stringResource(Res.string.bowel_place_delete_text_none)
                    } else {
                        pluralStringResource(Res.plurals.bowel_place_delete_text, count, count)
                    },
                )
                if (dialog.failed) {
                    Text(stringResource(Res.string.bowel_place_failed), color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onDelete, enabled = !dialog.deleting) {
                Text(stringResource(Res.string.bowel_delete_confirm), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onDismiss, enabled = !dialog.deleting) { Text(stringResource(Res.string.bowel_cancel)) }
        },
    )
}
