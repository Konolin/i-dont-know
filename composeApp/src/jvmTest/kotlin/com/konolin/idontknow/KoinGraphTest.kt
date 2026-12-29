package com.konolin.idontknow

import co.touchlab.kermit.LoggerConfig
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.storage.ProtectedFiles
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okio.Path
import okio.Path.Companion.toPath
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify
import kotlin.test.Test

class KoinGraphTest {
    /** What our modules create themselves, inside a definition, instead of asking Koin for it. */
    private val madeByHand = listOf(LoggerConfig::class, Path::class, CoroutineDispatcher::class)

    @OptIn(KoinExperimentalAPI::class)
    @Test // test-ok: verify() throws if a class needs something that no module provides
    fun `everything that Koin builds can be built`() {
        val files = ProtectedFiles("not-used".toPath(), Dispatchers.Unconfined)

        module { includes(shellModules(files, registeredAddons)) }
            .verify(extraTypes = listOf(Addon::class) + madeByHand)
    }
}
