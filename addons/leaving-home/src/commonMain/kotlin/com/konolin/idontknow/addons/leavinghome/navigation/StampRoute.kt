package com.konolin.idontknow.addons.leavinghome.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.uuid.Uuid

/** The stamp of the day that the check with this [checkId] got. */
data class StampRoute(
    val checkId: Uuid,
) : NavKey
