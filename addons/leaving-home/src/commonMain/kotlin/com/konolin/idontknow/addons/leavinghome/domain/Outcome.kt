package com.konolin.idontknow.addons.leavinghome.domain

/** A value, or why it couldn't be had. */
sealed interface Outcome<out T> {
    data class Success<T>(
        val value: T,
    ) : Outcome<T>

    data class Failure(
        val error: LeavingHomeError,
    ) : Outcome<Nothing>
}
