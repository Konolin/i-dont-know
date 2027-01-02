// Sizes are those of the mockup (docs/design/hall/screens/history.html).
package com.konolin.idontknow.addons.leavinghome.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.leavinghome.domain.EndedCheck
import com.konolin.idontknow.addons.leavinghome.domain.listedAt
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_close
import com.konolin.idontknow.addons.leavinghome.resources.leaving_close_card
import com.konolin.idontknow.addons.leavinghome.resources.leaving_count_short
import com.konolin.idontknow.addons.leavinghome.resources.leaving_history
import com.konolin.idontknow.addons.leavinghome.resources.leaving_history_card
import com.konolin.idontknow.addons.leavinghome.resources.leaving_history_count
import com.konolin.idontknow.addons.leavinghome.resources.leaving_history_empty
import com.konolin.idontknow.addons.leavinghome.resources.leaving_load_failed
import com.konolin.idontknow.addons.leavinghome.resources.leaving_open
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_label
import com.konolin.idontknow.addons.leavinghome.ui.clockTime
import com.konolin.idontknow.addons.leavinghome.ui.dayName
import com.konolin.idontknow.addons.leavinghome.ui.drawing.StampImage
import com.konolin.idontknow.addons.leavinghome.ui.localTime
import com.konolin.idontknow.addons.leavinghome.ui.monthName
import com.konolin.idontknow.addons.leavinghome.ui.sinceDate
import com.konolin.idontknow.addons.leavinghome.ui.summary.resultText
import com.konolin.idontknow.addons.leavinghome.ui.words
import com.konolin.idontknow.core.ui.AddonTopBar
import com.konolin.idontknow.core.ui.AppButton
import com.konolin.idontknow.core.ui.spacing
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** Three stamps stand next to each other, with large text fewer. */
private val CellWidth = 100.dp

/** Above this size of text a stamp's words get no wider a cell, so that two still stand side by side. */
private const val MAX_CELL_SCALE = 1.5f

/** Above this size of text the card's buttons stand under its words. */
private const val LARGE_TEXT = 1.3f

private const val TILT = 2f

@Composable
internal fun HistoryScreen(
    onBack: () -> Unit,
    onOpen: (Uuid) -> Unit,
    viewModel: HistoryViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.resumed()
        onPauseOrDispose {}
    }
    HistoryContent(state, onBack, viewModel::choose, onOpen)
}

@Composable
internal fun HistoryContent(
    state: HistoryUiState,
    onBack: () -> Unit,
    onChoose: (Uuid?) -> Unit,
    onOpen: (Uuid) -> Unit,
) {
    val loaded = state as? HistoryUiState.Loaded
    Scaffold(
        topBar = { AddonTopBar(stringResource(Res.string.leaving_history), onBack, subtitle = loaded?.subtitle()) },
        bottomBar = { loaded?.chosen?.let { ChosenCard(it, loaded.now, { onOpen(it.id) }, { onChoose(null) }) } },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
    ) { padding ->
        Surface(
            color = MaterialTheme.colorScheme.background,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.padding(padding).padding(horizontal = MaterialTheme.spacing.screen).fillMaxSize(),
        ) {
            when {
                state is HistoryUiState.Failed -> {
                    Message(stringResource(Res.string.leaving_load_failed))
                }

                loaded == null -> {}

                loaded.checks.isEmpty() -> {
                    Message(stringResource(Res.string.leaving_history_empty))
                }

                else -> {
                    Stamps(loaded, onChoose)
                }
            }
        }
    }
}

@Composable
private fun Message(text: String) {
    Text(text, modifier = Modifier.padding(MaterialTheme.spacing.large))
}

/** "41 checks since 3 November", or nothing while there is none. */
@Composable
private fun HistoryUiState.Loaded.subtitle(): String? {
    val oldest = checks.lastOrNull() ?: return null
    val since = sinceDate(oldest.listedDay(), localTime(now, null).date)
    return pluralStringResource(Res.plurals.leaving_history_count, checks.size, checks.size, since)
}

private fun EndedCheck.listedDay(): LocalDate = localTime(listedAt, timeZoneId).date

@Composable
private fun Stamps(
    state: HistoryUiState.Loaded,
    onChoose: (Uuid?) -> Unit,
) {
    val months = state.checks.groupBy { LocalDate(it.listedDay().year, it.listedDay().month, 1) }
    val cell = CellWidth * LocalDensity.current.fontScale.coerceIn(1f, MAX_CELL_SCALE)
    LazyVerticalGrid(
        columns = GridCells.Adaptive(cell),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        modifier = Modifier.padding(MaterialTheme.spacing.medium),
    ) {
        months.forEach { (month, checks) ->
            item(key = month.toString(), span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    monthName(month),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { heading() },
                )
            }
            items(checks, key = { it.id.toString() }) { check ->
                Stamped(check, state.now, check.id == state.chosen?.id) { onChoose(check.id) }
            }
        }
    }
}

/** A check as its stamp, with its day and when the user left, or how much was checked (AC-63). */
@Composable
private fun Stamped(
    check: EndedCheck,
    now: Instant,
    isChosen: Boolean,
    onClick: () -> Unit,
) {
    val day = dayName(check.listedDay(), localTime(now, check.timeZoneId).date)
    val isAll = !check.isClosed && check.ticked == check.total
    val detail =
        if (isAll) {
            clockTime(check.endedAt, check.timeZoneId)
        } else {
            stringResource(Res.string.leaving_count_short, check.ticked, check.total)
        }
    val stamp = check.stamp?.let { stringResource(Res.string.leaving_stamp_label, stringResource(it.words.name)) }
    val background = if (isChosen) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny),
        modifier =
            Modifier
                .clip(MaterialTheme.shapes.medium)
                .background(background)
                .selectable(selected = isChosen, onClick = onClick)
                .padding(vertical = MaterialTheme.spacing.small),
    ) {
        StampImage(check.stamp, stamp, Modifier.width(80.dp).rotate(if (isAll) -TILT else TILT))
        Text(day, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Text(
            detail,
            color =
                if (isAll) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.error
                },
        )
    }
}

/** The card of the tapped stamp (AC-64). With large text its buttons stand under what it says. */
@Composable
private fun ChosenCard(
    check: EndedCheck,
    now: Instant,
    onOpen: () -> Unit,
    onClose: () -> Unit,
) {
    val day = dayName(check.listedDay(), localTime(now, check.timeZoneId).date)
    val time = clockTime(check.listedAt, check.timeZoneId)
    val result = resultText(check)
    val text =
        check.stamp?.let { stringResource(Res.string.leaving_history_card, stringResource(it.words.name), result) }
    val words = @Composable { place: Modifier ->
        Column(place) {
            Text("$day, $time", style = MaterialTheme.typography.titleMedium)
            Text(text ?: result, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    val buttons = @Composable {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        ) {
            AppButton(stringResource(Res.string.leaving_open), onOpen)
            val close = stringResource(Res.string.leaving_close_card)
            IconButton(onClose, Modifier.heightIn(min = 48.dp).semantics { contentDescription = close }) {
                Icon(painterResource(Res.drawable.leaving_close), contentDescription = null)
            }
        }
    }
    val isLargeText = LocalDensity.current.fontScale > LARGE_TEXT
    // The card is the screen's bottom bar, which a Scaffold leaves under the system's bars.
    val bottomBars = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().windowInsetsPadding(bottomBars).padding(MaterialTheme.spacing.screen),
    ) {
        val inside = Modifier.padding(MaterialTheme.spacing.large)
        if (isLargeText) {
            Column(inside, verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
                words(Modifier)
                buttons()
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                modifier = inside,
            ) {
                words(Modifier.weight(1f))
                buttons()
            }
        }
    }
}
