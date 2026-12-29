package com.konolin.idontknow.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import com.konolin.idontknow.core.ui.AddonTopBar
import com.konolin.idontknow.core.ui.fontLicence
import com.konolin.idontknow.core.ui.spacing
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.about_font_licence
import com.konolin.idontknow.resources.about_licence_title
import com.konolin.idontknow.resources.about_version
import com.konolin.idontknow.resources.app_title
import com.konolin.idontknow.resources.menu_about
import com.konolin.idontknow.resources.menu_privacy
import com.konolin.idontknow.resources.privacy_text
import com.konolin.idontknow.shell.ListRow
import org.jetbrains.compose.resources.stringResource

/** What happens to the user's data (AC-61). */
@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    TextScreen(stringResource(Res.string.menu_privacy), onBack) {
        Text(stringResource(Res.string.privacy_text), style = MaterialTheme.typography.bodyLarge)
    }
}

/** Which [version] of the app this is, and whose work is in it (AC-61). */
@Composable
fun AboutScreen(
    version: String,
    onOpenFontLicence: () -> Unit,
    onBack: () -> Unit,
) {
    TextScreen(stringResource(Res.string.menu_about), onBack) {
        Column {
            Text(stringResource(Res.string.app_title), style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(Res.string.about_version, version), style = MaterialTheme.typography.bodyLarge)
        }
        ListRow(stringResource(Res.string.about_font_licence), onOpenFontLicence)
    }
}

/** The licence of the font in full, which it asks for (ADR-0025). */
@Composable
fun FontLicenceScreen(onBack: () -> Unit) {
    val licence by produceState("") { value = fontLicence() }
    TextScreen(stringResource(Res.string.about_licence_title), onBack) {
        Text(licence, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun TextScreen(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Scaffold(topBar = { AddonTopBar(title, onBack) }) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.section),
            modifier =
                Modifier
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.screen),
            content = content,
        )
    }
}
