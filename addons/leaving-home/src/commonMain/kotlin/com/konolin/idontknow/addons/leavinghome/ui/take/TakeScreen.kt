// Sizes of the tiles are those of the mockup (docs/design/hall/screens/take.html).
package com.konolin.idontknow.addons.leavinghome.ui.take

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.leavinghome.domain.Item
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_add
import com.konolin.idontknow.addons.leavinghome.resources.leaving_done
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_minus
import com.konolin.idontknow.addons.leavinghome.resources.leaving_remove
import com.konolin.idontknow.addons.leavinghome.resources.leaving_removed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_always
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_take_today_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_undo
import com.konolin.idontknow.addons.leavinghome.ui.AddTile
import com.konolin.idontknow.addons.leavinghome.ui.TileGrid
import com.konolin.idontknow.addons.leavinghome.ui.drawing.ThingImage
import com.konolin.idontknow.addons.leavinghome.ui.itemName
import com.konolin.idontknow.addons.leavinghome.ui.listName
import com.konolin.idontknow.core.ui.AddonTopBar
import com.konolin.idontknow.core.ui.AppButton
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.Uuid

/** A tile with its minus above the picture: taller than drawn, so that the two don't lie over each other. */
private val TileHeight = 132.dp

/** Where the things to take lead to. Each gets the list that is shown. */
internal class TakeNavigation(
    val onBack: () -> Unit,
    val onAdd: (listId: Uuid, onlyToday: Boolean) -> Unit,
    val onOpenItem: (listId: Uuid, itemId: Uuid) -> Unit,
)

/** The things to take with a list: those for every time and those only for today (AC-35). */
@Composable
internal fun TakeScreen(
    openedWith: Uuid,
    navigation: TakeNavigation,
    viewModel: TakeViewModel = koinViewModel { parametersOf(openedWith) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state is TakeUiState.Gone) {
        if (state is TakeUiState.Gone) navigation.onBack()
    }
    val loaded = state as? TakeUiState.Loaded
    val snackbar = remember { SnackbarHostState() }
    Messages(loaded?.message, snackbar, viewModel)
    Scaffold(
        topBar = {
            AddonTopBar(
                stringResource(Res.string.leaving_take),
                navigation.onBack,
                subtitle = stringResource(Res.string.leaving_take_sub),
            )
        },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            AppButton(
                stringResource(Res.string.leaving_done),
                navigation.onBack,
                Modifier
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
                    ).fillMaxWidth()
                    .padding(MaterialTheme.spacing.screen),
            )
        },
    ) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
            modifier =
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = MaterialTheme.spacing.screen, vertical = MaterialTheme.spacing.tiny),
        ) {
            if (state is TakeUiState.Failed) Text(stringResource(Res.string.leaving_load_failed))
            if (loaded != null) {
                ListChoice(loaded.lists, loaded.list.id, viewModel::choose)
                // An Undo belongs to what was just done here: it isn't offered again after another screen.
                val tiles =
                    TileActions(
                        onAdd = { onlyToday ->
                            viewModel.messageShown()
                            navigation.onAdd(loaded.list.id, onlyToday)
                        },
                        onOpen = { itemId ->
                            viewModel.messageShown()
                            navigation.onOpenItem(loaded.list.id, itemId)
                        },
                        onRemove = viewModel::remove,
                    )
                Sections(loaded.list, tiles)
            }
        }
    }
}

private class TileActions(
    val onAdd: (onlyToday: Boolean) -> Unit,
    val onOpen: (Uuid) -> Unit,
    val onRemove: (Uuid) -> Unit,
)

@Composable
private fun Sections(
    list: LeavingList,
    actions: TileActions,
) {
    val (today, always) = list.takes.partition { it.onlyToday }
    Section(stringResource(Res.string.leaving_take_always), null, always, actions) { actions.onAdd(false) }
    Section(
        stringResource(Res.string.leaving_take_today),
        stringResource(Res.string.leaving_take_today_sub),
        today,
        actions,
    ) { actions.onAdd(true) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ListChoice(
    lists: List<LeavingList>,
    chosen: Uuid,
    onChoose: (Uuid) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        modifier = Modifier.selectableGroup(),
    ) {
        lists.forEach { list ->
            val isChosen = list.id == chosen
            val colors = MaterialTheme.colorScheme
            Surface(
                color = if (isChosen) colors.primary else colors.surfaceContainer,
                contentColor = if (isChosen) colors.onPrimary else colors.onSurface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.selectable(isChosen, role = Role.Tab) { onChoose(list.id) },
            ) {
                Text(
                    listName(list.name, list.starter),
                    fontWeight = FontWeight.Medium,
                    modifier =
                        Modifier
                            .heightIn(min = 48.dp)
                            .padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.medium),
                )
            }
        }
    }
}

@Composable
private fun Section(
    title: String,
    subtitle: String?,
    things: List<Item>,
    actions: TileActions,
    onAdd: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(MaterialTheme.spacing.medium)) {
            Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(MaterialTheme.spacing.medium))
            TileGrid(
                things,
                MaterialTheme.spacing.small,
                last = { modifier -> AddTile(stringResource(Res.string.leaving_add), TileHeight, onAdd, modifier) },
            ) { item, modifier -> key(item.id) { Tile(item, actions, modifier) } }
        }
    }
}

/** A thing to take: a tap opens its form, the minus takes it off the list. They don't lie over each other. */
@Composable
private fun Tile(
    item: Item,
    actions: TileActions,
    modifier: Modifier = Modifier,
) {
    val name = itemName(item)
    Surface(
        color = MaterialTheme.colorScheme.background,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = { actions.onRemove(item.id) }, modifier = Modifier.align(Alignment.End)) {
                Icon(
                    painterResource(Res.drawable.leaving_minus),
                    contentDescription = stringResource(Res.string.leaving_remove, name),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { actions.onOpen(item.id) }
                        .heightIn(min = 56.dp)
                        .padding(start = MaterialTheme.spacing.tiny, end = MaterialTheme.spacing.tiny)
                        .padding(bottom = MaterialTheme.spacing.medium),
            ) {
                ThingImage(item.picture, isReady = true, null, Modifier.size(44.dp))
                Text(
                    name,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Says at the bottom that a thing was removed, with a way back, or that something wasn't stored (AC-12). */
@Composable
private fun Messages(
    message: TakeMessage?,
    snackbar: SnackbarHostState,
    viewModel: TakeViewModel,
) {
    val removed = (message as? TakeMessage.Removed)?.removal?.item
    val removedName = if (removed == null) "" else itemName(removed)
    LaunchedEffect(message) {
        when (message) {
            null -> {
                return@LaunchedEffect
            }

            is TakeMessage.Removed -> {
                val result =
                    snackbar.showSnackbar(
                        message = getString(Res.string.leaving_removed, removedName),
                        actionLabel = getString(Res.string.leaving_undo),
                        duration = SnackbarDuration.Long,
                    )
                if (result == SnackbarResult.ActionPerformed) viewModel.putBack(message.removal)
            }

            TakeMessage.SaveFailed -> {
                snackbar.showSnackbar(getString(Res.string.leaving_save_failed))
            }
        }
        viewModel.messageShown()
    }
}
