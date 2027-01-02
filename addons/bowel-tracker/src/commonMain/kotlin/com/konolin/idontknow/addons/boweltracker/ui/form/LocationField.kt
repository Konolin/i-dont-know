package com.konolin.idontknow.addons.boweltracker.ui.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.EntryLocation
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_blocked
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_denied
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_finding
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_off
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_rationale
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_remove
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_saved
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_unavailable
import com.konolin.idontknow.addons.boweltracker.resources.bowel_location_use
import com.konolin.idontknow.addons.boweltracker.resources.bowel_open_settings
import com.konolin.idontknow.core.location.LocationButton
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/**
 * The position of the entry: on a new one the button that asks for it, and on any the way to take it off again
 * (AC-27, AC-48). The texts stay plain, without the duck's jokes.
 */
@Composable
internal fun LocationField(
    location: EntryLocation?,
    locating: Locating,
    isNew: Boolean,
    actions: LocationActions,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        modifier = modifier.padding(horizontal = MaterialTheme.spacing.medium, vertical = MaterialTheme.spacing.small),
    ) {
        when {
            location != null -> {
                Said(stringResource(Res.string.bowel_location_saved, location.accuracyMeters.roundToInt()))
                FieldButton(stringResource(Res.string.bowel_location_remove), actions.remove)
            }

            isNew -> {
                Ask(locating, actions)
            }
        }
    }
}

@Composable
private fun Ask(
    locating: Locating,
    actions: LocationActions,
) {
    val refusal =
        when (locating) {
            Locating.IDLE, Locating.FINDING -> null
            Locating.DENIED -> Res.string.bowel_location_denied
            Locating.BLOCKED -> Res.string.bowel_location_blocked
            Locating.OFF -> Res.string.bowel_location_off
            Locating.UNAVAILABLE -> Res.string.bowel_location_unavailable
        }
    refusal?.let { Said(stringResource(it)) }
    if (locating == Locating.BLOCKED) {
        FieldButton(stringResource(Res.string.bowel_open_settings), actions.openSettings)
    }
    if (locating == Locating.FINDING) {
        Said(stringResource(Res.string.bowel_location_finding))
    } else {
        LocationButton(
            stringResource(Res.string.bowel_location_use),
            onAsk = actions.ask,
            onAnswered = actions.answered,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        )
        Text(
            stringResource(Res.string.bowel_location_rationale),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** A text that changes by itself, so a screen reader says it. */
@Composable
private fun Said(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
private fun FieldButton(
    text: String,
    onClick: () -> Unit,
) {
    TextButton(onClick, Modifier.heightIn(min = 48.dp)) { Text(text) }
}
