package com.konolin.idontknow.addons.boweltracker.domain.stats

import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.PlaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * The entries the stats are about, newest first. They fail too while the places or the settings can't be read, because
 * the tabs need all three (AC-50).
 */
class ObserveStatsEntriesUseCase(
    private val entries: BowelEntryRepository,
    private val places: PlaceRepository,
    private val settings: BowelSettingsRepository,
) {
    operator fun invoke(): Flow<Outcome<List<BowelEntry>>> =
        combine(entries.entries, places.places, settings.settings) { all, own, stored ->
            when {
                own is Outcome.Failure -> own
                stored is Outcome.Failure -> stored
                else -> all
            }
        }
}
