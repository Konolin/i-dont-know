package com.konolin.idontknow.addons.leavinghome.domain

import kotlin.jvm.JvmInline
import kotlin.uuid.Uuid

/** The temperatures a thing can be set to, in °C (AC-28). */
val TEMPERATURES = 5..30

const val DEFAULT_TEMPERATURE = 18

/** A thing's name: 1 to 40 code points without the spaces around them (AC-26). */
@JvmInline
value class ItemName private constructor(
    val value: String,
) {
    companion object {
        const val MAX_LENGTH = 40

        fun of(input: String): ItemName? = input.trimmedWithin(MAX_LENGTH)?.let(::ItemName)
    }
}

/** How a thing of the user's own words should be, or shouldn't: 1 to 20 code points (AC-29). */
@JvmInline
value class Word private constructor(
    val value: String,
) {
    companion object {
        const val MAX_LENGTH = 20

        fun of(input: String): Word? = input.trimmedWithin(MAX_LENGTH)?.let(::Word)
    }
}

/** A room the user typed: 1 to 30 code points (AC-30). */
@JvmInline
value class RoomName private constructor(
    val value: String,
) {
    companion object {
        const val MAX_LENGTH = 30

        fun of(input: String): RoomName? = input.trimmedWithin(MAX_LENGTH)?.let(::RoomName)
    }
}

sealed interface ItemRoom {
    data class Ready(
        val room: Room,
    ) : ItemRoom

    data class Typed(
        val name: RoomName,
    ) : ItemRoom
}

/** The two words of a thing of kind [Kind.WORDS]. */
data class Words(
    val ready: Word,
    val other: Word,
)

/** What only a check item has (AC-24). */
data class CheckSetup(
    val kind: Kind,
    val state: ItemState,
    /** Set for [Kind.TEMPERATURE] only. */
    val temperature: Int?,
    /** Null for the words of a ready-made thing, and for any other kind. */
    val words: Words?,
    val room: ItemRoom?,
    val alwaysPhoto: Boolean,
    val onlyWhenEmpty: Boolean,
)

/** What the item form saves. */
data class ItemDraft(
    /** Null while a ready-made thing keeps its own name. */
    val name: ItemName?,
    val picture: String,
    /** Null for a thing to take. */
    val check: CheckSetup?,
)

/** A thing the user made, under Yours. */
data class OwnThing(
    val id: Uuid,
    val name: String,
    val picture: String,
    val isTake: Boolean,
    val kind: Kind?,
    val state: ItemState?,
    val temperature: Int?,
    val wordReady: String?,
    val wordOther: String?,
    val room: Room?,
    val roomText: String?,
    val alwaysPhoto: Boolean,
    val onlyWhenEmpty: Boolean,
)
