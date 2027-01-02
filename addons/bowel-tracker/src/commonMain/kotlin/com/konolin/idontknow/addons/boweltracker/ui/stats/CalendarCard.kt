// The month of docs/design/bathroom/screens/stats-calendar-full.html.
package com.konolin.idontknow.addons.boweltracker.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.stats.CalendarDay
import com.konolin.idontknow.addons.boweltracker.domain.stats.CalendarMonth
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_0
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_1
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_2
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_after
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_before
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_count
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_day
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_many
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_month
import com.konolin.idontknow.addons.boweltracker.resources.bowel_calendar_picked
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_after
import com.konolin.idontknow.addons.boweltracker.resources.bowel_month_before
import com.konolin.idontknow.addons.boweltracker.ui.dayAndMonth
import com.konolin.idontknow.addons.boweltracker.ui.drawing.DuckDrawing
import com.konolin.idontknow.addons.boweltracker.ui.drawing.bathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.hasLargeText
import com.konolin.idontknow.addons.boweltracker.ui.monthNames
import com.konolin.idontknow.addons.boweltracker.ui.settings.Card
import com.konolin.idontknow.addons.boweltracker.ui.shortName
import com.konolin.idontknow.core.ui.spacing
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val DAYS_IN_A_WEEK = 7

/** A day after today that has an entry keeps its colour, only paler (AC-103). */
private const val LATER_WITH_ENTRIES = 0.7f

private val TileShape = RoundedCornerShape(6.dp)
private val GridShape = RoundedCornerShape(10.dp)
private val ButtonShape = RoundedCornerShape(14.dp)
private val TileGap = 3.dp

/** Half of the gap around each day; the whole of it can be tapped. */
private val TileInset = TileGap / 2
private val TileHeight = 48.dp

/** As wide as the tiles become when large text makes the month scroll sideways. */
private val LargeTileWidth = 64.dp
private val PickedBorder = 3.dp
private val PickedDuck = 46.dp

/** What can be done with the month. */
internal class CalendarActions(
    val before: () -> Unit,
    val after: () -> Unit,
    val pick: (LocalDate) -> Unit,
)

/** One month with the number of entries on each day, and a line about the marked one (AC-103, AC-104). */
@Composable
internal fun CalendarCard(
    calendar: CalendarMonth,
    duck: Duck,
    actions: CalendarActions,
    modifier: Modifier = Modifier,
) {
    // The month reaches further out than the texts, so that each day is wide enough to tap (AC-46).
    val inside = MaterialTheme.spacing.small
    Card(modifier, inside = inside) {
        val texts = Modifier.padding(horizontal = inside)
        Header(calendar, actions, texts)
        Month(calendar, actions.pick)
        Picked(calendar.picked, duck, texts)
    }
}

@Composable
private fun Header(
    calendar: CalendarMonth,
    actions: CalendarActions,
    modifier: Modifier,
) {
    val month = stringResource(monthNames[calendar.month.month.ordinal])
    val words: @Composable (Modifier) -> Unit = { place ->
        Column(place) {
            Text(
                stringResource(Res.string.bowel_calendar_month, month, calendar.month.year),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.semantics { heading() },
            )
            Text(
                pluralStringResource(
                    Res.plurals.bowel_calendar_count,
                    calendar.daysWithEntries,
                    calendar.entries,
                    calendar.daysWithEntries,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
    val buttons: @Composable () -> Unit = {
        val before = Res.string.bowel_calendar_before
        MonthButton(Res.drawable.bowel_month_before, before, calendar.hasBefore, actions.before)
        MonthButton(Res.drawable.bowel_month_after, Res.string.bowel_calendar_after, calendar.hasAfter, actions.after)
    }
    val between = Arrangement.spacedBy(MaterialTheme.spacing.small)
    // With large text the buttons beside the words would break the month in two, so they go below.
    if (hasLargeText()) {
        Column(modifier, verticalArrangement = between) {
            words(Modifier.fillMaxWidth())
            Row(horizontalArrangement = between) { buttons() }
        }
    } else {
        Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = between) {
            words(Modifier.weight(1f))
            buttons()
        }
    }
}

@Composable
private fun MonthButton(
    icon: DrawableResource,
    label: StringResource,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    FilledTonalIconButton(
        onClick = onClick,
        enabled = enabled,
        shape = ButtonShape,
        colors =
            IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.primary,
            ),
        modifier = Modifier.size(TileHeight),
    ) {
        Icon(painterResource(icon), contentDescription = stringResource(label))
    }
}

/** The weekdays and the weeks. With large text the tiles keep a width that their texts fit in, and scroll sideways. */
@Composable
private fun Month(
    calendar: CalendarMonth,
    onPick: (LocalDate) -> Unit,
) {
    val large = hasLargeText()
    val width = if (large) Modifier.width(LargeTileWidth * DAYS_IN_A_WEEK) else Modifier.fillMaxWidth()
    val blanks =
        calendar.days
            .first()
            .date.dayOfWeek.ordinal
    val cells = List(blanks) { null } + calendar.days
    Box(if (large) Modifier.horizontalScroll(rememberScrollState()) else Modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny), modifier = width) {
            Row {
                DayOfWeek.entries.forEach { day ->
                    Text(
                        stringResource(day.shortName),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Column(Modifier.fillMaxWidth().background(bathroomColors.grout, GridShape)) {
                cells.chunked(DAYS_IN_A_WEEK).forEach { week ->
                    Row {
                        week.forEach { day ->
                            if (day == null) {
                                Spacer(Modifier.weight(1f))
                            } else {
                                Tile(day, picked = day == calendar.picked, onPick, Modifier.weight(1f))
                            }
                        }
                        repeat(DAYS_IN_A_WEEK - week.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Tile(
    day: CalendarDay,
    picked: Boolean,
    onPick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = bathroomColors
    val later = day.afterToday && day.entries == 0
    val background =
        when (day.entries) {
            0 -> if (later) colors.dayLater else colors.dayNone
            1 -> colors.dayOne
            2 -> colors.dayTwo
            else -> colors.dayMany
        }
    val ink = if (day.entries > 2) colors.onDayMany else MaterialTheme.colorScheme.onSurface
    val date = day.date.dayAndMonthInFull()
    val description = stringResource(Res.string.bowel_calendar_day, date, day.entries)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            modifier
                .selectable(selected = picked, enabled = day.canBePicked, role = Role.Button) { onPick(day.date) }
                .semantics { contentDescription = description }
                .padding(TileInset)
                .heightIn(min = TileHeight)
                .alpha(if (day.afterToday && day.entries > 0) LATER_WITH_ENTRIES else 1f)
                .clip(TileShape)
                .background(background)
                .then(if (picked) Modifier.border(PickedBorder, colors.towel, TileShape) else Modifier)
                .padding(MaterialTheme.spacing.tiny),
    ) {
        Text(
            "${day.date.day}",
            color = ink,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.align(Alignment.Start).clearAndSetSemantics {},
        )
        Text(
            if (day.entries > 0) "${day.entries}" else "",
            color = ink,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}

@Composable
private fun LocalDate.dayAndMonthInFull(): String = "$day ${stringResource(monthNames[month.ordinal])}"

/** "Sat 26 Dec: 3" and what the duck says about it. */
@Composable
private fun Picked(
    day: CalendarDay,
    duck: Duck,
    modifier: Modifier,
) {
    val date = "${stringResource(day.date.dayOfWeek.shortName)} ${day.date.dayAndMonth()}"
    val line =
        when (day.entries) {
            0 -> Res.string.bowel_calendar_0
            1 -> Res.string.bowel_calendar_1
            2 -> Res.string.bowel_calendar_2
            else -> Res.string.bowel_calendar_many
        }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        modifier = modifier,
    ) {
        DuckDrawing(duck, Modifier.width(PickedDuck))
        Column {
            Text(
                stringResource(Res.string.bowel_calendar_picked, date, day.entries),
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                stringResource(line),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
