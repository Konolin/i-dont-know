package com.konolin.idontknow.addons.boweltracker.ui.trial

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_add
import com.konolin.idontknow.addons.boweltracker.resources.bowel_date_change
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_left
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_time_change
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_label
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_none
import com.konolin.idontknow.addons.boweltracker.ui.form.AnchoredPopover
import com.konolin.idontknow.addons.boweltracker.ui.form.DateDialog
import com.konolin.idontknow.addons.boweltracker.ui.form.RollRatingInput
import com.konolin.idontknow.addons.boweltracker.ui.form.TimeDialog
import com.konolin.idontknow.addons.boweltracker.ui.form.asNumber
import com.konolin.idontknow.core.ui.AddonTopBar
import com.konolin.idontknow.core.ui.AppButton
import com.konolin.idontknow.core.ui.spacing
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource

private enum class Open { DATE, TIME, POPOVER }

/** Where the pickers start; the form starts them at the entry's own time. */
private val SampleDate = LocalDate(2026, 1, 15)

/** The controls that the entry form is built on, on a page that scrolls. Nothing here is stored (001 T3, until T5). */
@Composable
internal fun FormTrialScreen(onBack: () -> Unit) {
    var date by remember { mutableStateOf(SampleDate) }
    var time by remember { mutableStateOf(LocalTime(17, 26)) }
    var open by remember { mutableStateOf<Open?>(null) }
    var popoverAnchor by remember { mutableFloatStateOf(0f) }
    Scaffold(topBar = { AddonTopBar(stringResource(Res.string.bowel_add), onBack) }) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
            modifier =
                Modifier
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(MaterialTheme.spacing.screen),
        ) {
            RollTrial()
            AppButton(stringResource(Res.string.bowel_date_change), onClick = { open = Open.DATE })
            AppButton(stringResource(Res.string.bowel_time_change), onClick = { open = Open.TIME })
            AppButton(
                stringResource(Res.string.bowel_type_label),
                onClick = { open = Open.POPOVER },
                Modifier.onGloballyPositioned { popoverAnchor = it.positionOnScreen().y },
            )
            Spacer(Modifier.height(400.dp))
        }
    }
    when (open) {
        Open.DATE -> {
            DateDialog(date, onPick = {
                date = it
                open = null
            }, onDismiss = { open = null })
        }

        Open.TIME -> {
            TimeDialog(time, onPick = {
                time = it
                open = null
            }, onDismiss = { open = null })
        }

        Open.POPOVER -> {
            AnchoredPopover(popoverAnchor, onDismiss = { open = null }) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.padding(MaterialTheme.spacing.screen),
                ) {
                    TextButton(onClick = { open = null }, Modifier.fillMaxWidth()) {
                        Text(stringResource(Res.string.bowel_type_none))
                    }
                }
            }
        }

        null -> {}
    }
}

/** A block of colour in place of the roll's drawing, which comes with T5. */
@Composable
private fun RollTrial() {
    var rating by remember { mutableStateOf<Rating?>(null) }
    RollRatingInput(rating, onRate = { rating = it }, Modifier.height(240.dp)) { pulled ->
        Spacer(
            Modifier
                .size(width = 90.dp, height = 90.dp + pulled.coerceAtLeast(0.dp))
                .background(MaterialTheme.colorScheme.primary),
        )
    }
    Text(
        rating?.let { stringResource(Res.string.bowel_rating_left, it.asNumber()) }
            ?: stringResource(Res.string.bowel_rating_none),
    )
}
