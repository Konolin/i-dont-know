package com.konolin.idontknow.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.ui.AppTheme
import com.konolin.idontknow.core.ui.spacing
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.ic_open
import org.jetbrains.compose.resources.painterResource

/** What Material uses for the content of anything disabled. */
private const val DISABLED_ALPHA = 0.38f

/** A row of a list that opens something, with an optional second line of [detail]. */
@Composable
fun ListRow(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    detail: String? = null,
    isEnabled: Boolean = true,
    icon: @Composable () -> Unit = {},
) {
    Surface(
        onClick = onClick,
        enabled = isEnabled,
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            modifier =
                Modifier
                    .alpha(if (isEnabled) 1f else DISABLED_ALPHA)
                    .heightIn(min = 56.dp)
                    .padding(MaterialTheme.spacing.large),
        ) {
            icon()
            Column(Modifier.weight(1f)) {
                Text(text, style = MaterialTheme.typography.titleMedium)
                if (detail != null) {
                    Text(
                        detail,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            Icon(
                painterResource(Res.drawable.ic_open),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** A [ListRow] for [addon], with its icon and in the colour of its room. */
@Composable
fun AddonRow(
    addon: Addon,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    detail: String? = null,
    isEnabled: Boolean = true,
) {
    AppTheme(addon.roomColor) {
        ListRow(text, onClick, modifier, detail, isEnabled) {
            Icon(
                painterResource(addon.icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}
