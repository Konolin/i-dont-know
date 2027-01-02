package com.konolin.idontknow.addons.boweltracker.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.Progress
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_progress
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.stringResource

/** "9 of 11" beside its bar. */
@Composable
internal fun HowFar(progress: Progress) {
    val spacing = MaterialTheme.spacing
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(top = spacing.small),
    ) {
        LinearProgressIndicator(
            progress = { progress.have.toFloat() / progress.needed },
            gapSize = 0.dp,
            drawStopIndicator = {},
            // The words beside it say the same.
            modifier = Modifier.weight(1f).clearAndSetSemantics {},
        )
        Text(
            stringResource(Res.string.bowel_progress, progress.have, progress.needed),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
