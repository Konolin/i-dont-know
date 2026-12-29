package com.konolin.idontknow.addons.boweltracker.ui

import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.DateLabel
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.domain.TimeOfDay
import com.konolin.idontknow.addons.boweltracker.domain.localDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** What a list and the room show of an entry: neither its description nor its location (AC-4). */
data class EntrySummary(
    val id: Uuid,
    val date: DateLabel,
    /** In the entry's own time zone. */
    val time: LocalTime,
    val timeOfDay: TimeOfDay,
    val place: Place?,
    /** In the order of [EntryKind]. */
    val kinds: List<EntryKind>,
    val rating: Rating,
)

internal fun BowelEntry.summary(
    now: Instant,
    deviceTimeZone: TimeZone,
): EntrySummary {
    val entered = localDateTime(deviceTimeZone)
    return EntrySummary(
        id = id,
        date = DateLabel.of(entered.date, today = now.toLocalDateTime(deviceTimeZone).date),
        time = entered.time,
        timeOfDay = TimeOfDay.of(entered.time),
        place = place,
        kinds = kinds.sorted(),
        rating = rating,
    )
}
