package com.konolin.idontknow.addons.boweltracker.ui.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_all_entries
import com.konolin.idontknow.addons.boweltracker.resources.bowel_arrow_down
import com.konolin.idontknow.addons.boweltracker.resources.bowel_list_empty
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pull
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_value
import com.konolin.idontknow.addons.boweltracker.ui.asNumber
import com.konolin.idontknow.addons.boweltracker.ui.drawing.RollTile
import com.konolin.idontknow.addons.boweltracker.ui.drawing.WallScreen
import com.konolin.idontknow.addons.boweltracker.ui.drawing.bathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.drawing.tearLine
import com.konolin.idontknow.addons.boweltracker.ui.label
import com.konolin.idontknow.addons.boweltracker.ui.text
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.uuid.Uuid

private val RollShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

@Composable
internal fun EntryListScreen(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onOpen: (Uuid) -> Unit,
    viewModel: EntryListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    EntryListContent(state, onBack, onAdd, onOpen)
}

/** A strip of paper that hangs from a roll, with an entry on every sheet. */
@Composable
internal fun EntryListContent(
    state: EntryListUiState,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onOpen: (Uuid) -> Unit,
) {
    val colors = bathroomColors
    WallScreen(stringResource(Res.string.bowel_all_entries), onBack) {
        Spacer(
            Modifier
                .padding(top = 54.dp)
                .fillMaxWidth()
                .height(14.dp)
                .background(colors.holder, RoundedCornerShape(7.dp)),
        )
        Column(
            Modifier
                .padding(horizontal = 34.dp)
                .widthIn(max = 412.dp)
                .padding(top = 16.dp)
                .fillMaxSize(),
        ) {
            Spacer(Modifier.fillMaxWidth().height(46.dp).background(colors.paperRoll, RollShape))
            LazyColumn(Modifier.weight(1f).fillMaxWidth().background(colors.paper)) {
                item { PullToAdd(onAdd) }
                when (state) {
                    EntryListUiState.Loading -> {}

                    EntryListUiState.Failed -> {
                        item { Message(stringResource(Res.string.bowel_load_failed)) }
                    }

                    is EntryListUiState.Loaded -> {
                        if (state.entries.isEmpty()) {
                            item { Message(stringResource(Res.string.bowel_list_empty)) }
                        }
                        items(state.entries, key = { it.id.toString() }) { EntryRow(it, onOpen) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PullToAdd(onAdd: () -> Unit) {
    val colors = bathroomColors
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            Modifier
                .fillMaxWidth()
                .tearLine(colors.tearLine)
                .clickable(role = Role.Button, onClick = onAdd)
                .heightIn(min = 78.dp)
                .padding(8.dp),
    ) {
        Text(
            stringResource(Res.string.bowel_pull),
            color = colors.accentOnPaper,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
        )
        Icon(painterResource(Res.drawable.bowel_arrow_down), contentDescription = null, tint = colors.accentOnPaper)
    }
}

@Composable
private fun EntryRow(
    entry: EntrySummary,
    onOpen: (Uuid) -> Unit,
) {
    val colors = bathroomColors
    val small = MaterialTheme.typography.labelMedium
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier =
            Modifier
                .fillMaxWidth()
                .tearLine(colors.tearLine)
                .clickable { onOpen(entry.id) }
                .heightIn(min = 98.dp)
                .padding(start = 18.dp, end = 14.dp, top = 5.dp, bottom = 5.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                entry.date.text(),
                color = colors.inkOnPaper,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                listOfNotNull(stringResource(entry.timeOfDay.label), entry.place?.text()).joinToString(),
                color = colors.mutedOnPaper,
                style = small.copy(fontWeight = FontWeight.Normal),
            )
            if (entry.kinds.isNotEmpty()) Text(entry.kinds.text(), color = colors.accentOnPaper, style = small)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            RollTile(entry.rating)
            Text(
                stringResource(Res.string.bowel_rating_value, entry.rating.asNumber()),
                color = colors.mutedOnPaper,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun Message(text: String) {
    Box(Modifier.fillMaxWidth().padding(18.dp)) { Text(text, color = bathroomColors.inkOnPaper) }
}
