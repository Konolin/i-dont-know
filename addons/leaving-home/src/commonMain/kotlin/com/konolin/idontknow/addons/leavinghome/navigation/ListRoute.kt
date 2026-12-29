package com.konolin.idontknow.addons.leavinghome.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.uuid.Uuid

/** The list with this [id]. */
data class ListRoute(
    val id: Uuid,
) : NavKey
