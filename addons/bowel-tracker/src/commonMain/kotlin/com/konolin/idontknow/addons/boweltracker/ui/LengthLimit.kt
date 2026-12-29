package com.konolin.idontknow.addons.boweltracker.ui

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.delete
import com.konolin.idontknow.addons.boweltracker.domain.limitAddedText

/** Drops the part of typed or pasted text that doesn't fit, and keeps what was there (AC-21). */
internal class LengthLimit(
    /** In code points, so an emoji doesn't count twice. */
    private val maxLength: Int,
) : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        if (changes.changeCount == 0) return
        val first = changes.getRange(0).min
        val end = changes.getRange(changes.changeCount - 1).max
        val typed = asCharSequence().toString()
        val cut = typed.length - limitAddedText(typed, first..<end, maxLength).length
        if (cut > 0) delete(end - cut, end)
    }
}
