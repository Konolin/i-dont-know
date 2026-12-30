package com.konolin.idontknow.addons.leavinghome.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.uuid.Uuid

/**
 * The collection, to add things to the list with this [listId]. It opens on the things to take if [isTake], and what is
 * added to them is [onlyToday] if it was opened from there.
 */
data class CollectionRoute(
    val listId: Uuid,
    val isTake: Boolean = false,
    val onlyToday: Boolean = false,
) : NavKey
