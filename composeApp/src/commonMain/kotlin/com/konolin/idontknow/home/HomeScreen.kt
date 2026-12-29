package com.konolin.idontknow.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.ui.BarButton
import com.konolin.idontknow.core.ui.spacing
import com.konolin.idontknow.domain.PartOfDay
import com.konolin.idontknow.domain.PartOfWeek
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.day_friday
import com.konolin.idontknow.resources.day_monday
import com.konolin.idontknow.resources.day_saturday
import com.konolin.idontknow.resources.day_sunday
import com.konolin.idontknow.resources.day_thursday
import com.konolin.idontknow.resources.day_tuesday
import com.konolin.idontknow.resources.day_wednesday
import com.konolin.idontknow.resources.home_afternoon
import com.konolin.idontknow.resources.home_empty
import com.konolin.idontknow.resources.home_empty_action
import com.konolin.idontknow.resources.home_evening
import com.konolin.idontknow.resources.home_list_reset
import com.konolin.idontknow.resources.home_morning
import com.konolin.idontknow.resources.home_night
import com.konolin.idontknow.resources.ic_rearrange
import com.konolin.idontknow.resources.menu_rearrange
import com.konolin.idontknow.shell.BarActions
import com.konolin.idontknow.shell.LoadFailed
import com.konolin.idontknow.shell.MessageWithButton
import com.konolin.idontknow.shell.Tab
import com.konolin.idontknow.shell.TabScaffold
import kotlinx.datetime.DayOfWeek
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** The house: one room for each added addon. */
@Composable
fun HomeScreen(
    onOpen: (Addon) -> Unit,
    onBrowseAddons: () -> Unit,
    bars: BarActions,
    floorToShow: Int?,
    onFloorShown: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.askAgain()
        onPauseOrDispose {}
    }
    val partOfWeek by viewModel.partOfWeek.collectAsStateWithLifecycle()
    TabScaffold(
        Tab.HOME,
        bars,
        subtitle = partOfWeek.text(),
        trailing = {
            if (state.canRearrange) {
                BarButton(
                    Res.drawable.ic_rearrange,
                    label = stringResource(Res.string.menu_rearrange),
                    onClick = bars.rearrange,
                )
            }
        },
    ) { padding ->
        HomeContent(
            state = state,
            onOpen = onOpen,
            onBrowseAddons = onBrowseAddons,
            onRetry = viewModel::loadAgain,
            modifier = Modifier.padding(padding),
            floorToShow = floorToShow,
            onFloorShown = onFloorShown,
        )
    }
}

@Composable
fun HomeContent(
    state: HomeUiState,
    onOpen: (Addon) -> Unit,
    onBrowseAddons: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    floorToShow: Int? = null,
    onFloorShown: () -> Unit = {},
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.Bottom,
            modifier =
                Modifier
                    // Counted from the bottom, so the screen opens at the ground floor (AC-52) and a floor added on
                    // top doesn't move what the user was looking at.
                    .verticalScroll(rememberScrollState(), reverseScrolling = true)
                    .fillMaxWidth()
                    .heightIn(min = maxHeight),
        ) {
            when (state) {
                HomeUiState.Loading -> {}

                HomeUiState.Failed -> {
                    LoadFailed(onRetry)
                }

                is HomeUiState.Loaded -> {
                    if (state.addons.isEmpty()) {
                        EmptyHouse { Invitation(state.wasReset, onBrowseAddons) }
                    } else {
                        House(
                            addons = state.addons,
                            doneToday = state.doneToday,
                            hasFreeRoom = state.hasFreeRoom,
                            onOpen = onOpen,
                            onAddRoom = onBrowseAddons,
                            floorToShow = floorToShow,
                            onFloorShown = onFloorShown,
                        )
                    }
                }
            }
        }
    }
}

/** Leads to the catalog, and says so if the list of added addons was damaged (AC-44). */
@Composable
private fun Invitation(
    wasReset: Boolean,
    onBrowseAddons: () -> Unit,
) {
    if (wasReset) {
        Text(
            stringResource(Res.string.home_list_reset),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier =
                Modifier.padding(
                    start = MaterialTheme.spacing.screen,
                    end = MaterialTheme.spacing.screen,
                    top = MaterialTheme.spacing.screen,
                ),
        )
    }
    MessageWithButton(
        message = stringResource(Res.string.home_empty),
        button = stringResource(Res.string.home_empty_action),
        onClick = onBrowseAddons,
    )
}

/** Such as "Monday evening". */
@Composable
private fun PartOfWeek.text(): String {
    val pattern =
        when (part) {
            PartOfDay.MORNING -> Res.string.home_morning
            PartOfDay.AFTERNOON -> Res.string.home_afternoon
            PartOfDay.EVENING -> Res.string.home_evening
            PartOfDay.NIGHT -> Res.string.home_night
        }
    return stringResource(pattern, stringResource(day.label))
}

private val DayOfWeek.label: StringResource
    get() =
        when (this) {
            DayOfWeek.MONDAY -> Res.string.day_monday
            DayOfWeek.TUESDAY -> Res.string.day_tuesday
            DayOfWeek.WEDNESDAY -> Res.string.day_wednesday
            DayOfWeek.THURSDAY -> Res.string.day_thursday
            DayOfWeek.FRIDAY -> Res.string.day_friday
            DayOfWeek.SATURDAY -> Res.string.day_saturday
            DayOfWeek.SUNDAY -> Res.string.day_sunday
        }
