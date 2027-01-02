package com.konolin.idontknow.addons.leavinghome.ui.check

import kotlin.uuid.Uuid

/** Where a check leads to. */
internal class CheckNavigation(
    val onBack: () -> Unit,
    val onTakeToday: () -> Unit,
    /** The check of another list, which hasn't ended. */
    val onOtherCheck: (listId: Uuid) -> Unit,
    /** The check is finished. */
    val onLeft: (stamped: Uuid?) -> Unit,
)
