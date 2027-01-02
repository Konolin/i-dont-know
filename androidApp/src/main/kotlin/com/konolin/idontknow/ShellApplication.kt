package com.konolin.idontknow

import android.app.Application
import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.location.androidLocationModule
import com.konolin.idontknow.core.notifications.BackgroundAddon
import com.konolin.idontknow.core.notifications.BackgroundKey
import com.konolin.idontknow.core.notifications.NotificationHost
import com.konolin.idontknow.core.notifications.androidNotificationsModule
import com.konolin.idontknow.core.storage.ProtectedFiles
import kotlinx.coroutines.Dispatchers
import okio.Path.Companion.toOkioPath
import org.koin.core.KoinApplication
import org.koin.core.qualifier.named

/** Starts the shell once per process, before any activity, receiver or service. */
class ShellApplication :
    Application(),
    NotificationHost {
    lateinit var shell: KoinApplication
        private set

    override fun onCreate() {
        super.onCreate()
        val files = ProtectedFiles(root = filesDir.toOkioPath() / "app", io = Dispatchers.IO)
        shell =
            startShell(
                files,
                location = androidLocationModule(this),
                notifications = androidNotificationsModule(this, R.drawable.ic_notification),
            )
        logCrashes(shell.koin.get())
    }

    override fun backgroundAddon(id: AddonId): BackgroundAddon? = shell.koin.getOrNull(named(id.value))

    // No addon sets alarms or shows notifications yet. The shell answers these two from 004 T11 on.
    override suspend fun rescheduleAll() = Unit

    override fun opened(key: BackgroundKey) = Unit
}
