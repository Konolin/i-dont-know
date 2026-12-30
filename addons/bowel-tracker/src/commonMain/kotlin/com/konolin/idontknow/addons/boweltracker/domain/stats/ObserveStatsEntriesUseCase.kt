package com.konolin.idontknow.addons.boweltracker.domain.stats

import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** The entries the stats are about, newest first, and the user's places in the order they were added. */
data class StatsSource(
    val entries: List<BowelEntry>,
    val places: List<Place.Own>,
)

/**
 * What the stats are worked out from. It fails too while the places or the settings can't be read, because
 * the tabs need all three (AC-50).
 */
class ObserveStatsEntriesUseCase(
    private val entries: BowelEntryRepository,
    private val places: PlaceRepository,
    private val settings: BowelSettingsRepository,
) {
    operator fun invoke(): Flow<Outcome<StatsSource>> =
        combine(entries.entries, places.places, settings.settings) { all, own, stored ->
            when {
                all is Outcome.Failure -> all
                own is Outcome.Failure -> own
                stored is Outcome.Failure -> stored
                else -> Outcome.Success(StatsSource((all as Outcome.Success).value, (own as Outcome.Success).value))
            }
        }
}
