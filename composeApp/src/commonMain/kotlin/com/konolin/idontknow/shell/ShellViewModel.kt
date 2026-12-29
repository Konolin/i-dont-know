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

    private val floor = MutableStateFlow<Int?>(null)

    val backStack: StateFlow<List<NavKey>> = screens.asStateFlow()
    val isQuickAddOpen: StateFlow<Boolean> = quickAdd.asStateFlow()

    /** The floor Home still has to scroll to, counted from the ground floor, which is 0. */
    val floorToShow: StateFlow<Int?> = floor.asStateFlow()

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

    /** Shows Home at [number] (AC-58). */
    fun showFloor(number: Int) {
        selectTab(Tab.HOME)
        floor.value = number
    }

    fun floorShown() {
        floor.value = null
    }

    /** Shows the rooms as a list, with only Home behind it: that is where the user sees the new order (AC-59). */
    fun rearrange() {
        selectTab(Tab.HOME)
        open(RearrangeRoute)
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
