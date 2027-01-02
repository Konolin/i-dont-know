package com.konolin.idontknow.core.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.core.ui.resources.Res
import com.konolin.idontknow.core.ui.resources.ic_back
import com.konolin.idontknow.core.ui.resources.nav_back
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * The bar of a screen that was opened from another one: every screen of an addon, and the shell's own screens without
 * the bottom bar (spec 000 AC-5). It is filled with the room's tint. A [subtitle] stands under the title, and [trailing]
 * buttons at its end.
 */
@Composable
public fun AddonTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    TopBar(
        title,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        subtitle = subtitle,
        modifier = modifier,
        trailing = trailing,
    ) {
        BarButton(Res.drawable.ic_back, label = stringResource(Res.string.nav_back), onClick = onBack)
    }
}

/**
 * A bar with a [title], and an optional [subtitle] under it, between the buttons in [leading] and those in [trailing].
 * Unlike Material's own bar it grows with the text, so nothing is cut off when the phone's font is set to twice its
 * size.
 */
@Composable
public fun TopBar(
    title: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.background,
    subtitle: String? = null,
    trailing: @Composable RowScope.() -> Unit = {},
    leading: @Composable RowScope.() -> Unit,
) {
    Surface(color = containerColor, modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                    ).heightIn(min = 64.dp)
                    .padding(horizontal = MaterialTheme.spacing.small),
        ) {
            leading()
            Column(Modifier.weight(1f).padding(start = MaterialTheme.spacing.small)) {
                val titleStyle = MaterialTheme.typography.headlineMedium
                // A title of one word has nowhere to break, so it gets smaller instead of breaking in two.
                val oneWord = ' ' !in title
                Text(
                    text = title,
                    style = titleStyle,
                    maxLines = if (oneWord) 1 else Int.MAX_VALUE,
                    autoSize = if (oneWord) TextAutoSize.StepBased(maxFontSize = titleStyle.fontSize) else null,
                    modifier = Modifier.semantics { heading() },
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            trailing()
        }
    }
}

/** A button in a bar that shows only an [icon]; a screen reader says [label]. */
@Composable
public fun BarButton(
    icon: DrawableResource,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(painterResource(icon), contentDescription = label)
    }
}
