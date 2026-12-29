package com.konolin.idontknow.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.konolin.idontknow.core.ui.AppButton
import com.konolin.idontknow.core.ui.spacing
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.home_load_failed
import com.konolin.idontknow.resources.home_retry
import org.jetbrains.compose.resources.stringResource

/** What every screen shows instead of its content while the list of added addons can't be read (AC-44, AC-65). */
@Composable
fun LoadFailed(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MessageWithButton(
        message = stringResource(Res.string.home_load_failed),
        button = stringResource(Res.string.home_retry),
        onClick = onRetry,
        modifier = modifier,
    )
}

/** A screen or a sheet that has nothing to show but knows what to do next. */
@Composable
fun MessageWithButton(
    message: String,
    button: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.section),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth().padding(MaterialTheme.spacing.screen),
    ) {
        Text(message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        AppButton(button, onClick)
    }
}
