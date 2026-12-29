package com.konolin.idontknow

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performTextReplacement
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.export_continue
import com.konolin.idontknow.resources.export_passphrase
import com.konolin.idontknow.resources.export_passphrase_repeat
import com.konolin.idontknow.resources.nav_settings
import com.konolin.idontknow.resources.settings_export
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

/** The shortest passphrase that is long enough. */
const val PASSPHRASE_15 = "fake words two."

/** Opens the Export data screen from any screen with the bottom bar. */
@OptIn(ExperimentalTestApi::class)
suspend fun ComposeUiTest.openExport() {
    openTab(Res.string.nav_settings)
    tap(Res.string.settings_export)
}

/** Types into both fields of the passphrase dialog. */
@OptIn(ExperimentalTestApi::class)
suspend fun ComposeUiTest.type(
    passphrase: String,
    repeated: String,
) {
    field(Res.string.export_passphrase).performTextReplacement(passphrase)
    field(Res.string.export_passphrase_repeat).performTextReplacement(repeated)
}

@OptIn(ExperimentalTestApi::class)
suspend fun ComposeUiTest.field(label: StringResource) = onNode(hasSetTextAction() and hasText(getString(label)))

/** The button of the passphrase dialog that starts the export. */
@OptIn(ExperimentalTestApi::class)
suspend fun ComposeUiTest.continueButton() = onNode(hasClickAction() and hasText(getString(Res.string.export_continue)))
