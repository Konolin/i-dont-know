package com.konolin.idontknow

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.waitUntilDoesNotExist
import com.konolin.idontknow.core.addonapi.AddonDataFailure
import com.konolin.idontknow.core.addonapi.ExportResult
import com.konolin.idontknow.core.addonapi.Exportable
import com.konolin.idontknow.core.storage.DialogFileSaver
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.core.testing.FakePickedPlace
import com.konolin.idontknow.core.testing.FakeSaveDialog
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.ui.resources.nav_back
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.export_failed
import com.konolin.idontknow.resources.export_nothing
import com.konolin.idontknow.resources.export_passphrase
import com.konolin.idontknow.resources.export_passphrase_mismatch
import com.konolin.idontknow.resources.export_passphrase_repeat
import com.konolin.idontknow.resources.export_passphrase_title
import com.konolin.idontknow.resources.export_passphrase_too_short
import com.konolin.idontknow.resources.export_passphrase_warning
import com.konolin.idontknow.resources.export_title
import com.konolin.idontknow.resources.export_too_large
import com.konolin.idontknow.resources.export_working
import com.konolin.idontknow.resources.nav_settings
import com.konolin.idontknow.resources.remove_cancel
import com.konolin.idontknow.resources.settings_export
import kotlinx.coroutines.CompletableDeferred
import okio.FileSystem
import okio.SYSTEM
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import com.konolin.idontknow.core.ui.resources.Res as UiRes

private const val PASSPHRASE_14 = "fake words one"

/** Exporting an addon's data, on the whole app. That the saved file holds the data is for [ExportFlowTest]. */
@OptIn(ExperimentalTestApi::class)
class ExportTest {
    private val addon = FakeAddon()
    private val other = FakeAddon(2)
    private val third = FakeAddon(3)
    private val dialog = FakeSaveDialog()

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

    @Test
    fun `AC-47 while the export is prepared the dialog says so and can't be used or closed`() =
        passphraseDialogTest { saver ->
            val exporting = CompletableDeferred<Unit>()
            addon.data.onExport = { exporting.await() }
            type(PASSPHRASE_15, repeated = PASSPHRASE_15)
            continueButton().performClick()

            waitUntilShown(Res.string.export_working)
            continueButton().assertIsNotEnabled()
            onNodeWithText(getString(Res.string.remove_cancel)).assertIsNotEnabled()
            // A field that is off has no text to set.
            field(Res.string.export_passphrase).assertDoesNotExist()
            pressBack()
            waitForIdle()
            onNodeWithText(getString(Res.string.export_passphrase_title)).assertIsDisplayed()

            exporting.complete(Unit)
            waitUntilSaveDialogIsOpen()
            onNodeWithText(getString(Res.string.export_passphrase_title)).assertDoesNotExist()
            dialog.cancel(saver)
        }

    @Test
    fun `AC-47 while the file is saved the list says so and no other export can be started`() =
        passphraseDialogTest { saver ->
            type(PASSPHRASE_15, repeated = PASSPHRASE_15)
            continueButton().performClick()
            waitUntilSaveDialogIsOpen()

            waitUntilShown(Res.string.export_working)
            onNodeWithText(getString(addon.displayName)).assertIsNotEnabled()

            dialog.cancel(saver)
            waitUntilDoesNotExist(hasText(getString(Res.string.export_working)), timeoutMillis = 5_000)
            onNodeWithText(getString(addon.displayName)).assertIsEnabled()
        }

    @Test
    fun `AC-32 when the addon can't export its data the app says so and opens no save dialog`() =
        passphraseDialogTest {
            addon.data.exportAnswer = ExportResult.Failure(AddonDataFailure.STORAGE)

            type(PASSPHRASE_15, repeated = PASSPHRASE_15)
            continueButton().performClick()

            waitUntilShown(Res.string.export_failed)
            onNodeWithText(getString(Res.string.export_passphrase_title)).assertDoesNotExist()
            assertNull(dialog.openWith)
        }

    @Test
    fun `AC-32 when the temporary file is gone before the user picks a place the app says so`() =
        passphraseDialogTest { saver ->
            type(PASSPHRASE_15, repeated = PASSPHRASE_15)
            continueButton().performClick()
            waitUntilSaveDialogIsOpen()

            FileSystem.SYSTEM.deleteRecursively(root / "export-tmp")
            dialog.pick(saver, FakePickedPlace(root / "picked"))

            waitUntilShown(Res.string.export_failed)
            assertFalse(FileSystem.SYSTEM.exists(root / "picked"))
        }

    @Test
    fun `AC-32 when the temporary file can't be written the app says so and opens no save dialog`() =
        passphraseDialogTest {
            // A file where the directory belongs: nothing can be written there, like on a full disk.
            FileSystem.SYSTEM.deleteRecursively(root / "export-tmp")
            FileSystem.SYSTEM.write(root / "export-tmp") { writeUtf8("in the way") }

            type(PASSPHRASE_15, repeated = PASSPHRASE_15)
            continueButton().performClick()

            waitUntilShown(Res.string.export_failed)
            assertNull(dialog.openWith)
        }

    @Test
    fun `AC-49 an export of more than 20 MB is not saved`() =
        passphraseDialogTest {
            addon.data.exportAnswer = ExportResult.Success(ByteArray(20_000_000))

            type(PASSPHRASE_15, repeated = PASSPHRASE_15)
            continueButton().performClick()

            waitUntilShown(Res.string.export_too_large)
            assertNull(dialog.openWith)
            assertEquals(emptyList(), FileSystem.SYSTEM.listOrNull(root / "export-tmp").orEmpty())
        }

    @Test
    fun `AC-41 the phone's back button closes the dialog too`() =
        passphraseDialogTest {
            pressBack()

            waitForIdle()
            onNodeWithText(getString(Res.string.export_passphrase_title)).assertDoesNotExist()
            onNode(isHeading() and hasText(getString(Res.string.export_title))).assertIsDisplayed()
        }

    /** The passphrase dialog of an addon with a record. */
    private fun passphraseDialogTest(test: suspend FlowTestScreen.(DialogFileSaver) -> Unit) =
        runShellTest(addon) {
            launchApp { koin ->
                val saver = koin.get<DialogFileSaver>().also { it.attach(dialog) }
                addon.data.add()
                openExport()
                tap(addon.displayName)
                waitUntilShown(Res.string.export_passphrase_title)
                FlowTestScreen(this@runShellTest, this).test(saver)
            }
        }

    private fun ComposeUiTest.waitUntilSaveDialogIsOpen() = waitUntil(timeoutMillis = 5_000) { dialog.openWith != null }

    private suspend fun ComposeUiTest.assertSettingsAreOpen() {
        waitUntilShown(Res.string.settings_export)
        onNode(isSelectable() and hasText(getString(Res.string.nav_settings))).assertIsDisplayed()
    }
}
