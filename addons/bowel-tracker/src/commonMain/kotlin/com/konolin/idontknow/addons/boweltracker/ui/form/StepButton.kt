package com.konolin.idontknow.addons.boweltracker.ui.form

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

private val StepSize = 48.dp
private const val HOLD_BEFORE_REPEATING_MILLIS = 400L
private const val REPEAT_EVERY_MILLIS = 80L

/**
 * A square button with a sign on it, which [label] says in words to a screen reader. With [repeats] holding it does the
 * same again and again, until [goesOn] is false.
 */
@Composable
internal fun StepButton(
    sign: String,
    label: String,
    repeats: Boolean = false,
    goesOn: Boolean = true,
    onClick: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val action by rememberUpdatedState(onClick)
    val mayGoOn by rememberUpdatedState(goesOn)
    // Whether the press that is ending has done its work by repeating, so that letting go adds nothing.
    var repeated by remember { mutableStateOf(false) }
    if (repeats) {
        LaunchedEffect(source) {
            source.interactions.collectLatest { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> {
                        repeated = false
                        delay(HOLD_BEFORE_REPEATING_MILLIS)
                        while (mayGoOn) {
                            repeated = true
                            action()
                            delay(REPEAT_EVERY_MILLIS)
                        }
                    }

                    is PressInteraction.Cancel -> {
                        repeated = false
                    }
                }
            }
        }
    }
    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer) {
        Box(
            contentAlignment = Alignment.Center,
            modifier =
                Modifier
                    .clickable(source, LocalIndication.current, role = Role.Button) {
                        if (!repeated) action()
                        repeated = false
                    }.size(StepSize)
                    .semantics { contentDescription = label },
        ) {
            Text(
                sign,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.clearAndSetSemantics {},
            )
        }
    }
}
