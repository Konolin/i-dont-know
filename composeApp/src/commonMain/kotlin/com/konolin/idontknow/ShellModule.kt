package com.konolin.idontknow

import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.domain.House
import com.konolin.idontknow.home.HomeViewModel
import com.konolin.idontknow.shell.ShellViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** The shell's own parts, for the [addons] of this version of the app. */
internal fun shellModule(addons: List<Addon>): Module =
    module {
        single { House(addons, get()) }
        viewModelOf(::ShellViewModel)
        viewModelOf(::HomeViewModel)
    }
