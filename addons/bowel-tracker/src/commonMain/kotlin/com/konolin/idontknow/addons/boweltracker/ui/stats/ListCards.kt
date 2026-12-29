// The lists about all entries, and the card that every one of them stands on.
package com.konolin.idontknow.addons.boweltracker.ui.stats

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.konolin.idontknow.addons.boweltracker.domain.DuckLine
import com.konolin.idontknow.addons.boweltracker.domain.stats.Kinds
import com.konolin.idontknow.addons.boweltracker.domain.stats.Records
import com.konolin.idontknow.addons.boweltracker.domain.stats.Sit
import com.konolin.idontknow.addons.boweltracker.domain.stats.Types
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_minutes
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_value
import com.konolin.idontknow.addons.boweltracker.resources.bowel_record_average
import com.konolin.idontknow.addons.boweltracker.resources.bowel_record_average_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_record_fastest
import com.konolin.idontknow.addons.boweltracker.resources.bowel_record_fastest_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_record_hour
import com.konolin.idontknow.addons.boweltracker.resources.bowel_record_longest
import com.konolin.idontknow.addons.boweltracker.resources.bowel_records
import com.konolin.idontknow.addons.boweltracker.resources.bowel_signature
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_kinds
import com.konolin.idontknow.addons.boweltracker.resources.bowel_types_count
import com.konolin.idontknow.addons.boweltracker.resources.bowel_types_most
import com.konolin.idontknow.addons.boweltracker.ui.asHoursAndMinutes
import com.konolin.idontknow.addons.boweltracker.ui.dayAndMonth
import com.konolin.idontknow.addons.boweltracker.ui.drawing.bathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.drawing.text
import com.konolin.idontknow.addons.boweltracker.ui.hasLargeText
import com.konolin.idontknow.addons.boweltracker.ui.label
import com.konolin.idontknow.addons.boweltracker.ui.settings.Card
import com.konolin.idontknow.addons.boweltracker.ui.text
import com.konolin.idontknow.addons.boweltracker.ui.texts
import com.konolin.idontknow.core.ui.spacing
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** How wide a name stands in front of its strip. */
private val KindName = 92.dp
private val KindRoll = 24.dp
private val Strip = 22.dp
private val ShortestStrip = 32.dp

/** A strip pulled off a roll, as long as [count] is beside [most], with the number at its end. */
@Composable
internal fun Bar(
    name: String,
    count: Int,
    most: Int,
) {
    val large = hasLargeText()
    val strip: @Composable (Modifier) -> Unit = { modifier ->
        Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
            RollEnd(KindRoll)
            BoxWithConstraints(Modifier.weight(1f)) {
                val width = ShortestStrip + (maxWidth - ShortestStrip) * (count.toFloat() / most)
                Box(
                    contentAlignment = Alignment.CenterEnd,
                    modifier =
                        Modifier
                            .width(width)
                            .heightIn(min = Strip)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .dashedEnd(bathroomColors.rollEndRing)
                            .padding(end = MaterialTheme.spacing.small),
                ) {
                    Text("$count", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
    if (large) {
        Column(Modifier.semantics(mergeDescendants = true) {}) {
            Text(name, fontWeight = FontWeight.Medium)
            strip(Modifier.fillMaxWidth())
        }
    } else {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.semantics(mergeDescendants = true) {}) {
            Text(name, fontWeight = FontWeight.Medium, modifier = Modifier.width(KindName))
            strip(Modifier.weight(1f))
        }
    }
}

/** A card with a title, a line under it, and a picture or a list. */
@Composable
internal fun StatsCard(
    title: String,
    line: String?,
    content: @Composable () -> Unit,
) {
    Card(Modifier.semantics(mergeDescendants = true) {}) {
        Column {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.semantics { heading() },
            )
            if (line != null) {
                Text(
                    line,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        content()
    }
}

@Composable
internal fun Modifier.picture() =
    fillMaxWidth()
        .background(MaterialTheme.colorScheme.primaryContainer, PictureShape)
        .padding(MaterialTheme.spacing.medium)

@Composable
internal fun KindsCard(kinds: Kinds) {
    val signature =
        kinds.signature?.let {
            stringResource(
                Res.string.bowel_signature,
                stringResource(it.first.label),
                stringResource(it.second.label).lowercase(),
                it.entries,
            )
        }
    StatsCard(stringResource(Res.string.bowel_stats_kinds), signature) {
        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
            val most = kinds.top.first().entries
            kinds.top.forEach { Bar(stringResource(it.kind.label), it.entries, most) }
        }
    }
}

@Composable
internal fun TypesCard(types: Types) {
    StatsCard(
        stringResource(Res.string.bowel_types_most, stringResource(types.most.texts.name).lowercase()),
        stringResource(Res.string.bowel_types_count, types.mostCount, types.looked),
    ) {
        Row(Modifier.fillMaxWidth()) {
            types.counts.forEach { (type, count) ->
                val name = stringResource(type.texts.name)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f).clearAndSetSemantics { contentDescription = "$name $count" },
                ) {
                    Image(painterResource(type.texts.drawing), contentDescription = null)
                    Text("$count", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/** "12 Dec", with the year if it isn't this one (AC-67). */
@Composable
private fun LocalDate.short(today: LocalDate): String =
    if (year == today.year) dayAndMonth() else "${dayAndMonth()} $year"

/** The date of a record, and its place if it has one. */
@Composable
private fun Sit.whenAndWhere(today: LocalDate): String {
    val date = at.date.short(today)
    return place?.let { "$date, ${it.text()}" } ?: date
}

/** A record: what it is, when and where it was, and its number. */
private data class Record(
    val name: String,
    val detail: String,
    val value: String,
)

@Composable
internal fun RecordsCard(
    records: Records,
    today: LocalDate,
) {
    StatsCard(stringResource(Res.string.bowel_records), line = null) {
        val rows = records.rows(today)
        Column {
            rows.forEachIndexed { index, row ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainer)
                RecordRow(row)
            }
        }
    }
}

/** A record without an entry to hold it has no row. */
@Composable
private fun Records.rows(today: LocalDate): List<Record> =
    listOfNotNull(
        longest?.let {
            Record(
                stringResource(Res.string.bowel_record_longest),
                it.whenAndWhere(today),
                stringResource(Res.string.bowel_minutes, it.minutes ?: 0),
            )
        },
        fastest?.let {
            Record(
                stringResource(Res.string.bowel_record_fastest),
                stringResource(Res.string.bowel_record_fastest_line, it.whenAndWhere(today)),
                stringResource(Res.string.bowel_minutes, it.minutes ?: 0),
            )
        },
        strangestHour?.let {
            Record(
                stringResource(Res.string.bowel_record_hour),
                it.whenAndWhere(today),
                it.at.time.asHoursAndMinutes(),
            )
        },
        average(),
    )

@Composable
private fun Records.average(): Record {
    val line = stringResource(DuckLine.ForRating(averageRating).text)
    return Record(
        stringResource(Res.string.bowel_record_average),
        stringResource(Res.string.bowel_record_average_line, line),
        stringResource(Res.string.bowel_rating_value, oneDecimal(averageTenths)),
    )
}

@Composable
private fun RecordRow(record: Record) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        modifier =
            Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {}
                .padding(vertical = MaterialTheme.spacing.small),
    ) {
        Column(Modifier.weight(1f)) {
            Text(record.name)
            Text(
                record.detail,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Text(record.value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
    }
}
