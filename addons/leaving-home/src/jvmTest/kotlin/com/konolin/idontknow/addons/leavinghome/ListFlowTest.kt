package com.konolin.idontknow.addons.leavinghome

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.waitUntilDoesNotExist
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.domain.ItemRepository
import com.konolin.idontknow.addons.leavinghome.domain.ItemState
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
import com.konolin.idontknow.addons.leavinghome.domain.ListName
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.addons.leavinghome.domain.MAX_ITEMS
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_add_items
import com.konolin.idontknow.addons.leavinghome.resources.leaving_always_photo
import com.konolin.idontknow.addons.leavinghome.resources.leaving_cancel
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_done
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_done_added
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_in_list
import com.konolin.idontknow.addons.leavinghome.resources.leaving_degrees
import com.konolin.idontknow.addons.leavinghome.resources.leaving_delete
import com.konolin.idontknow.addons.leavinghome.resources.leaving_delete_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_discard
import com.konolin.idontknow.addons.leavinghome.resources.leaving_discard_title
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_edit
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_edit_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_line
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_line_photo
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_new
import com.konolin.idontknow.addons.leavinghome.resources.leaving_item_save
import com.konolin.idontknow.addons.leavinghome.resources.leaving_keep_editing
import com.konolin.idontknow.addons.leavinghome.resources.leaving_kind_temperature
import com.konolin.idontknow.addons.leavinghome.resources.leaving_kind_words
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_delete
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_empty
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_everyday
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_full
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_menu
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_name_taken
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_new
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_order
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_rename
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_move
import com.konolin.idontknow.addons.leavinghome.resources.leaving_move_down
import com.konolin.idontknow.addons.leavinghome.resources.leaving_name_label
import com.konolin.idontknow.addons.leavinghome.resources.leaving_own_delete
import com.konolin.idontknow.addons.leavinghome.resources.leaving_own_delete_title
import com.konolin.idontknow.addons.leavinghome.resources.leaving_own_manage
import com.konolin.idontknow.addons.leavinghome.resources.leaving_own_new
import com.konolin.idontknow.addons.leavinghome.resources.leaving_remove
import com.konolin.idontknow.addons.leavinghome.resources.leaving_removed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_other
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_tab_take
import com.konolin.idontknow.addons.leavinghome.resources.leaving_temp_more
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_hob
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_kettle
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_keys
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_lights
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_oven
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_window
import com.konolin.idontknow.addons.leavinghome.resources.leaving_undo
import com.konolin.idontknow.addons.leavinghome.resources.leaving_words_other
import com.konolin.idontknow.addons.leavinghome.resources.leaving_words_ready
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.runAddonFlowTest
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private const val WAIT = 5_000L

/** The journeys of the lists and the collection (004 T3), from a tap to the database file. */
@OptIn(ExperimentalTestApi::class)
class ListFlowTest {
    private val addon = LeavingHomeAddon()

    private fun flow(test: FlowTest.() -> Unit) = runAddonFlowTest(addon, test = test)

    @Test
    fun `AC-15 AC-19 to AC-21 a list built from the collection is there after a restart`() =
        flow {
            launchApp {
                tapText(Res.string.leaving_list_new)
                waitUntilShown(Res.string.leaving_save)
                onNode(hasText(getString(Res.string.leaving_save)) and hasClickAction()).assertIsNotEnabled()
                onNode(hasSetTextAction()).performTextInput("  Gym  ")
                tapText(Res.string.leaving_save)
                waitUntilShown(Res.string.leaving_list_empty)
                waitUntilShown("Gym")
                waitUntilShown(Res.string.leaving_list_order)

                tapText(Res.string.leaving_add_items)
                val oven = getString(Res.string.leaving_thing_oven)
                tapDescription(oven)
                waitUntilDescribed(getString(Res.string.leaving_coll_in_list, oven, 1))
                tapDescription(getString(Res.string.leaving_coll_in_list, oven, 1))
                waitUntilDescribed(getString(Res.string.leaving_coll_in_list, oven, 2))
                tapDescription(getString(Res.string.leaving_thing_hob))
                waitUntilShown(getString(Res.string.leaving_coll_done_added, 3))
                assertTapTargetsAreAccessible()

                tapText(Res.string.leaving_tab_take)
                tapDescription(getString(Res.string.leaving_thing_keys))
                waitUntilShown(getString(Res.string.leaving_coll_done_added, 4))
                onNodeText(getString(Res.string.leaving_coll_done_added, 4)).performClick()

                waitUntilShown(Res.string.leaving_add_items)
                waitUntilCount(getString(Res.string.leaving_thing_oven), 2)
                assertTapTargetsAreAccessible()
            }
            launchApp {
                tapText("Gym")
                waitUntilCount(getString(Res.string.leaving_thing_oven), 2)
                waitUntilShown(getString(Res.string.leaving_thing_hob))
                waitUntilCount("Kitchen, off", 3)
                // What is taken isn't among the checks.
                onNodeWithTextCount(getString(Res.string.leaving_thing_keys), 0)

                // Opened again, the collection says what the list holds, and nothing was added yet.
                tapText(Res.string.leaving_add_items)
                waitUntilShown(Res.string.leaving_coll_done)
                waitUntilDescribed(
                    getString(Res.string.leaving_coll_in_list, getString(Res.string.leaving_thing_oven), 2),
                )
                pressBack()
                waitUntilShown(Res.string.leaving_add_items)
            }
        }

    @Test
    fun `AC-12 a removed thing comes back with Undo, and stays removed without it`() =
        flow {
            launchApp {
                openEveryday()
                val oven = getString(Res.string.leaving_thing_oven)
                tapDescription(getString(Res.string.leaving_remove, oven))
                waitUntilShown(getString(Res.string.leaving_removed, oven))
                waitUntilDoesNotExist(hasText(oven), WAIT)
                tapText(Res.string.leaving_undo)
                waitUntilShown(oven)

                val hob = getString(Res.string.leaving_thing_hob)
                tapDescription(getString(Res.string.leaving_remove, hob))
                waitUntilDoesNotExist(hasText(hob), WAIT)
                waitUntilShown(getString(Res.string.leaving_removed, hob))
                // Undo isn't offered again after a visit to the collection.
                tapText(Res.string.leaving_add_items)
                waitUntilShown(Res.string.leaving_coll_done)
                pressBack()
                waitUntilShown(Res.string.leaving_add_items)
                waitForIdle()
                onNodeWithTextCount(getString(Res.string.leaving_undo), 0)
            }
            launchApp {
                openEveryday()
                val oven = getString(Res.string.leaving_thing_oven)
                waitUntilShown(oven)
                onNodeWithTextCount(getString(Res.string.leaving_thing_hob), 0)
                assertEquals(oven, order(handles()).first())
            }
        }

    @Test
    fun `AC-11 the order changes by dragging a handle and by a screen reader action`() =
        flow {
            launchApp {
                openEveryday()
                val (oven, hob, window, lights) = everydayNames()
                val handles = handles()
                assertEquals(listOf(oven, hob, window, lights), order(handles))

                // A screen reader's "Move down" on the first row.
                moveDown(oven)
                waitUntil(timeoutMillis = WAIT) { order(handles) == listOf(hob, oven, window, lights) }

                // A finger drags the last row two rows up.
                val rowHeight = 68
                onNode(hasContentDescription(getString(Res.string.leaving_move, lights))).performTouchInput {
                    down(center)
                    repeat(20) { moveBy(Offset(0f, -rowHeight.dp.toPx() / 10)) }
                    up()
                }
                waitUntil(timeoutMillis = WAIT) { order(handles) == listOf(hob, lights, oven, window) }
            }
            launchApp {
                openEveryday()
                val (oven, hob, window, lights) = everydayNames()
                val handles = handles()
                waitUntil(timeoutMillis = WAIT) { order(handles) == listOf(hob, lights, oven, window) }
            }
        }

    @Test
    fun `AC-16 AC-18 renaming refuses a taken name, and deleting returns to the hall`() =
        flow {
            launchApp {
                openEveryday()
                openMenu(Res.string.leaving_list_rename)
                waitUntilShown(Res.string.leaving_save)
                onNode(hasSetTextAction()).performTextReplacement("away FOR days")
                tapText(Res.string.leaving_save)
                waitUntilShown(Res.string.leaving_list_name_taken)
                onNode(hasSetTextAction()).performTextReplacement("Workdays")
                tapText(Res.string.leaving_save)
                waitUntilDoesNotExist(hasSetTextAction(), WAIT)
                waitUntilShown("Workdays")

                openMenu(Res.string.leaving_list_delete)
                tapText(Res.string.leaving_delete)
                waitUntilShown(Res.string.leaving_list_new)
                waitUntilDoesNotExist(hasText("Workdays"), WAIT)
            }
            launchApp {
                waitUntilShown(Res.string.leaving_list_new)
                onNodeWithTextCount("Workdays", 0)
                onNodeWithTextCount(getString(Res.string.leaving_list_everyday), 0)
                // The only list left can't be deleted (AC-18).
                tapText("Away for days")
                waitUntilShown(Res.string.leaving_add_items)
                onNode(hasContentDescription(getString(Res.string.leaving_list_menu))).performClick()
                waitUntilShown(Res.string.leaving_list_rename)
                onNodeWithTextCount(getString(Res.string.leaving_list_delete), 0)
            }
        }

    @Test
    fun `AC-109 AC-110 what can't be stored is said, and nothing is lost`() =
        flow {
            launchApp { openEveryday() }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER no_rename BEFORE UPDATE ON leaving_list BEGIN SELECT RAISE(ABORT, 'no'); END",
            )
            changeDatabase(
                addon.id,
                "CREATE TRIGGER no_delete BEFORE DELETE ON leaving_item BEGIN SELECT RAISE(ABORT, 'no'); END",
            )
            launchApp {
                openEveryday()
                openMenu(Res.string.leaving_list_rename)
                waitUntilShown(Res.string.leaving_save)
                onNode(hasSetTextAction()).performTextReplacement("Workdays")
                tapText(Res.string.leaving_save)
                // The dialog stays, with what was typed.
                waitUntilShown(Res.string.leaving_save_failed)
                waitUntilShown("Workdays")
                pressBack()
                tapText(Res.string.leaving_discard)

                openMenu(Res.string.leaving_list_delete)
                tapText(Res.string.leaving_delete)
                waitUntilShown(Res.string.leaving_delete_failed)

                val oven = getString(Res.string.leaving_thing_oven)
                tapDescription(getString(Res.string.leaving_remove, oven))
                waitUntilShown(Res.string.leaving_save_failed)
                waitUntilShown(oven)
            }
            launchApp {
                openEveryday()
                val names = everydayNames()
                val handles = handles()
                waitUntil(timeoutMillis = WAIT) { order(handles) == names }
            }
        }

    @Test
    fun `AC-109 an order that can't be stored goes back`() =
        flow {
            launchApp { openEveryday() }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER no_order BEFORE UPDATE ON leaving_item BEGIN SELECT RAISE(ABORT, 'no'); END",
            )
            launchApp {
                openEveryday()
                val names = everydayNames()
                val handles = handles()
                moveDown(names.first())
                waitUntilShown(Res.string.leaving_save_failed)
                waitUntil(timeoutMillis = WAIT) { order(handles) == names }
            }
        }

    @Test
    fun `AC-16 AC-17 a name stops at 30 characters, and at 10 lists there is no New list`() =
        flow {
            launchApp { koin ->
                waitUntilShown(Res.string.leaving_list_new)
                val lists = koin.get<ListRepository>()
                repeat(7) { lists.add(checkNotNull(ListName.of("Test list $it")), emptyMap()) }
                waitUntilShown("Test list 6")
                // Under nine lists, it is below the screen's edge.
                val new = hasText(getString(Res.string.leaving_list_new)) and hasClickAction()
                waitUntilExactlyOneExists(new, WAIT)
                onNode(new).performScrollTo().performClick()
                waitUntilShown(Res.string.leaving_save)
                val name = "a".repeat(30)
                onNode(hasSetTextAction()).performTextInput(name)
                onNode(hasSetTextAction()).performTextInput("b")
                tapText(Res.string.leaving_save)
                waitUntilShown(Res.string.leaving_list_empty)
                waitUntilShown(name)
                pressBack()
                waitUntilShown("Test list 6")
                waitUntilDoesNotExist(hasText(getString(Res.string.leaving_list_new)), WAIT)
            }
        }

    @Test
    fun `AC-17 a list with 100 things says it is full`() =
        flow {
            launchApp { koin ->
                waitUntilOne(keyOf(getString(Res.string.leaving_list_everyday)))
                val lists = koin.get<ListRepository>()
                val items = koin.get<ItemRepository>()
                val everyday = (lists.lists.first { it.isNotEmptyList() } as Outcome.Success).value.first()
                repeat(MAX_ITEMS - everyday.checks.size - everyday.takes.size) {
                    items.addThing(everyday.id, ReadyThing.OVEN)
                }
                openEveryday()
                tapText(Res.string.leaving_add_items)
                tapDescription(getString(Res.string.leaving_thing_kettle))
                waitUntilShown(Res.string.leaving_list_full)
                waitUntilShown(Res.string.leaving_coll_done)
            }
        }

    @Test
    fun `AC-108 lists that can't be read say so`() =
        flow {
            launchApp { openEveryday() }
            changeDatabase(addon.id, "DROP TABLE leaving_item")

            launchApp { waitUntilShown(Res.string.leaving_load_failed) }
        }

    @Test
    fun `AC-20 AC-23 AC-32 AC-34 an own thing is made, changed and deleted`() =
        flow {
            val tank = "Fish tank"
            launchApp {
                openEveryday()
                makeAquarium()
                pressBack()
                waitUntilShown(getString(Res.string.leaving_degrees, 20))
                changeToFishTank()
            }
            launchApp {
                openEveryday()
                waitUntilShown(tank)
                waitUntilShown(tankLine())

                // Yours took the change over: the next one is set up like it.
                tapText(Res.string.leaving_add_items)
                tapDescription(getString(Res.string.leaving_coll_in_list, tank, 1))
                waitUntilDescribed(getString(Res.string.leaving_coll_in_list, tank, 2))
                pressBack()
                waitUntilCount(tankLine(), 2)

                // Changed through Edit yours, only Yours changes.
                tapText(Res.string.leaving_add_items)
                manage(tank)
                type(Res.string.leaving_name_label, "Tank")
                tapText(Res.string.leaving_item_save)
                waitUntilDescribed(getString(Res.string.leaving_coll_in_list, "Tank", 2))
                pressBack()
                waitUntilCount(tank, 2)

                tapText(Res.string.leaving_add_items)
                manage("Tank")
                scrollAndTap(Res.string.leaving_own_delete)
                waitUntilShown(getString(Res.string.leaving_own_delete_title, "Tank"))
                tapText(Res.string.leaving_delete)
                waitUntilShown(Res.string.leaving_coll_done)
                waitUntilDoesNotExist(hasText(getString(Res.string.leaving_own_manage)), WAIT)
                pressBack()
                waitUntilShown(Res.string.leaving_add_items)
                waitUntilCount(tank, 0)
            }
            launchApp {
                openEveryday()
                waitUntilShown(getString(Res.string.leaving_thing_oven))
                onNodeWithTextCount(tank, 0)
                tapText(Res.string.leaving_add_items)
                waitUntilShown(Res.string.leaving_own_new)
                onNodeWithTextCount(getString(Res.string.leaving_own_manage), 0)
            }
        }

    @Test
    fun `AC-14 a ready-made thing is changed in its list and keeps its own name`() =
        flow {
            launchApp {
                openEveryday()
                val oven = getString(Res.string.leaving_thing_oven)
                tapText(oven)
                waitUntilShown(getString(Res.string.leaving_item_edit_sub, "Everyday"))
                saveButton().assertIsEnabled()
                tapText("On")
                tapText(Res.string.leaving_item_save)
                waitUntilShown(getString(Res.string.leaving_item_line, "Kitchen", "on"))
            }
            launchApp { koin ->
                openEveryday()
                waitUntilShown(getString(Res.string.leaving_item_line, "Kitchen", "on"))
                val lists = koin.get<ListRepository>().lists.first { it.isNotEmptyList() } as Outcome.Success
                val oven =
                    lists.value
                        .first()
                        .checks
                        .first()
                // Still the phone's word for it, in whatever language.
                assertNull(oven.name)
                assertEquals(ItemState.ON, oven.state)
            }
        }

    @Test
    fun `AC-33 leaving with something typed asks first`() =
        flow {
            launchApp {
                openEveryday()
                tapText(Res.string.leaving_add_items)
                openNewForm()
                // Nothing typed: back leaves at once.
                pressBack()
                waitUntilShown(Res.string.leaving_coll_done)

                openNewForm()
                type(Res.string.leaving_name_label, "Aquarium")
                // Back is the phone's, which doesn't wait for the screen the way a tap of a test does.
                waitForIdle()
                pressBack()
                waitUntilShown(Res.string.leaving_discard_title)
                tapText(Res.string.leaving_keep_editing)
                waitUntilShown("Aquarium")
                pressBack()
                tapText(Res.string.leaving_discard)
                waitUntilShown(Res.string.leaving_coll_done)

                pressBack()
                waitUntilShown(Res.string.leaving_add_items)
                pressBack()
                tapText(Res.string.leaving_list_new)
                waitUntilShown(Res.string.leaving_save)
                onNode(hasSetTextAction()).performTextInput("Gym")
                tapText(Res.string.leaving_cancel)
                waitUntilShown(Res.string.leaving_discard_title)
                tapText(Res.string.leaving_discard)
                waitUntilDoesNotExist(hasSetTextAction(), WAIT)
            }
            launchApp {
                waitUntilShown(Res.string.leaving_list_new)
                onNodeWithTextCount("Gym", 0)
            }
        }

    @Test
    fun `AC-109 an item that can't be stored is said, and the form keeps what was typed`() =
        flow {
            launchApp { openEveryday() }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER no_own BEFORE INSERT ON leaving_own BEGIN SELECT RAISE(ABORT, 'no'); END",
            )
            launchApp {
                openEveryday()
                tapText(Res.string.leaving_add_items)
                openNewForm()
                type(Res.string.leaving_name_label, "Aquarium")
                tapText(Res.string.leaving_item_save)
                waitUntilShown(Res.string.leaving_save_failed)
                waitUntilShown("Aquarium")
            }
        }

    /** Makes a thermostat-like thing of the user's in the everyday list, from that list and back to it. */
    private suspend fun ComposeUiTest.makeAquarium() {
        tapText(Res.string.leaving_add_items)
        openNewForm()
        saveButton().assertIsNotEnabled()
        type(Res.string.leaving_name_label, "  Aquarium  ")
        tapText(Res.string.leaving_kind_temperature)
        repeat(2) { tapDescription(getString(Res.string.leaving_temp_more)) }
        assertTapTargetsAreAccessible()
        tapText(Res.string.leaving_item_save)

        // Back in the collection, under Yours and in the list.
        waitUntilDescribed(getString(Res.string.leaving_coll_in_list, "Aquarium", 1))
        waitUntilShown(getString(Res.string.leaving_coll_done_added, 1))
    }

    /** Changes it, in the list, into a thing with words of its own, in a room of its own. */
    private suspend fun ComposeUiTest.changeToFishTank() {
        tapText("Aquarium")
        waitUntilShown(Res.string.leaving_item_edit)
        type(Res.string.leaving_name_label, "Fish tank")
        tapText(Res.string.leaving_kind_words)
        type(Res.string.leaving_words_ready, "lamp off")
        type(Res.string.leaving_words_other, "LAMP OFF")
        saveButton().assertIsNotEnabled()
        type(Res.string.leaving_words_other, "lamp on")
        scrollAndTap(Res.string.leaving_room)
        type(Res.string.leaving_room_other, "  Study ")
        tapText(Res.string.leaving_save)
        waitUntilShown("Study")
        scrollAndTap(Res.string.leaving_always_photo)
        assertTapTargetsAreAccessible()
        tapText(Res.string.leaving_item_save)
        waitUntilShown(tankLine())
    }

    private suspend fun tankLine(): String =
        getString(Res.string.leaving_item_line_photo, getString(Res.string.leaving_item_line, "Study", "lamp off"))

    private suspend fun ComposeUiTest.openNewForm() {
        val new = hasText(getString(Res.string.leaving_own_new)) and hasClickAction()
        waitUntilExactlyOneExists(new, WAIT)
        onNode(new).performScrollTo().performClick()
        waitUntilShown(Res.string.leaving_item_new)
    }

    /** Opens the form of the thing under Yours with this [name]. */
    private suspend fun ComposeUiTest.manage(name: String) {
        scrollAndTap(Res.string.leaving_own_manage)
        tapText(name)
        waitUntilShown(Res.string.leaving_item_edit)
    }

    private suspend fun ComposeUiTest.saveButton(): SemanticsNodeInteraction {
        val save = hasText(getString(Res.string.leaving_item_save)) and hasClickAction()
        waitUntilExactlyOneExists(save, WAIT)
        return onNode(save)
    }

    private suspend fun ComposeUiTest.scrollAndTap(text: StringResource) {
        val way = hasText(getString(text)) and hasClickAction()
        waitUntilExactlyOneExists(way, WAIT)
        onNode(way).performScrollTo().performClick()
    }

    private suspend fun ComposeUiTest.type(
        label: StringResource,
        text: String,
    ) {
        val field = hasSetTextAction() and hasContentDescription(getString(label), substring = true)
        waitUntilExactlyOneExists(field, WAIT)
        onNode(field).performTextReplacement(text)
    }

    private suspend fun ComposeUiTest.openEveryday() {
        tapKey(Res.string.leaving_list_everyday)
        waitUntilShown(Res.string.leaving_add_items)
        waitUntilShown(Res.string.leaving_list_order)
    }

    private suspend fun ComposeUiTest.openMenu(entry: StringResource) {
        // In the bar, which doesn't scroll.
        val menu = hasContentDescription(getString(Res.string.leaving_list_menu))
        waitUntilExactlyOneExists(menu, WAIT)
        onNode(menu).performClick()
        tapText(entry)
    }

    private suspend fun ComposeUiTest.moveDown(name: String) {
        val handle = hasContentDescription(getString(Res.string.leaving_move, name))
        val down = getString(Res.string.leaving_move_down)
        val actions = onNode(handle).fetchSemanticsNode().config[SemanticsActions.CustomActions]
        runOnUiThread { actions.single { it.label == down }.action() }
    }

    private fun Outcome<List<LeavingList>>.isNotEmptyList(): Boolean = this is Outcome.Success && value.isNotEmpty()

    private suspend fun everydayNames(): List<String> =
        listOf(
            Res.string.leaving_thing_oven,
            Res.string.leaving_thing_hob,
            Res.string.leaving_thing_window,
            Res.string.leaving_thing_lights,
        ).map { getString(it) }

    /** The names of everyday's things, under what their handles say. */
    private suspend fun handles(): Map<String, String> =
        everydayNames().associateBy { getString(Res.string.leaving_move, it) }

    /** The names of the rows, from the top, as their handles say them. */
    private fun ComposeUiTest.order(handles: Map<String, String>): List<String> {
        val isHandle =
            SemanticsMatcher("is a drag handle") { node ->
                node.config
                    .getOrNull(SemanticsProperties.ContentDescription)
                    .orEmpty()
                    .any { it in handles }
            }
        return onAllNodes(isHandle)
            .fetchSemanticsNodes()
            .sortedBy { it.positionInRoot.y }
            .map { handles.getValue(it.config[SemanticsProperties.ContentDescription].single()) }
    }

    private fun ComposeUiTest.onNodeText(text: String) = onNode(hasText(text) and hasClickAction())

    private fun ComposeUiTest.onNodeWithTextCount(
        text: String,
        count: Int,
    ) = assertEquals(count, onAllNodes(hasText(text)).fetchSemanticsNodes().size, text)

    private fun ComposeUiTest.waitUntilCount(
        text: String,
        count: Int,
    ) = waitUntil(timeoutMillis = WAIT) { onAllNodes(hasText(text)).fetchSemanticsNodes().size == count }

    private fun ComposeUiTest.waitUntilShown(text: String) = waitUntilExactlyOneExists(hasText(text), WAIT)

    private suspend fun ComposeUiTest.waitUntilShown(text: StringResource) = waitUntilShown(getString(text))

    private fun ComposeUiTest.waitUntilDescribed(label: String) =
        waitUntilExactlyOneExists(hasContentDescription(label), WAIT)

    private fun ComposeUiTest.tapText(text: String) {
        val way = hasText(text) and hasClickAction()
        waitUntilExactlyOneExists(way, WAIT)
        onNode(way).performClick()
    }

    private suspend fun ComposeUiTest.tapText(text: StringResource) = tapText(getString(text))

    private fun ComposeUiTest.tapDescription(label: String) {
        val way = hasContentDescription(label) and hasClickAction()
        waitUntilExactlyOneExists(way, WAIT)
        onNode(way).performScrollTo().performClick()
    }
}
