package com.konolin.idontknow.export

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.domain.ExportState
import com.konolin.idontknow.domain.Exporter
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.export_done
import com.konolin.idontknow.resources.export_failed
import com.konolin.idontknow.resources.export_too_large
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

/**
 * Tells how the last export ended, on whatever screen the user is by then. After Android has stopped the app behind the
 * save dialog that is Home (AC-33).
 */
@Composable
fun ExportOutcomeSnackbar(
    modifier: Modifier = Modifier,
    viewModel: ExportOutcomeViewModel = koinViewModel(),
) {
    val export by viewModel.export.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(export) {
        val outcome = export as? ExportState.Outcome ?: return@LaunchedEffect
        snackbar.showSnackbar(getString(outcome.message))
        viewModel.outcomeShown()
    }
    SnackbarHost(snackbar, modifier)
}

private val ExportState.Outcome.message
    get() =
        when (this) {
            ExportState.Outcome.SAVED -> Res.string.export_done
            ExportState.Outcome.FAILED -> Res.string.export_failed
            ExportState.Outcome.TOO_LARGE -> Res.string.export_too_large
        }

/** Lives as long as the app is on the screen, not only while an export is. */
class ExportOutcomeViewModel(
    private val exporter: Exporter,
) : ViewModel() {
    val export: StateFlow<ExportState> = exporter.state

    init {
        viewModelScope.launch { exporter.watchLostSaves() }
    }

    fun outcomeShown() = exporter.outcomeShown()
}
