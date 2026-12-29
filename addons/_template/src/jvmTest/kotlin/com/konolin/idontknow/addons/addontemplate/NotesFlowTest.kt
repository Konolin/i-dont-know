package com.konolin.idontknow.addons.addontemplate

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.addontemplate.resources.Res
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_delete_cancel
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_delete_confirm
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_delete
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_delete_failed
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_empty
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_load_failed
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_retry
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_save
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_save_failed
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_text_too_long
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.runAddonFlowTest
import okio.FileSystem
import okio.SYSTEM
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class NotesFlowTest {
    private val addon = AddonTemplateAddon()

    @Test
    fun `a saved note is still listed after a restart`() =
        runAddonFlowTest(addon) {
            launchApp {
                waitUntilShown(Res.string.addon_template_list_empty)
                assertTapTargetsAreAccessible()
                save("Test note 1")
                waitUntilShown("Test note 1")
                // Ready for the next one.
                onNode(hasSetTextAction() and hasText("Test note 1")).assertDoesNotExist()
                assertTapTargetsAreAccessible()
            }

            launchApp { waitUntilShown("Test note 1") }
        }

    @Test
    fun `a note is deleted only after the user confirms and stays deleted after a restart`() =
        runAddonFlowTest(addon) {
            launchApp {
                save("Test note 1")
                tap(Res.string.addon_template_list_delete)
                tap(Res.string.addon_template_delete_cancel)
                waitUntilShown("Test note 1")

                tap(Res.string.addon_template_list_delete)
                tap(Res.string.addon_template_delete_confirm)
                waitUntilShown(Res.string.addon_template_list_empty)
            }

            launchApp { waitUntilShown(Res.string.addon_template_list_empty) }
        }

    @Test
    fun `a note that can't be saved stays in the field and can be saved later`() =
        runAddonFlowTest(addon) {
            launchApp {
                save("Test note 1")
                waitUntilShown("Test note 1")
            }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER refuse BEFORE INSERT ON note BEGIN SELECT RAISE(ABORT, 'refused'); END",
            )

            launchApp {
                save("Test note 2")
                waitUntilShown(Res.string.addon_template_list_save_failed)
                onNode(hasSetTextAction() and hasText("Test note 2")).assertExists()
            }
            changeDatabase(addon.id, "DROP TRIGGER refuse")

            launchApp {
                save("Test note 2")
                waitUntilShown("Test note 2")
                waitUntilShown("Test note 1")
            }
        }

    @Test
    fun `a note that can't be deleted is still there`() =
        runAddonFlowTest(addon) {
            launchApp {
                save("Test note 1")
                waitUntilShown("Test note 1")
            }
            // The second half of a delete: the note itself could go.
            changeDatabase(
                addon.id,
                "CREATE TRIGGER refuse BEFORE INSERT ON deleted_record BEGIN SELECT RAISE(ABORT, 'refused'); END",
            )

            launchApp {
                tap(Res.string.addon_template_list_delete)
                tap(Res.string.addon_template_delete_confirm)
                waitUntilShown(Res.string.addon_template_list_delete_failed)
            }

            launchApp { waitUntilShown("Test note 1") }
        }

    @Test
    fun `notes that can't be read are not shown as an empty list and trying again finds them`() =
        runAddonFlowTest(addon) {
            launchApp {
                save("Test note 1")
                waitUntilShown("Test note 1")
            }
            val good = root / "databases" / "addon-template.db"
            val aside = root / "aside.db"
            FileSystem.SYSTEM.atomicMove(good, aside)
            FileSystem.SYSTEM.createDirectories(good / "in-the-way")

            launchApp {
                waitUntilShown(Res.string.addon_template_list_load_failed)
                assertTapTargetsAreAccessible()

                FileSystem.SYSTEM.deleteRecursively(good)
                FileSystem.SYSTEM.atomicMove(aside, good)
                tap(Res.string.addon_template_list_retry)
                waitUntilShown("Test note 1")
            }
        }

    @Test
    fun `text that is too long says so and can't be saved`() =
        runAddonFlowTest(addon) {
            launchApp {
                waitUntilShown(Res.string.addon_template_list_empty)
                onNode(hasSetTextAction()).performTextInput("x".repeat(201))

                // Part of the field for a screen reader, so it isn't a node of its own.
                val message = hasText(getString(Res.string.addon_template_list_text_too_long, 200))
                onNode(hasSetTextAction() and hasAnyDescendant(message), useUnmergedTree = true).assertExists()
                onNodeWithText(getString(Res.string.addon_template_list_save)).assertIsNotEnabled()
            }
        }

    private suspend fun ComposeUiTest.save(text: String) {
        waitUntilExactlyOneExists(hasSetTextAction(), timeoutMillis = 5_000)
        onNode(hasSetTextAction()).performTextInput(text)
        tap(Res.string.addon_template_list_save)
    }

    private suspend fun ComposeUiTest.tap(text: StringResource) {
        waitUntilShown(text)
        onNodeWithText(getString(text)).performClick()
    }

    private suspend fun ComposeUiTest.waitUntilShown(text: StringResource) = waitUntilShown(getString(text))

    /** Storage works on real threads, so what it changes is on the screen a moment later. */
    private fun ComposeUiTest.waitUntilShown(text: String) =
        waitUntilExactlyOneExists(hasText(text) and !hasSetTextAction(), timeoutMillis = 5_000)
}
