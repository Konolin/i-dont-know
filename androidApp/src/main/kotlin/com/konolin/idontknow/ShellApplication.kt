package com.konolin.idontknow

import android.app.Application
import com.konolin.idontknow.core.storage.ProtectedFiles
import kotlinx.coroutines.Dispatchers
import okio.Path.Companion.toOkioPath
import org.koin.core.KoinApplication

/** Starts the shell once per process, before any activity. */
class ShellApplication : Application() {
    lateinit var shell: KoinApplication
        private set

    override fun onCreate() {
        super.onCreate()
        shell = startShell(files = ProtectedFiles(filesDir.toOkioPath() / "app"), io = Dispatchers.IO)
        logCrashes(shell.koin.get())
    }
}
