package com.konolin.idontknow

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.konolin.idontknow.core.addonapi.Exportable
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.ui.resources.nav_back
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.export_continue
import com.konolin.idontknow.resources.export_nothing
import com.konolin.idontknow.resources.export_passphrase
import com.konolin.idontknow.resources.export_passphrase_mismatch
import com.konolin.idontknow.resources.export_passphrase_repeat
import com.konolin.idontknow.resources.export_passphrase_title
import com.konolin.idontknow.resources.export_passphrase_too_short
import com.konolin.idontknow.resources.export_passphrase_warning
import com.konolin.idontknow.resources.export_title
import com.konolin.idontknow.resources.nav_settings
import com.konolin.idontknow.resources.remove_cancel
import com.konolin.idontknow.resources.settings_export
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import com.konolin.idontknow.core.ui.resources.Res as UiRes

private const val PASSPHRASE_14 = "fake words one"
private const val PASSPHRASE_15 = "fake words two."

/** The way to an export, up to the passphrase. */
@OptIn(ExperimentalTestApi::class)
class ExportTest {
    private val addon = FakeAddon()
    private val other = FakeAddon(2)
    private val third = FakeAddon(3)

    @Test
    fun `AC-25 AC-5 and AC-6 Settings opens Export data and back shows Settings again`() =
        runShellTest(addon) {
            launchApp {
                openTab(Res.string.nav_settings)
                assertTapTargetsAreAccessible()

                tap(Res.string.settings_export)
                onNode(isHeading() and hasText(getString(Res.string.export_title))).assertIsDisplayed()
                onAllNodes(isSelectable()).assertCountEquals(0)
                assertTapTargetsAreAccessible()
                onNodeWithContentDescription(getString(UiRes.string.nav_back)).performClick()
                assertSettingsAreOpen()

                tap(Res.string.settings_export)
                pressBack()
                assertSettingsAreOpen()
            }
        }

    @Test
    fun `AC-26 every addon with data is listed, also one that was removed with its data kept`() =
        runShellTest(addon, other, third) {
            launchApp { koin ->
                // The first has a room, the second was removed, and the third has a room but no records.
                addon.data.add()
                other.data.add()
                koin.addToHouse(addon, third)

                openExport()

                waitUntilShown(addon.displayName)
                onNodeWithText(getString(other.displayName)).assertIsDisplayed()
                onNodeWithText(getString(third.displayName)).assertDoesNotExist()
                onNodeWithText(getString(Res.string.export_nothing)).assertDoesNotExist()
                assertTapTargetsAreAccessible()
            }
        }

    @Test
    fun `AC-26 and AC-46 an addon whose data can't be read is listed too`() =
        runShellTest(addon) {
            launchApp {
                addon.data.exportableAnswer = Exportable.UNKNOWN

                openExport()

                waitUntilShown(addon.displayName)
            }
        }

    @Test
    fun `AC-27 without any data the screen says so, and lists an addon once it has some`() =
        runShellTest(addon) {
            launchApp { koin ->
                koin.addToHouse(addon)
                openExport()
                waitUntilShown(Res.string.export_nothing)
                onNodeWithText(getString(addon.displayName)).assertDoesNotExist()

                pressBack()
                addon.data.add()
                openExport()
                waitUntilShown(addon.displayName)
            }
        }

    @Test
    fun `AC-38 picking an addon asks for a passphrase twice, hidden while typing`() =
        passphraseDialogTest {
            onNodeWithText(getString(Res.string.export_passphrase_title)).assertIsDisplayed()
            onNodeWithText(getString(Res.string.export_passphrase_warning)).assertIsDisplayed()
            onNodeWithText(getString(Res.string.remove_cancel)).assertIsDisplayed()
            continueButton().assertIsDisplayed()
            field(Res.string.export_passphrase).assertIsDisplayed()
            field(Res.string.export_passphrase_repeat).assertIsDisplayed()
            onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password)).assertCountEquals(2)
            assertTapTargetsAreAccessible()
        }

    @Test
    fun `AC-39 a passphrase needs 15 characters, and an empty one is no mistake yet`() =
        passphraseDialogTest {
            continueButton().assertIsNotEnabled()
            onNodeWithText(getString(Res.string.export_passphrase_too_short)).assertDoesNotExist()

            type(PASSPHRASE_14, repeated = PASSPHRASE_14)
            onNodeWithText(getString(Res.string.export_passphrase_too_short)).assertIsDisplayed()
            continueButton().assertIsNotEnabled()

            type(PASSPHRASE_15, repeated = PASSPHRASE_15)
            onNodeWithText(getString(Res.string.export_passphrase_too_short)).assertDoesNotExist()
            continueButton().assertIsEnabled()

            type("", repeated = "")
            onNodeWithText(getString(Res.string.export_passphrase_too_short)).assertDoesNotExist()
            continueButton().assertIsNotEnabled()
        }

    @Test
    fun `AC-40 the passphrases must match, which is said once the second one is started`() =
        passphraseDialogTest {
            type(PASSPHRASE_15, repeated = "")
            onNodeWithText(getString(Res.string.export_passphrase_mismatch)).assertDoesNotExist()
            continueButton().assertIsNotEnabled()

            type(PASSPHRASE_15, repeated = PASSPHRASE_15.uppercase())
            onNodeWithText(getString(Res.string.export_passphrase_mismatch)).assertIsDisplayed()
            continueButton().assertIsNotEnabled()

            type(PASSPHRASE_15, repeated = PASSPHRASE_15)
            onNodeWithText(getString(Res.string.export_passphrase_mismatch)).assertDoesNotExist()
            continueButton().assertIsEnabled()
        }

    @Test
    fun `AC-41 cancel closes the dialog and what was typed is gone`() =
        passphraseDialogTest {
            type(PASSPHRASE_15, repeated = PASSPHRASE_15)
            tap(Res.string.remove_cancel)
            onNodeWithText(getString(Res.string.export_passphrase_title)).assertDoesNotExist()

            tap(addon.displayName)
            waitUntilShown(Res.string.export_passphrase_title)
            continueButton().assertIsNotEnabled()
        }

    /** The passphrase dialog of an addon with a record. */
    private fun passphraseDialogTest(test: suspend ComposeUiTest.() -> Unit) =
        runShellTest(addon) {
            launchApp {
                addon.data.add()
                openExport()
                tap(addon.displayName)
                waitUntilShown(Res.string.export_passphrase_title)
                test()
            }
        }

    private suspend fun ComposeUiTest.openExport() {
        openTab(Res.string.nav_settings)
        tap(Res.string.settings_export)
    }

    private suspend fun ComposeUiTest.assertSettingsAreOpen() {
        waitUntilShown(Res.string.settings_export)
        onNode(isSelectable() and hasText(getString(Res.string.nav_settings))).assertIsDisplayed()
    }

    private suspend fun ComposeUiTest.type(
        passphrase: String,
        repeated: String,
    ) {
        field(Res.string.export_passphrase).performTextReplacement(passphrase)
        field(Res.string.export_passphrase_repeat).performTextReplacement(repeated)
    }

    private suspend fun ComposeUiTest.field(label: StringResource) =
        onNode(hasSetTextAction() and hasText(getString(label)))

    private suspend fun ComposeUiTest.continueButton() =
        onNode(hasClickAction() and hasText(getString(Res.string.export_continue)))
}
