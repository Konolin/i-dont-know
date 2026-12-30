package com.konolin.idontknow.addons.leavinghome.domain

import kotlin.jvm.JvmInline
import kotlin.uuid.Uuid

/** The app adds no more lists than this (AC-17). An import can bring more (AC-123). */
const val MAX_LISTS = 10

/** The app adds no more things to a list than this, checks and things to take together (AC-17). */
const val MAX_ITEMS = 100

/** A list's name: 1 to 30 code points without the spaces around them (AC-16). */
@JvmInline
value class ListName private constructor(
    val value: String,
) {
    companion object {
        const val MAX_LENGTH = 30

        /** [input] without the spaces around it, or null if that can't be a name. */
        fun of(input: String): ListName? = input.trimmedWithin(MAX_LENGTH)?.let(::ListName)
    }
}

/** This without the spaces around it, or null if that leaves nothing or more than [max] code points. */
internal fun String.trimmedWithin(max: Int): String? = trim().takeIf { it.isNotEmpty() && it.codePointCount() <= max }

/** Counts an emoji once: it is two characters of which the second is skipped. */
private fun String.codePointCount(): Int =
    indices.count { it == 0 || !(this[it].isLowSurrogate() && this[it - 1].isHighSurrogate()) }

/** What the starter lists are called in the phone's words, while the user hasn't renamed them. */
typealias StarterNames = Map<StarterList, String>

/** One list with what is on it. */
data class LeavingList(
    val id: Uuid,
    /** Null while a starter list still has its own name, which [starter] gives. */
    val name: String?,
    val starter: StarterList?,
    /** What to check, in the order the user walks. */
    val checks: List<Item>,
    /** What to take, in the order it was added. */
    val takes: List<Item>,
)

/** A thing on a list. */
data class Item(
    val id: Uuid,
    /** Null for a thing the user made. */
    val thing: ReadyThing?,
    /** The thing under Yours that this is a copy of. */
    val ownId: Uuid?,
    val isTake: Boolean,
    /** Null while a ready-made thing still has its own name. */
    val name: String?,
    val picture: String,
    /** Null for a thing to take, like [state]. */
    val kind: Kind?,
    val state: ItemState?,
    val temperature: Int?,
    /** Null for the words of a ready-made thing, like [wordOther]. */
    val wordReady: String?,
    val wordOther: String?,
    val room: Room?,
    /** A room the user typed. At most one of this and [room] is set. */
    val roomText: String?,
    val alwaysPhoto: Boolean,
    val onlyWhenEmpty: Boolean,
    /** A thing to take that leaves the list once the user has left (AC-36). */
    val onlyToday: Boolean,
)

/** A thing that was taken off a list, with what is needed to put it back (AC-12). */
interface Removal {
    val item: Item
}
