package com.konolin.idontknow

import androidx.compose.runtime.Composable
import com.konolin.idontknow.core.ui.AppTheme
import com.konolin.idontknow.domain.House
import com.konolin.idontknow.shell.AppShell
import org.koin.compose.KoinIsolatedContext
import org.koin.core.KoinApplication

/** The whole app, shared by Android and iOS. [shell] is what [startShell] built for this process. */
@Composable
fun App(shell: KoinApplication) {
    // Screens find their ViewModels in this Koin; there is no global one.
    KoinIsolatedContext(shell) {
        AppTheme { AppShell(shell.koin.get<House>().registered) }
    }
}
