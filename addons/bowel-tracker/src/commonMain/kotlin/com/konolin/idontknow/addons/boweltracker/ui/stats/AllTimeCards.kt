// The pictures about all entries, from docs/design/bathroom/screens/stats-calendar-full.html.
package com.konolin.idontknow.addons.boweltracker.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.TimeOfDay
import com.konolin.idontknow.addons.boweltracker.domain.stats.AllTimeStats
import com.konolin.idontknow.addons.boweltracker.domain.stats.PaperUsed
import com.konolin.idontknow.addons.boweltracker.domain.stats.TimeSat
import com.konolin.idontknow.addons.boweltracker.domain.stats.TimesOfDay
import com.konolin.idontknow.addons.boweltracker.domain.stats.Weekdays
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_hours_minutes
import com.konolin.idontknow.addons.boweltracker.resources.bowel_minutes
import com.konolin.idontknow.addons.boweltracker.resources.bowel_paper
import com.konolin.idontknow.addons.boweltracker.resources.bowel_paper_length
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_all
import com.konolin.idontknow.addons.boweltracker.resources.bowel_total
import com.konolin.idontknow.addons.boweltracker.resources.bowel_total_1
import com.konolin.idontknow.addons.boweltracker.resources.bowel_total_2
import com.konolin.idontknow.addons.boweltracker.resources.bowel_total_3
import com.konolin.idontknow.addons.boweltracker.resources.bowel_total_4
import com.konolin.idontknow.addons.boweltracker.resources.bowel_total_5
import com.konolin.idontknow.addons.boweltracker.resources.bowel_weekday
import com.konolin.idontknow.addons.boweltracker.resources.bowel_weekday_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_weekday_one
import com.konolin.idontknow.addons.boweltracker.resources.bowel_weekday_tie
import com.konolin.idontknow.addons.boweltracker.resources.bowel_weekdays_1
import com.konolin.idontknow.addons.boweltracker.resources.bowel_weekdays_2
import com.konolin.idontknow.addons.boweltracker.resources.bowel_weekdays_3
import com.konolin.idontknow.addons.boweltracker.resources.bowel_weekdays_4
import com.konolin.idontknow.addons.boweltracker.resources.bowel_weekdays_5
import com.konolin.idontknow.addons.boweltracker.resources.bowel_weekdays_6
import com.konolin.idontknow.addons.boweltracker.resources.bowel_weekdays_7
import com.konolin.idontknow.addons.boweltracker.resources.bowel_when
import com.konolin.idontknow.addons.boweltracker.resources.bowel_when_evening
import com.konolin.idontknow.addons.boweltracker.resources.bowel_when_morning
import com.konolin.idontknow.addons.boweltracker.resources.bowel_when_night
import com.konolin.idontknow.addons.boweltracker.resources.bowel_when_noon
import com.konolin.idontknow.addons.boweltracker.ui.drawing.DuckDrawing
import com.konolin.idontknow.addons.boweltracker.ui.drawing.bathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.drawing.tornEdge
import com.konolin.idontknow.addons.boweltracker.ui.hasLargeText
import com.konolin.idontknow.addons.boweltracker.ui.label
import com.konolin.idontknow.addons.boweltracker.ui.shortName
import com.konolin.idontknow.core.ui.spacing
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val MINUTES_IN_AN_HOUR = 60
private const val TENTHS = 10

private val MirrorFrame = 9.dp
private val MirrorFrameShape = RoundedCornerShape(22.dp)
private val MirrorShape = RoundedCornerShape(15.dp)
private val MirrorHeight = 196.dp
private val MirrorDuck = 112.dp
internal val PictureShape = RoundedCornerShape(12.dp)

/** A roll of the row of used paper, at most this large. */
private val LargestRoll = 28.dp
private const val MOST_ROLLS_DRAWN = 12
private const val DUCK_IN_ROLLS = 0.8f
private val Shelf = 4.dp

private val SheetWidth = 62.dp
private val ShortestSheet = 30.dp
private val LongestSheet = 108.dp
private val Rail = 8.dp
private val RollOnRail = 16.dp
private val WeekdayName = 92.dp
private val StackedRoll = 24.dp
private val StackStep = 22.dp

/** Every card about all entries, under its heading. */
@Composable
internal fun AllTimeCards(
    stats: AllTimeStats,
    duck: Duck,
    today: LocalDate,
) {
    Text(
        stringResource(Res.string.bowel_stats_all),
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        modifier = Modifier.semantics { heading() }.padding(top = MaterialTheme.spacing.small),
    )
    stats.timeSat?.let { TimeInTheMirror(it, duck) }
    stats.paper?.let { PaperCard(it, duck) }
    TimesOfDayCard(stats.timesOfDay)
    WeekdaysCard(stats.weekdays)
    stats.kinds?.let { KindsCard(it) }
    stats.types?.let { TypesCard(it) }
    RecordsCard(stats.records, today)
}

/** 32 tenths as "3.2", with a dot on every phone. */
internal fun oneDecimal(tenths: Int): String = "${tenths / TENTHS}.${tenths % TENTHS}"

@Composable
internal fun hoursAndMinutes(minutes: Int): String =
    if (minutes < MINUTES_IN_AN_HOUR) {
        stringResource(Res.string.bowel_minutes, minutes)
    } else {
        stringResource(
            Res.string.bowel_hours_minutes,
            minutes / MINUTES_IN_AN_HOUR,
            (minutes % MINUTES_IN_AN_HOUR).toString().padStart(2, '0'),
        )
    }

private val totalLines =
    listOf(
        Res.string.bowel_total_1,
        Res.string.bowel_total_2,
        Res.string.bowel_total_3,
        Res.string.bowel_total_4,
        Res.string.bowel_total_5,
    )

/** What the rolls stand on. */
@Composable
private fun ShelfBoard() =
    Box(Modifier.fillMaxWidth().height(Shelf).background(bathroomColors.shelf, RoundedCornerShape(Shelf / 2)))

/** All the time sat, written on a mirror. */
@Composable
private fun TimeInTheMirror(
    time: TimeSat,
    duck: Duck,
) {
    val colors = bathroomColors
    val large = hasLargeText()
    Box(
        Modifier
            .fillMaxWidth()
            .background(colors.holder, MirrorFrameShape)
            .padding(MirrorFrame)
            .semantics(mergeDescendants = true) {},
    ) {
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = MirrorHeight)
                    .clip(MirrorShape)
                    .background(colors.mirrorGlass)
                    .mirrorShine(colors.mirrorShine.copy(alpha = if (large) 0f else 0.5f)),
        ) {
            Column(
                Modifier
                    .padding(MaterialTheme.spacing.large)
                    // Beside the duck, or above it with large text.
                    .padding(end = if (large) 0.dp else MirrorDuck, bottom = if (large) MirrorDuck else 0.dp),
            ) {
                val ink = MaterialTheme.colorScheme.onSurface
                Text(stringResource(Res.string.bowel_total), color = ink)
                Text(
                    hoursAndMinutes(time.minutes),
                    color = ink,
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    stringResource(totalLines[time.line - 1]),
                    color = ink,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = MaterialTheme.spacing.tiny),
                )
            }
            DuckDrawing(
                duck,
                Modifier.align(Alignment.BottomEnd).padding(MaterialTheme.spacing.small).width(MirrorDuck),
            )
        }
    }
}

@Composable
private fun PaperCard(
    paper: PaperUsed,
    duck: Duck,
) {
    val rolls = oneDecimal(paper.tenthsOfARoll)
    val metres = oneDecimal(paper.tenthsOfAMetre)
    StatsCard(
        stringResource(Res.string.bowel_paper, rolls),
        pluralStringResource(Res.plurals.bowel_paper_length, paper.ducks, metres, paper.ducks),
    ) {
        val shown = minOf(paper.tenthsOfARoll / 10f, MOST_ROLLS_DRAWN.toFloat())
        BoxWithConstraints(Modifier.picture().clearAndSetSemantics {}) {
            val roll = min(LargestRoll, maxWidth / shown)
            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny)) {
                RollRow(shown, roll)
                ShelfBoard()
                Row {
                    repeat((shown / DUCK_IN_ROLLS).toInt()) { DuckDrawing(duck, Modifier.width(roll * DUCK_IN_ROLLS)) }
                }
                ShelfBoard()
            }
        }
    }
}

private val TimeOfDay.line: StringResource
    get() =
        when (this) {
            TimeOfDay.MORNING -> Res.string.bowel_when_morning
            TimeOfDay.NOON -> Res.string.bowel_when_noon
            TimeOfDay.EVENING -> Res.string.bowel_when_evening
            TimeOfDay.NIGHT -> Res.string.bowel_when_night
        }

/** Sheets hanging from a rail, the longer the more entries; with large text, one below another and sideways. */
@Composable
private fun TimesOfDayCard(times: TimesOfDay) {
    val total = times.counts.values.sum()
    val largest = times.counts.getValue(times.largest)
    StatsCard(
        stringResource(Res.string.bowel_when),
        stringResource(times.largest.line, largest, total),
    ) {
        if (hasLargeText()) {
            times.counts.forEach { (time, count) -> Bar(stringResource(time.label), count, largest) }
        } else {
            HangingSheets(times, largest)
        }
    }
}

@Composable
private fun HangingSheets(
    times: TimesOfDay,
    largest: Int,
) {
    val colors = bathroomColors
    Box(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer, PictureShape)) {
        Box(
            Modifier
                .padding(top = MaterialTheme.spacing.small)
                .fillMaxWidth()
                .height(Rail)
                .background(colors.holder, RoundedCornerShape(Rail / 2)),
        )
        Row(Modifier.fillMaxWidth().padding(vertical = MaterialTheme.spacing.tiny)) {
            times.counts.forEach { (time, count) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f).semantics(mergeDescendants = true) {},
                ) {
                    val length = ShortestSheet + (LongestSheet - ShortestSheet) * (count.toFloat() / largest)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        // As high for every sheet, so that the names stand in one line.
                        modifier = Modifier.height(RollOnRail + LongestSheet + Rail),
                    ) {
                        Box(
                            Modifier
                                .size(SheetWidth, RollOnRail)
                                .background(colors.paperRoll, RoundedCornerShape(Rail)),
                        )
                        Box(
                            contentAlignment = Alignment.BottomCenter,
                            modifier = Modifier.width(SheetWidth).height(length).background(colors.paper),
                        ) {
                            Text("$count", color = colors.inkOnPaper, fontWeight = FontWeight.Bold)
                        }
                        Box(Modifier.width(SheetWidth).height(Rail).tornEdge(colors.paper))
                    }
                    Text(
                        stringResource(time.label),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = MaterialTheme.spacing.tiny),
                    )
                }
            }
        }
    }
}

private val weekdayPlurals =
    listOf(
        Res.string.bowel_weekdays_1,
        Res.string.bowel_weekdays_2,
        Res.string.bowel_weekdays_3,
        Res.string.bowel_weekdays_4,
        Res.string.bowel_weekdays_5,
        Res.string.bowel_weekdays_6,
        Res.string.bowel_weekdays_7,
    )

/** A stack of rolls for each weekday; with large text, the stacks lie on their sides. */
@Composable
private fun WeekdaysCard(weekdays: Weekdays) {
    val busiest = weekdays.busiest
    StatsCard(
        if (busiest == null) {
            stringResource(Res.string.bowel_weekday_tie)
        } else {
            stringResource(Res.string.bowel_weekday, stringResource(weekdayPlurals[busiest.ordinal]))
        },
        if (weekdays.visitsPerRoll == 1) {
            stringResource(Res.string.bowel_weekday_one)
        } else {
            stringResource(Res.string.bowel_weekday_more, weekdays.visitsPerRoll)
        },
    ) {
        val names = DayOfWeek.entries.map { stringResource(it.shortName) }
        // The numbers are in the drawing only, so screen readers are told them.
        val numbers = names.zip(weekdays.counts).joinToString { (name, count) -> "$name $count" }
        val large = hasLargeText()
        Column(Modifier.picture().clearAndSetSemantics { contentDescription = numbers }) {
            if (large) {
                names.zip(weekdays.rolls).forEach { (name, rolls) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(name, modifier = Modifier.widthIn(min = WeekdayName))
                        // A long stack goes on in a second line instead of being squeezed.
                        FlowRow(Modifier.weight(1f)) { repeat(rolls) { RollEnd(StackedRoll) } }
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.Bottom) {
                    weekdays.rolls.forEach { rolls ->
                        Column(
                            verticalArrangement = Arrangement.spacedBy(StackStep - StackedRoll, Alignment.Bottom),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f),
                        ) {
                            repeat(rolls) { RollEnd(StackedRoll) }
                        }
                    }
                }
                ShelfBoard()
                Row {
                    names.forEach {
                        Text(
                            it,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}
