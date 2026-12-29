package com.konolin.idontknow.addons.boweltracker.ui.placeholder

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_description
import com.konolin.idontknow.addons.boweltracker.resources.bowel_name
import com.konolin.idontknow.core.ui.AddonTopBar
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.stringResource

/** Stands in for the entry list until 001 T4 builds it. */
@Composable
fun PlaceholderScreen(onBack: () -> Unit) {
    Scaffold(topBar = { AddonTopBar(stringResource(Res.string.bowel_name), onBack) }) { padding ->
        Text(
            stringResource(Res.string.bowel_description),
            Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(MaterialTheme.spacing.screen),
        )
    }
}
