package com.konolin.idontknow.domain

import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.addonapi.TodayStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.update

/**
 * What the added addons say about today, for one screen that shows it. The addons don't tell when that changes, so the
 * screen calls [askAgain] each time the user comes to it (AC-53).
 *
 * The answers are as private as the addon's own data: they are only kept in memory and never logged.
 */
class DoneToday(
    house: House,
    data: AddonDataSource,
) {
    private val asks = MutableStateFlow(0)

    /** The rooms with the answer of each addon in them, once every addon has answered. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val answers: Flow<Answers> =
        combine(house.rooms, asks) { rooms, _ -> rooms }.mapLatest { rooms ->
            val addons = (rooms as? Rooms.Loaded)?.addons.orEmpty()
            Answers(rooms, addons.associate { it.id to data.of(it).today() })
        }

    fun askAgain() = asks.update { it + 1 }

    data class Answers(
        val rooms: Rooms,
        /** For every addon in [rooms]. */
        val statuses: Map<AddonId, TodayStatus>,
    )
}
