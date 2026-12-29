package com.konolin.idontknow.addons.boweltracker.domain

/** What was read or stored, or why that didn't work. */
sealed interface Outcome<out T> {
    data class Success<T>(
        val value: T,
    ) : Outcome<T>

    data class Failure(
        val error: BowelTrackerError,
    ) : Outcome<Nothing>
}

/** What can go wrong without being a bug. Whatever it is, nothing was changed. */
sealed interface BowelTrackerError {
    /** The database couldn't be read or written, for example because the phone is full. */
    data object StorageFailed : BowelTrackerError

    /** The entry or place isn't there any more. */
    data object NotFound : BowelTrackerError

    /** Another place has this name (AC-95). */
    data object NameTaken : BowelTrackerError

    /** The user has as many places as the app allows (AC-95). */
    data object TooManyPlaces : BowelTrackerError
}
