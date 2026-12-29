package com.konolin.idontknow.shell

/** What the user can do with the bars around the four screens of the bottom bar. */
class BarActions(
    val selectTab: (Tab) -> Unit,
    val openQuickAdd: () -> Unit,
    val openMenu: () -> Unit,
    val rearrange: () -> Unit,
)
