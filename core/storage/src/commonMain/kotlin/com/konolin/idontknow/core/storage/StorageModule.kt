package com.konolin.idontknow.core.storage

import kotlinx.coroutines.CoroutineDispatcher
import org.koin.core.module.Module
import org.koin.dsl.module

/** Binds the app's storage under [files]. [io] runs reads and writes of small files. */
public fun storageModule(
    files: ProtectedFiles,
    io: CoroutineDispatcher,
): Module =
    module {
        single { files }
        single { AddedAddonsRepository(files = get(), io = io, log = get()) }
    }
