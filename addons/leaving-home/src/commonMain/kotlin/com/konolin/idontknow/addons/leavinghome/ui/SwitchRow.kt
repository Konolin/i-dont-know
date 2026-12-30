package com.konolin.idontknow.addons.leavinghome.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.core.ui.spacing

/** A setting that is on or off. The whole row switches, so that a screen reader reads the text with the switch. */
@Composable
internal fun SwitchRow(
    title: String,
    subtitle: String,
    isOn: Boolean,
    modifier: Modifier = Modifier,
    onChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        modifier =
            modifier
                .fillMaxWidth()
                .toggleable(isOn, role = Role.Switch, onValueChange = onChange)
                .heightIn(min = 64.dp)
                .padding(vertical = MaterialTheme.spacing.small),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        val colors = MaterialTheme.colorScheme
        Switch(
            checked = isOn,
            onCheckedChange = null,
            colors =
                SwitchDefaults.colors(
                    uncheckedThumbColor = colors.surfaceContainer,
                    uncheckedTrackColor = colors.outline,
                    uncheckedBorderColor = colors.outline,
                ),
        )
    }
}
