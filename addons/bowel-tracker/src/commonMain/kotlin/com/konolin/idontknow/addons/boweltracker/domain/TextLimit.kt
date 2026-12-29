package com.konolin.idontknow.addons.boweltracker.domain

/**
 * What a text field holds after the user typed or pasted what is now at [added] in [text]. Only that part is cut,
 * at the end of what fits into [maxLength] code points; the text around it was there already and stays (AC-21).
 *
 * The field says what was added. Comparing the texts can't: pasting "the " before "the end" looks the same as
 * pasting it after "the ".
 */
fun limitAddedText(
    text: String,
    added: IntRange,
    maxLength: Int,
): String {
    val tooMany = text.codePointCount() - maxLength
    if (tooMany <= 0) return text
    val new = text.substring(added)
    return text.replaceRange(added, new.takeCodePoints(new.codePointCount() - tooMany))
}
