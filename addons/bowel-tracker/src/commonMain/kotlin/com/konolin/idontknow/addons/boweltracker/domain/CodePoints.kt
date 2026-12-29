package com.konolin.idontknow.addons.boweltracker.domain

/** The number of Unicode code points: an emoji outside the basic plane is two `Char`s but one code point. */
internal fun String.codePointCount(): Int =
    length - (1..lastIndex).count { this[it].isLowSurrogate() && this[it - 1].isHighSurrogate() }
