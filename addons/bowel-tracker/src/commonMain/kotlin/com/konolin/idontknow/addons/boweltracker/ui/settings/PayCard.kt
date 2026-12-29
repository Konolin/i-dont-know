package com.konolin.idontknow.addons.boweltracker.ui.settings

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.Currency
import com.konolin.idontknow.addons.boweltracker.domain.Minutes
import com.konolin.idontknow.addons.boweltracker.domain.PayAmount
import com.konolin.idontknow.addons.boweltracker.domain.PayPeriod
import com.konolin.idontknow.addons.boweltracker.domain.PaySettings
import com.konolin.idontknow.addons.boweltracker.domain.earned
import com.konolin.idontknow.addons.boweltracker.domain.hourlyPay
import com.konolin.idontknow.addons.boweltracker.domain.perHour
import com.konolin.idontknow.addons.boweltracker.domain.perMinute
import com.konolin.idontknow.addons.boweltracker.domain.text
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_cancel
import com.konolin.idontknow.addons.boweltracker.resources.bowel_currency
import com.konolin.idontknow.addons.boweltracker.resources.bowel_currency_other
import com.konolin.idontknow.addons.boweltracker.resources.bowel_currency_pick
import com.konolin.idontknow.addons.boweltracker.resources.bowel_hours
import com.konolin.idontknow.addons.boweltracker.resources.bowel_hours_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_hours_less
import com.konolin.idontknow.addons.boweltracker.resources.bowel_hours_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_amount_hour
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_amount_month
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_example
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_hour
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_is_hour
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_minute
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_month
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_new_only
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_per
import com.konolin.idontknow.addons.boweltracker.ui.drawing.MoneyBox
import com.konolin.idontknow.addons.boweltracker.ui.form.StepButton
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** The ones with a button of their own; the others are in the list behind "Other" (AC-97). */
private val MainCurrencies = listOf(Currency.EUR, Currency.USD, Currency.GBP, Currency.RON)
private val ButtonHeight = 48.dp
private val MainButtonWidth = 52.dp

/** The minutes of the example under the pay per minute (AC-98). */
private const val EXAMPLE_MINUTES = 8

/** What can be changed about the pay. */
data class PayActions(
    val currency: (Currency) -> Unit,
    val pickCurrency: () -> Unit,
    val period: (PayPeriod) -> Unit,
    val amount: (PayAmount?) -> Unit,
    /** One hour more, or less if negative. */
    val hours: (Int) -> Unit,
)

/** The currency, the period, the amount and, for a month, the hours in a day, with what that makes (AC-97, AC-98). */
@Composable
internal fun PayCard(
    pay: PaySettings,
    /** The last change here wasn't stored. */
    failed: Boolean,
    /** How many changes here weren't stored, so that the field notices each one. */
    failures: Int,
    actions: PayActions,
) {
    Card {
        Column {
            Title(stringResource(Res.string.bowel_pay))
            Note(stringResource(Res.string.bowel_pay_hint))
        }
        Currencies(pay.currency, actions)
        Periods(pay.period, actions.period)
        Amount(pay, failures, actions.amount)
        if (pay.period == PayPeriod.MONTH) Hours(pay.hoursPerDay.value, actions.hours)
        if (failed) SaveFailed()
        WhatThatMakes(pay)
        Note(stringResource(Res.string.bowel_pay_new_only))
    }
}

@Composable
private fun Note(text: String) =
    Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)

@Composable
private fun Currencies(
    picked: Currency,
    actions: PayActions,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny)) {
        Note(stringResource(Res.string.bowel_currency))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            modifier = Modifier.selectableGroup(),
        ) {
            MainCurrencies.forEach { currency ->
                Option(currency.symbol, currency == picked, Modifier.widthIn(min = MainButtonWidth)) {
                    actions.currency(currency)
                }
            }
            val other = picked !in MainCurrencies
            val label = if (other) picked.name else stringResource(Res.string.bowel_currency_other)
            Option(label, other, Modifier.weight(1f), MaterialTheme.colorScheme.primary, actions.pickCurrency)
        }
    }
}

@Composable
private fun Periods(
    picked: PayPeriod,
    onPick: (PayPeriod) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny)) {
        Note(stringResource(Res.string.bowel_pay_per))
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            modifier = Modifier.selectableGroup(),
        ) {
            val hour = stringResource(Res.string.bowel_pay_hour)
            val month = stringResource(Res.string.bowel_pay_month)
            Option(hour, picked == PayPeriod.HOUR, Modifier.weight(1f)) { onPick(PayPeriod.HOUR) }
            Option(month, picked == PayPeriod.MONTH, Modifier.weight(1f)) { onPick(PayPeriod.MONTH) }
        }
    }
}

/** One of several, of which one is picked. */
@Composable
private fun Option(
    text: String,
    selected: Boolean,
    modifier: Modifier,
    /** The colour of the text while it isn't picked. */
    ink: Color = MaterialTheme.colorScheme.onSurface,
    onPick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (selected) colors.primary else colors.surfaceContainer,
        contentColor = if (selected) colors.onPrimary else ink,
        modifier = modifier,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier =
                Modifier
                    .selectable(selected = selected, role = Role.RadioButton, onClick = onPick)
                    .heightIn(min = ButtonHeight)
                    .padding(horizontal = MaterialTheme.spacing.medium),
        ) {
            Text(text, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        }
    }
}

/**
 * The amount keeps the text the user typed while the field has the focus, and is stored at every change. It takes what
 * is stored when the period changes, which converts it, when the user is not typing in it, and when a change wasn't
 * stored (AC-96).
 */
@Composable
private fun Amount(
    pay: PaySettings,
    failures: Int,
    onAmount: (PayAmount?) -> Unit,
) {
    val stored = pay.amount?.text().orEmpty()
    val field = rememberTextFieldState(stored)
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val latest by rememberUpdatedState(onAmount)
    val current by rememberUpdatedState(stored)
    // What the field held last. A text that the app puts there is not the user's, so it isn't stored again.
    var known by remember { mutableStateOf(field.text.toString()) }

    fun show(text: String) {
        known = text
        field.setTextAndPlaceCursorAtEnd(text)
    }
    LaunchedEffect(pay.period) { show(current) }
    LaunchedEffect(failures) { show(current) }
    LaunchedEffect(stored, focused) {
        if (!focused && PayAmount.of(field.text.toString()) != pay.amount) show(stored)
    }
    LaunchedEffect(field) {
        snapshotFlow { field.text.toString() }.collect {
            if (it != known) {
                known = it
                latest(PayAmount.of(it))
            }
        }
    }
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny)) {
        val label =
            stringResource(
                if (pay.period == PayPeriod.HOUR) {
                    Res.string.bowel_pay_amount_hour
                } else {
                    Res.string.bowel_pay_amount_month
                },
            )
        Note(label)
        TextField(
            state = field,
            inputTransformation = OnlyAmounts,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            lineLimits = TextFieldLineLimits.SingleLine,
            textStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
            suffix = { Text(pay.currency.symbol) },
            shape = MaterialTheme.shapes.medium,
            colors =
                TextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceContainer,
                    unfocusedContainerColor = colors.surfaceContainer,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
            interactionSource = source,
            // The label above says what it is, also to a screen reader.
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
        )
    }
}

/** What doesn't fit in the field is not taken (AC-97). */
private val OnlyAmounts =
    InputTransformation {
        if (!PayAmount.fits(asCharSequence().toString())) revertAllChanges()
    }

@Composable
private fun Hours(
    hours: Int,
    onChange: (Int) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Title(pluralStringResource(Res.plurals.bowel_hours, hours, hours))
            Note(stringResource(Res.string.bowel_hours_hint))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
            StepButton("−", stringResource(Res.string.bowel_hours_less)) { onChange(-1) }
            StepButton("+", stringResource(Res.string.bowel_hours_more)) { onChange(1) }
        }
    }
}

/** What a minute earns, while there is a pay (AC-98). */
@Composable
private fun WhatThatMakes(pay: PaySettings) {
    val hourly = pay.hourlyPay() ?: return
    val note =
        if (pay.period == PayPeriod.MONTH) {
            stringResource(Res.string.bowel_pay_is_hour, hourly.perHour().text())
        } else {
            val example = checkNotNull(Minutes.of(EXAMPLE_MINUTES))
            stringResource(Res.string.bowel_pay_example, hourly.earned(example).text())
        }
    MoneyBox(
        title = stringResource(Res.string.bowel_pay_minute, hourly.perMinute().text()),
        note = note,
        titleStyle = MaterialTheme.typography.titleLarge,
    )
}

/** The list of all other currencies (AC-97). */
@Composable
internal fun CurrencyDialog(
    picked: Currency,
    onPick: (Currency) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.bowel_currency_pick)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()).selectableGroup()) {
                Currency.entries.filterNot { it in MainCurrencies }.forEach { currency ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .selectable(selected = currency == picked, role = Role.RadioButton) { onPick(currency) }
                                .heightIn(min = ButtonHeight),
                    ) {
                        RadioButton(selected = currency == picked, onClick = null)
                        Text(currency.name)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onDismiss) { Text(stringResource(Res.string.bowel_cancel)) } },
    )
}
