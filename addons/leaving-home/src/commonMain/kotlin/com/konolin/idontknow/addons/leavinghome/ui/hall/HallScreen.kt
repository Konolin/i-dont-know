package com.konolin.idontknow.addons.leavinghome.ui.hall

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_name
import com.konolin.idontknow.core.ui.AddonTopBar
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Stands in for the hall until 004 T8 builds it. */
@Composable
fun HallScreen(
    onBack: () -> Unit,
    // Asked for only so that the starter lists exist after the first entry (AC-8).
    @Suppress("UNUSED_PARAMETER") viewModel: HallViewModel = koinViewModel(),
) {
    Scaffold(topBar = { AddonTopBar(stringResource(Res.string.leaving_name), onBack) }) { padding ->
        Box(Modifier.padding(padding))
    }
}
