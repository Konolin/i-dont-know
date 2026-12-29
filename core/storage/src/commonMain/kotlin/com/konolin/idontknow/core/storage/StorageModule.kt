package com.konolin.idontknow.core.storage

import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module

/** Binds the app's storage under [files]. */
public fun storageModule(files: ProtectedFiles): Module =
    module {
        single { files }
        single { AddedAddonsRepository(files = get(), log = get()) }
        single { TemporaryExports(files = get(), log = get()) }
        single { DialogFileSaver(files = get(), log = get()) } bind UserFileSaver::class
    }
