package com.konolin.idontknow.addons.leavinghome

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.leavinghome.domain.ItemRepository
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.addons.leavinghome.domain.MAX_ITEMS
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_add_items
import com.konolin.idontknow.addons.leavinghome.resources.leaving_always_photo
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cancel
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_in_list
import com.konolin.idontknow.addons.leavinghome.resources.leaving_degrees
import com.konolin.idontknow.addons.leavinghome.resources.leaving_delete
import com.konolin.idontknow.addons.leavinghome.resources.leaving_delete_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_new
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_save
import com.konolin.idontknow.addons.leavinghome.resources.leaving_kind
import com.konolin.idontknow.addons.leavinghome.resources.leaving_kind_onoff
import com.konolin.idontknow.addons.leavinghome.resources.leaving_kind_open
import com.konolin.idontknow.addons.leavinghome.resources.leaving_kind_temperature
import com.konolin.idontknow.addons.leavinghome.resources.leaving_kind_words
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_everyday
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_full
import com.konolin.idontknow.addons.leavinghome.resources.leaving_name_label
import com.konolin.idontknow.addons.leavinghome.resources.leaving_only_empty
import com.konolin.idontknow.addons.leavinghome.resources.leaving_own_delete
import com.konolin.idontknow.addons.leavinghome.resources.leaving_own_delete_title
import com.konolin.idontknow.addons.leavinghome.resources.leaving_own_manage
import com.konolin.idontknow.addons.leavinghome.resources.leaving_own_new
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room
import com.konolin.idontknow.addons.leavinghome.resources.leaving_should_be
import com.konolin.idontknow.addons.leavinghome.resources.leaving_tab_check
import com.konolin.idontknow.addons.leavinghome.resources.leaving_tab_take
import com.konolin.idontknow.addons.leavinghome.resources.leaving_temp_less
import com.konolin.idontknow.addons.leavinghome.resources.leaving_temp_more
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_closed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_off
import com.konolin.idontknow.addons.leavinghome.resources.leaving_word_on
import com.konolin.idontknow.addons.leavinghome.resources.leaving_words_ready
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.runAddonFlowTest
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals

private const val WAIT = 5_000L
private const val TAKE_THING = "Test take thing"
private const val THING = "Test thing"

/** What the item form shows and refuses (004 T4). The journey of an own thing is in [ListFlowTest]. */
@OptIn(ExperimentalTestApi::class)
class ItemFormFlowTest {
    private val addon = LeavingHomeAddon()

    private fun flow(test: FlowTest.() -> Unit) = runAddonFlowTest(addon, test = test)

    @Test
    fun `AC-27 choosing a kind picks its first state`() =
        flow {
            launchApp {
                openCollection()
                openNewForm()
                tap(word(Res.string.leaving_word_on))
                onNode(hasText(word(Res.string.leaving_word_on))).assertIsSelected()
                // The kind picked already, tapped again, changes nothing.
                tap(Res.string.leaving_kind_onoff)
                onNode(hasText(word(Res.string.leaving_word_on))).assertIsSelected()

                tap(Res.string.leaving_kind_open)
                onNode(hasText(word(Res.string.leaving_word_closed))).assertIsSelected()

                tap(Res.string.leaving_kind_onoff)
                onNode(hasText(word(Res.string.leaving_word_off))).assertIsSelected()
            }
        }

    @Test
    fun `AC-28 the temperature starts at 18 and stops at 5 and at 30`() =
        flow {
            launchApp {
                openCollection()
                openNewForm()
                tap(Res.string.leaving_kind_temperature)
                waitUntilDescribed(getString(Res.string.leaving_degrees, 18))
                val less = button(getString(Res.string.leaving_temp_less))
                val more = button(getString(Res.string.leaving_temp_more))

                repeat(12) { less.performScrollTo().performClick() }
                waitUntilDescribed(getString(Res.string.leaving_degrees, 6))
                less.assertIsEnabled()
                less.performClick()
                waitUntilDescribed(getString(Res.string.leaving_degrees, 5))
                less.assertIsNotEnabled()
                more.assertIsEnabled()

                repeat(24) { more.performClick() }
                waitUntilDescribed(getString(Res.string.leaving_degrees, 29))
                more.assertIsEnabled()
                more.performClick()
                waitUntilDescribed(getString(Res.string.leaving_degrees, 30))
                more.assertIsNotEnabled()
                less.assertIsEnabled()
            }
        }

    @Test
    fun `AC-26 AC-29 typing stops at the longest name and word`() =
        flow {
            launchApp {
                openCollection()
                openNewForm()
                val name = field(Res.string.leaving_name_label)
                name.performTextReplacement("a".repeat(40))
                name.performTextInput("b")
                name.assertTextContains("a".repeat(40))
                // A screen reader reads what the field is for and what is in it.
                name.assertContentDescriptionEquals("Name, " + "a".repeat(40))

                tap(Res.string.leaving_kind_words)
                val ready = field(Res.string.leaving_words_ready)
                ready.performScrollTo().performTextReplacement("c".repeat(20))
                ready.performTextInput("d")
                ready.assertTextContains("c".repeat(20))
            }
        }

    @Test
    fun `AC-24 AC-19 a thing to take has a name and a picture only, and is under Yours of its own tab`() =
        flow {
            launchApp {
                openCollection()
                tap(Res.string.leaving_tab_take)
                openNewForm()
                listOf(
                    Res.string.leaving_kind,
                    Res.string.leaving_should_be,
                    Res.string.leaving_room,
                    Res.string.leaving_always_photo,
                    Res.string.leaving_only_empty,
                    Res.string.leaving_own_delete,
                ).forEach { absent -> assertCount(getString(absent), 0) }
                field(Res.string.leaving_name_label).performTextReplacement(TAKE_THING)
                tap(Res.string.leaving_item_save)
                waitUntilDescribed(getString(Res.string.leaving_coll_in_list, TAKE_THING, 1))
            }
            launchApp {
                openCollection()
                waitUntilShown(getString(Res.string.leaving_own_new))
                assertCount(getString(Res.string.leaving_own_manage), 0)
                assertEquals(0, described(getString(Res.string.leaving_coll_in_list, TAKE_THING, 1)))

                tap(Res.string.leaving_tab_take)
                waitUntilDescribed(getString(Res.string.leaving_coll_in_list, TAKE_THING, 1))
                waitUntilShown(getString(Res.string.leaving_own_manage))
                tap(Res.string.leaving_tab_check)
                waitUntilShown(getString(Res.string.leaving_own_new))
                assertCount(getString(Res.string.leaving_own_manage), 0)
            }
        }

    @Test
    fun `AC-34 AC-110 an own thing stays when its delete is cancelled or can't be done`() =
        flow {
            launchApp {
                openCollection()
                makeThing()
            }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER no_delete BEFORE DELETE ON leaving_own BEGIN SELECT RAISE(ABORT, 'no'); END",
            )
            launchApp {
                openCollection()
                tap(Res.string.leaving_own_manage, scroll = true)
                tap(THING)
                // The question names the thing that goes, not what is being typed.
                field(Res.string.leaving_name_label).performTextReplacement("Test other name")
                tap(Res.string.leaving_own_delete, scroll = true)
                waitUntilShown(getString(Res.string.leaving_own_delete_title, THING))
                tap(Res.string.leaving_cancel)
                // Still on the form of the thing.
                waitUntilShown(getString(Res.string.leaving_own_delete))

                tap(Res.string.leaving_own_delete, scroll = true)
                tap(Res.string.leaving_delete)
                waitUntilShown(getString(Res.string.leaving_delete_failed))
                waitUntilShown(getString(Res.string.leaving_own_delete))
            }
            launchApp {
                openCollection()
                // In Yours and on the list still.
                waitUntilDescribed(getString(Res.string.leaving_coll_in_list, THING, 1))
                waitUntilShown(getString(Res.string.leaving_own_manage))
            }
        }

    @Test
    fun `AC-17 a full list keeps a new thing out of it and out of Yours, and says so`() =
        flow {
            launchApp { koin ->
                waitUntilOne(keyOf(getString(Res.string.leaving_list_everyday)))
                val lists = koin.get<ListRepository>()
                val items = koin.get<ItemRepository>()
                val everyday =
                    (lists.lists.first { it is Outcome.Success && it.value.isNotEmpty() } as Outcome.Success)
                        .value
                        .first()
                repeat(MAX_ITEMS - everyday.checks.size - everyday.takes.size) {
                    items.addThing(everyday.id, ReadyThing.OVEN)
                }
                openCollection()
                openNewForm()
                field(Res.string.leaving_name_label).performTextReplacement(THING)
                tap(Res.string.leaving_item_save)
                waitUntilShown(getString(Res.string.leaving_list_full))
                field(Res.string.leaving_name_label).assertTextContains(THING)
            }
            launchApp {
                openCollection()
                waitUntilShown(getString(Res.string.leaving_own_new))
                assertCount(getString(Res.string.leaving_own_manage), 0)
            }
        }

    private suspend fun ComposeUiTest.openCollection() {
        tapKey(Res.string.leaving_list_everyday)
        tap(Res.string.leaving_add_items)
    }

    private suspend fun ComposeUiTest.openNewForm() {
        tap(Res.string.leaving_own_new, scroll = true)
        waitUntilShown(getString(Res.string.leaving_item_new))
    }

    private suspend fun ComposeUiTest.makeThing() {
        openNewForm()
        field(Res.string.leaving_name_label).performTextReplacement(THING)
        tap(Res.string.leaving_item_save)
        waitUntilDescribed(getString(Res.string.leaving_coll_in_list, THING, 1))
    }

    /** A state as its button says it: with a capital. */
    private suspend fun word(resource: StringResource): String = getString(resource).replaceFirstChar { it.uppercase() }

    private suspend fun ComposeUiTest.field(label: StringResource) =
        (hasSetTextAction() and hasContentDescription(getString(label), substring = true)).let {
            waitUntilExactlyOneExists(it, WAIT)
            onNode(it)
        }

    private fun ComposeUiTest.button(label: String) = onNode(hasContentDescription(label) and hasClickAction())

    private fun ComposeUiTest.tap(
        text: String,
        scroll: Boolean = false,
    ) {
        val way = hasText(text) and hasClickAction()
        waitUntilExactlyOneExists(way, WAIT)
        val node = onNode(way)
        if (scroll) node.performScrollTo()
        node.performClick()
    }

    private suspend fun ComposeUiTest.tap(
        text: StringResource,
        scroll: Boolean = false,
    ) = tap(getString(text), scroll)

    private fun ComposeUiTest.waitUntilShown(text: String) = waitUntilExactlyOneExists(hasText(text), WAIT)

    private fun ComposeUiTest.waitUntilDescribed(label: String) =
        waitUntilExactlyOneExists(hasContentDescription(label), WAIT)

    private fun ComposeUiTest.described(label: String): Int =
        onAllNodes(hasContentDescription(label)).fetchSemanticsNodes().size

    private fun ComposeUiTest.assertCount(
        text: String,
        count: Int,
    ) = assertEquals(count, onAllNodes(hasText(text)).fetchSemanticsNodes().size, text)
}
