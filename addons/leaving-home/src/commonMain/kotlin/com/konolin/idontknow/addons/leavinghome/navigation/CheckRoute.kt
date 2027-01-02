package com.konolin.idontknow.addons.leavinghome.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.uuid.Uuid

/** Where a check was opened from, which is where leaving has to get back from. */
enum class CheckOrigin {
    /** The sign on the door or the summary: the hall lies under the check. */
    HALL,

    /** A list, which lies on the hall. */
    LIST,

    /** The quick action: there may be no hall under the check. */
    OUTSIDE,
}

/** The check of the list with this [listId]. */
data class CheckRoute(
    val listId: Uuid,
    val origin: CheckOrigin = CheckOrigin.LIST,
) : NavKey
