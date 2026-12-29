package com.konolin.idontknow.addons.boweltracker.domain

/** The number of Unicode code points: an emoji outside the basic plane is two `Char`s but one code point. */
internal fun String.codePointCount(): Int = indices.count(::isCodePointStart)

/** The first [count] code points, or all if there are fewer. */
internal fun String.takeCodePoints(count: Int): String {
    val end = indices.filter(::isCodePointStart).getOrNull(count.coerceAtLeast(0)) ?: length
    return substring(0, end)
}

/** False only for the second half of an emoji. */
private fun String.isCodePointStart(index: Int): Boolean =
    index == 0 || !(this[index].isLowSurrogate() && this[index - 1].isHighSurrogate())
