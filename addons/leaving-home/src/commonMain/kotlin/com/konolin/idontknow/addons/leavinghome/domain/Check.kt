package com.konolin.idontknow.addons.leavinghome.domain

import kotlin.jvm.JvmInline
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** How many windows the house front always has (AC-48). */
const val WINDOWS = 5

/** An open check is closed this long after its first change (AC-59). */
val CLOSES_AFTER: Duration = 12.hours

/** A note on a thing in a check: 1 to 200 code points without the spaces around them (AC-46). */
@JvmInline
value class CheckNote private constructor(
    val value: String,
) {
    companion object {
        const val MAX_LENGTH = 200

        /** [input] without the spaces around it, or null if that can't be a note. */
        fun of(input: String): CheckNote? = input.trimmedWithin(MAX_LENGTH)?.let(::CheckNote)
    }
}

/** What the user did to one thing in the open check. */
data class Mark(
    val tickedAt: Instant? = null,
    /** The state the thing should be in when it was ticked, as [shouldBe] had it then. */
    val tickedFor: String? = null,
    val isSkipped: Boolean = false,
    val note: String? = null,
)

/** The check of a list that hasn't ended, as it is stored. */
data class OpenCheck(
    /** The time zone the check was started in. */
    val timeZoneId: String,
    val stayHome: Boolean = false,
    /** By the id of the thing on the list. */
    val marks: Map<Uuid, Mark> = emptyMap(),
)

/**
 * Whether the thing should be left the other way round than the ready-made thing of its picture, such as a window that
 * should be open. Its two drawings then change places (AC-41).
 */
val Item.isTurnedAround: Boolean
    get() {
        val usual = ReadyThing.entries.find { it.code == picture }?.check ?: return false
        return state != usual.state && state in usual.kind.states
    }

/** The state this thing should be in, with its degrees or own word. A change of it takes the tick (AC-51). */
val Item.shouldBe: String
    get() =
        listOfNotNull(
            state?.name,
            temperature?.takeIf { state == ItemState.TEMPERATURE }?.toString(),
            wordReady?.takeIf { state == ItemState.WORDS },
        ).joinToString(" ")

/** One thing of a list, as its check has it. */
data class Checked(
    val item: Item,
    private val mark: Mark = Mark(),
) {
    /** Null if it isn't ticked, also if it should be another way than when it was ticked (AC-51). */
    val tickedAt: Instant? = mark.tickedAt?.takeIf { mark.tickedFor == item.shouldBe }

    val isTicked: Boolean get() = tickedAt != null

    /** Only something to check can be skipped. */
    val isSkipped: Boolean get() = mark.isSkipped && !item.isTake

    val note: String? get() = mark.note

    /** Whether the check has anything about it, which keeps it in sight while someone stays home (AC-50). */
    val hasRecord: Boolean get() = isTicked || isSkipped || note != null
}

/** A list as its check shows it: what is on the list now, with what the check knows about each thing. */
data class CheckBoard(
    /** The things to check that are shown, in walking order. */
    val checks: List<Checked>,
    val takes: List<Checked>,
    /** How many things to check are hidden because someone stays home. */
    val hidden: Int,
) {
    private val counted: List<Checked> = checks + takes

    /** Everything that counts: what is shown (AC-47). */
    val total: Int get() = counted.size

    /** What is neither ticked nor skipped, the things to check first (AC-56). */
    val unchecked: List<Checked> get() = counted.filterNot { it.isTicked || it.isSkipped }

    val left: Int get() = unchecked.size

    /** Whether the check holds anything about a thing that counts, without which a closed one is removed (AC-59). */
    val hasRecords: Boolean get() = counted.any { it.hasRecord }

    val skipped: Int get() = counted.count { it.isSkipped }

    /** All five only when everything is ticked, else the ticked share of five, rounded up, and at most four (AC-48). */
    val litWindows: Int
        get() {
            val ticked = counted.count { it.isTicked }
            return when {
                total == 0 -> 0
                ticked == total -> WINDOWS
                else -> ((ticked * WINDOWS + total - 1) / total).coerceAtMost(WINDOWS - 1)
            }
        }

    companion object {
        fun of(
            list: LeavingList,
            check: OpenCheck?,
        ): CheckBoard {
            fun checked(item: Item) = Checked(item, check?.marks?.get(item.id) ?: Mark())
            val checks = list.checks.map(::checked)
            val shown =
                if (check?.stayHome == true) checks.filter { !it.item.onlyWhenEmpty || it.hasRecord } else checks
            return CheckBoard(shown, list.takes.map(::checked), hidden = checks.size - shown.size)
        }
    }
}
