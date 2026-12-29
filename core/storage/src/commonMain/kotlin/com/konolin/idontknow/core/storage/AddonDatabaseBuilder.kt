package com.konolin.idontknow.core.storage

import androidx.room3.RoomDatabase

/**
 * Room's builder for a database file at [path]. Room has the same function on every platform, but not in common code.
 * [create] is the `initialize` function of the database's `RoomDatabaseConstructor`.
 */
public expect inline fun <reified T : RoomDatabase> addonDatabaseBuilder(
    path: String,
    noinline create: () -> T,
): RoomDatabase.Builder<T>
