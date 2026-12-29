package com.konolin.idontknow.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.core.ui.BarButton
import com.konolin.idontknow.core.ui.TopBar
import com.konolin.idontknow.core.ui.spacing
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.ic_add
import com.konolin.idontknow.resources.ic_menu
import com.konolin.idontknow.resources.menu_open
import com.konolin.idontknow.resources.nav_add
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** The largest text in the bottom bar. Five items share the width, so a larger label would be cut off. */
private const val MAX_BAR_FONT_SCALE = 1.3f

/** With the phone's usual text size; larger text makes the bar a little higher. */
val BOTTOM_BAR_HEIGHT = 72.dp

/** One of the four screens with the top bar and the bottom bar (AC-1, AC-2). */
@Composable
fun TabScaffold(
    tab: Tab,
    onSelectTab: (Tab) -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        topBar = {
            TopBar(stringResource(tab.title)) {
                // TODO(#43): open the menu.
                BarButton(Res.drawable.ic_menu, label = stringResource(Res.string.menu_open), onClick = {})
            }
        },
        bottomBar = { BottomBar(tab, onSelectTab) },
        snackbarHost = { SnackbarHost(snackbar) },
        content = content,
    )
}

@Composable
private fun BottomBar(
    selected: Tab,
    onSelectTab: (Tab) -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
                    ).heightIn(min = BOTTOM_BAR_HEIGHT)
                    .selectableGroup(),
        ) {
            val (before, after) = Tab.entries.partition { it <= Tab.TODAY }
            before.forEach { TabItem(it, isSelected = it == selected, onClick = { onSelectTab(it) }) }
            // TODO(#42): open quick add.
            FilledIconButton(
                onClick = {},
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.size(56.dp),
            ) {
                Icon(painterResource(Res.drawable.ic_add), contentDescription = stringResource(Res.string.nav_add))
            }
            after.forEach { TabItem(it, isSelected = it == selected, onClick = { onSelectTab(it) }) }
        }
    }
}

@Composable
private fun RowScope.TabItem(
    tab: Tab,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val color = if (isSelected) colors.primary else colors.onSurfaceVariant
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny),
        modifier =
            Modifier
                .weight(1f)
                .selectable(selected = isSelected, role = Role.Tab, onClick = onClick)
                .padding(vertical = MaterialTheme.spacing.small),
    ) {
        // The filled background says which one is selected, not only the colour.
        Surface(
            color = if (isSelected) colors.primaryContainer else colors.surfaceContainer,
            shape = MaterialTheme.shapes.medium,
        ) {
            Icon(
                painterResource(tab.icon),
                contentDescription = null,
                tint = color,
                modifier =
                    Modifier.padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.tiny),
            )
        }
        val density = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(MAX_BAR_FONT_SCALE)),
        ) {
            Text(
                text = stringResource(tab.label),
                color = color,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
