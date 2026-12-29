package com.konolin.idontknow.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.ui.spacing
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.home_empty
import com.konolin.idontknow.resources.home_empty_action
import com.konolin.idontknow.resources.today_done
import com.konolin.idontknow.resources.today_done_at
import com.konolin.idontknow.resources.today_todo
import com.konolin.idontknow.resources.today_unknown
import com.konolin.idontknow.shell.AddonRow
import com.konolin.idontknow.shell.BarActions
import com.konolin.idontknow.shell.LoadFailed
import com.konolin.idontknow.shell.MessageWithButton
import com.konolin.idontknow.shell.Tab
import com.konolin.idontknow.shell.TabScaffold
import kotlinx.datetime.LocalTime
import kotlinx.datetime.format.char
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Which addons were used today and which not yet (AC-54). */
@Composable
fun TodayScreen(
    onOpen: (Addon) -> Unit,
    onBrowseAddons: () -> Unit,
    bars: BarActions,
    viewModel: TodayViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.askAgain()
        onPauseOrDispose {}
    }
    TabScaffold(Tab.TODAY, bars) { padding ->
        TodayContent(state, onOpen, onBrowseAddons, viewModel::loadAgain, Modifier.padding(padding))
    }
}

@Composable
fun TodayContent(
    state: TodayUiState,
    onOpen: (Addon) -> Unit,
    onBrowseAddons: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        TodayUiState.Loading -> {}

        TodayUiState.Failed -> {
            LoadFailed(onRetry, modifier)
        }

        is TodayUiState.Loaded -> {
            if (state.done.isEmpty() && state.todo.isEmpty()) {
                MessageWithButton(
                    message = stringResource(Res.string.home_empty),
                    button = stringResource(Res.string.home_empty_action),
                    onClick = onBrowseAddons,
                    modifier = modifier,
                )
            } else {
                TodayList(state, onOpen, modifier)
            }
        }
    }
}

@Composable
private fun TodayList(
    state: TodayUiState.Loaded,
    onOpen: (Addon) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        contentPadding = PaddingValues(MaterialTheme.spacing.screen),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        modifier = modifier.fillMaxSize(),
    ) {
        group(Res.string.today_done, state.done, addon = { it.addon }, onOpen) {
            stringResource(Res.string.today_done_at, clockTime.format(it.latest))
        }
        group(Res.string.today_todo, state.todo, addon = { it.addon }, onOpen) {
            if (it.isUnknown) stringResource(Res.string.today_unknown) else null
        }
    }
}

/** A heading with a row for each of [entries], or nothing if there are none. */
private fun <T> LazyListScope.group(
    title: StringResource,
    entries: List<T>,
    addon: (T) -> Addon,
    onOpen: (Addon) -> Unit,
    detail: @Composable (T) -> String?,
) {
    if (entries.isEmpty()) return
    item(key = title.key) {
        Text(
            stringResource(title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = MaterialTheme.spacing.small).semantics { heading() },
        )
    }
    items(entries, key = { addon(it).id.value }) { entry ->
        AddonRow(
            addon = addon(entry),
            text = stringResource(addon(entry).displayName),
            onClick = { onOpen(addon(entry)) },
            detail = detail(entry),
        )
    }
}

/** As in 08:05. */
private val clockTime =
    LocalTime.Format {
        hour()
        char(':')
        minute()
    }
