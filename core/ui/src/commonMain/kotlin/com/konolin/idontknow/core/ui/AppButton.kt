package com.konolin.idontknow.core.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** The filled button for the main thing to do on a screen. */
@Composable
public fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.large,
        contentPadding =
            PaddingValues(horizontal = MaterialTheme.spacing.section, vertical = MaterialTheme.spacing.medium),
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        Text(text)
    }
}
