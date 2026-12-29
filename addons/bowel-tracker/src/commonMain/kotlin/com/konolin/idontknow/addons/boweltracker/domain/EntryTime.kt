package com.konolin.idontknow.addons.boweltracker.domain

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.TransitionHandler
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/**
 * The time zone the entry is shown and edited in: the one it was logged in, so that travelling changes nothing about
 * it, or [deviceTimeZone] if the phone doesn't know that one (AC-45).
 */
fun BowelEntry.timeZone(deviceTimeZone: TimeZone): TimeZone =
    TimeZoneContext.System.getOrNull(timeZoneId) ?: deviceTimeZone

/** The date and time a clock on the wall showed when the entry happened. */
fun BowelEntry.localDateTime(deviceTimeZone: TimeZone): LocalDateTime =
    occurredAt.toLocalDateTime(timeZone(deviceTimeZone))

/**
 * The moment the user means by a [picked] date and time (AC-14). A time that the clocks skipped moves forward by as
 * much as they did, and of a time that came twice it is the first.
 */
fun entryTime(
    picked: LocalDateTime,
    timeZone: TimeZone,
): Instant = picked.toInstant(timeZone, TransitionHandler.USE_OFFSET_BEFORE)
