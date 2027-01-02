package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.text.TextLayoutResult
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Checks that no text on the screen leaves out lines or breaks a word in two, which is what a box too narrow for its
 * words does (AC-60). Only lines are looked at: the sizes in the layout that a plain text reports are not the ones it
 * is drawn with.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.assertTextsAreWhole() {
    val texts = SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)
    val nodes = onAllNodes(texts, useUnmergedTree = true).fetchSemanticsNodes()
    assertTrue(nodes.isNotEmpty(), "Nothing on this screen has a text")
    runOnIdle {
        nodes.forEach { node ->
            val layouts = mutableListOf<TextLayoutResult>()
            node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
            layouts.forEach { assertFalse(isCut(it), "'${it.layoutInput.text}' is cut off") }
        }
    }
}

private fun isCut(text: TextLayoutResult): Boolean {
    val words = text.layoutInput.text.text
    val broken =
        (0 until text.lineCount - 1).any { line ->
            val end = text.getLineEnd(line)
            words.getOrNull(end - 1)?.isLetterOrDigit() == true && words.getOrNull(end)?.isLetterOrDigit() == true
        }
    return broken ||
        text.multiParagraph.didExceedMaxLines ||
        (0 until text.lineCount).any { text.isLineEllipsized(it) }
}
