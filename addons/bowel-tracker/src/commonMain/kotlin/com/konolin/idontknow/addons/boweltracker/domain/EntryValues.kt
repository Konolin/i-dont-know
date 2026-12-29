package com.konolin.idontknow.addons.boweltracker.domain

import kotlin.jvm.JvmInline

/** How much of the roll is left, from 0 to 5 in steps of a half. */
@JvmInline
value class Rating private constructor(
    /** 0 to 10. */
    val halfPoints: Int,
) {
    companion object {
        private val range = 0..10

        /** 5 of 5: the roll wasn't needed. */
        val FULL = Rating(range.last)

        /** Null outside 0 to 10. */
        fun ofHalfPoints(halfPoints: Int): Rating? = halfPoints.takeIf { it in range }?.let(::Rating)

        /** The rating closest to [halfPoints]. */
        fun closestTo(halfPoints: Int): Rating = Rating(halfPoints.coerceIn(range))
    }
}

/**
 * This rating with [halfPoints] more, or less if negative, but never beyond the ends. Without a rating the first change
 * starts from a full roll (AC-17).
 */
fun Rating?.changedBy(halfPoints: Int): Rating = Rating.closestTo((this ?: Rating.FULL).halfPoints + halfPoints)

/** How long the user sat. */
@JvmInline
value class Minutes private constructor(
    val value: Int,
) {
    companion object {
        const val MOST = 180

        private val range = 1..MOST

        /** Null outside 1 to 180. */
        fun of(value: Int): Minutes? = value.takeIf { it in range }?.let(::Minutes)
    }
}

/** What the user wrote about an entry. It may be empty. */
@JvmInline
value class EntryDescription private constructor(
    val value: String,
) {
    companion object {
        /** In Unicode code points, so an emoji doesn't count twice. */
        const val MAX_LENGTH = 500

        val EMPTY = EntryDescription("")

        /** Null if [text] is too long. */
        fun of(text: String): EntryDescription? =
            text.takeIf { it.codePointCount() <= MAX_LENGTH }?.let(::EntryDescription)
    }
}

/** Any number of these say what an entry was like, in the order the app lists them (AC-62). */
enum class EntryKind {
    // The names are stored and exported: never change one.
    EASY,
    HARD,
    LONG,
    QUICK,
    SPICY,
    EMERGENCY,
    FALSE_ALARM,
    ROUND_TWO,
}

/** What came out: the seven types of the Bristol scale, in its order. */
enum class StoolType {
    GRAVEL,
    TRAIL_MIX,
    BAGUETTE,
    SOFT_SERVE,
    NUGGETS,
    PORRIDGE,
    SOUP,
    ;

    /** The number on the scale, from 1 to 7. It is stored and exported, so the order above never changes. */
    val number: Int get() = ordinal + 1

    companion object {
        /** Null outside 1 to 7. */
        fun ofNumber(number: Int): StoolType? = entries.find { it.number == number }
    }
}
