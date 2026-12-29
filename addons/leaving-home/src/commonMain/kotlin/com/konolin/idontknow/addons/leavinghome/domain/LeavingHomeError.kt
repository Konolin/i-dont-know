package com.konolin.idontknow.addons.leavinghome.domain

/** What can go wrong with the addon's data, as a value that a screen shows. */
sealed interface LeavingHomeError {
    /** The database couldn't be read or written. */
    data object StorageFailed : LeavingHomeError

    /** Another list has that name (AC-16). */
    data object NameTaken : LeavingHomeError

    /** There are [MAX_LISTS] lists already (AC-17). */
    data object TooManyLists : LeavingHomeError

    /** The list holds [MAX_ITEMS] things already (AC-17). */
    data object ListFull : LeavingHomeError

    /** What was to be changed is gone. */
    data object NotFound : LeavingHomeError
}
