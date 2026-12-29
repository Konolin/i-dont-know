package com.konolin.idontknow.core.storage

import androidx.room3.Room
import androidx.room3.RoomDatabase

/** Room's own builder. */
public actual inline fun <reified T : RoomDatabase> addonDatabaseBuilder(
    path: String,
    noinline create: () -> T,
): RoomDatabase.Builder<T> = Room.databaseBuilder(path, create)
