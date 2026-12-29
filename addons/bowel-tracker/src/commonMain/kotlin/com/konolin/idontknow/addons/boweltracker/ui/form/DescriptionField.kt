package com.konolin.idontknow.addons.boweltracker.ui.form

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.delete
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.konolin.idontknow.addons.boweltracker.domain.EntryDescription
import com.konolin.idontknow.addons.boweltracker.domain.codePointCount
import com.konolin.idontknow.addons.boweltracker.domain.limitAddedText
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_description_count
import com.konolin.idontknow.addons.boweltracker.resources.bowel_description_hint
import org.jetbrains.compose.resources.stringResource

/** Drops the part of typed or pasted text that doesn't fit, and keeps what was there (AC-21). */
private object DescriptionLimit : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        if (changes.changeCount == 0) return
        val first = changes.getRange(0).min
        val end = changes.getRange(changes.changeCount - 1).max
        val typed = asCharSequence().toString()
        val cut = typed.length - limitAddedText(typed, first..<end, EntryDescription.MAX_LENGTH).length
        if (cut > 0) delete(end - cut, end)
    }
}

/** The notes of an entry, with the number of characters used (AC-20). */
@Composable
internal fun DescriptionField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
) {
    TextField(
        state = state,
        inputTransformation = DescriptionLimit,
        placeholder = { Text(stringResource(Res.string.bowel_description_hint)) },
        supportingText = {
            val count = state.text.toString().codePointCount()
            Text(stringResource(Res.string.bowel_description_count, count))
        },
        colors =
            TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
        modifier = modifier,
    )
}
