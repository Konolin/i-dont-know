package com.konolin.idontknow.menu

/** What the user can do in the menu. Each of these closes it. */
class MenuActions(
    val close: () -> Unit,
    /** The ground floor is 0. */
    val showFloor: (Int) -> Unit,
    val rearrange: () -> Unit,
    val openBackup: () -> Unit,
    val openPrivacy: () -> Unit,
    val openAbout: () -> Unit,
)
