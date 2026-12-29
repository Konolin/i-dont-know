package com.konolin.idontknow.shell

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.konolin.idontknow.domain.HouseChange
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.addons_change_failed
import com.konolin.idontknow.resources.remove_delete_failed
import org.jetbrains.compose.resources.getString

/** Says in [snackbar] once what went wrong with the last change of the house, and then calls [onTold]. */
@Composable
fun HouseFailure(
    failure: HouseChange.Failure?,
    snackbar: SnackbarHostState,
    onTold: () -> Unit,
) {
    LaunchedEffect(failure) {
        if (failure == null) return@LaunchedEffect
        snackbar.showSnackbar(getString(failure.message))
        onTold()
    }
}

private val HouseChange.Failure.message
    get() =
        when (this) {
            HouseChange.NotSaved -> Res.string.addons_change_failed
            HouseChange.DataNotDeleted -> Res.string.remove_delete_failed
        }
