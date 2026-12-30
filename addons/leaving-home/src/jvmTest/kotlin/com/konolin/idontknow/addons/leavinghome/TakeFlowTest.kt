package com.konolin.idontknow.addons.leavinghome

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_add
import com.konolin.idontknow.addons.leavinghome.resources.leaving_add_items
import com.konolin.idontknow.addons.leavinghome.resources.leaving_change
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_sub_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_done
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_edit
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_save
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_away
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_everyday
import com.konolin.idontknow.addons.leavinghome.resources.leaving_name_label
import com.konolin.idontknow.addons.leavinghome.resources.leaving_own_new
import com.konolin.idontknow.addons.leavinghome.resources.leaving_remove
import com.konolin.idontknow.addons.leavinghome.resources.leaving_removed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_start
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stay
import com.konolin.idontknow.addons.leavinghome.resources.leaving_tab_check
import com.konolin.idontknow.addons.leavinghome.resources.leaving_tab_take
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_always
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_count
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_today_mark
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_today_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_bottle
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_charger
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_id
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_keys
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_phone
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_umbrella
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_wallet
import com.konolin.idontknow.addons.leavinghome.resources.leaving_undo
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.runAddonFlowTest
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The things to take with a list: the card on the list and the screen it leads to (004 T5). */
@OptIn(ExperimentalTestApi::class)
class TakeFlowTest {
    private val addon = LeavingHomeAddon()

    private fun flow(
        fontScale: Float = 1f,
        test: FlowTest.() -> Unit,
    ) = runAddonFlowTest(addon, fontScale = fontScale, test = test)

    @Test
    fun `AC-9 AC-10 the list shows what to take and leads to the collection and to the take screen`() =
        flow {
            launchApp {
                openEveryday()
                val card = card()
                waitUntilOne(card)
                listOf(Res.string.leaving_thing_keys, Res.string.leaving_thing_wallet, Res.string.leaving_thing_phone)
                    .forEach { thing -> onNode(card).assertContentDescriptionContains(getString(thing)) }
                onNode(card).assertTextContains(getString(Res.string.leaving_change))

                tapText(Res.string.leaving_add_items)
                waitUntilShown(getString(Res.string.leaving_coll_sub, everyday()))
                onNode(tab(Res.string.leaving_tab_check)).assertIsSelected()
                pressBack()

                tap(card())
                waitUntilShown(Res.string.leaving_take_sub)
                waitUntilShown(Res.string.leaving_take_always)
                waitUntilShown(Res.string.leaving_take_today)
                waitUntilShown(Res.string.leaving_take_today_sub)
                onNode(tab(Res.string.leaving_list_everyday)).assertIsSelected()
                val keys = removeButton(Res.string.leaving_thing_keys)
                assertTrue(topOf(keys) > topOf(heading(Res.string.leaving_take_always)))
                assertTrue(topOf(keys) < topOf(heading(Res.string.leaving_take_today)))
            }
        }

    @Test
    fun `AC-35 AC-20 a thing added from a section lands there and is there after a restart`() =
        flow {
            launchApp {
                openTake()
                addInSection(today = false)
                waitUntilShown(getString(Res.string.leaving_coll_sub, everyday()))
                onNode(tab(Res.string.leaving_tab_take)).assertIsSelected()
                tapDescription(getString(Res.string.leaving_thing_umbrella))
                pressBack()

                waitUntilShown(Res.string.leaving_take_sub)
                addInSection(today = true)
                waitUntilShown(getString(Res.string.leaving_coll_sub_today, everyday()))
                onNode(tab(Res.string.leaving_tab_take)).assertIsSelected()
                tapDescription(getString(Res.string.leaving_thing_bottle))
                // A new thing made here is only for today too.
                tapText(Res.string.leaving_own_new)
                waitUntilOne(nameField())
                onNode(nameField()).performTextReplacement("Test thing")
                tapText(Res.string.leaving_item_save)
                waitUntilShown(getString(Res.string.leaving_coll_sub_today, everyday()))
                pressBack()
                waitUntilShown(Res.string.leaving_take_sub)
            }
            launchApp {
                openTake()
                val todayTop = topOf(heading(Res.string.leaving_take_today))
                assertTrue(topOf(removeButton(Res.string.leaving_thing_umbrella)) < todayTop)
                assertTrue(topOf(removeButton(Res.string.leaving_thing_bottle)) > todayTop)
                assertTrue(topOf(remove("Test thing")) > todayTop)

                // The check marks the two that are only for today.
                tapText(Res.string.leaving_done)
                tapText(getString(Res.string.leaving_start))
                waitUntilShown(Res.string.leaving_stay)
                val mark = getString(Res.string.leaving_take_today_mark)
                val bottle = getString(Res.string.leaving_thing_bottle)
                waitUntilOne(thingCalled(bottle) and hasText(mark))
                waitUntilOne(thingCalled("Test thing") and hasText(mark))
                val umbrella = getString(Res.string.leaving_thing_umbrella)
                waitUntilOne(thingCalled(umbrella))
                assertEquals(0, onAllNodes(thingCalled(umbrella) and hasText(mark)).fetchSemanticsNodes().size)
                waitUntilShown(getString(Res.string.leaving_take_count, 0, 6))
            }
        }

    @Test
    fun `AC-35 AC-12 the minus removes a thing to take and Undo puts it back in its place`() =
        flow {
            launchApp {
                openTake()
                val keys = getString(Res.string.leaving_thing_keys)
                val wallet = getString(Res.string.leaving_thing_wallet)
                tapDescription(getString(Res.string.leaving_remove, keys))
                waitUntilShown(getString(Res.string.leaving_removed, keys))
                waitUntilGone(keys)
                tapText(Res.string.leaving_undo)
                waitUntilShown(keys)
                // First again, in front of the wallet in the same row.
                assertEquals(topOf(remove(keys)), topOf(remove(wallet)))
                assertTrue(leftOf(remove(keys)) < leftOf(remove(wallet)))

                tapDescription(getString(Res.string.leaving_remove, wallet))
                waitUntilShown(getString(Res.string.leaving_removed, wallet))
                waitUntilGone(wallet)
            }
            launchApp {
                openTake()
                waitUntilShown(getString(Res.string.leaving_thing_keys))
                val wallet = getString(Res.string.leaving_thing_wallet)
                assertEquals(0, onAllNodes(hasText(wallet)).fetchSemanticsNodes().size)
                pressBack()
                waitUntilShown(Res.string.leaving_add_items)
                val card = card()
                waitUntilOne(card)
                onNode(card).assertContentDescriptionContains(getString(Res.string.leaving_thing_phone))
                assertEquals(0, onAllNodes(card and hasContentDescription(wallet)).fetchSemanticsNodes().size)
            }
        }

    @Test
    fun `AC-35 a tap on a thing to take opens its form`() =
        flow {
            launchApp {
                openTake()
                tapText(Res.string.leaving_thing_keys)
                waitUntilShown(Res.string.leaving_item_edit)
                onNode(nameField()).performTextReplacement("Test keys")
                tapText(Res.string.leaving_item_save)
                waitUntilShown(Res.string.leaving_take_sub)
                waitUntilShown("Test keys")
            }
            launchApp {
                openTake()
                waitUntilShown("Test keys")
            }
        }

    @Test
    fun `AC-35 the list is picked at the top and Done and back return`() =
        flow {
            launchApp {
                openTake()
                val charger = getString(Res.string.leaving_thing_charger)
                tapDescription(getString(Res.string.leaving_remove, getString(Res.string.leaving_thing_keys)))
                waitUntilShown(Res.string.leaving_undo)
                tap(tab(Res.string.leaving_list_away))
                waitUntilShown(charger)
                waitUntilShown(getString(Res.string.leaving_thing_id))
                onNode(tab(Res.string.leaving_list_away)).assertIsSelected()
                // Undo belongs to the list the thing was removed from. Not waited for: it would time out by itself.
                waitForIdle()
                assertEquals(0, onAllNodes(hasText(getString(Res.string.leaving_undo))).fetchSemanticsNodes().size)

                addInSection(today = false)
                waitUntilShown(getString(Res.string.leaving_coll_sub, getString(Res.string.leaving_list_away)))
                tapDescription(getString(Res.string.leaving_thing_umbrella))
                pressBack()
                waitUntilShown(getString(Res.string.leaving_thing_umbrella))

                tap(tab(Res.string.leaving_list_everyday))
                waitUntilGone(charger)
                waitUntilGone(getString(Res.string.leaving_thing_umbrella))
                waitUntilShown(getString(Res.string.leaving_thing_wallet))

                tapText(Res.string.leaving_done)
                waitUntilShown(Res.string.leaving_add_items)
                pressBack()
                tapText(Res.string.leaving_list_away)
                tap(card())
                // It opens with the list it was opened from.
                waitUntilShown(charger)
                onNode(tab(Res.string.leaving_list_away)).assertIsSelected()
                pressBack()
                waitUntilShown(Res.string.leaving_add_items)
            }
        }

    @Test
    fun `AC-109 a removal that can't be stored is said and the thing stays`() =
        flow {
            launchApp { openEveryday() }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER no_delete BEFORE DELETE ON leaving_item BEGIN SELECT RAISE(ABORT, 'no'); END",
            )
            launchApp {
                openTake()
                val keys = getString(Res.string.leaving_thing_keys)
                tapDescription(getString(Res.string.leaving_remove, keys))
                waitUntilShown(Res.string.leaving_save_failed)
                waitUntilShown(keys)
                assertEquals(0, onAllNodes(hasText(getString(Res.string.leaving_undo))).fetchSemanticsNodes().size)
            }
        }

    @Test
    fun `AC-126 AC-127 the list and the take screen can be used at both text sizes`() {
        listOf(1f, 2f).forEach { scale ->
            flow(fontScale = scale) {
                launchApp {
                    openEveryday()
                    waitUntilOne(card())
                    assertTapTargetsAreAccessible()
                    onNode(card()).performScrollTo()
                    assertTapTargetsAreAccessible()
                    assertTextsStayOnScreen()

                    tap(card())
                    waitUntilShown(Res.string.leaving_take_sub)
                    assertTapTargetsAreAccessible()
                    assertTextsStayOnScreen()
                    addInSection(today = true)
                    waitUntilShown(getString(Res.string.leaving_coll_sub_today, everyday()))
                }
            }
        }
    }

    private suspend fun everyday(): String = getString(Res.string.leaving_list_everyday)

    /** The card with what to take, on a list. */
    private suspend fun card(): SemanticsMatcher = hasText(getString(Res.string.leaving_take)) and hasClickAction()

    private suspend fun tab(text: StringResource): SemanticsMatcher = hasText(getString(text)) and hasClickAction()

    private suspend fun heading(text: StringResource): SemanticsMatcher = hasText(getString(text))

    private suspend fun remove(name: String): SemanticsMatcher =
        hasContentDescription(getString(Res.string.leaving_remove, name))

    private suspend fun removeButton(name: StringResource): SemanticsMatcher = remove(getString(name))

    private suspend fun nameField(): SemanticsMatcher =
        hasSetTextAction() and hasContentDescription(getString(Res.string.leaving_name_label), substring = true)

    private fun ComposeUiTest.leftOf(matcher: SemanticsMatcher): Float =
        onNode(matcher).fetchSemanticsNode().positionInRoot.x

    private suspend fun ComposeUiTest.openTake() {
        openEveryday()
        tap(card())
        waitUntilShown(Res.string.leaving_take_sub)
    }

    /** Taps the Add of a section: every time comes first on the screen, then only today. */
    private suspend fun ComposeUiTest.addInSection(today: Boolean) {
        val add = hasContentDescription(getString(Res.string.leaving_add)) and hasClickAction()
        waitUntil { onAllNodes(add).fetchSemanticsNodes().size == 2 }
        val inOrder =
            onAllNodes(add)
                .fetchSemanticsNodes()
                .indices
                .sortedBy { onAllNodes(add).fetchSemanticsNodes()[it].positionInRoot.y }
        onAllNodes(add)[inOrder[if (today) 1 else 0]].performScrollTo().performClick()
    }
}
