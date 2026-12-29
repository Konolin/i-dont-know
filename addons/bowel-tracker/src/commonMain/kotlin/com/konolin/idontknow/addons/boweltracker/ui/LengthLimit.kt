package com.konolin.idontknow.addons.boweltracker.ui

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.delete
import com.konolin.idontknow.addons.boweltracker.domain.codePointCount
import com.konolin.idontknow.addons.boweltracker.domain.limitAddedText

/** Drops the part of typed or pasted text that doesn't fit, and keeps what was there (AC-21). */
internal class LengthLimit(
    /** In code points, so an emoji doesn't count twice. */
    private val maxLength: Int,
    /** Whether spaces around the text don't count, for a field whose value they are cut from (AC-95). */
    private val outerSpacesFree: Boolean = false,
) : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        if (changes.changeCount == 0) return
        val first = changes.getRange(0).min
        val end = changes.getRange(changes.changeCount - 1).max
        val typed = asCharSequence().toString()
        val free = if (outerSpacesFree) typed.length - typed.trim().length else 0
        val limited = limitAddedText(typed, first..<end, maxLength + free)
        val cut = typed.length - limited.length
        // Spaces that were around the text count once something is typed beyond them.
        if (outerSpacesFree && limited.trim().codePointCount() > maxLength) {
            revertAllChanges()
        } else if (cut > 0) {
            delete(end - cut, end)
        }
    }
}
