package com.konolin.idontknow.addons.leavinghome.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.uuid.Uuid

/** The check of the list with this [listId]. */
data class CheckRoute(
    val listId: Uuid,
) : NavKey
