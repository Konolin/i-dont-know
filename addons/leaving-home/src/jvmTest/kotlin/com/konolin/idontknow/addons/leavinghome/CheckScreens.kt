package com.konolin.idontknow.addons.leavinghome

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.waitUntilDoesNotExist
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.domain.WINDOWS
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_add_items
import com.konolin.idontknow.addons.leavinghome.resources.leaving_close_sheet
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_everyday
import com.konolin.idontknow.addons.leavinghome.resources.leaving_more
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note_edit
import com.konolin.idontknow.addons.leavinghome.resources.leaving_note_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_now_it
import com.konolin.idontknow.addons.leavinghome.resources.leaving_room_kitchen
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save
import com.konolin.idontknow.addons.leavinghome.resources.leaving_sheet_line
import com.konolin.idontknow.addons.leavinghome.resources.leaving_should
import com.konolin.idontknow.addons.leavinghome.resources.leaving_skip
import com.konolin.idontknow.addons.leavinghome.resources.leaving_start
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stay
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_hob
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_keys
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_lights
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_oven
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_phone
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_wallet
import com.konolin.idontknow.addons.leavinghome.resources.leaving_thing_window
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ticked
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant
import java.util.TimeZone as PhoneZone

// What the flow tests of the check and of the things to take do on a screen.

private const val WAIT = 5_000L

/** The width of the phone a flow test shows the app on. */
private val SCREEN_WIDTH = 360.dp

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.waitUntilShown(text: String) = waitUntilExactlyOneExists(hasText(text), WAIT)

@OptIn(ExperimentalTestApi::class)
internal suspend fun ComposeUiTest.waitUntilShown(text: StringResource) = waitUntilShown(getString(text))

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.waitUntilGone(text: String) = waitUntilDoesNotExist(hasText(text), WAIT)

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.waitUntilOne(matcher: SemanticsMatcher) = waitUntilExactlyOneExists(matcher, WAIT)

internal fun ComposeUiTest.tap(matcher: SemanticsMatcher) {
    waitUntilOne(matcher)
    val node = onNode(matcher)
    // Only what is in a scrolling part of the screen can be scrolled to.
    if (generateSequence(node.fetchSemanticsNode().parent) { it.parent }.any { hasScrollAction().matches(it) }) {
        node.performScrollTo()
    }
    node.performClick()
}

internal fun ComposeUiTest.tapText(text: String) = tap(hasText(text) and hasClickAction())

internal suspend fun ComposeUiTest.tapText(text: StringResource) = tapText(getString(text))

internal fun ComposeUiTest.tapDescription(label: String) = tap(hasContentDescription(label) and hasClickAction())

internal fun ComposeUiTest.typeIntoTheField(text: String) {
    waitUntilOne(hasSetTextAction())
    onNode(hasSetTextAction()).performTextReplacement(text)
}

/** A row of a thing to check, or the tile of a thing to take: what a tap ticks. */
internal fun thingCalled(name: String): SemanticsMatcher = hasText(name) and isToggleable()

internal fun ComposeUiTest.tapThing(name: String) = tap(thingCalled(name))

/** Waits until the row of [name] shows [line] under it. */
internal fun ComposeUiTest.waitUntilRow(
    name: String,
    line: String,
) = waitUntilOne(thingCalled(name) and hasText(line))

/** The key of a list on the rack. The sign on the door names the list too, with more than its name. */
internal fun keyOf(name: String): SemanticsMatcher =
    hasClickAction() and
        SemanticsMatcher("has only the text '$name'") { node ->
            node.config.getOrNull(SemanticsProperties.Text)?.map { it.text } == listOf(name)
        }

internal suspend fun ComposeUiTest.tapKey(list: StringResource) = tap(keyOf(getString(list)))

internal suspend fun ComposeUiTest.openEveryday() {
    tapKey(Res.string.leaving_list_everyday)
    waitUntilShown(Res.string.leaving_add_items)
}

/** From the list on the screen to its check. */
internal suspend fun ComposeUiTest.startCheck() {
    tapText(Res.string.leaving_start)
    waitUntilShown(Res.string.leaving_stay)
}

/** Opens the sheet of a thing: [named] is its name and room, such as "Oven, Kitchen". */
internal suspend fun ComposeUiTest.openSheet(named: String) = tapDescription(getString(Res.string.leaving_more, named))

internal suspend fun left(
    left: Int,
    of: Int,
): String = getString(Res.string.leaving_left, left, of)

/** The switch for someone who stays home, which is the only one that can be toggled under that name. */
internal suspend fun staySwitch(): SemanticsMatcher = thingCalled(getString(Res.string.leaving_stay))

/** The colour of the glass of each window of the house, which says [label] to a screen reader. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.glass(label: String): List<Int> {
    waitUntilOne(hasContentDescription(label))
    val image = onNode(hasContentDescription(label)).captureToImage().toPixelMap()
    // The drawing is 390 units wide; the point is in a pane, beside the bars of the window.
    val unit = image.width / 390f
    return List(WINDOWS) { image[((33 + it * 60) * unit).toInt(), (55 * unit).toInt()].hashCode() }
}

/** Checks that the first [lit] windows of the house are lit and the others have the [dark] glass. */
internal fun ComposeUiTest.assertLitWindows(
    lit: Int,
    label: String,
    dark: Int,
) {
    waitForIdle()
    assertEquals(List(WINDOWS) { it < lit }, glass(label).map { it != dark }, "lit windows at '$label'")
}

/** The tops of what is on the screen, to see in which order things stand. Also of what is scrolled away. */
internal fun ComposeUiTest.topOf(matcher: SemanticsMatcher): Float {
    waitUntilOne(matcher)
    return onNode(matcher).fetchSemanticsNode().positionInRoot.y
}

/**
 * Checks that every text of the screen lies within its width, which large text could push it out of (AC-127). It
 * can't tell whether a text is cut off inside its own box: what Compose reports for that doesn't match what it draws.
 * With [mayScrollSideways] what can be scrolled to that way is left out, as the keys of the hall (AC-2).
 */
internal fun ComposeUiTest.assertTextsStayOnScreen(mayScrollSideways: Boolean = false) {
    val texts =
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes()
            .filterNot { node ->
                mayScrollSideways &&
                    generateSequence(node.parent) { it.parent }
                        .any { SemanticsProperties.HorizontalScrollAxisRange in it.config }
            }
    assertTrue(texts.isNotEmpty(), "There is no text on this screen")
    texts.forEach { node ->
        val text = node.config[SemanticsProperties.Text].joinToString { it.text }
        val left = node.positionInRoot.x
        val width = with(density) { SCREEN_WIDTH.toPx() }
        assertTrue(left >= 0f && left + node.size.width <= width, "'$text' ends beside the screen")
    }
}

/** 13:56 on the phones of these tests. */
internal val LEAVING = Instant.parse("2026-12-29T12:56:00Z")

internal const val HOME_ZONE = "Europe/Berlin"

internal const val CHECKS = "SELECT COUNT(*) FROM leaving_check"
internal const val CHECKED_THINGS = "SELECT COUNT(*) FROM leaving_check_item"

/** Runs [test] with the phone in the time zone [id]. */
internal fun inZone(
    id: String,
    test: () -> Unit,
) {
    val before = PhoneZone.getDefault()
    PhoneZone.setDefault(PhoneZone.getTimeZone(id))
    try {
        test()
    } finally {
        PhoneZone.setDefault(before)
    }
}

internal suspend fun names(): List<String> =
    listOf(
        Res.string.leaving_thing_oven,
        Res.string.leaving_thing_hob,
        Res.string.leaving_thing_window,
        Res.string.leaving_thing_lights,
    ).map { getString(it) }

internal suspend fun ovenInKitchen(): String =
    "${getString(Res.string.leaving_thing_oven)}, ${getString(Res.string.leaving_room_kitchen)}"

internal suspend fun should(word: StringResource): String = getString(Res.string.leaving_should, getString(word))

internal suspend fun sheetLine(word: StringResource): String =
    getString(Res.string.leaving_sheet_line, getString(Res.string.leaving_room_kitchen), getString(word))

internal suspend fun nowIt(word: StringResource): String = getString(Res.string.leaving_now_it, getString(word))

/** Such as "Off, 13:56". */
internal suspend fun ticked(
    word: StringResource,
    time: String,
): String = getString(Res.string.leaving_ticked, getString(word).replaceFirstChar(Char::uppercase), time)

internal suspend fun ComposeUiTest.skip(named: String) {
    openSheet(named)
    tapText(Res.string.leaving_skip)
    waitUntilGone(getString(Res.string.leaving_note_sub))
}

internal suspend fun ComposeUiTest.closeSheet() {
    tapDescription(getString(Res.string.leaving_close_sheet))
    waitUntilGone(getString(Res.string.leaving_note_sub))
}

/** Writes the first note of the oven and returns to the check. */
internal suspend fun ComposeUiTest.writeNote(note: String) {
    openSheet(ovenInKitchen())
    tapText(Res.string.leaving_note)
    typeIntoTheField(note)
    tapText(Res.string.leaving_save)
    waitUntilShown(Res.string.leaving_note_edit)
    closeSheet()
    waitUntilRow(getString(Res.string.leaving_thing_oven), note)
}

internal suspend fun ComposeUiTest.openNote() {
    openSheet(ovenInKitchen())
    tapText(Res.string.leaving_note_edit)
    waitUntilShown(Res.string.leaving_save)
}

internal suspend fun ComposeUiTest.tickAll() {
    val things =
        names() +
            listOf(Res.string.leaving_thing_keys, Res.string.leaving_thing_wallet, Res.string.leaving_thing_phone)
                .map { getString(it) }
    things.forEach {
        tapThing(it)
        waitUntilOne(thingCalled(it) and isOn())
    }
}
