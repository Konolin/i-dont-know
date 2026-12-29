package com.konolin.idontknow.addons.boweltracker.ui.form

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.MOST_DUCKS_IN_QUEUE
import com.konolin.idontknow.addons.boweltracker.domain.Minutes
import com.konolin.idontknow.addons.boweltracker.domain.queueLength
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_door
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_guess
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_less
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_queue
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_unset
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_value
import com.konolin.idontknow.addons.boweltracker.ui.drawing.DuckDrawing
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// The queue at the door, measured in docs/design/bathroom/screens/form-full-at-work.html.
private val QueueHeight = 52.dp
private val DoorWidth = 34.dp
private val DoorHeight = 40.dp
private val DoorGap = 6.dp
private val WaitingDuck = 25.dp

/** How long the user sat, with the buttons that change it, and the ducks that had to wait (AC-83, AC-85). */
@Composable
internal fun MinutesInput(
    minutes: Minutes?,
    guessed: Boolean,
    onChange: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    minutes?.let { stringResource(Res.string.bowel_sat_value, it.value) }
                        ?: stringResource(Res.string.bowel_sat_unset),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                )
                Text(
                    stringResource(if (guessed) Res.string.bowel_sat_guess else Res.string.bowel_sat_hint),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
                // Holding it stops once the minutes are gone, so that only a new tap sets them again.
                val less = stringResource(Res.string.bowel_sat_less)
                StepButton("−", less, repeats = true, goesOn = minutes != null) { onChange(-1) }
                StepButton("+", stringResource(Res.string.bowel_sat_more), repeats = true) { onChange(1) }
            }
        }
        Queue(queueLength(minutes))
    }
}

@Composable
private fun Queue(ducks: Int) {
    val label = stringResource(Res.string.bowel_sat_queue, ducks)
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.medium)
            .height(QueueHeight)
            .padding(horizontal = MaterialTheme.spacing.small)
            .padding(top = MaterialTheme.spacing.small, bottom = MaterialTheme.spacing.tiny)
            .clearAndSetSemantics { contentDescription = label },
    ) {
        // Smaller where the longest queue wouldn't fit.
        val duck = min(WaitingDuck, (maxWidth - DoorWidth - DoorGap) / MOST_DUCKS_IN_QUEUE)
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.align(Alignment.BottomStart)) {
            Image(
                painterResource(Res.drawable.bowel_door),
                contentDescription = null,
                modifier = Modifier.size(DoorWidth, DoorHeight),
            )
            Row(Modifier.padding(start = DoorGap)) {
                repeat(ducks) { DuckDrawing(Duck.CLASSIC, Modifier.width(duck), facesLeft = true) }
            }
        }
    }
}
