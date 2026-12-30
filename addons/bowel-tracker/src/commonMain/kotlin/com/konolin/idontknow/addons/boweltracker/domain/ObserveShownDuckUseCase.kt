package com.konolin.idontknow.addons.boweltracker.domain

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.datetime.TimeZone

/**
 * The duck on every screen that shows one: the chosen one, or Classic while there is no choice, the choice is locked or
 * it can't be read (AC-80, AC-81). Which ducks are unlocked is worked out on [worker].
 */
class ObserveShownDuckUseCase(
    private val entries: BowelEntryRepository,
    private val settings: BowelSettingsRepository,
    private val currentTimeZone: () -> TimeZone,
    private val worker: CoroutineDispatcher,
) {
    operator fun invoke(): Flow<Duck> =
        combine(settings.settings, entries.entries) { settings, entries ->
            val chosen = (settings as? Outcome.Success)?.value?.duck
            val stored = (entries as? Outcome.Success)?.value
            // The cabinet is only needed to tell whether a chosen duck is still there.
            if (chosen == null || stored == null) {
                Duck.CLASSIC
            } else {
                shownDuck(chosen, unlockedDucks(stored.size, Cabinet.of(stored, currentTimeZone())))
            }
        }.distinctUntilChanged()
            .flowOn(worker)
}
