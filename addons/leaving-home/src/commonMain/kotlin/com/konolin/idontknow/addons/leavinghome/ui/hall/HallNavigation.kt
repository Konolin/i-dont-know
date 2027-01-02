package com.konolin.idontknow.addons.leavinghome.ui.hall

import kotlin.uuid.Uuid

/** Where the hall leads. */
@Suppress("LongParameterList") // One way out for each thing in the hall.
internal class HallNavigation(
    val onBack: () -> Unit,
    val onOpenList: (listId: Uuid) -> Unit,
    /** The check screen of a list. */
    val onCheck: (listId: Uuid) -> Unit,
    val onAddItems: (listId: Uuid) -> Unit,
    val onTake: (listId: Uuid) -> Unit,
    val onHistory: () -> Unit,
    /** One of the earlier checks. */
    val onOpenCheck: (checkId: Uuid) -> Unit,
    val onSettings: () -> Unit,
)
