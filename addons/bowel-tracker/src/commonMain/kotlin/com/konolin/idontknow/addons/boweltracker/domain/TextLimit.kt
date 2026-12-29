package com.konolin.idontknow.addons.boweltracker.domain

/**
 * What a text field holds after the user typed or pasted something that turned [before] into [after]. Only the new part
 * is cut, at the end of what fits into [maxLength] code points; the text that was there already stays (AC-21).
 */
fun limitAddedText(
    before: String,
    after: String,
    maxLength: Int,
): String {
    val tooMany = after.codePointCount() - maxLength
    if (tooMany <= 0) return after
    // What both have at the start and at the end was there already. The rest is new. Neither half of an emoji is taken
    // alone: the two functions of the standard library see to that.
    val start = before.commonPrefixWith(after).length
    val end = after.length - before.substring(start).commonSuffixWith(after.substring(start)).length
    val added = after.substring(start, end)
    return after.take(start) + added.takeCodePoints(added.codePointCount() - tooMany) + after.substring(end)
}
