package com.konolin.idontknow.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.ui.BarButton
import com.konolin.idontknow.core.ui.TopBar
import com.konolin.idontknow.core.ui.spacing
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.ic_close
import com.konolin.idontknow.resources.menu_about
import com.konolin.idontknow.resources.menu_backup
import com.konolin.idontknow.resources.menu_close
import com.konolin.idontknow.resources.menu_floor
import com.konolin.idontknow.resources.menu_floor_ground
import com.konolin.idontknow.resources.menu_house
import com.konolin.idontknow.resources.menu_privacy
import com.konolin.idontknow.resources.menu_rearrange
import com.konolin.idontknow.shell.LoadFailed
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** [content] with the side menu over it while [drawer] is open (AC-57). */
@Composable
fun MenuDrawer(
    drawer: DrawerState,
    actions: MenuActions,
    content: @Composable () -> Unit,
) {
    ModalNavigationDrawer(
        drawerState = drawer,
        // Only to close it: from the edge of the screen Android's own back gesture starts.
        gesturesEnabled = drawer.isOpen,
        drawerContent = {
            // Given the state, the sheet closes on back.
            ModalDrawerSheet(
                drawerState = drawer,
                drawerContainerColor = MaterialTheme.colorScheme.background,
                modifier = Modifier.width(300.dp),
            ) {
                // A closed menu is still there, beside the screen, where a screen reader would find what is in it.
                if (drawer.isOpen || drawer.targetValue == DrawerValue.Open) {
                    Menu(actions)
                }
            }
        },
        content = content,
    )
}

@Composable
private fun Menu(
    actions: MenuActions,
    viewModel: MenuViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    MenuContent(state, actions, onRetry = viewModel::loadAgain)
}

@Composable
fun MenuContent(
    state: MenuUiState,
    actions: MenuActions,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        // The button is where the one that opened the menu was.
        TopBar(stringResource(Res.string.menu_house)) {
            BarButton(Res.drawable.ic_close, label = stringResource(Res.string.menu_close), onClick = actions.close)
        }
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = MaterialTheme.spacing.screen)) {
            when (state) {
                MenuUiState.Loading -> {}

                MenuUiState.Failed -> {
                    LoadFailed(onRetry)
                }

                is MenuUiState.Loaded -> {
                    state.floors.forEachIndexed { number, addons ->
                        MenuRow(floorName(number), onClick = { actions.showFloor(number) }, detail = roomNames(addons))
                    }
                }
            }
            HorizontalDivider(
                Modifier.padding(horizontal = MaterialTheme.spacing.screen, vertical = MaterialTheme.spacing.small),
            )
            if (state is MenuUiState.Loaded && state.canRearrange) {
                MenuRow(stringResource(Res.string.menu_rearrange), actions.rearrange)
            }
            MenuRow(stringResource(Res.string.menu_backup), actions.openBackup)
            MenuRow(stringResource(Res.string.menu_privacy), actions.openPrivacy)
            MenuRow(stringResource(Res.string.menu_about), actions.openAbout)
        }
    }
}

@Composable
private fun floorName(number: Int): String =
    if (number == 0) stringResource(Res.string.menu_floor_ground) else stringResource(Res.string.menu_floor, number)

@Composable
private fun roomNames(addons: List<Addon>): String? =
    addons.map { stringResource(it.roomName) }.joinToString().ifEmpty { null }

@Composable
private fun MenuRow(
    text: String,
    onClick: () -> Unit,
    detail: String? = null,
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth().semantics { role = Role.Button },
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            modifier =
                Modifier
                    .heightIn(min = 56.dp)
                    .padding(horizontal = MaterialTheme.spacing.screen, vertical = MaterialTheme.spacing.small),
        ) {
            Text(text, style = MaterialTheme.typography.titleMedium)
            if (detail != null) {
                Text(
                    detail,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
