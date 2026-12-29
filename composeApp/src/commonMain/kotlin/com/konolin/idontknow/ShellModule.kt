package com.konolin.idontknow

import com.konolin.idontknow.catalog.AddonsViewModel
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.domain.AddonDataSource
import com.konolin.idontknow.domain.DoneToday
import com.konolin.idontknow.domain.Exporter
import com.konolin.idontknow.domain.House
import com.konolin.idontknow.export.ExportOutcomeViewModel
import com.konolin.idontknow.export.ExportViewModel
import com.konolin.idontknow.home.HomeViewModel
import com.konolin.idontknow.menu.MenuViewModel
import com.konolin.idontknow.quickadd.QuickAddViewModel
import com.konolin.idontknow.rearrange.RearrangeViewModel
import com.konolin.idontknow.shell.ShellViewModel
import com.konolin.idontknow.today.TodayViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module
import kotlin.time.Clock

/** The shell's own parts, for the [addons] of this version of the app. */
internal fun shellModule(
    addons: List<Addon>,
    clock: Clock,
): Module =
    module {
        // The addons read the time from here too.
        single<Clock> { clock }
        single<AddonDataSource> { AddonDataSource { addon -> get(named(addon.id.value)) } }
        single { House(addons, get(), get(), get()) }
        singleOf(::Exporter)
        // One for each screen that shows it.
        factoryOf(::DoneToday)
        viewModelOf(::ShellViewModel)
        viewModelOf(::HomeViewModel)
        viewModelOf(::TodayViewModel)
        viewModelOf(::QuickAddViewModel)
        viewModelOf(::AddonsViewModel)
        viewModelOf(::ExportViewModel)
        viewModelOf(::MenuViewModel)
        viewModelOf(::RearrangeViewModel)
        viewModelOf(::ExportOutcomeViewModel)
    }
