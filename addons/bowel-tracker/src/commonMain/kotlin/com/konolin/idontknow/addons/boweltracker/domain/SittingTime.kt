package com.konolin.idontknow.addons.boweltracker.domain

private const val WITHOUT_KINDS = 8
private const val MINUTES_PER_DUCK = 3
const val MOST_DUCKS_IN_QUEUE = 11

/** What each kind usually takes, in minutes (AC-86). */
private val EntryKind.usualMinutes: Int
    get() =
        when (this) {
            EntryKind.EASY -> 7
            EntryKind.HARD -> 15
            EntryKind.LONG -> 20
            EntryKind.QUICK -> 3
            EntryKind.SPICY -> 8
            EntryKind.EMERGENCY -> 5
            EntryKind.FALSE_ALARM -> 4
            EntryKind.ROUND_TWO -> 6
        }

/** The guess for an entry of these [kinds]: their average, to a whole minute with halves going up (AC-86). */
fun guessMinutes(kinds: Collection<EntryKind>): Minutes {
    val count = kinds.size
    // Twice the sum and the count, so that halves go up without leaving whole numbers.
    val guess =
        if (count == 0) {
            WITHOUT_KINDS
        } else {
            (2 * kinds.sumOf { it.usualMinutes } + count) / (2 * count)
        }
    return checkNotNull(Minutes.of(guess))
}

/**
 * [minutes] with [change] more, or less if negative, and nothing below the fewest. Without minutes the first change
 * sets what an entry without kinds is guessed at (AC-83).
 */
fun changedMinutes(
    minutes: Minutes?,
    change: Int,
): Minutes? =
    if (minutes == null) {
        Minutes.of(WITHOUT_KINDS)
    } else {
        Minutes.of((minutes.value + change).coerceAtMost(Minutes.MOST))
    }

/** How many ducks wait at the door: one for every 3 minutes, rounded, at least one (AC-85). */
fun queueLength(minutes: Minutes?): Int =
    if (minutes == null) {
        0
    } else {
        ((minutes.value + 1) / MINUTES_PER_DUCK).coerceIn(1, MOST_DUCKS_IN_QUEUE)
    }
