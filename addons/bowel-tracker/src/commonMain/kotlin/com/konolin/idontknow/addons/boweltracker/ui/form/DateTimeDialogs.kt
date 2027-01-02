package com.konolin.idontknow.addons.boweltracker.ui.form

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_cancel
import com.konolin.idontknow.addons.boweltracker.resources.bowel_date_change
import com.konolin.idontknow.addons.boweltracker.resources.bowel_picker_done
import com.konolin.idontknow.addons.boweltracker.resources.bowel_time_change
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

/** A day later than 1 Jan 1970, so that an entry is never before 1970 in UTC, wherever it was logged (AC-13). */
private val FirstDate = LocalDate(1970, 1, 2)

private const val PICKER_FONT_SCALE = 1.3f

/** Lets the user pick a date from 2 Jan 1970 on. A date that is still to come is refused on saving (AC-15). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DateDialog(
    date: LocalDate,
    onPick: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val state =
        rememberDatePickerState(
            initialSelectedDateMillis = date.toPickerMillis(),
            yearRange = FirstDate.year..DatePickerDefaults.YearRange.last,
            selectableDates =
                object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis.toPickedDate() >= FirstDate
                },
        )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let { onPick(it.toPickedDate()) } },
                enabled = state.selectedDateMillis != null,
            ) { Text(stringResource(Res.string.bowel_picker_done)) }
        },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(Res.string.bowel_cancel)) } },
    ) {
        PickerText {
            DatePicker(
                state,
                Modifier.verticalScroll(rememberScrollState()),
                title = null,
                headline = { Text(stringResource(Res.string.bowel_date_change)) },
            )
        }
    }
}

/**
 * Lets the user type hours and minutes, on a 24-hour clock like every time in the app. Material's dial puts the hours
 * of such a clock closer to each other than 48 dp (AC-46).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TimeDialog(
    time: LocalTime,
    onPick: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberTimePickerState(time.hour, time.minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.bowel_time_change)) },
        text = {
            Box(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), Alignment.Center) {
                PickerText { TimeInput(state) }
            }
        },
        confirmButton = {
            TextButton(onClick = { onPick(LocalTime(state.hour, state.minute)) }) {
                Text(stringResource(Res.string.bowel_picker_done))
            }
        },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(Res.string.bowel_cancel)) } },
    )
}

/** Material's pickers are made of boxes of a fixed size: text grows only as far as still fits in them (AC-60). */
@Composable
private fun PickerText(content: @Composable () -> Unit) {
    val density = LocalDensity.current
    val capped = Density(density.density, density.fontScale.coerceAtMost(PICKER_FONT_SCALE))
    CompositionLocalProvider(LocalDensity provides capped, content = content)
}

/** Material's date picker means a day by its start in UTC, whatever the phone's time zone is. */
private fun LocalDate.toPickerMillis(): Long = atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

private fun Long.toPickedDate(): LocalDate = Instant.fromEpochMilliseconds(this).toLocalDateTime(TimeZone.UTC).date
