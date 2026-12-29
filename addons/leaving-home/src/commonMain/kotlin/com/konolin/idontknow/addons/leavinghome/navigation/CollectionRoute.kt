package com.konolin.idontknow.addons.leavinghome.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.uuid.Uuid

/** The collection, to add things to the list with this [listId]. */
data class CollectionRoute(
    val listId: Uuid,
) : NavKey
