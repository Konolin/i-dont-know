package com.konolin.idontknow.addons.boweltracker.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.uuid.Uuid

/** The entry with this [id]. */
data class EntryDetailRoute(
    val id: Uuid,
) : NavKey
