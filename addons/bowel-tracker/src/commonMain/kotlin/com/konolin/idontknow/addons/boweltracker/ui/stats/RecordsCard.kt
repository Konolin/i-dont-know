// The records, the last list about all entries.
package com.konolin.idontknow.addons.boweltracker.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.konolin.idontknow.addons.boweltracker.domain.DuckLine
import com.konolin.idontknow.addons.boweltracker.domain.stats.Records
import com.konolin.idontknow.addons.boweltracker.domain.stats.Sit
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
import com.konolin.idontknow.addons.boweltracker.ui.asHoursAndMinutes
import com.konolin.idontknow.addons.boweltracker.ui.dayAndMonth
import com.konolin.idontknow.addons.boweltracker.ui.drawing.text
import com.konolin.idontknow.addons.boweltracker.ui.hasLargeText
import com.konolin.idontknow.addons.boweltracker.ui.text
import com.konolin.idontknow.core.ui.spacing
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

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
    val row =
        Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .padding(vertical = MaterialTheme.spacing.small)
    val words: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier) {
            Text(record.name)
            Text(
                record.detail,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
    val value: @Composable () -> Unit = {
        Text(record.value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
    }
    // Large text leaves the words too little room beside the value (AC-60).
    if (hasLargeText()) {
        Column(row) {
            words(Modifier.fillMaxWidth())
            value()
        }
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            modifier = row,
        ) {
            words(Modifier.weight(1f))
            value()
        }
    }
}
