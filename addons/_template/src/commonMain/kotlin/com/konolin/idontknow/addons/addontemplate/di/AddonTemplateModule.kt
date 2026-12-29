package com.konolin.idontknow.addons.addontemplate.di

import com.konolin.idontknow.addons.addontemplate.data.AddonTemplateAddonData
import com.konolin.idontknow.addons.addontemplate.data.AddonTemplateDatabase
import com.konolin.idontknow.addons.addontemplate.data.AddonTemplateDatabaseConstructor
import com.konolin.idontknow.addons.addontemplate.data.RoomNoteRepository
import com.konolin.idontknow.addons.addontemplate.domain.NoteRepository
import com.konolin.idontknow.addons.addontemplate.ui.notelist.NoteListViewModel
import com.konolin.idontknow.core.addonapi.AddonData
import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.addonDatabaseBuilder
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Everything Koin builds for the addon with this [id]. The clock and the log come from the shell. */
internal fun addonTemplateModule(id: AddonId): Module =
    module {
        single(named(id.value)) {
            AddonDatabaseHolder<AddonTemplateDatabase>(id, files = get()) { path ->
                addonDatabaseBuilder(path, AddonTemplateDatabaseConstructor::initialize)
            }
        }
        single<AddonData>(named(id.value)) { AddonTemplateAddonData(get(named(id.value)), clock = get(), log = get()) }
        single<NoteRepository> { RoomNoteRepository(get(named(id.value)), clock = get(), log = get()) }
        viewModelOf(::NoteListViewModel)
    }
