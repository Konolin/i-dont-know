package com.konolin.idontknow.addons.leavinghome.di

import com.konolin.idontknow.addons.leavinghome.data.LeavingHomeAddonData
import com.konolin.idontknow.addons.leavinghome.data.LeavingHomeDatabase
import com.konolin.idontknow.addons.leavinghome.data.LeavingHomeDatabaseConstructor
import com.konolin.idontknow.addons.leavinghome.data.RoomCheckEndingRepository
import com.konolin.idontknow.addons.leavinghome.data.RoomCheckHistoryRepository
import com.konolin.idontknow.addons.leavinghome.data.RoomCheckRepository
import com.konolin.idontknow.addons.leavinghome.data.RoomItemRepository
import com.konolin.idontknow.addons.leavinghome.data.RoomListRepository
import com.konolin.idontknow.addons.leavinghome.data.RoomOwnThingRepository
import com.konolin.idontknow.addons.leavinghome.data.RoomSettingsRepository
import com.konolin.idontknow.addons.leavinghome.domain.CheckEndingRepository
import com.konolin.idontknow.addons.leavinghome.domain.CheckHistoryRepository
import com.konolin.idontknow.addons.leavinghome.domain.CheckRepository
import com.konolin.idontknow.addons.leavinghome.domain.ItemRepository
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.addons.leavinghome.domain.OwnThingRepository
import com.konolin.idontknow.addons.leavinghome.domain.SettingsRepository
import com.konolin.idontknow.addons.leavinghome.ui.check.CheckViewModel
import com.konolin.idontknow.addons.leavinghome.ui.check.LeaveViewModel
import com.konolin.idontknow.addons.leavinghome.ui.collection.CollectionViewModel
import com.konolin.idontknow.addons.leavinghome.ui.form.ItemFormViewModel
import com.konolin.idontknow.addons.leavinghome.ui.hall.HallViewModel
import com.konolin.idontknow.addons.leavinghome.ui.history.HistoryViewModel
import com.konolin.idontknow.addons.leavinghome.ui.list.ListViewModel
import com.konolin.idontknow.addons.leavinghome.ui.quick.QuickCheckViewModel
import com.konolin.idontknow.addons.leavinghome.ui.settings.SettingsViewModel
import com.konolin.idontknow.addons.leavinghome.ui.summary.SummaryViewModel
import com.konolin.idontknow.addons.leavinghome.ui.take.TakeViewModel
import com.konolin.idontknow.core.addonapi.AddonData
import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.addonDatabaseBuilder
import kotlinx.datetime.TimeZoneContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Everything Koin builds for the addon with this [id]. The clock and the log come from the shell. */
internal fun leavingHomeModule(id: AddonId): Module =
    module {
        single(named(id.value)) {
            AddonDatabaseHolder<LeavingHomeDatabase>(id, files = get()) { path ->
                addonDatabaseBuilder(path, LeavingHomeDatabaseConstructor::initialize)
            }
        }
        single<AddonData>(named(id.value)) {
            LeavingHomeAddonData(
                database = get(named(id.value)),
                clock = get(),
                currentTimeZone = TimeZoneContext.System::currentTimeZone,
                log = get(),
            )
        }
        single<ListRepository> { RoomListRepository(get(named(id.value)), clock = get(), log = get()) }
        single<ItemRepository> { RoomItemRepository(get(named(id.value)), clock = get(), log = get()) }
        single<OwnThingRepository> { RoomOwnThingRepository(get(named(id.value)), clock = get(), log = get()) }
        single<CheckRepository> {
            RoomCheckRepository(
                get(named(id.value)),
                clock = get(),
                currentTimeZone = TimeZoneContext.System::currentTimeZone,
                log = get(),
            )
        }
        single<CheckEndingRepository> {
            RoomCheckEndingRepository(
                get(named(id.value)),
                clock = get(),
                currentTimeZone = TimeZoneContext.System::currentTimeZone,
                log = get(),
            )
        }
        single<CheckHistoryRepository> { RoomCheckHistoryRepository(get(named(id.value)), clock = get(), log = get()) }
        single<SettingsRepository> { RoomSettingsRepository(get(named(id.value)), clock = get(), log = get()) }
        viewModelOf(::HallViewModel)
        viewModelOf(::SettingsViewModel)
        viewModelOf(::HistoryViewModel)
        viewModelOf(::QuickCheckViewModel)
        viewModel { parameters -> ListViewModel(parameters.get(), lists = get(), items = get()) }
        viewModel { parameters ->
            CollectionViewModel(
                parameters.get(),
                onlyToday = parameters.get(),
                lists = get(),
                ownThings = get(),
                items = get(),
            )
        }
        viewModel { parameters -> CheckViewModel(parameters.get(), lists = get(), checks = get()) }
        viewModel { parameters -> LeaveViewModel(parameters.get(), lists = get(), checks = get()) }
        viewModel { parameters -> SummaryViewModel(parameters.get(), lists = get(), history = get(), clock = get()) }
        viewModel { parameters -> TakeViewModel(parameters.get(), lists = get(), items = get()) }
        viewModel { parameters ->
            ItemFormViewModel(parameters.get(), parameters.get(), lists = get(), items = get(), ownThings = get())
        }
    }
