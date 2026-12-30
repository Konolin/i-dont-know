package com.konolin.idontknow.addons.boweltracker.domain

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlin.uuid.Uuid

// Which trophies the entries make, and when each one was completed (AC-65, AC-68).

private const val HALF_POINTS_OF_1 = 2
private const val HALF_POINTS_OF_2_5 = 5
private const val HALF_POINTS_OF_4 = 8
private const val HALF_POINTS_OF_4_5 = 9

private const val VISITS_FOR_A_SPEEDRUN = 5
private const val VISITS_FOR_A_SLOW_LEARNER = 5
private const val VISITS_ON_THE_CLOCK = 10
private const val ALL_RATINGS = 11
private const val ZONES_FOR_A_FLYER = 2

private const val EARLY_HOUR = 2
private const val LATE_HOUR = 3

private const val ON_THE_SHELF = 4

/** How far a condition that counts is, such as 3 of 5 (AC-67). */
data class Progress(
    val have: Int,
    val needed: Int,
)

/** A found trophy, and the entry at which its condition was first met. */
data class Completion(
    val trophy: Trophy,
    val entry: Uuid,
    /** On the clock of the zone that entry was logged in. */
    val at: LocalDateTime,
)

/** What a new entry brought. */
sealed interface Brought

/** At least one trophy, and the ducks that came with it (AC-74). */
data class NewTrophies(
    /** The rarest of them. */
    val best: Trophy,
    val others: List<Trophy>,
    /** How many are found with it. */
    val number: Int,
    /** In the order of the collection. */
    val ducks: List<Duck> = emptyList(),
) : Brought

/** A duck that moved in by the number of [entries], without a trophy (AC-75). */
data class NewDuck(
    val duck: Duck,
    val entries: Int,
) : Brought

/** The trophies that the entries make now. */
data class Cabinet(
    /** In the order they were completed, those of one entry in the order of AC-65. */
    val completions: List<Completion>,
    /** For the trophies whose condition counts. */
    val progress: Map<Trophy, Progress>,
) {
    private val byTrophy = completions.associateBy { it.trophy }

    val found: Int get() = completions.size

    /** Null while [trophy] isn't found. */
    fun completion(trophy: Trophy): Completion? = byTrophy[trophy]

    /** The four completed last, the latest at the end (AC-73). */
    val shelf: List<Trophy> get() = completions.takeLast(ON_THE_SHELF).map { it.trophy }

    /** The trophies that are found here and weren't in [before], the rarest first, then in the order of AC-65. */
    fun newSince(before: Cabinet): List<Trophy> =
        completions
            .map { it.trophy }
            .filter { before.completion(it) == null }
            .sortedWith(compareByDescending<Trophy> { it.rarity }.thenBy { it })

    companion object {
        /** What the entry with [id] brought: what [entries] unlock and wouldn't without it. */
        fun broughtBy(
            id: Uuid,
            entries: List<BowelEntry>,
            deviceTimeZone: TimeZone,
        ): Brought? {
            val now = of(entries, deviceTimeZone)
            val others = entries.filterNot { it.id == id }
            val before = of(others, deviceTimeZone)
            val trophies = now.newSince(before)
            val ducks = (unlockedDucks(entries.size, now) - unlockedDucks(others.size, before)).sorted()
            val best = trophies.firstOrNull()
            return if (best != null) {
                NewTrophies(best, trophies.drop(1), now.found, ducks)
            } else {
                // Without a new trophy only the number of entries can have brought a duck.
                ducks.firstOrNull()?.let { duck -> duck.entriesNeeded?.let { NewDuck(duck, it) } }
            }
        }

        /** [deviceTimeZone] is only for an entry whose own zone this phone doesn't know. */
        fun of(
            entries: List<BowelEntry>,
            deviceTimeZone: TimeZone,
        ): Cabinet {
            // The order of AC-68: by the time of the entry, and by when it was saved if two are equal.
            val inTime =
                entries
                    .sortedWith(compareBy<BowelEntry> { it.occurredAt }.thenBy { it.createdAt })
                    .map { Timed(it, it.localDateTime(deviceTimeZone)) }
            val completions =
                Trophy.entries
                    .mapNotNull { trophy ->
                        completedAt(trophy, inTime)?.let { index -> index to trophy }
                    }
                    // Sorting keeps the order of AC-65 for the trophies of one entry.
                    .sortedBy { it.first }
                    .map { (index, trophy) -> Completion(trophy, inTime[index].entry.id, inTime[index].at) }
            return Cabinet(completions, progress(inTime))
        }
    }
}

private data class Timed(
    val entry: BowelEntry,
    val at: LocalDateTime,
) {
    val halves: Int get() = entry.rating.halfPoints

    fun has(kind: EntryKind): Boolean = kind in entry.kinds

    fun isAt(tag: PlaceTag): Boolean = (entry.place as? Place.BuiltIn)?.tag == tag
}

/** The position in [entries] at which [trophy] is first met, or null. */
@Suppress("CyclomaticComplexMethod") // One short line for each trophy of the table in AC-65.
private fun completedAt(
    trophy: Trophy,
    entries: List<Timed>,
): Int? =
    when (trophy) {
        Trophy.GHOST_WIPE -> entries.first { it.halves == Rating.FULL.halfPoints }
        Trophy.PERFECTLY_MID -> entries.first { it.halves == HALF_POINTS_OF_2_5 }
        Trophy.COMEBACK -> entries.second { a, b -> a.halves <= HALF_POINTS_OF_1 && b.halves >= HALF_POINTS_OF_4_5 }
        Trophy.PLOT_TWIST -> entries.second { a, b -> a.halves >= HALF_POINTS_OF_4_5 && b.halves <= HALF_POINTS_OF_1 }
        Trophy.ROCK_BOTTOM -> entries.first { it.halves == 0 }
        Trophy.COMPLETIONIST -> entries.firstWithDifferent(ALL_RATINGS) { it.halves }
        Trophy.SPEEDRUN -> entries.nth(VISITS_FOR_A_SPEEDRUN) { it.has(EntryKind.QUICK) }
        Trophy.SIDE_QUEST -> entries.first { it.has(EntryKind.LONG) }
        Trophy.SEQUEL -> entries.first { it.has(EntryKind.ROUND_TWO) }
        Trophy.NOTHING_BURGER -> entries.first { it.has(EntryKind.FALSE_ALARM) }
        Trophy.SLOW_LEARNER -> entries.nth(VISITS_FOR_A_SLOW_LEARNER) { it.has(EntryKind.SPICY) }
        Trophy.CLUTCH -> entries.first { it.has(EntryKind.EMERGENCY) && it.halves >= HALF_POINTS_OF_4 }
        Trophy.AWAY_GAME -> entries.first { it.isAt(PlaceTag.FRIENDS_HOME) }
        Trophy.ON_THE_CLOCK -> entries.nth(VISITS_ON_THE_CLOCK) { it.isAt(PlaceTag.WORK) }
        Trophy.QUICK_SYNC -> entries.first { it.has(EntryKind.LONG) && it.isAt(PlaceTag.WORK) }
        Trophy.THREE_AM -> entries.first { it.at.hour in EARLY_HOUR..LATE_HOUR }
        Trophy.FREQUENT_FLYER -> entries.firstWithDifferent(ZONES_FOR_A_FLYER) { it.entry.timeZoneId }
        Trophy.SAME_ME -> entries.first { it.at.month == Month.JANUARY && it.at.day == 1 }
    }

private fun progress(entries: List<Timed>): Map<Trophy, Progress> {
    fun progress(
        have: Int,
        needed: Int,
    ) = Progress(have.coerceAtMost(needed), needed)

    return mapOf(
        Trophy.COMPLETIONIST to progress(entries.map { it.halves }.distinct().size, ALL_RATINGS),
        Trophy.SPEEDRUN to progress(entries.count { it.has(EntryKind.QUICK) }, VISITS_FOR_A_SPEEDRUN),
        Trophy.SLOW_LEARNER to progress(entries.count { it.has(EntryKind.SPICY) }, VISITS_FOR_A_SLOW_LEARNER),
        Trophy.ON_THE_CLOCK to progress(entries.count { it.isAt(PlaceTag.WORK) }, VISITS_ON_THE_CLOCK),
        Trophy.FREQUENT_FLYER to progress(entries.map { it.entry.timeZoneId }.distinct().size, ZONES_FOR_A_FLYER),
    )
}

private fun List<Timed>.first(met: (Timed) -> Boolean): Int? = nth(1, met)

/** The position of the [count]th entry that is [met]. */
private fun List<Timed>.nth(
    count: Int,
    met: (Timed) -> Boolean,
): Int? = indices.filter { met(this[it]) }.getOrNull(count - 1)

/** The position of the later of the first two neighbours that are [met]. */
private fun List<Timed>.second(met: (Timed, Timed) -> Boolean): Int? =
    (1 until size).firstOrNull { met(this[it - 1], this[it]) }

/** The position at which there are [count] different values of [of]. */
private fun <T> List<Timed>.firstWithDifferent(
    count: Int,
    of: (Timed) -> T,
): Int? {
    val seen = mutableSetOf<T>()
    val index = indexOfFirst { seen.add(of(it)) && seen.size == count }
    return index.takeIf { it >= 0 }
}
