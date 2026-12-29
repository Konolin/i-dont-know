package com.konolin.idontknow.addons.boweltracker.domain

import kotlinx.coroutines.flow.Flow

interface BowelSettingsRepository {
    /**
     * The settings now and after every change. After an [Outcome.Failure] it ends: collect it again to try again.
     */
    val settings: Flow<Outcome<BowelSettings>>

    /**
     * Stores what [edit] makes of the settings, and answers null when that is done. [edit] gets what is stored at that
     * moment, so two quick changes can't undo each other.
     */
    suspend fun change(edit: (BowelSettings) -> BowelSettings): BowelTrackerError?
}
