package com.konolin.idontknow.addons.boweltracker.domain.stats

import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.domain.StoolType
import com.konolin.idontknow.addons.boweltracker.domain.TimeOfDay
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime

private const val MOST_KINDS = 5
private const val MOST_ROLLS_IN_A_STACK = 8

/** The strangest hour is one of these, the closer to 03:00 the stranger (AC-105). */
private const val LAST_STRANGE_HOUR = 4
private const val STRANGEST_MINUTE = 3 * 60
private const val MINUTES_IN_AN_HOUR = 60

private val filmHours = listOf(2, 4, 10, 24)

private const val TENTHS = 10
private const val CENTIMETRES_PER_DUCK = 8
private const val SMALLEST_SHOWN_TENTHS = 5

/** An entry with the date and time its own clock showed (AC-3). */
data class LocalEntry(
    val entry: BowelEntry,
    val at: LocalDateTime,
)

/** All the time sat, and which of the five lines it gets, from 1. */
data class TimeSat(
    val minutes: Int,
    val line: Int,
)

/** The paper that was used: a roll's worth for every entry that left none of it, in tenths of a roll. */
data class PaperUsed(
    val tenthsOfARoll: Int,
) {
    /** A roll is 10 cm wide, so the tenths are centimetres too. */
    val tenthsOfAMetre: Int get() = (tenthsOfARoll + TENTHS / 2) / TENTHS

    val ducks: Int get() = (tenthsOfARoll + CENTIMETRES_PER_DUCK / 2) / CENTIMETRES_PER_DUCK
}

data class TimesOfDay(
    /** For every time of day, also those without an entry. */
    val counts: Map<TimeOfDay, Int>,
    /** The earliest of the largest ones. */
    val largest: TimeOfDay,
)

data class Weekdays(
    /** Monday to Sunday. */
    val counts: List<Int>,
) {
    /** Null if several days have the most entries. */
    val busiest: DayOfWeek? =
        counts.indices
            .singleOrNull { counts[it] == counts.max() }
            ?.let { DayOfWeek.entries[it] }

    /** How many entries one roll of a stack stands for, so that no stack is higher than eight. */
    val visitsPerRoll: Int = divideUp(counts.max(), MOST_ROLLS_IN_A_STACK).coerceAtLeast(1)

    /** A started roll counts as a whole one. */
    val rolls: List<Int> get() = counts.map { divideUp(it, visitsPerRoll) }

    private fun divideUp(
        number: Int,
        by: Int,
    ) = (number + by - 1) / by
}

data class KindCount(
    val kind: EntryKind,
    val entries: Int,
)

/** The pair that most entries with exactly two kinds have. */
data class Signature(
    val first: EntryKind,
    val second: EntryKind,
    val entries: Int,
)

data class Kinds(
    /** At most five, the most picked first. */
    val top: List<KindCount>,
    val signature: Signature?,
)

data class Types(
    /** The number of entries with each of the seven types. */
    val counts: Map<StoolType, Int>,
    val most: StoolType,
) {
    val looked: Int get() = counts.values.sum()

    val mostCount: Int get() = counts.getValue(most)
}

/** An entry that holds a record, with what is told about it. */
data class Sit(
    val minutes: Int?,
    val at: LocalDateTime,
    val place: Place?,
)

data class Records(
    val longest: Sit?,
    val fastest: Sit?,
    val strangestHour: Sit?,
    val averageTenths: Int,
    /** The average rounded to half a point, which picks the line under it. */
    val averageRating: Rating,
)

/** The cards about all entries, below the calendar (AC-105). */
data class AllTimeStats(
    val timeSat: TimeSat?,
    val paper: PaperUsed?,
    val timesOfDay: TimesOfDay,
    val weekdays: Weekdays,
    val kinds: Kinds?,
    val types: Types?,
    val records: Records,
) {
    companion object {
        /** Null without entries. [entries] is newest first, so the newest one wins where two are equal. */
        fun of(entries: List<LocalEntry>): AllTimeStats? =
            if (entries.isEmpty()) {
                null
            } else {
                AllTimeStats(
                    timeSat = timeSat(entries),
                    paper = paperUsed(entries),
                    timesOfDay = timesOfDay(entries),
                    weekdays = weekdays(entries),
                    kinds = kinds(entries),
                    types = types(entries),
                    records = records(entries),
                )
            }
    }
}

private fun timeSat(entries: List<LocalEntry>): TimeSat? {
    val minutes = entries.sumOf { it.entry.minutes?.value ?: 0 }
    if (minutes == 0) return null
    return TimeSat(minutes, line = 1 + filmHours.count { minutes >= it * MINUTES_IN_AN_HOUR })
}

private fun paperUsed(entries: List<LocalEntry>): PaperUsed? {
    // A rating is in half points out of ten, so what is missing from ten is tenths of a roll.
    val tenths = entries.sumOf { Rating.FULL.halfPoints - it.entry.rating.halfPoints }
    return if (tenths < SMALLEST_SHOWN_TENTHS) null else PaperUsed(tenths)
}

private fun timesOfDay(entries: List<LocalEntry>): TimesOfDay {
    val all = entries.groupingBy { TimeOfDay.of(it.at.time) }.eachCount()
    val counts = TimeOfDay.entries.associateWith { all[it] ?: 0 }
    return TimesOfDay(counts, largest = TimeOfDay.entries.maxBy { counts.getValue(it) })
}

private fun weekdays(entries: List<LocalEntry>): Weekdays {
    val all = entries.groupingBy { it.at.dayOfWeek }.eachCount()
    return Weekdays(DayOfWeek.entries.map { all[it] ?: 0 })
}

private fun kinds(entries: List<LocalEntry>): Kinds? {
    val counts =
        EntryKind.entries.map { kind -> KindCount(kind, entries.count { kind in it.entry.kinds }) }
    // Sorting keeps the order of the list for equal numbers.
    val top = counts.filter { it.entries > 0 }.sortedByDescending { it.entries }.take(MOST_KINDS)
    return if (top.isEmpty()) null else Kinds(top, signature(entries))
}

private fun signature(entries: List<LocalEntry>): Signature? {
    val pairs =
        entries
            .filter { it.entry.kinds.size == 2 }
            .groupingBy { it.entry.kinds.sorted() }
            .eachCount()
    val (kinds, count) =
        pairs.entries
            .sortedWith(
                compareByDescending<Map.Entry<List<EntryKind>, Int>> { it.value }
                    .thenBy { it.key.first() }
                    .thenBy { it.key.last() },
            ).firstOrNull()
            ?.toPair() ?: return null
    return if (count < 2) null else Signature(kinds.first(), kinds.last(), count)
}

private fun types(entries: List<LocalEntry>): Types? {
    val all = entries.mapNotNull { it.entry.stoolType }.groupingBy { it }.eachCount()
    if (all.isEmpty()) return null
    val counts = StoolType.entries.associateWith { all[it] ?: 0 }
    // The first of the largest, which is the one with the lower number.
    return Types(counts, most = StoolType.entries.maxBy { counts.getValue(it) })
}

private fun records(entries: List<LocalEntry>): Records {
    val timed = entries.filter { it.entry.minutes != null }
    val halves = entries.sumOf { it.entry.rating.halfPoints }
    val count = entries.size
    return Records(
        longest = timed.maxByOrNull { it.minutes() }?.sit(),
        fastest = timed.minByOrNull { it.minutes() }?.sit(),
        strangestHour =
            entries
                .filter { it.at.hour <= LAST_STRANGE_HOUR }
                .minByOrNull { kotlin.math.abs(it.at.hour * MINUTES_IN_AN_HOUR + it.at.minute - STRANGEST_MINUTE) }
                ?.sit(),
        // Halves up, in whole numbers so that nothing is rounded twice. A rating of 5 is 10 half points.
        averageTenths = (halves * TENTHS + count) / (2 * count),
        averageRating = Rating.closestTo((2 * halves + count) / (2 * count)),
    )
}

private fun LocalEntry.minutes(): Int = entry.minutes?.value ?: 0

private fun LocalEntry.sit() = Sit(entry.minutes?.value, at, entry.place)
