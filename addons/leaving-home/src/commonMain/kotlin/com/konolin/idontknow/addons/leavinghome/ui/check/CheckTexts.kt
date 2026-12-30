package com.konolin.idontknow.addons.leavinghome.ui.check

import androidx.compose.runtime.Composable
import com.konolin.idontknow.addons.leavinghome.domain.CheckBoard
import com.konolin.idontknow.addons.leavinghome.domain.Checked
import com.konolin.idontknow.addons.leavinghome.domain.ItemState
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_all_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_dock_open
import com.konolin.idontknow.addons.leavinghome.resources.leaving_dock_ready
import com.konolin.idontknow.addons.leavinghome.resources.leaving_dock_skipped
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left
import com.konolin.idontknow.addons.leavinghome.resources.leaving_left_skipped
import com.konolin.idontknow.addons.leavinghome.resources.leaving_list_empty
import com.konolin.idontknow.addons.leavinghome.resources.leaving_rest_checked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_should
import com.konolin.idontknow.addons.leavinghome.resources.leaving_should_set
import com.konolin.idontknow.addons.leavinghome.resources.leaving_skipped_line
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ticked
import com.konolin.idontknow.addons.leavinghome.resources.leaving_ticked_set
import com.konolin.idontknow.addons.leavinghome.ui.stateText
import kotlinx.datetime.IllegalTimeZoneException
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

/** How much is left, such as "5 of 13 left, 1 skipped" (AC-47, AC-49). */
@Composable
internal fun leftText(board: CheckBoard): String =
    when {
        board.total == 0 -> {
            stringResource(Res.string.leaving_list_empty)
        }

        board.left > 0 -> {
            val left = stringResource(Res.string.leaving_left, board.left, board.total)
            if (board.skipped == 0) left else stringResource(Res.string.leaving_left_skipped, left, board.skipped)
        }

        board.skipped > 0 -> {
            stringResource(Res.string.leaving_rest_checked, board.skipped)
        }

        else -> {
            stringResource(Res.string.leaving_all_checked)
        }
    }

/** What stands under a thing's name: how it should be, when it was ticked, or that it is skipped (AC-41). */
@Composable
internal fun checkLine(
    thing: Checked,
    timeZoneId: String?,
): String {
    val state = stateText(thing.item)
    val isTemperature = thing.item.state == ItemState.TEMPERATURE
    val tickedAt = thing.tickedAt
    return when {
        tickedAt != null -> {
            val time = clockTime(tickedAt, timeZoneId)
            if (isTemperature) {
                stringResource(Res.string.leaving_ticked_set, state, time)
            } else {
                stringResource(Res.string.leaving_ticked, state.replaceFirstChar { it.uppercase() }, time)
            }
        }

        thing.isSkipped -> {
            stringResource(Res.string.leaving_skipped_line)
        }

        isTemperature -> {
            stringResource(Res.string.leaving_should_set, state)
        }

        else -> {
            stringResource(Res.string.leaving_should, state)
        }
    }
}

/** What stands above the key (AC-55). */
@Composable
internal fun dockText(board: CheckBoard): String =
    when {
        board.left > 0 -> stringResource(Res.string.leaving_dock_open)
        board.skipped > 0 -> stringResource(Res.string.leaving_dock_skipped, board.skipped)
        else -> stringResource(Res.string.leaving_dock_ready)
    }

/** Hours and minutes on a 24-hour clock in the check's time zone, or in the phone's if that one is unknown (AC-68). */
internal fun clockTime(
    instant: Instant,
    timeZoneId: String?,
): String {
    val zone = timeZoneId?.let(::zoneOf) ?: TimeZone.currentSystemDefault()
    val time = instant.toLocalDateTime(zone).time
    return "${time.hour.twoDigits()}:${time.minute.twoDigits()}"
}

private fun zoneOf(id: String): TimeZone =
    try {
        TimeZone.of(id)
    } catch (expected: IllegalTimeZoneException) {
        TimeZone.currentSystemDefault()
    }

private fun Int.twoDigits() = toString().padStart(2, '0')
