package com.konolin.idontknow

import android.app.Application
import org.koin.core.KoinApplication

/** Starts the shell once per process, before any activity. */
class ShellApplication : Application() {
    lateinit var shell: KoinApplication
        private set

    override fun onCreate() {
        super.onCreate()
        shell = startShell()
    }
}
