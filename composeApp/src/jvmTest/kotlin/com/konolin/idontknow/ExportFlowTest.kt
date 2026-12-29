package com.konolin.idontknow

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.addontemplate.AddonTemplateAddon
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_save
import com.konolin.idontknow.core.security.DecryptResult
import com.konolin.idontknow.core.security.ExportCipher
import com.konolin.idontknow.core.security.Passphrase
import com.konolin.idontknow.core.storage.DialogFileSaver
import com.konolin.idontknow.core.testing.FakePickedPlace
import com.konolin.idontknow.core.testing.FakeSaveDialog
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.domain.ExportState
import com.konolin.idontknow.domain.Exporter
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.addons_add
import com.konolin.idontknow.resources.addons_added
import com.konolin.idontknow.resources.export_done
import com.konolin.idontknow.resources.export_failed
import com.konolin.idontknow.resources.export_passphrase_title
import com.konolin.idontknow.resources.export_title
import com.konolin.idontknow.resources.nav_addons
import com.konolin.idontknow.resources.nav_home
import com.konolin.idontknow.resources.nav_settings
import com.konolin.idontknow.resources.settings_export
import okio.FileSystem
import okio.SYSTEM
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import com.konolin.idontknow.addons.addontemplate.resources.Res as NotesRes

/** From a note to the file the user saved, with the real encryption. */
@OptIn(ExperimentalTestApi::class)
class ExportFlowTest {
    private val notes = AddonTemplateAddon()
    private val dialog = FakeSaveDialog()

    @Test
    fun `AC-28 AC-30 and AC-42 the saved file holds the note, opens with the passphrase and replaces an older one`() =
        runShellTest(notes) {
            val target = root / "picked"
            FileSystem.SYSTEM.write(target) { writeUtf8("x".repeat(10_000)) }
            launchApp { saveNote() }

            launchApp { koin ->
                exportNotes(koin)
                val waiting = FileSystem.SYSTEM.read(temporaryFiles().single()) { readUtf8() }
                assertFalse("Test note 1" in waiting)
                dialog.pick(koin.get(), FakePickedPlace(target))
                waitUntilShown(Res.string.export_done)

                val saved = FileSystem.SYSTEM.read(target) { readByteArray() }
                val opened = koin.get<ExportCipher>().decrypt(saved, assertNotNull(Passphrase.of(PASSPHRASE_15)))
                assertIs<DecryptResult.Success>(opened)
                assertEquals("addon-template", opened.addonId)
                assertContains(opened.json.decodeToString(), "Test note 1")
                assertEquals(emptyList(), temporaryFiles())
            }
        }

    @Test
    fun `AC-31 cancelling the save leaves no file and shows nothing`() =
        runShellTest(notes) {
            launchApp { koin ->
                saveNote()
                pressBack()
                exportNotes(koin)

                dialog.cancel(koin.get())

                waitUntil(timeoutMillis = 5_000) { temporaryFiles().isEmpty() }
                onNodeWithText(getString(Res.string.export_title)).assertExists()
                onNodeWithText(getString(Res.string.export_done)).assertDoesNotExist()
                onNodeWithText(getString(Res.string.export_failed)).assertDoesNotExist()
            }

            launchApp { assertOnlyTheNoteIsLeft() }
        }

    @Test
    fun `AC-32 a save that fails halfway leaves no file, and the next one works`() =
        runShellTest(notes) {
            val target = root / "picked"
            launchApp { koin ->
                saveNote()
                pressBack()
                exportNotes(koin)

                dialog.pick(koin.get(), FakePickedPlace(target, space = 100))

                waitUntilShown(Res.string.export_failed)
                assertEquals(emptyList(), temporaryFiles())
                assertFalse(FileSystem.SYSTEM.exists(target))
                // Told once, not again on every screen.
                mainClock.advanceTimeBy(10_000)
                waitUntil(timeoutMillis = 5_000) { koin.get<Exporter>().state.value == ExportState.None }

                pressBack()
                exportNotes(koin)
                dialog.pick(koin.get(), FakePickedPlace(target))
                waitUntilShown(Res.string.export_done)
            }

            launchApp { assertOnlyTheNoteIsLeft() }
        }

    @Test
    fun `AC-33 a place picked after the app was stopped is a failed save, and only the note is left`() =
        runShellTest(notes) {
            val target = root / "picked"
            launchApp { koin ->
                saveNote()
                pressBack()
                exportNotes(koin)
                assertEquals(1, temporaryFiles().size)
            }

            launchApp { koin ->
                assertEquals(emptyList(), temporaryFiles())

                // Android's dialog has made the empty file.
                FileSystem.SYSTEM.write(target) {}
                dialog.pick(koin.get(), FakePickedPlace(target))

                waitUntilShown(Res.string.export_failed)
                assertFalse(FileSystem.SYSTEM.exists(target))
                assertOnlyTheNoteIsLeft()
            }
        }

    @Test
    fun `AC-30 leaving Export data while the save is running doesn't cut it off`() =
        runShellTest(notes) {
            val target = root / "picked"
            launchApp { koin ->
                saveNote()
                pressBack()
                exportNotes(koin)

                // Back to Settings, which ends the screen that started the export.
                waitForIdle()
                pressBack()
                // The bottom bar is back, and the fade to Settings is over, so the screen is gone for good.
                waitUntilExactlyOneExists(isSelectable() and hasText(getString(Res.string.nav_settings)), 5_000)
                mainClock.advanceTimeBy(1_000)
                waitForIdle()
                dialog.pick(koin.get(), FakePickedPlace(target))

                waitUntilShown(Res.string.export_done)
                assertEquals(emptyList(), temporaryFiles())
                // And the next export is not ignored as a second one.
                tap(Res.string.settings_export)
                tap(notes.displayName)
                waitUntilShown(Res.string.export_passphrase_title)
                type(PASSPHRASE_15, repeated = PASSPHRASE_15)
                continueButton().performClick()
                waitUntil(timeoutMillis = 5_000) { dialog.openWith != null }
                dialog.cancel(koin.get())
            }
        }

    @Test
    fun `AC-42 the passphrase is in no file of the app, also not in the log after a failed save`() =
        runShellTest(notes) {
            launchApp { koin ->
                saveNote()
                pressBack()
                exportNotes(koin)
                dialog.pick(koin.get(), FakePickedPlace(root / "picked", space = 100))
                waitUntilShown(Res.string.export_failed)
            }

            val stored =
                FileSystem.SYSTEM
                    .listRecursively(root)
                    .filter { FileSystem.SYSTEM.metadata(it).isRegularFile }
                    .associateWith { FileSystem.SYSTEM.read(it) { readUtf8() } }
            // The failure was logged, so there is a log that could have held it.
            assertContains(stored.getValue(root / "logs" / "app.log"), "save file")
            assertEquals(emptySet(), stored.filterValues { PASSPHRASE_15 in it }.keys)
        }

    context(flow: FlowTest)
    private suspend fun ComposeUiTest.assertOnlyTheNoteIsLeft() {
        assertEquals(emptyList(), flow.temporaryFiles())
        tap(notes.displayName)
        waitUntilExactlyOneExists(hasText("Test note 1"), timeoutMillis = 5_000)
    }

    private suspend fun ComposeUiTest.saveNote() {
        openTab(Res.string.nav_addons)
        tap(Res.string.addons_add)
        waitUntilShown(Res.string.addons_added)
        openTab(Res.string.nav_home)
        tap(notes.displayName)
        waitUntilExactlyOneExists(hasSetTextAction(), timeoutMillis = 5_000)
        onNode(hasSetTextAction()).performTextInput("Test note 1")
        tap(NotesRes.string.addon_template_list_save)
        waitUntilExactlyOneExists(hasText("Test note 1") and !hasSetTextAction(), timeoutMillis = 5_000)
    }

    /** Exports the notes up to the phone's save dialog. */
    private suspend fun ComposeUiTest.exportNotes(koin: Koin) {
        koin.get<DialogFileSaver>().attach(dialog)
        openExport()
        tap(notes.displayName)
        type(PASSPHRASE_15, repeated = PASSPHRASE_15)
        continueButton().performClick()
        waitUntil(timeoutMillis = 5_000) { dialog.openWith != null }
    }

    private fun FlowTest.temporaryFiles() = FileSystem.SYSTEM.listOrNull(root / "export-tmp").orEmpty()
}
