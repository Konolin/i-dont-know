package com.konolin.idontknow.addons.boweltracker.domain

import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

/** The places the user added. */
interface PlaceRepository {
    /**
     * All of them now and after every change, in the order they were added. After an [Outcome.Failure] it ends: collect
     * it again to try again.
     */
    val places: Flow<Outcome<List<Place.Own>>>

    /** Stores a new place, unless another one or one of [builtInNames] is called the same. */
    suspend fun add(
        name: PlaceName,
        builtInNames: Collection<String>,
    ): Outcome<Place.Own>

    /** Changes the name, which shows on all entries of the place. Answers null when it is stored. */
    suspend fun rename(
        id: Uuid,
        name: PlaceName,
        builtInNames: Collection<String>,
    ): BowelTrackerError?

    /** Takes the place off its entries and deletes it (AC-108). Answers null when it is gone. */
    suspend fun delete(id: Uuid): BowelTrackerError?
}
