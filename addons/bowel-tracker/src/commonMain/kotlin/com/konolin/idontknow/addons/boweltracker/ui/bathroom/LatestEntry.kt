package com.konolin.idontknow.addons.boweltracker.ui.bathroom

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_all_entries
import com.konolin.idontknow.addons.boweltracker.resources.bowel_list_empty
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_value
import com.konolin.idontknow.addons.boweltracker.ui.EntrySummary
import com.konolin.idontknow.addons.boweltracker.ui.asNumber
import com.konolin.idontknow.addons.boweltracker.ui.drawing.RollTile
import com.konolin.idontknow.addons.boweltracker.ui.hasLargeText
import com.konolin.idontknow.addons.boweltracker.ui.label
import com.konolin.idontknow.addons.boweltracker.ui.text
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.stringResource

/** The card on the floor of the room: the latest entry, and the way to all of them (AC-57). */
@Composable
internal fun LatestEntry(
    state: BathroomUiState,
    onList: () -> Unit,
) {
    Surface(
        onClick = onList,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.padding(MaterialTheme.spacing.screen).widthIn(max = 420.dp).fillMaxWidth(),
    ) {
        val inside = Modifier.heightIn(min = 68.dp).padding(horizontal = 16.dp, vertical = 8.dp)
        // With large text the words stand above the roll and the button, which would squeeze them.
        if (hasLargeText()) {
            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small), modifier = inside) {
                Words(state)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium, Alignment.End),
                    modifier = Modifier.fillMaxWidth(),
                ) { RollAndAllEntries(state) }
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                modifier = inside,
            ) {
                Column(Modifier.weight(1f)) { Words(state) }
                RollAndAllEntries(state)
            }
        }
    }
}

/** The latest entry in words, or why there is none to show. */
@Composable
private fun Words(state: BathroomUiState) {
    val latest = (state as? BathroomUiState.Loaded)?.latest
    when {
        latest != null -> EntryWords(latest)
        state is BathroomUiState.Loaded -> Text(stringResource(Res.string.bowel_list_empty))
        state == BathroomUiState.Failed -> Text(stringResource(Res.string.bowel_load_failed))
    }
}

@Composable
private fun RollAndAllEntries(state: BathroomUiState) {
    val latest = (state as? BathroomUiState.Loaded)?.latest
    if (latest != null) {
        val rating = stringResource(Res.string.bowel_rating_value, latest.rating.asNumber())
        RollTile(latest.rating, Modifier.semantics { contentDescription = rating }, width = 56.dp)
    }
    Text(
        stringResource(Res.string.bowel_all_entries),
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.labelLarge,
    )
}

@Composable
private fun EntryWords(entry: EntrySummary) {
    Text(entry.date.text(), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
    Text(
        listOfNotNull(stringResource(entry.timeOfDay.label), entry.place?.text()).joinToString(),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
    )
}
