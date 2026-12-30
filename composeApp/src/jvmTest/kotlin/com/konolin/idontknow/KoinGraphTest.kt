package com.konolin.idontknow

import co.touchlab.kermit.LoggerConfig
import com.konolin.idontknow.addons.addontemplate.AddonTemplateAddon
import com.konolin.idontknow.addons.leavinghome.ui.form.FormTarget
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.storage.ProtectedFiles
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okio.Path
import okio.Path.Companion.toPath
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify
import kotlin.test.Test
import kotlin.uuid.Uuid

class KoinGraphTest {
    /** What our modules create themselves, inside a definition, instead of asking Koin for it. */
    private val madeByHand =
        listOf(
            LoggerConfig::class,
            Path::class,
            CoroutineDispatcher::class,
            // Whether a screen adds things only for today: passed when it is opened.
            Boolean::class,
            // An addon's database holder: whose it is, and the function that makes Room's builder.
            AddonId::class,
            Function1::class,
            // A screen's time zone: asked of the phone each time, so it is a function too.
            Function0::class,
            // What a screen is opened with, such as the entry to show: its route passes it in.
            Uuid::class,
            // The same for leaving home's item form: what it was opened for.
            FormTarget::class,
        )

    @OptIn(KoinExperimentalAPI::class)
    @Test // test-ok: verify() throws if a class needs something that no module provides
    fun `everything that Koin builds can be built`() {
        val files = ProtectedFiles("not-used".toPath(), Dispatchers.Unconfined)

        // The template too: an addon made from it has to pass here as it is.
        module { includes(shellModules(files, registeredAddons + AddonTemplateAddon())) }
            .verify(extraTypes = listOf(Addon::class) + madeByHand)
    }
}
