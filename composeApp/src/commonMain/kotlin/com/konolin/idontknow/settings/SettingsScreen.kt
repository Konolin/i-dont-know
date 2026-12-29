package com.konolin.idontknow.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.konolin.idontknow.core.ui.spacing
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.settings_export
import com.konolin.idontknow.shell.BarActions
import com.konolin.idontknow.shell.ListRow
import com.konolin.idontknow.shell.Tab
import com.konolin.idontknow.shell.TabScaffold
import org.jetbrains.compose.resources.stringResource

/** What the user can do with the app as a whole (AC-25). */
@Composable
fun SettingsScreen(
    onOpenExport: () -> Unit,
    bars: BarActions,
) {
    TabScaffold(Tab.SETTINGS, bars) { padding ->
        Column(
            Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(MaterialTheme.spacing.screen),
        ) {
            ListRow(stringResource(Res.string.settings_export), onOpenExport)
        }
    }
}
