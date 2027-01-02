package com.konolin.idontknow.addons.boweltracker.di

import com.konolin.idontknow.addons.boweltracker.data.BowelTrackerAddonData
import com.konolin.idontknow.addons.boweltracker.data.BowelTrackerDatabase
import com.konolin.idontknow.addons.boweltracker.data.BowelTrackerDatabaseConstructor
import com.konolin.idontknow.addons.boweltracker.data.RoomBowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.data.RoomBowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.data.RoomPlaceRepository
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.ObserveShownDuckUseCase
import com.konolin.idontknow.addons.boweltracker.domain.PlaceRepository
import com.konolin.idontknow.addons.boweltracker.domain.stats.ObserveStatsEntriesUseCase
import com.konolin.idontknow.addons.boweltracker.ui.bathroom.BathroomViewModel
import com.konolin.idontknow.addons.boweltracker.ui.detail.EntryDetailViewModel
import com.konolin.idontknow.addons.boweltracker.ui.ducks.DucksViewModel
import com.konolin.idontknow.addons.boweltracker.ui.form.EntryFormViewModel
import com.konolin.idontknow.addons.boweltracker.ui.list.EntryListViewModel
import com.konolin.idontknow.addons.boweltracker.ui.place.PlaceDialogViewModel
import com.konolin.idontknow.addons.boweltracker.ui.settings.BowelSettingsViewModel
import com.konolin.idontknow.addons.boweltracker.ui.stats.StatsViewModel
import com.konolin.idontknow.addons.boweltracker.ui.trophies.TrophiesViewModel
import com.konolin.idontknow.core.addonapi.AddonData
import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.addonDatabaseBuilder
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.datetime.TimeZoneContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * Everything Koin builds for the addon with this [id]. The clock and the log come from the shell. Work that takes a
 * while is done on [worker].
 */
internal fun bowelTrackerModule(
    id: AddonId,
    worker: CoroutineDispatcher,
): Module =
    module {
        single(named(id.value)) {
            AddonDatabaseHolder<BowelTrackerDatabase>(id, files = get()) { path ->
                addonDatabaseBuilder(path, BowelTrackerDatabaseConstructor::initialize)
            }
        }
        single<AddonData>(named(id.value)) {
            BowelTrackerAddonData(
                database = get(named(id.value)),
                clock = get(),
                currentTimeZone = TimeZoneContext.System::currentTimeZone,
                log = get(),
            )
        }
        single<BowelEntryRepository> { RoomBowelEntryRepository(get(named(id.value)), clock = get(), log = get()) }
        factory {
            ObserveShownDuckUseCase(
                entries = get(),
                settings = get(),
                currentTimeZone = TimeZoneContext.System::currentTimeZone,
                worker = worker,
            )
        }
        factory { ObserveStatsEntriesUseCase(entries = get(), places = get(), settings = get()) }
        single<PlaceRepository> { RoomPlaceRepository(get(named(id.value)), clock = get(), log = get()) }
        single<BowelSettingsRepository> {
            RoomBowelSettingsRepository(get(named(id.value)), clock = get(), log = get())
        }

        screens(worker)
        collections(worker)
    }

/** The view model of each screen. */
private fun Module.screens(worker: CoroutineDispatcher) {
    viewModel {
        BathroomViewModel(
            repository = get(),
            settings = get(),
            worker = worker,
            observeShownDuck = get(),
            clock = get(),
            currentTimeZone = TimeZoneContext.System::currentTimeZone,
        )
    }
    viewModel { EntryListViewModel(repository = get(), clock = get(), TimeZoneContext.System::currentTimeZone) }
    viewModel { PlaceDialogViewModel(repository = get()) }
    viewModel {
        StatsViewModel(
            observeEntries = get(),
            observeShownDuck = get(),
            clock = get(),
            currentTimeZone = TimeZoneContext.System::currentTimeZone,
            worker = worker,
        )
    }
    viewModel { BowelSettingsViewModel(settings = get(), places = get(), entries = get()) }
    viewModel { parameters ->
        EntryFormViewModel(
            id = parameters.getOrNull(),
            repository = get(),
            places = get(),
            settings = get(),
            observeShownDuck = get(),
            clock = get(),
            currentTimeZone = TimeZoneContext.System::currentTimeZone,
            worker = worker,
            locationProvider = get(),
        )
    }
    viewModel { parameters ->
        EntryDetailViewModel(
            id = parameters.get(),
            repository = get(),
            observeShownDuck = get(),
            clock = get(),
            currentTimeZone = TimeZoneContext.System::currentTimeZone,
        )
    }
}

/** The view models of the trophies and the ducks. */
private fun Module.collections(worker: CoroutineDispatcher) {
    viewModel {
        TrophiesViewModel(
            repository = get(),
            clock = get(),
            currentTimeZone = TimeZoneContext.System::currentTimeZone,
            worker = worker,
        )
    }
    viewModel {
        DucksViewModel(
            entries = get(),
            settings = get(),
            currentTimeZone = TimeZoneContext.System::currentTimeZone,
            worker = worker,
        )
    }
}
