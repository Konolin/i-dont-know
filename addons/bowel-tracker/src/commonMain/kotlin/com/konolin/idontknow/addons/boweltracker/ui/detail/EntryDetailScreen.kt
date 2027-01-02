package com.konolin.idontknow.addons.boweltracker.ui.detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.boweltracker.domain.StoolType
import com.konolin.idontknow.addons.boweltracker.domain.TimeOfDay
import com.konolin.idontknow.addons.boweltracker.domain.text
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_delete
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_description
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_earned
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_kind
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_location
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_location_label
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_minutes
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_no_description
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_no_kind
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_no_location
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_no_minutes
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_no_tag
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_rating
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_when
import com.konolin.idontknow.addons.boweltracker.resources.bowel_edit
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_minutes
import com.konolin.idontknow.addons.boweltracker.resources.bowel_name
import com.konolin.idontknow.addons.boweltracker.resources.bowel_not_medical_advice
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_value
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tag_label
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_label
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_value
import com.konolin.idontknow.addons.boweltracker.ui.asHoursAndMinutes
import com.konolin.idontknow.addons.boweltracker.ui.asNumber
import com.konolin.idontknow.addons.boweltracker.ui.drawing.TornEdgeHeight
import com.konolin.idontknow.addons.boweltracker.ui.drawing.WallScreen
import com.konolin.idontknow.addons.boweltracker.ui.drawing.bathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.drawing.tearLine
import com.konolin.idontknow.addons.boweltracker.ui.drawing.tornEdge
import com.konolin.idontknow.addons.boweltracker.ui.hasLargeText
import com.konolin.idontknow.addons.boweltracker.ui.label
import com.konolin.idontknow.addons.boweltracker.ui.text
import com.konolin.idontknow.addons.boweltracker.ui.texts
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.Uuid

private val SheetShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)

// The sheet and what stands below it, measured in docs/design/bathroom/screens/detail.html.
private val SheetMaxWidth = 440.dp
private val LineHeight = 44.dp
private val LineTear = 1.5.dp
private val ActionGap = 10.dp
private val ActionHeight = 56.dp
private val DrawingWidth = 44.dp
private val DrawingHeight = 31.dp

@Composable
internal fun EntryDetailScreen(
    id: Uuid,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    viewModel: EntryDetailViewModel = koinViewModel { parametersOf(id) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isGone = state == EntryDetailUiState.Gone
    LaunchedEffect(isGone) { if (isGone) onBack() }
    val actions = remember(viewModel) { DetailActions(viewModel::askDelete, viewModel::delete, viewModel::keep) }
    EntryDetailContent(state, onBack, onEdit, actions)
}

/** What the screen can ask of the view model. */
internal class DetailActions(
    val askDelete: () -> Unit,
    val delete: () -> Unit,
    val keep: () -> Unit,
)

/** One entry on a sheet of paper that was torn off the strip. */
@Composable
internal fun EntryDetailContent(
    state: EntryDetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    actions: DetailActions,
) {
    when (state) {
        is EntryDetailUiState.Loaded -> {
            val time = state.time.asHoursAndMinutes()
            val timeOfDay = stringResource(TimeOfDay.of(state.time).label).lowercase()
            WallScreen(state.date.text(), onBack, stringResource(Res.string.bowel_detail_when, time, timeOfDay)) {
                LoadedEntry(state, onEdit, actions.askDelete)
            }
            state.question?.let { DeleteEntryDialog(it, onDelete = actions.delete, onKeep = actions.keep) }
        }

        EntryDetailUiState.Failed -> {
            WallScreen(stringResource(Res.string.bowel_name), onBack) {
                Sheet { Text(stringResource(Res.string.bowel_load_failed), color = bathroomColors.inkOnPaper) }
            }
        }

        EntryDetailUiState.Loading, EntryDetailUiState.Gone -> {
            WallScreen(title = "", onBack) {}
        }
    }
}

@Composable
private fun LoadedEntry(
    entry: EntryDetailUiState.Loaded,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Sheet(below = {
        Actions(onEdit = onEdit, onDelete = onDelete)
        NotMedicalAdvice()
    }) {
        DetailDrawing(entry)
        val noKind = stringResource(Res.string.bowel_detail_no_kind)
        Detail(
            stringResource(Res.string.bowel_detail_rating),
            stringResource(Res.string.bowel_rating_value, entry.rating.asNumber()),
        )
        Detail(stringResource(Res.string.bowel_detail_kind), entry.kinds.text().ifEmpty { noKind })
        Detail(
            stringResource(Res.string.bowel_tag_label),
            entry.place?.text() ?: stringResource(Res.string.bowel_detail_no_tag),
        )
        Detail(
            stringResource(Res.string.bowel_detail_minutes),
            entry.minutes?.let { stringResource(Res.string.bowel_minutes, it.value) }
                ?: stringResource(Res.string.bowel_detail_no_minutes),
        )
        // Only for a counted sitting (AC-84).
        entry.earned?.let { Detail(stringResource(Res.string.bowel_detail_earned), it.text()) }
        CameOut(entry.stoolType)
        Detail(
            stringResource(Res.string.bowel_detail_location_label),
            entry.accuracyMeters?.let { stringResource(Res.string.bowel_detail_location, it) }
                ?: stringResource(Res.string.bowel_detail_no_location),
        )
        val noDescription = stringResource(Res.string.bowel_detail_no_description)
        Detail(
            stringResource(Res.string.bowel_detail_description),
            entry.description.value.ifEmpty { noDescription },
            isLast = true,
        )
    }
}

/** The paper with [content] on it, and what stands below it. */
@Composable
private fun Sheet(
    below: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val colors = bathroomColors
    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.spacing.screen)
            .widthIn(max = SheetMaxWidth),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(colors.paper, SheetShape)
                .padding(
                    start = MaterialTheme.spacing.screen,
                    end = MaterialTheme.spacing.screen,
                    top = MaterialTheme.spacing.large,
                    bottom = MaterialTheme.spacing.tiny,
                ),
        ) { content() }
        Spacer(Modifier.fillMaxWidth().height(TornEdgeHeight).tornEdge(colors.paper))
        below()
    }
}

/** What came out, as its drawing and its name (AC-84). */
@Composable
private fun CameOut(type: StoolType?) {
    val label = stringResource(Res.string.bowel_type_label)
    if (type == null) {
        Detail(label, stringResource(Res.string.bowel_type_none))
    } else {
        val texts = type.texts
        Detail(label, stringResource(Res.string.bowel_type_value, stringResource(texts.name), type.number)) {
            Image(
                painterResource(texts.drawing),
                contentDescription = null,
                modifier = Modifier.size(DrawingWidth, DrawingHeight),
            )
        }
    }
}

/**
 * One line of the sheet: what it is, and the [value] of this entry, with [beside] in front of it. With large text the
 * value goes below, where it has the whole width (AC-60).
 */
@Composable
private fun Detail(
    label: String,
    value: String,
    isLast: Boolean = false,
    beside: @Composable () -> Unit = {},
) {
    val colors = bathroomColors
    val line =
        Modifier
            .fillMaxWidth()
            .then(if (isLast) Modifier else Modifier.tearLine(colors.tearLine, width = LineTear))
            .heightIn(min = LineHeight)
            .padding(vertical = MaterialTheme.spacing.tiny)
            .semantics(mergeDescendants = true) {}
    val name: @Composable () -> Unit = { Text(label, color = colors.mutedOnPaper) }
    val shown: @Composable (Modifier) -> Unit = { modifier ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small, Alignment.End),
            modifier = modifier,
        ) {
            beside()
            Text(
                value,
                color = colors.inkOnPaper,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
    if (hasLargeText()) {
        Column(line) {
            name()
            shown(Modifier.fillMaxWidth())
        }
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            modifier = line,
        ) {
            name()
            shown(Modifier.weight(1f))
        }
    }
}

@Composable
private fun Actions(
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val edit: @Composable (Modifier) -> Unit = { modifier ->
        Action(stringResource(Res.string.bowel_edit), MaterialTheme.colorScheme.primary, onEdit, modifier)
    }
    val delete: @Composable (Modifier) -> Unit = { modifier ->
        Action(stringResource(Res.string.bowel_delete), MaterialTheme.colorScheme.error, onDelete, modifier)
    }
    val gap = Arrangement.spacedBy(ActionGap)
    if (hasLargeText()) {
        Column(verticalArrangement = gap, modifier = Modifier.padding(top = ActionGap)) {
            edit(Modifier.fillMaxWidth())
            delete(Modifier.fillMaxWidth())
        }
    } else {
        Row(horizontalArrangement = gap, modifier = Modifier.padding(top = ActionGap)) {
            edit(Modifier.weight(1f))
            delete(Modifier.weight(1f))
        }
    }
}

@Composable
private fun Action(
    text: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val surface = MaterialTheme.colorScheme.surfaceContainer
    Button(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = surface,
                contentColor = color,
            ),
        modifier = modifier.heightIn(min = ActionHeight),
    ) { Text(text) }
}

@Composable
private fun NotMedicalAdvice() =
    Text(
        stringResource(Res.string.bowel_not_medical_advice),
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(top = MaterialTheme.spacing.medium),
    )
