package com.konolin.idontknow.addons.boweltracker.ui.form

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.domain.changedBy
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_date_change
import com.konolin.idontknow.addons.boweltracker.resources.bowel_kind_label
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_left
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_less
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tag_label
import com.konolin.idontknow.addons.boweltracker.resources.bowel_time_change
import com.konolin.idontknow.addons.boweltracker.resources.bowel_time_in_future
import com.konolin.idontknow.addons.boweltracker.resources.bowel_time_label
import com.konolin.idontknow.addons.boweltracker.resources.bowel_time_value
import com.konolin.idontknow.addons.boweltracker.ui.asHoursAndMinutes
import com.konolin.idontknow.addons.boweltracker.ui.asNumber
import com.konolin.idontknow.addons.boweltracker.ui.label
import com.konolin.idontknow.addons.boweltracker.ui.text
import com.konolin.idontknow.core.ui.spacing
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource

private enum class Picker { DATE, TIME }

/** What the user can do on the form. */
internal class FormActions(
    val rate: (Rating) -> Unit,
    val toggleKind: (EntryKind) -> Unit,
    val togglePlace: (Place) -> Unit,
    val pickDate: (LocalDate) -> Unit,
    val pickTime: (LocalTime) -> Unit,
    val save: () -> Unit,
)

/** Everything between the drawing and the save button. */
@Composable
internal fun FormFields(
    state: EntryFormUiState.Editing,
    description: TextFieldState,
    actions: FormActions,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        modifier = Modifier.padding(horizontal = MaterialTheme.spacing.screen, vertical = MaterialTheme.spacing.small),
    ) {
        RatingRow(state.values.rating, onRate = actions.rate)
        Choices(stringResource(Res.string.bowel_kind_label)) {
            EntryKind.entries.forEach { kind ->
                Choice(stringResource(kind.label), selected = kind in state.values.kinds) { actions.toggleKind(kind) }
            }
        }
        Choices(stringResource(Res.string.bowel_tag_label)) {
            val places: List<Place> = PlaceTag.entries.map { Place.BuiltIn(it) } + state.ownPlaces
            places.forEach { place ->
                Choice(place.text(), selected = place == state.values.place) { actions.togglePlace(place) }
            }
        }
        Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer) {
            Column {
                TimeRows(state, actions)
                HorizontalDivider()
                DescriptionField(description, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun RatingRow(
    rating: Rating?,
    onRate: (Rating) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                rating?.let { stringResource(Res.string.bowel_rating_left, it.asNumber()) }
                    ?: stringResource(Res.string.bowel_rating_none),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            )
            Text(
                stringResource(Res.string.bowel_rating_hint),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
            Step("−", stringResource(Res.string.bowel_rating_less)) { onRate(rating.changedBy(-1)) }
            Step("+", stringResource(Res.string.bowel_rating_more)) { onRate(rating.changedBy(1)) }
        }
    }
}

/** A square button with a sign on it, which [label] says in words to a screen reader. */
@Composable
private fun Step(
    sign: String,
    label: String,
    onClick: () -> Unit,
) {
    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer) {
        Box(
            contentAlignment = Alignment.Center,
            modifier =
                Modifier
                    .clickable(role = Role.Button, onClick = onClick)
                    .size(48.dp)
                    .semantics { contentDescription = label },
        ) {
            Text(
                sign,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.clearAndSetSemantics {},
            )
        }
    }
}

@Composable
private fun Choices(
    title: String,
    choices: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny)) {
        Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) { choices() }
    }
}

@Composable
private fun Choice(
    text: String,
    selected: Boolean,
    onToggle: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (selected) colors.primary else colors.surfaceContainer,
        contentColor = if (selected) colors.onPrimary else colors.onSurface,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier =
                Modifier
                    .toggleable(value = selected, role = Role.Checkbox) { onToggle() }
                    .heightIn(min = 48.dp)
                    .padding(horizontal = MaterialTheme.spacing.medium),
        ) {
            Text(text, style = MaterialTheme.typography.labelMedium)
        }
    }
}

/** When it was, with the two pickers that change it. */
@Composable
private fun TimeRows(
    state: EntryFormUiState.Editing,
    actions: FormActions,
) {
    var picker by rememberSaveable { mutableStateOf<Picker?>(null) }
    Column(Modifier.padding(horizontal = MaterialTheme.spacing.medium, vertical = MaterialTheme.spacing.small)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(Res.string.bowel_time_label))
            val time = state.values.time.asHoursAndMinutes()
            Text(
                stringResource(Res.string.bowel_time_value, state.dateLabel.text(), time),
                fontWeight = FontWeight.SemiBold,
            )
        }
        FlowRow {
            TextButton(onClick = { picker = Picker.DATE }) { Text(stringResource(Res.string.bowel_date_change)) }
            TextButton(onClick = { picker = Picker.TIME }) { Text(stringResource(Res.string.bowel_time_change)) }
        }
        if (state.timeInFuture) {
            Text(stringResource(Res.string.bowel_time_in_future), color = MaterialTheme.colorScheme.error)
        }
    }
    when (picker) {
        Picker.DATE -> {
            DateDialog(state.values.date, onPick = {
                actions.pickDate(it)
                picker = null
            }, onDismiss = { picker = null })
        }

        Picker.TIME -> {
            TimeDialog(state.values.time, onPick = {
                actions.pickTime(it)
                picker = null
            }, onDismiss = { picker = null })
        }

        null -> {}
    }
}
