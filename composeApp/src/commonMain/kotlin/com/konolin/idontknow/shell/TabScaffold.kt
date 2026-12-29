package com.konolin.idontknow.shell

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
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

/** How far the Add button reaches above the bar. */
val ADD_BUTTON_RISE = 18.dp

private val ADD_BUTTON_SIZE = 52.dp

/** The ring around the Add button, which parts it from what is behind it. */
private val ADD_BUTTON_RING = 4.dp

/** What an icon of the bar takes with its background. */
private val ICON_HEIGHT = 32.dp

/** As round as the button, seen from the same centre. */
private val addButtonRingShape = RoundedCornerShape(20.dp)

/** One of the four screens with the top bar and the bottom bar (AC-1, AC-2). */
@Composable
fun TabScaffold(
    tab: Tab,
    bars: BarActions,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
    subtitle: String? = null,
    trailing: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        topBar = {
            TopBar(stringResource(tab.title), subtitle = subtitle, trailing = trailing) {
                BarButton(Res.drawable.ic_menu, label = stringResource(Res.string.menu_open), onClick = bars.openMenu)
            }
        },
        bottomBar = { BottomBar(tab, bars) },
        snackbarHost = { SnackbarHost(snackbar, Modifier.padding(bottom = ADD_BUTTON_RISE)) },
        content = content,
    )
}

@Composable
private fun BottomBar(
    selected: Tab,
    bars: BarActions,
) {
    Box(contentAlignment = Alignment.TopCenter) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier =
                    Modifier
                        .windowInsetsPadding(barInsets())
                        .heightIn(min = BOTTOM_BAR_HEIGHT)
                        .selectableGroup(),
            ) {
                val (before, after) = Tab.entries.partition { it <= Tab.TODAY }
                before.forEach { TabItem(it, isSelected = it == selected, onClick = { bars.selectTab(it) }) }
                AddLabel(bars.openQuickAdd, Modifier.weight(1f))
                after.forEach { TabItem(it, isSelected = it == selected, onClick = { bars.selectTab(it) }) }
            }
        }
        // Beside the bar and not in it: the bar would cut off what reaches above it.
        AddButton(
            bars.openQuickAdd,
            Modifier.windowInsetsPadding(barInsets().only(WindowInsetsSides.Horizontal)).offset(y = -ADD_BUTTON_RISE),
        )
    }
}

@Composable
private fun barInsets(): WindowInsets =
    WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)

@Composable
private fun AddButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(color = MaterialTheme.colorScheme.background, shape = addButtonRingShape, modifier = modifier) {
        FilledIconButton(
            onClick = onClick,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.padding(ADD_BUTTON_RING).size(ADD_BUTTON_SIZE),
        ) {
            Icon(painterResource(Res.drawable.ic_add), contentDescription = stringResource(Res.string.nav_add))
        }
    }
}

/**
 * The word under the Add button, in line with the other labels. A tap on it does the same. A screen reader only finds
 * the button, which says the same word.
 */
@Composable
private fun AddLabel(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny),
        modifier =
            modifier
                .clearAndSetSemantics {}
                // The button shows the tap.
                .clickable(interactionSource = null, indication = null, onClick = onClick)
                .padding(vertical = MaterialTheme.spacing.small),
    ) {
        Spacer(Modifier.height(ICON_HEIGHT))
        BarLabel(stringResource(Res.string.nav_add), MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun RowScope.TabItem(
    tab: Tab,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val color = if (isSelected) colors.onSurface else colors.onSurfaceVariant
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
            shape = CircleShape,
        ) {
            Icon(
                painterResource(tab.icon),
                contentDescription = null,
                tint = color,
                modifier =
                    Modifier.padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.tiny),
            )
        }
        BarLabel(stringResource(tab.label), color, weight = if (isSelected) FontWeight.Bold else null)
    }
}

@Composable
private fun BarLabel(
    text: String,
    color: Color,
    weight: FontWeight? = null,
) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(MAX_BAR_FONT_SCALE)),
    ) {
        Text(
            text = text,
            color = color,
            fontWeight = weight,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
