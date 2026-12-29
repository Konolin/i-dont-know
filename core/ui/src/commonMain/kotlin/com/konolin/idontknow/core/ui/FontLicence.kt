package com.konolin.idontknow.core.ui

import com.konolin.idontknow.core.ui.resources.Res

/** The end of a line that is only there because the file is 70 characters wide; the short lines are headings. */
private val lineBreakInParagraph = Regex("(.{55})\n(?=.)")

/** A line of dashes above and below a heading. */
private val ruler = Regex("-{10,}\n")

/** The licence of the bundled font, word for word, with each paragraph in one line so that it fits any screen. */
public suspend fun fontLicence(): String =
    Res
        .readBytes("files/OFL.txt")
        .decodeToString()
        .replace(ruler, "")
        .replace(lineBreakInParagraph, "$1 ")
