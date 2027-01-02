package com.konolin.idontknow.addons.boweltracker.domain

/** What the duck in the bathroom says. The texts are in `ui/drawing`. */
sealed interface DuckLine {
    /** What each duck greets with in the room (AC-59). */
    data class Hello(
        val duck: Duck,
    ) : DuckLine

    /** On the entry form before anything is picked (AC-17). */
    data object Ask : DuckLine

    /** On the entry form for a new [rating] (AC-70). */
    data class ForRating(
        val rating: Rating,
    ) : DuckLine

    /** About how long the sitting took, said when the user changes it (AC-87). */
    data class ForMinutes(
        val minutes: Minutes,
    ) : DuckLine

    /** About an entry without a kind (AC-71), as are all of the following with their kinds. */
    data object NoKind : DuckLine

    data class OneKind(
        val kind: EntryKind,
    ) : DuckLine

    /** Two kinds, [first] and then [second] in the order of [EntryKind]. Made by [kindLine]. */
    data class TwoKinds(
        val first: EntryKind,
        val second: EntryKind,
    ) : DuckLine

    /** Five to seven kinds. */
    data object ManyKinds : DuckLine

    data object AllKinds : DuckLine
}

private const val SOME_KINDS = 4

/**
 * What the duck says about the kinds in [picked], which are in the order they were picked (AC-71). Where that order
 * isn't known they are in the order of [EntryKind].
 */
fun kindLine(picked: List<EntryKind>): DuckLine =
    when {
        picked.isEmpty() -> {
            DuckLine.NoKind
        }

        picked.size == 1 -> {
            DuckLine.OneKind(picked.single())
        }

        picked.size <= SOME_KINDS -> {
            val (first, second) = picked.takeLast(2).sorted()
            DuckLine.TwoKinds(first, second)
        }

        picked.size < EntryKind.entries.size -> {
            DuckLine.ManyKinds
        }

        else -> {
            DuckLine.AllKinds
        }
    }

/** How the duck looks. */
enum class DuckMood { CALM, UNIMPRESSED, HAPPY }

private const val LAST_TO_THE_WALL = 2
private const val LAST_UNIMPRESSED = 5

/** How the duck looks at this rating: unimpressed up to 2.5 and happy at 5 (AC-70). */
val Rating?.duckMood: DuckMood
    get() =
        when {
            this == null -> DuckMood.CALM
            halfPoints <= LAST_UNIMPRESSED -> DuckMood.UNIMPRESSED
            this == Rating.FULL -> DuckMood.HAPPY
            else -> DuckMood.CALM
        }

/** Whether the duck turns to the wall at this rating: up to 1 (AC-70). */
val Rating?.turnsDuckToWall: Boolean
    get() = this != null && halfPoints <= LAST_TO_THE_WALL
