package com.konolin.idontknow.addons.leavinghome.navigation

import androidx.navigation3.runtime.NavKey
import com.konolin.idontknow.addons.leavinghome.ui.form.FormTarget
import kotlin.uuid.Uuid

/** The item form, opened from the list with this [listId] or from its collection. */
data class ItemFormRoute(
    val listId: Uuid,
    val target: FormTarget,
) : NavKey
