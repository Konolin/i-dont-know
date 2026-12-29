package com.konolin.idontknow.addons.boweltracker.domain

import kotlin.jvm.JvmInline
import kotlin.uuid.Uuid

/** Where an entry happened. */
sealed interface Place {
    /** One of the places that everybody has. */
    data class BuiltIn(
        val tag: PlaceTag,
    ) : Place

    /** One the user added. */
    data class Own(
        val id: Uuid,
        val name: PlaceName,
    ) : Place
}

/** The built-in places, in the order the app lists them (AC-19). */
enum class PlaceTag {
    // The names are stored and exported: never change one.
    HOME,
    WORK,
    FRIENDS_HOME,
}

/** The name of a place the user added: not blank and not too long. */
@JvmInline
value class PlaceName private constructor(
    val value: String,
) {
    companion object {
        /** In Unicode code points, so an emoji doesn't count twice. */
        const val MAX_LENGTH = 30

        /** [input] without the spaces around it, or null if that can't be a name. */
        fun of(input: String): PlaceName? =
            input.trim().takeIf { it.isNotEmpty() && it.codePointCount() <= MAX_LENGTH }?.let(::PlaceName)
    }
}

/** The app adds no more places than this. An import can bring more (AC-95). */
const val MAX_OWN_PLACES = 30

/**
 * Whether [name] can be the name of one more place, or of the place [renamed] (AC-95). Null means yes.
 *
 * [builtInNames] are the names the screen shows for the built-in places. They are text of the app, so only the screen
 * knows them.
 */
internal fun checkName(
    name: PlaceName,
    places: List<Place.Own>,
    builtInNames: Collection<String>,
    renamed: Uuid? = null,
): BowelTrackerError? {
    val taken = builtInNames + places.filter { it.id != renamed }.map { it.name.value }
    return when {
        renamed == null && places.size >= MAX_OWN_PLACES -> BowelTrackerError.TooManyPlaces
        taken.any { it.equals(name.value, ignoreCase = true) } -> BowelTrackerError.NameTaken
        else -> null
    }
}

/** Whether both are one place, also while one of them still has its earlier name. */
fun Place.isSameAs(other: Place): Boolean =
    if (this is Place.Own && other is Place.Own) id == other.id else this == other
