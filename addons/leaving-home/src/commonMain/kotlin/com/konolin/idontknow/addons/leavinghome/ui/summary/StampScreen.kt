// Sizes are those of the mockup (docs/design/hall/screens/stamp.html).
package com.konolin.idontknow.addons.leavinghome.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.leavinghome.domain.EndedCheck
import com.konolin.idontknow.addons.leavinghome.domain.Stamp
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_all_things
import com.konolin.idontknow.addons.leavinghome.resources.leaving_done
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left_at
import com.konolin.idontknow.addons.leavinghome.resources.leaving_some_things
import com.konolin.idontknow.addons.leavinghome.resources.leaving_some_things_skipped
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_all
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_label
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_some
import com.konolin.idontknow.addons.leavinghome.resources.leaving_stamp_today
import com.konolin.idontknow.addons.leavinghome.ui.clockTime
import com.konolin.idontknow.addons.leavinghome.ui.drawing.PostmarkText
import com.konolin.idontknow.addons.leavinghome.ui.drawing.StampImage
import com.konolin.idontknow.addons.leavinghome.ui.localTime
import com.konolin.idontknow.addons.leavinghome.ui.shortDate
import com.konolin.idontknow.addons.leavinghome.ui.words
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.Uuid

/** The stamp is drawn this wide, and a little crooked. */
private val StampWidth = 238.dp
private const val TILT = -4f

private val TextWidth = 320.dp
private val ButtonWidth = 390.dp

/** The stamp of the day, full screen, right after leaving (AC-58). */
@Composable
internal fun StampScreen(
    checkId: Uuid,
    onDone: () -> Unit,
    viewModel: SummaryViewModel = koinViewModel { parametersOf(checkId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // A check that can't be read has no stamp to show, and the summary says what is wrong.
    LaunchedEffect(state is SummaryUiState.Failed) {
        if (state is SummaryUiState.Failed) onDone()
    }
    StampContent(state, onDone)
}

@Composable
internal fun StampContent(
    state: SummaryUiState,
    onDone: () -> Unit,
) {
    val check = (state as? SummaryUiState.Loaded)?.check
    Surface(
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.fillMaxSize(),
    ) {
        val stamp = check?.stamp
        if (stamp != null) Stamped(check, stamp, onDone)
    }
}

@Composable
private fun Stamped(
    check: EndedCheck,
    stamp: Stamp,
    onDone: () -> Unit,
) {
    val time = clockTime(check.endedAt, check.timeZoneId)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(MaterialTheme.spacing.screen),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.section * 2),
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(top = MaterialTheme.spacing.section),
        ) {
            Heading(stringResource(Res.string.leaving_left_at, time), resultLine(check))
            val day = shortDate(localTime(check.endedAt, check.timeZoneId).date)
            StampImage(
                stamp,
                label = stringResource(Res.string.leaving_stamp_label, stringResource(stamp.words.name)),
                modifier = Modifier.width(StampWidth).rotate(TILT),
                postmark = PostmarkText(day, time),
            )
            val word = stringResource(stamp.words.word)
            val remember =
                if (check.ticked ==
                    check.total
                ) {
                    Res.string.leaving_stamp_all
                } else {
                    Res.string.leaving_stamp_some
                }
            Heading(stringResource(Res.string.leaving_stamp_today, word), stringResource(remember, word))
        }
        Button(
            onDone,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onPrimary,
                    contentColor = MaterialTheme.colorScheme.primary,
                ),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.widthIn(max = ButtonWidth).fillMaxWidth().heightIn(min = 56.dp),
        ) {
            Text(stringResource(Res.string.leaving_done), fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun Heading(
    title: String,
    text: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        modifier = Modifier.widthIn(max = TextWidth),
    ) {
        Text(
            title,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(text, textAlign = TextAlign.Center)
    }
}

/** What was checked when the user left, with the number skipped if there are any (AC-58). */
@Composable
private fun resultLine(check: EndedCheck): String =
    when {
        check.skipped > 0 -> {
            stringResource(Res.string.leaving_some_things_skipped, check.ticked, check.total, check.skipped)
        }

        check.ticked == check.total -> {
            pluralStringResource(Res.plurals.leaving_all_things, check.total, check.total)
        }

        else -> {
            stringResource(Res.string.leaving_some_things, check.ticked, check.total)
        }
    }
