package com.konolin.idontknow.addons.boweltracker.domain.stats

import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.domain.TimeOfDay
import com.konolin.idontknow.addons.boweltracker.domain.isSameAs

private const val VISITS_FOR_A_RANK = 3
private const val TENTHS = 10

/** A tier, with the average it starts at, in quarters of a point (AC-112). */
enum class Tier(
    val fromQuarters: Int,
) {
    S(fromQuarters = 18),
    A(fromQuarters = 15),
    B(fromQuarters = 12),
    C(fromQuarters = 8),
    D(fromQuarters = 4),
    F(fromQuarters = 0),
}

/** A place with entries, and what is told about it (AC-112, AC-113). */
data class RatedPlace(
    val place: Place,
    val visits: Int,
    /** The ratings of all visits added up, in half points. */
    val halfPoints: Int,
    /** The average minutes of the visits that have them, halves up. */
    val minutes: Int?,
    /** The kind most visits have, or null if none has a kind. */
    val kind: EntryKind?,
    /** The time of day most visits have. */
    val time: TimeOfDay,
) {
    /** Null with too few visits for a rank. */
    val tier: Tier? =
        if (visits < VISITS_FOR_A_RANK) {
            null
        } else {
            // The average in points is halfPoints / (2 × visits), so nothing is rounded before it is compared.
            Tier.entries.first { 2L * halfPoints >= it.fromQuarters.toLong() * visits }
        }

    /** The average out of 5 in tenths, halves up. */
    val averageTenths: Int get() = (halfPoints * TENTHS + visits) / (2 * visits)
}

/** The places that have entries, by how their visits were rated. */
data class TierList(
    /** Every tier, also an empty one, the highest first. */
    val tiers: Map<Tier, List<RatedPlace>>,
    /** Those with too few visits for a rank. */
    val unranked: List<RatedPlace>,
) {
    /** All of them, in the order they are shown. */
    val places: List<RatedPlace> get() = tiers.values.flatten() + unranked

    /** The one that [place] names, or the first one without it. Null if no entry has a place. */
    fun shown(place: Place?): RatedPlace? {
        val all = places
        return all.firstOrNull { place != null && it.place.isSameAs(place) } ?: all.firstOrNull()
    }

    companion object {
        /** [own] is the user's places in the order they were added. */
        fun of(
            entries: List<LocalEntry>,
            own: List<Place.Own>,
        ): TierList {
            // The order of AC-19, which sorting keeps for places that are equal.
            val places = PlaceTag.entries.map { Place.BuiltIn(it) } + own
            val visited =
                places.mapNotNull { place ->
                    val visits = entries.filter { it.entry.place?.isSameAs(place) == true }
                    if (visits.isEmpty()) null else rated(place, visits)
                }
            val (ranked, unranked) = visited.partition { it.tier != null }
            val best = ranked.sortedWith(::higherAverageThenMoreVisits)
            return TierList(
                tiers = Tier.entries.associateWith { tier -> best.filter { it.tier == tier } },
                unranked = unranked.sortedByDescending { it.visits },
            )
        }
    }
}

private fun higherAverageThenMoreVisits(
    first: RatedPlace,
    second: RatedPlace,
): Int {
    // first/visits against second/visits, without dividing.
    val average =
        (second.halfPoints.toLong() * first.visits).compareTo(first.halfPoints.toLong() * second.visits)
    return if (average != 0) average else second.visits.compareTo(first.visits)
}

private fun rated(
    place: Place,
    visits: List<LocalEntry>,
): RatedPlace {
    val minutes = visits.mapNotNull { it.entry.minutes?.value }
    val kinds = EntryKind.entries.associateWith { kind -> visits.count { kind in it.entry.kinds } }
    val times = visits.groupingBy { TimeOfDay.of(it.at.time) }.eachCount()
    return RatedPlace(
        place = place,
        visits = visits.size,
        halfPoints = visits.sumOf { it.entry.rating.halfPoints },
        minutes = if (minutes.isEmpty()) null else (minutes.sum() * 2 + minutes.size) / (2 * minutes.size),
        // The first of the largest: kinds in the order of AC-62, times in the order of AC-3.
        kind =
            kinds.entries
                .filter { it.value > 0 }
                .maxByOrNull { it.value }
                ?.key,
        time = TimeOfDay.entries.maxBy { times[it] ?: 0 },
    )
}
