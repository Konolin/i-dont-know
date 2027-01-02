package com.konolin.idontknow.addons.leavinghome.domain

import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

/** What the user chose in the settings (AC-103). */
data class Settings(
    /** Days to keep earlier checks, or null for never deleting them (AC-105). */
    val historyDays: Int? = DEFAULT_HISTORY_DAYS,
    /** Whether leaving gives a stamp of the day (AC-58). */
    val stamps: Boolean = true,
)

private const val SHORT_HISTORY_DAYS = 30
private const val DEFAULT_HISTORY_DAYS = 90

/** The choices of how long to keep earlier checks, the shortest first. Null is never deleting them. */
val HISTORY_CHOICES: List<Int?> = listOf(SHORT_HISTORY_DAYS, DEFAULT_HISTORY_DAYS, null)

/** Whether a check that ended at [endedAt] has been kept for [days] by [now], so it is to be deleted (AC-105). */
fun isDueForDeletion(
    endedAt: Instant,
    days: Int?,
    now: Instant,
): Boolean = days != null && now - endedAt >= days.days
