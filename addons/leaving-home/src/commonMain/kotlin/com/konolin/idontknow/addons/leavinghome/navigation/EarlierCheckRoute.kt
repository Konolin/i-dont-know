package com.konolin.idontknow.addons.leavinghome.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.uuid.Uuid

/** The summary of an earlier check, the one with this [checkId]. */
data class EarlierCheckRoute(
    val checkId: Uuid,
) : NavKey
