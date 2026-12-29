// Sizes are those of the mockup (docs/design/hall/screens/item-new.html).
package com.konolin.idontknow.addons.leavinghome.ui.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.domain.ItemName
import com.konolin.idontknow.addons.leavinghome.domain.ItemState
import com.konolin.idontknow.addons.leavinghome.domain.Kind
import com.konolin.idontknow.addons.leavinghome.domain.TEMPERATURES
import com.konolin.idontknow.addons.leavinghome.domain.Word
import com.konolin.idontknow.addons.leavinghome.domain.states
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_degrees
import com.konolin.idontknow.addons.leavinghome.resources.leaving_kind
import com.konolin.idontknow.addons.leavinghome.resources.leaving_kind_done
import com.konolin.idontknow.addons.leavinghome.resources.leaving_kind_locked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_kind_onoff
import com.konolin.idontknow.addons.leavinghome.resources.leaving_kind_open
import com.konolin.idontknow.addons.leavinghome.resources.leaving_kind_temperature
import com.konolin.idontknow.addons.leavinghome.resources.leaving_kind_words
import com.konolin.idontknow.addons.leavinghome.resources.leaving_minus
import com.konolin.idontknow.addons.leavinghome.resources.leaving_name_label
import com.konolin.idontknow.addons.leavinghome.resources.leaving_picture_degrees
import com.konolin.idontknow.addons.leavinghome.resources.leaving_plus
import com.konolin.idontknow.addons.leavinghome.resources.leaving_should_be
import com.konolin.idontknow.addons.leavinghome.resources.leaving_temp_less
import com.konolin.idontknow.addons.leavinghome.resources.leaving_temp_more
import com.konolin.idontknow.addons.leavinghome.resources.leaving_words_other
import com.konolin.idontknow.addons.leavinghome.resources.leaving_words_ready
import com.konolin.idontknow.addons.leavinghome.ui.drawing.TemperatureDial
import com.konolin.idontknow.addons.leavinghome.ui.drawing.ThingImage
import com.konolin.idontknow.addons.leavinghome.ui.stateWord
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** A heading over a part of the form. */
@Composable
internal fun Heading(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(text, fontWeight = FontWeight.SemiBold, modifier = modifier.semantics { heading() })
}

/** A field on a box of its own. A change after which [isWithin] says no is undone, so typing stops at the limit. */
@Composable
internal fun FormTextField(
    field: TextFieldState,
    label: String,
    isWithin: (String) -> Boolean,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.surfaceContainer,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny), modifier = modifier) {
        Heading(label)
        TextField(
            state = field,
            textStyle = MaterialTheme.typography.labelLarge,
            lineLimits = TextFieldLineLimits.SingleLine,
            inputTransformation =
                InputTransformation {
                    val typed = asCharSequence().toString()
                    if (typed.isNotBlank() && !isWithin(typed)) revertAllChanges()
                },
            shape = MaterialTheme.shapes.medium,
            colors =
                TextFieldDefaults.colors(
                    focusedContainerColor = container,
                    unfocusedContainerColor = container,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
            // What the field is for and what it holds: a screen reader reads this in place of the text.
            modifier =
                Modifier.fillMaxWidth().semantics {
                    contentDescription = listOf(label, field.text).filter { it.isNotEmpty() }.joinToString()
                },
        )
    }
}

/** The picked picture, large, beside the name. */
@Composable
internal fun NameAndPicture(
    choices: FormChoices,
    name: TextFieldState,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
    ) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.large) {
            ThingImage(
                choices.picture,
                isReady = true,
                null,
                Modifier.size(84.dp).padding(MaterialTheme.spacing.medium),
                choices.temperature,
            )
        }
        FormTextField(
            name,
            stringResource(Res.string.leaving_name_label),
            { ItemName.of(it) != null },
            Modifier.weight(1f),
        )
    }
}

/** A choice among a few, filled with the accent once chosen. */
@Composable
private fun Choice(
    text: String,
    isChosen: Boolean,
    onChoose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = if (isChosen) colors.primary else colors.surfaceContainer,
        contentColor = if (isChosen) colors.onPrimary else colors.onSurface,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.selectable(isChosen, role = Role.RadioButton, onClick = onChoose),
    ) {
        Box(
            Modifier.heightIn(min = 48.dp).widthIn(min = 48.dp).padding(MaterialTheme.spacing.medium),
            Alignment.Center,
        ) {
            Text(text, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
        }
    }
}

private val kindNames =
    mapOf(
        Kind.ON_OFF to Res.string.leaving_kind_onoff,
        Kind.OPEN to Res.string.leaving_kind_open,
        Kind.LOCKED to Res.string.leaving_kind_locked,
        Kind.TEMPERATURE to Res.string.leaving_kind_temperature,
        Kind.DONE to Res.string.leaving_kind_done,
        Kind.WORDS to Res.string.leaving_kind_words,
    )

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun KindPicker(
    picked: Kind,
    onPick: (Kind) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
        Heading(stringResource(Res.string.leaving_kind))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            modifier = Modifier.selectableGroup(),
        ) {
            Kind.entries.forEach { kind ->
                Choice(stringResource(kindNames.getValue(kind)), kind == picked, { onPick(kind) })
            }
        }
    }
}

/** The state the thing should be in: one of two words, a temperature or the user's own words (AC-27). */
@Composable
internal fun StatePicker(
    choices: FormChoices,
    viewModel: ItemFormViewModel,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
        Heading(stringResource(Res.string.leaving_should_be))
        when (choices.kind) {
            Kind.TEMPERATURE -> {
                TemperaturePicker(choices.temperature, viewModel::changeTemperature)
            }

            Kind.WORDS -> {
                val isWord = { typed: String -> Word.of(typed) != null }
                FormTextField(viewModel.wordReady, stringResource(Res.string.leaving_words_ready), isWord)
                FormTextField(viewModel.wordOther, stringResource(Res.string.leaving_words_other), isWord)
            }

            else -> {
                States(choices.kind.states, choices.state) { viewModel.choose(choices.copy(state = it)) }
            }
        }
    }
}

@Composable
private fun States(
    states: List<ItemState>,
    picked: ItemState,
    onPick: (ItemState) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        modifier = Modifier.selectableGroup(),
    ) {
        states.forEach { state ->
            val word = stringResource(stateWord(state)).replaceFirstChar { it.uppercase() }
            Choice(word, state == picked, { onPick(state) }, Modifier.weight(1f))
        }
    }
}

@Composable
internal fun TemperaturePicker(
    temperature: Int,
    onChange: (Int) -> Unit,
) {
    val spoken = stringResource(Res.string.leaving_degrees, temperature)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Step(
            Res.drawable.leaving_minus,
            stringResource(Res.string.leaving_temp_less),
            temperature > TEMPERATURES.first,
        ) {
            onChange(-1)
        }
        TemperatureDial(
            temperature,
            stringResource(Res.string.leaving_picture_degrees, temperature),
            // The dial gives way on a narrow screen, so that the buttons keep their size.
            Modifier.weight(1f, fill = false).semantics(mergeDescendants = true) {
                contentDescription = spoken
                // Said again after each tap on a button beside it.
                liveRegion = LiveRegionMode.Polite
            },
        )
        Step(Res.drawable.leaving_plus, stringResource(Res.string.leaving_temp_more), temperature < TEMPERATURES.last) {
            onChange(1)
        }
    }
}

@Composable
private fun Step(
    icon: DrawableResource,
    label: String,
    isEnabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = isEnabled,
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
    ) {
        Box(Modifier.size(60.dp), Alignment.Center) {
            val color = MaterialTheme.colorScheme.primary
            Icon(painterResource(icon), label, tint = if (isEnabled) color else color.copy(alpha = DIMMED))
        }
    }
}

/** How faint the sign of a button is that can't be used. */
private const val DIMMED = 0.38f
