package com.konolin.idontknow.addons.boweltracker.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.uuid.Uuid

/** The entry form, for a new entry, or for the one with this [id]. */
data class EntryFormRoute(
    val id: Uuid? = null,
) : NavKey
