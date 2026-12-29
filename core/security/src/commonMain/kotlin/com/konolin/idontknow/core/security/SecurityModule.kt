package com.konolin.idontknow.core.security

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.Module
import org.koin.dsl.module

/** Binds [ExportCipher], which works on [dispatcher]. */
public fun securityModule(
    dispatcher: CoroutineDispatcher = Dispatchers.Default, // smell-ok: injected here, and tests pass their own
): Module =
    module {
        single<ExportCipher> { AesExportCipher(dispatcher, log = get()) }
    }
