package com.konolin.idontknow.addons.boweltracker.ui.drawing

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.konolin.idontknow.core.ui.spacing

/** The yellow box that says what was earned, with a smaller line under it if there is one. */
@Composable
internal fun MoneyBox(
    title: String,
    note: String?,
    titleStyle: TextStyle = MaterialTheme.typography.bodyLarge,
) {
    val colors = bathroomColors
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = colors.money,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            Modifier
                .semantics(mergeDescendants = true) {}
                .padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.medium),
        ) {
            Text(title, style = titleStyle, fontWeight = FontWeight.SemiBold)
            if (note != null) Text(note, color = colors.moneyNote, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
