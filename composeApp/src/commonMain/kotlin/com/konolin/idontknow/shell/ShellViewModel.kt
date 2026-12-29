package com.konolin.idontknow.shell

import androidx.lifecycle.ViewModel
import androidx.navigation3.runtime.NavKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Which screens are open, the visible one last. It survives turning the phone, but not the end of the process: the app
 * always starts on Home (AC-3).
 */
class ShellViewModel : ViewModel() {
    private val screens = MutableStateFlow<List<NavKey>>(listOf(HomeRoute))

    private val quickAdd = MutableStateFlow(false)

    val backStack: StateFlow<List<NavKey>> = screens.asStateFlow()
    val isQuickAddOpen: StateFlow<Boolean> = quickAdd.asStateFlow()

    /** Shows [tab] with only Home behind it, so that back shows Home and then leaves the app (AC-6). */
    fun selectTab(tab: Tab) {
        closeQuickAdd()
        screens.value = listOf(HomeRoute, tab.route).distinct()
    }

    /** Shows [route] on top of the current screen. A second tap on what opened it does nothing. */
    fun open(route: NavKey) {
        closeQuickAdd()
        screens.update { if (it.last() == route) it else it + route }
    }

    fun back() = screens.update { if (it.size > 1) it.dropLast(1) else it }

    /** Shows quick add over the current screen (AC-62). */
    fun openQuickAdd() {
        quickAdd.value = true
    }

    fun closeQuickAdd() {
        quickAdd.value = false
    }
}
