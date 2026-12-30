// Sizes of the chest of drawers are those of the mockup (docs/design/hall/screens/collection.html).
package com.konolin.idontknow.addons.leavinghome.ui.collection

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
import com.konolin.idontknow.addons.leavinghome.domain.ThingGroup
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_done
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_done_added
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_in_list
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_sub
import com.konolin.idontknow.addons.leavinghome.resources.leaving_coll_sub_today
import com.konolin.idontknow.addons.leavinghome.resources.leaving_collection
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_full
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_save_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_tab_check
import com.konolin.idontknow.addons.leavinghome.resources.leaving_tab_take
import com.konolin.idontknow.addons.leavinghome.ui.PictureTile
import com.konolin.idontknow.addons.leavinghome.ui.drawing.hallColors
import com.konolin.idontknow.addons.leavinghome.ui.form.FormTarget
import com.konolin.idontknow.addons.leavinghome.ui.listName
import com.konolin.idontknow.addons.leavinghome.ui.nameResource
import com.konolin.idontknow.core.ui.AddonTopBar
import com.konolin.idontknow.core.ui.AppButton
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.Uuid

/** Above these sizes of text the drawers show fewer things in a row. */
private const val LARGE_TEXT = 1.15f
private const val LARGEST_TEXT = 1.5f
private const val COLUMNS = 4

private val ChestShape = RoundedCornerShape(12.dp)
private val DrawerShape = RoundedCornerShape(8.dp)
private val InsideShape = RoundedCornerShape(5.dp)

@Composable
internal fun CollectionScreen(
    id: Uuid,
    opensOnTake: Boolean,
    onlyToday: Boolean,
    onBack: () -> Unit,
    onOpenForm: (FormTarget) -> Unit,
    viewModel: CollectionViewModel = koinViewModel { parametersOf(id, onlyToday) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state is CollectionUiState.Gone) {
        if (state is CollectionUiState.Gone) onBack()
    }
    CollectionContent(
        state,
        opensOnTake,
        subtitle = if (onlyToday) Res.string.leaving_coll_sub_today else Res.string.leaving_coll_sub,
        onBack,
        viewModel::add,
        viewModel::addOwn,
        // A new thing made here is only for today too.
        { onOpenForm(if (it is FormTarget.New) it.copy(onlyToday = onlyToday && it.isTake) else it) },
        viewModel::errorShown,
    )
}

@Composable
private fun CollectionContent(
    state: CollectionUiState,
    opensOnTake: Boolean,
    subtitle: StringResource,
    onBack: () -> Unit,
    onAdd: (ReadyThing) -> Unit,
    onAddOwn: (Uuid) -> Unit,
    onOpenForm: (FormTarget) -> Unit,
    onErrorShown: () -> Unit,
) {
    val loaded = state as? CollectionUiState.Loaded
    var isTake by rememberSaveable { mutableStateOf(opensOnTake) }
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(loaded?.error) {
        val error = loaded?.error ?: return@LaunchedEffect
        val text =
            if (error == LeavingHomeError.ListFull) Res.string.leaving_list_full else Res.string.leaving_save_failed
        snackbar.showSnackbar(getString(text))
        onErrorShown()
    }
    Scaffold(
        topBar = {
            val list = loaded?.let { listName(it.list.name, it.list.starter) }
            AddonTopBar(
                stringResource(Res.string.leaving_collection),
                onBack,
                subtitle = list?.let { stringResource(subtitle, it) },
            )
        },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = { DoneButton(loaded?.added ?: 0, onBack) },
    ) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = MaterialTheme.spacing.medium),
        ) {
            if (state is CollectionUiState.Failed) {
                Text(stringResource(Res.string.leaving_load_failed))
            }
            if (loaded != null) {
                Tabs(isTake) { isTake = it }
                // A scroll of its own for each tab, so the other one opens at its top.
                key(isTake) {
                    Box(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        Chest(isTake, loaded.counts, onAdd) {
                            val own = loaded.own.filter { it.isTake == isTake }
                            YoursDrawer(isTake, own, loaded.ownCounts, onAddOwn, onOpenForm)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DoneButton(
    added: Int,
    onClick: () -> Unit,
) {
    val text =
        if (added == 0) {
            stringResource(Res.string.leaving_coll_done)
        } else {
            stringResource(Res.string.leaving_coll_done_added, added)
        }
    AppButton(
        text,
        onClick,
        Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
            .fillMaxWidth()
            .padding(MaterialTheme.spacing.screen),
    )
}

@Composable
private fun Tabs(
    isTake: Boolean,
    onChoose: (Boolean) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        modifier = Modifier.selectableGroup(),
    ) {
        listOf(false to Res.string.leaving_tab_check, true to Res.string.leaving_tab_take).forEach { (take, text) ->
            val isSelected = take == isTake
            val colors = MaterialTheme.colorScheme
            Surface(
                color = if (isSelected) colors.primary else colors.surfaceContainer,
                contentColor = if (isSelected) colors.onPrimary else colors.onSurface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.weight(1f).selectable(isSelected, role = Role.Tab) { onChoose(take) },
            ) {
                Box(Modifier.heightIn(min = 50.dp).padding(MaterialTheme.spacing.small), Alignment.Center) {
                    Text(stringResource(text), fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

/** The collection is a chest with one drawer for each group. */
@Composable
private fun Chest(
    isTake: Boolean,
    counts: Map<ReadyThing, Int>,
    onAdd: (ReadyThing) -> Unit,
    yours: @Composable () -> Unit,
) {
    val colors = hallColors
    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        modifier =
            Modifier
                .padding(bottom = MaterialTheme.spacing.large)
                .fillMaxWidth()
                .background(colors.wood, ChestShape)
                .padding(10.dp),
    ) {
        ThingGroup.entries.filter { (it == ThingGroup.TAKE) == isTake }.forEach { group ->
            Drawer(stringResource(group.nameResource), group.things) { thing, modifier ->
                Thing(thing, counts[thing] ?: 0, onAdd, modifier)
            }
        }
        yours()
    }
}

/** A drawer with its [things] in rows, and room under them for [below]. */
@Composable
internal fun <T> Drawer(
    title: String,
    things: List<T>,
    below: @Composable () -> Unit = {},
    thing: @Composable (T, Modifier) -> Unit,
) {
    val colors = hallColors
    Column(Modifier.fillMaxWidth().background(colors.lightWood, DrawerShape).padding(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(MaterialTheme.spacing.small),
        ) {
            Text(
                title,
                // The wood is the same in light and dark, so the words on it are too.
                color = colors.ink,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            Spacer(Modifier.size(width = 44.dp, height = 8.dp).background(colors.gold, CircleShape))
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background, InsideShape)
                    .padding(horizontal = MaterialTheme.spacing.tiny, vertical = MaterialTheme.spacing.medium),
        ) {
            val columns = columns()
            things.chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny)) {
                    row.forEach { thing(it, Modifier.weight(1f)) }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            below()
        }
    }
}

/** Four things in a row, as drawn, and fewer with large text, so that their names don't break inside a word. */
@Composable
private fun columns(): Int {
    val fontScale = LocalDensity.current.fontScale
    return when {
        fontScale > LARGEST_TEXT -> COLUMNS - 2
        fontScale > LARGE_TEXT -> COLUMNS - 1
        else -> COLUMNS
    }
}

@Composable
private fun Thing(
    thing: ReadyThing,
    count: Int,
    onAdd: (ReadyThing) -> Unit,
    modifier: Modifier = Modifier,
) {
    val name = stringResource(thing.nameResource)
    ThingButton(name, thing.code, thing.check?.temperature, count, { onAdd(thing) }, modifier)
}

/** A thing's picture and name, with how often it is on the list. */
@Composable
internal fun ThingButton(
    name: String,
    picture: String,
    temperature: Int?,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = if (count == 0) name else stringResource(Res.string.leaving_coll_in_list, name, count)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny),
        modifier =
            modifier
                .clickable(role = Role.Button, onClick = onClick)
                // A screen reader hears the name and the count as one thing.
                .clearAndSetSemantics {
                    contentDescription = label
                    onClick {
                        onClick()
                        true
                    }
                },
    ) {
        Box {
            PictureTile(picture, temperature, 66.dp, isChosen = count > 0)
            if (count > 0) Badge(count, Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-8).dp))
        }
        Text(name, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
    }
}

@Composable
private fun Badge(
    count: Int,
    modifier: Modifier = Modifier,
) {
    Surface(color = MaterialTheme.colorScheme.primary, shape = CircleShape, modifier = modifier) {
        Box(Modifier.defaultMinSize(minWidth = 24.dp, minHeight = 24.dp), Alignment.Center) {
            Text(count.toString(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}
