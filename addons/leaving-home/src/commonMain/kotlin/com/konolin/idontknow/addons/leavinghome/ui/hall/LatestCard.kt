// Sizes are those of the mockup (docs/design/hall/screens/hall.html).
package com.konolin.idontknow.addons.leavinghome.ui.hall

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.domain.EndedCheck
import com.konolin.idontknow.addons.leavinghome.domain.listedAt
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_no_checks
import com.konolin.idontknow.addons.leavinghome.resources.leaving_open
import com.konolin.idontknow.addons.leavinghome.ui.clockTime
import com.konolin.idontknow.addons.leavinghome.ui.dayName
import com.konolin.idontknow.addons.leavinghome.ui.drawing.StampImage
import com.konolin.idontknow.addons.leavinghome.ui.localTime
import com.konolin.idontknow.addons.leavinghome.ui.summary.resultText
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** The latest check that has ended, or that there is none (AC-7). */
@Composable
internal fun LatestCard(
    check: EndedCheck?,
    now: Instant,
    onOpen: (Uuid) -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = MaterialTheme.colorScheme.surfaceContainer
    val shape = MaterialTheme.shapes.large
    val place = modifier.fillMaxWidth()
    if (check == null) {
        Surface(color = color, shape = shape, modifier = place) {
            Text(stringResource(Res.string.leaving_no_checks), Modifier.padding(MaterialTheme.spacing.large))
        }
        return
    }
    Surface(onClick = { onOpen(check.id) }, color = color, shape = shape, modifier = place) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            modifier = Modifier.heightIn(min = 76.dp).padding(MaterialTheme.spacing.medium),
        ) {
            Box(
                Modifier
                    .size(50.dp, 54.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center,
            ) {
                StampImage(check.stamp, label = null, modifier = Modifier.width(36.dp))
            }
            val open = @Composable {
                Text(
                    stringResource(Res.string.leaving_open),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            // With large text the word stands under the rest, which then has the whole width.
            val isLargeText = LocalDensity.current.fontScale > LARGE_TEXT
            Column(Modifier.weight(1f)) {
                val day = localTime(check.listedAt, check.timeZoneId).date
                val today = localTime(now, check.timeZoneId).date
                Text(
                    "${dayName(day, today)}, ${clockTime(check.listedAt, check.timeZoneId)}",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(resultText(check), color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (isLargeText) open()
            }
            if (!isLargeText) open()
        }
    }
}
