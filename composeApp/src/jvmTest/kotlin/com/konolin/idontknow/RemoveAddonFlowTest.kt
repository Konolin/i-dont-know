package com.konolin.idontknow

import androidx.compose.ui.semantics.SemanticsProperties.ContentDescription
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.addontemplate.AddonTemplateAddon
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_empty
import com.konolin.idontknow.addons.addontemplate.resources.addon_template_list_save
import com.konolin.idontknow.core.addonapi.AddonDataFailure
import com.konolin.idontknow.core.addonapi.DeleteResult
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.addons_add
import com.konolin.idontknow.resources.addons_added
import com.konolin.idontknow.resources.addons_remove
import com.konolin.idontknow.resources.home_empty
import com.konolin.idontknow.resources.nav_addons
import com.konolin.idontknow.resources.nav_home
import com.konolin.idontknow.resources.remove_delete
import com.konolin.idontknow.resources.remove_delete_failed
import com.konolin.idontknow.resources.remove_keep
import okio.FileSystem
import okio.SYSTEM
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import com.konolin.idontknow.addons.addontemplate.resources.Res as NotesRes

@OptIn(ExperimentalTestApi::class)
class RemoveAddonFlowTest {
    private val notes = AddonTemplateAddon()

    @Test
    fun `AC-17 and AC-18 a removed addon whose data was kept shows it again when it is added again`() =
        runShellTest(notes) {
            launchApp { saveNote() }

            launchApp { remove(Res.string.remove_keep) }

            launchApp {
                addAgain()
                waitUntilExactlyOneExists(hasText("Test note 1"), timeoutMillis = 5_000)

                // The arrow in the bar, the only button without a text.
                onNode(hasClickAction() and SemanticsMatcher.keyIsDefined(ContentDescription)).performClick()
                waitUntilShown(notes.roomName)
            }
        }

    @Test
    fun `AC-19 and AC-20 deleting an addon's data deletes its files and it starts empty when it is added again`() =
        runShellTest(notes) {
            launchApp { saveNote() }
            val databases = root / "databases"
            assertContains(FileSystem.SYSTEM.list(databases).map { it.name }, "addon-template.db")

            launchApp { remove(Res.string.remove_delete) }
            assertEquals(emptyList(), FileSystem.SYSTEM.list(databases))

            launchApp {
                addAgain()
                waitUntilExactlyOneExists(
                    hasText(getString(NotesRes.string.addon_template_list_empty)),
                    timeoutMillis = 5_000,
                )
            }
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

    private suspend fun ComposeUiTest.remove(answer: StringResource) {
        openTab(Res.string.nav_addons)
        tap(Res.string.addons_remove)
        tap(answer)
        waitUntilShown(Res.string.addons_add)
    }

    /** Ends on the addon's own screen. */
    private suspend fun ComposeUiTest.addAgain() {
        waitUntilShown(Res.string.home_empty)
        openTab(Res.string.nav_addons)
        tap(Res.string.addons_add)
        waitUntilShown(Res.string.addons_added)
        openTab(Res.string.nav_home)
        tap(notes.displayName)
    }

    @Test
    fun `AC-21 an addon whose data can't be deleted is still added after a restart`() {
        // No real file refuses to be deleted on every system.
        val addon = FakeAddon().apply { data.deleteAnswer = DeleteResult.Failure(AddonDataFailure.STORAGE) }
        runShellTest(addon) {
            launchApp { koin ->
                koin.addToHouse(addon)
                openTab(Res.string.nav_addons)
                waitUntilShown(Res.string.addons_remove)
                tap(Res.string.addons_remove)
                tap(Res.string.remove_delete)
                waitUntilShown(Res.string.remove_delete_failed)
            }

            launchApp { waitUntilShown(addon.displayName) }
        }
    }
}
