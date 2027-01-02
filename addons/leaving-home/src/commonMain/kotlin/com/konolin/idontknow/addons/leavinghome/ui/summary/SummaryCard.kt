// Sizes are those of the mockup (docs/design/hall/screens/summary.html).
package com.konolin.idontknow.addons.leavinghome.ui.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.domain.Checked
import com.konolin.idontknow.addons.leavinghome.domain.EndedCheck
import com.konolin.idontknow.addons.leavinghome.domain.isTurnedAround
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_count_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_everything_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left_day
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left_yesterday
import com.konolin.idontknow.addons.leavinghome.resources.leaving_not_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_not_finished
import com.konolin.idontknow.addons.leavinghome.resources.leaving_not_finished_since
import com.konolin.idontknow.addons.leavinghome.resources.leaving_not_finished_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_not_finished_yesterday
import com.konolin.idontknow.addons.leavinghome.resources.leaving_skipped
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_label
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_count
import com.konolin.idontknow.addons.leavinghome.resources.leaving_with_me
import com.konolin.idontknow.addons.leavinghome.ui.PictureTile
import com.konolin.idontknow.addons.leavinghome.ui.clockTime
import com.konolin.idontknow.addons.leavinghome.ui.dayName
import com.konolin.idontknow.addons.leavinghome.ui.drawing.StampImage
import com.konolin.idontknow.addons.leavinghome.ui.drawing.hallColors
import com.konolin.idontknow.addons.leavinghome.ui.itemName
import com.konolin.idontknow.addons.leavinghome.ui.localTime
import com.konolin.idontknow.addons.leavinghome.ui.longDate
import com.konolin.idontknow.addons.leavinghome.ui.roomName
import com.konolin.idontknow.addons.leavinghome.ui.words
import com.konolin.idontknow.core.ui.spacing
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.minus
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

/** Above this size of text the result stands under the stamp. */
private const val LARGE_TEXT = 1.3f

/** What was not taken is shown pale. */
private const val PALE = 0.4f

/** The stamp, the result and every thing of an ended check (AC-61). */
@Composable
internal fun SummaryCard(
    check: EndedCheck,
    now: Instant,
    modifier: Modifier = Modifier,
    /** Whether the card scrolls by itself, and not with the screen. */
    scrolls: Boolean = true,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth(),
    ) {
        val scroll = if (scrolls) Modifier.verticalScroll(rememberScrollState()) else Modifier
        Column(scroll.padding(MaterialTheme.spacing.large)) {
            Head(check, now)
            check.checks.forEach { thing ->
                Divider()
                Line(thing, check.timeZoneId)
            }
            if (check.takes.isNotEmpty()) {
                Divider()
                WithMe(check.takes)
            }
        }
    }
}

@Composable
private fun Divider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.background)
}

@Composable
private fun Head(
    check: EndedCheck,
    now: Instant,
) {
    val stamp = @Composable {
        check.stamp?.let {
            Box(
                Modifier
                    .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.medium)
                    .padding(horizontal = 10.dp, vertical = MaterialTheme.spacing.small),
            ) {
                StampImage(
                    it,
                    label = stringResource(Res.string.leaving_stamp_label, stringResource(it.words.name)),
                    modifier = Modifier.width(64.dp),
                )
            }
        }
        Unit
    }
    val text = @Composable {
        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny)) {
            Text(
                resultText(check),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            val since = if (check.isClosed) startedText(check, now) else leftText(check, now)
            Text(since, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    val place = Modifier.fillMaxWidth().padding(bottom = MaterialTheme.spacing.medium)
    if (LocalDensity.current.fontScale > LARGE_TEXT) {
        Column(place, Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
            stamp()
            text()
        }
    } else {
        Row(place, Arrangement.spacedBy(MaterialTheme.spacing.large), Alignment.CenterVertically) {
            stamp()
            text()
        }
    }
}

/** The result of a check (AC-65). */
@Composable
internal fun resultText(check: EndedCheck): String =
    when {
        check.isClosed -> stringResource(Res.string.leaving_not_finished, check.ticked, check.total)
        check.ticked == check.total -> stringResource(Res.string.leaving_everything_checked)
        else -> stringResource(Res.string.leaving_count_checked, check.ticked, check.total)
    }

/** When a check that was never finished was started (AC-66). */
@Composable
private fun startedText(
    check: EndedCheck,
    now: Instant,
): String {
    val day = localTime(check.startedAt, check.timeZoneId).date
    val today = localTime(now, check.timeZoneId).date
    val time = clockTime(check.startedAt, check.timeZoneId)
    return when (day) {
        today -> stringResource(Res.string.leaving_not_finished_today, time)
        today.minus(1, DateTimeUnit.DAY) -> stringResource(Res.string.leaving_not_finished_yesterday, time)
        else -> stringResource(Res.string.leaving_not_finished_since, dayName(day, today), time)
    }
}

/** When the user left, counted from [now] on the calendar of the check's time zone. */
@Composable
private fun leftText(
    check: EndedCheck,
    now: Instant,
): String {
    val day = localTime(check.endedAt, check.timeZoneId).date
    val today = localTime(now, check.timeZoneId).date
    val time = clockTime(check.endedAt, check.timeZoneId)
    return when (day) {
        today -> stringResource(Res.string.leaving_left_today, time)
        today.minus(1, DateTimeUnit.DAY) -> stringResource(Res.string.leaving_left_yesterday, time)
        else -> stringResource(Res.string.leaving_left_day, longDate(day, today), time)
    }
}

/** One thing that was checked, or not, with its room, its note and when it was ticked. */
@Composable
private fun Line(
    thing: Checked,
    timeZoneId: String,
) {
    val item = thing.item
    val colors = hallColors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        modifier =
            Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) { toggleableState = ToggleableState(thing.isTicked) }
                .heightIn(min = 52.dp)
                .padding(vertical = MaterialTheme.spacing.tiny),
    ) {
        val asLeft = thing.isTicked != item.isTurnedAround
        PictureTile(item.picture, item.temperature, 40.dp, isReady = asLeft, color = colors.tile)
        Column(Modifier.weight(1f)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny)) {
                Text(itemName(item), fontWeight = FontWeight.SemiBold)
                roomName(item)?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            thing.note?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
        Outcome(thing, timeZoneId)
    }
}

@Composable
private fun Outcome(
    thing: Checked,
    timeZoneId: String,
) {
    val tickedAt = thing.tickedAt
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    when {
        tickedAt != null -> {
            Text(clockTime(tickedAt, timeZoneId), color = muted)
        }

        thing.isSkipped -> {
            Surface(color = hallColors.skippedRow, shape = MaterialTheme.shapes.small) {
                Text(
                    stringResource(Res.string.leaving_skipped),
                    color = hallColors.skippedText,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = MaterialTheme.spacing.tiny),
                )
            }
        }

        else -> {
            Text(stringResource(Res.string.leaving_not_checked), color = muted)
        }
    }
}

/** The things to take, pale if they weren't ticked. */
@Composable
private fun WithMe(takes: List<Checked>) {
    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        modifier = Modifier.padding(vertical = MaterialTheme.spacing.medium),
    ) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text(
                stringResource(Res.string.leaving_with_me),
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                stringResource(Res.string.leaving_take_count, takes.count { it.isTicked }, takes.size),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        ) {
            takes.forEach { thing ->
                val name = itemName(thing.item)
                Box(
                    Modifier
                        .semantics(mergeDescendants = true) {
                            contentDescription = name
                            toggleableState = ToggleableState(thing.isTicked)
                        }.alpha(if (thing.isTicked) 1f else PALE),
                ) {
                    val item = thing.item
                    PictureTile(item.picture, item.temperature, 52.dp, isReady = true, color = hallColors.tile)
                }
            }
        }
    }
}
