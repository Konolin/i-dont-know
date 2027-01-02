package com.konolin.idontknow.addons.leavinghome.domain

import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** How long after leaving the summary still shows by itself (AC-60). */
val SUMMARY_SHOWS_FOR: Duration = 12.hours

/** This many of the stamps given last don't come again (AC-58). */
private const val NOT_AGAIN = 5

/** The stamp of a check that is being finished: any but the five in [lastGiven], which has the latest first. */
fun stampOfTheDay(
    lastGiven: List<Stamp>,
    random: Random,
): Stamp = (Stamp.entries - lastGiven.take(NOT_AGAIN).toSet()).random(random)

/** The check the user left with last. */
data class LastLeft(
    val checkId: Uuid,
    val leftAt: Instant,
    /** Whether the user is done with its summary (AC-62). */
    val isPutAway: Boolean,
) {
    fun showsSummaryAt(now: Instant): Boolean = !isPutAway && now - leftAt < SUMMARY_SHOWS_FOR
}

/** A check that has ended, with the copy of everything counted as it was then (AC-57). */
data class EndedCheck(
    val id: Uuid,
    val listId: Uuid,
    /** The time zone it was started in (AC-68). */
    val timeZoneId: String,
    val startedAt: Instant,
    /** When the user left, or when the app closed it. */
    val endedAt: Instant,
    /** Whether the app closed it, so the user didn't leave with it (AC-59). */
    val isClosed: Boolean,
    val stamp: Stamp?,
    /** In walking order. */
    val checks: List<Checked>,
    val takes: List<Checked>,
) {
    val total: Int get() = checks.size + takes.size

    val ticked: Int get() = (checks + takes).count { it.isTicked }

    val skipped: Int get() = checks.count { it.isSkipped }
}

/** The time the check is listed under: when the user left, or, for one the app closed, when it was started (AC-63). */
val EndedCheck.listedAt: Instant
    get() = if (isClosed) startedAt else endedAt

/**
 * The list that the door and the quick action are about: the one of the open check, otherwise the first (AC-4). The
 * reminders of 004 T12 and later come between the two.
 */
fun nextList(
    lists: List<LeavingList>,
    openList: Uuid?,
): LeavingList? = lists.find { it.id == openList } ?: lists.firstOrNull()
