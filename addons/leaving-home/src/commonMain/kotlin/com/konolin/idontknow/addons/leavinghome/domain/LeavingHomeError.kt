package com.konolin.idontknow.addons.leavinghome.domain

/** What can go wrong with the addon's data, as a value that a screen shows. */
sealed interface LeavingHomeError {
    /** The database couldn't be read or written. */
    data object StorageFailed : LeavingHomeError
}
