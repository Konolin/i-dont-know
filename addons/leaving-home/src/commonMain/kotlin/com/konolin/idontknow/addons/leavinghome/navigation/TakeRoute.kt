package com.konolin.idontknow.addons.leavinghome.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.uuid.Uuid

/** The things to take with the list with this [listId]. */
data class TakeRoute(
    val listId: Uuid,
) : NavKey
