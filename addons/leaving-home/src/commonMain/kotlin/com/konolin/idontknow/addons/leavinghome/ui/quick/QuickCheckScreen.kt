package com.konolin.idontknow.addons.leavinghome.ui.quick

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_delete_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_name
import com.konolin.idontknow.core.ui.AddonTopBar
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.uuid.Uuid

/** The quick action's screen: [check] of the next list, or its [collection] while it has nothing in it (AC-113). */
@Composable
internal fun QuickCheckScreen(
    onBack: () -> Unit,
    check: @Composable (listId: Uuid) -> Unit,
    collection: @Composable (listId: Uuid) -> Unit,
    viewModel: QuickCheckViewModel = koinViewModel(),
) {
    val target by viewModel.target.collectAsStateWithLifecycle()
    when (val found = target) {
        QuickTarget.Loading -> {}

        QuickTarget.Failed -> {
            Scaffold(topBar = { AddonTopBar(stringResource(Res.string.leaving_name), onBack) }) { padding ->
                Text(
                    stringResource(Res.string.leaving_load_failed),
                    Modifier.padding(padding).padding(MaterialTheme.spacing.screen),
                )
            }
        }

        is QuickTarget.Open -> {
            val snackbar = remember { SnackbarHostState() }
            LaunchedEffect(found.deleteFailed) {
                if (found.deleteFailed) {
                    snackbar.showSnackbar(getString(Res.string.leaving_delete_failed))
                    viewModel.deleteFailureShown()
                }
            }
            // The screen that opens is another one's, so the failure is said over it.
            Box(Modifier.fillMaxSize()) {
                if (found.isEmpty) collection(found.listId) else check(found.listId)
                SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).safeDrawingPadding())
            }
        }
    }
}
