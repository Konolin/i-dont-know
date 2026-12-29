package com.konolin.idontknow.addons.boweltracker.data

import androidx.room3.ColumnTypeConverters
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import com.konolin.idontknow.core.storage.DeletedRecordDao
import com.konolin.idontknow.core.storage.DeletedRecordEntity
import com.konolin.idontknow.core.storage.StorageConverters

@Database(
    entities = [
        BowelEntryEntity::class,
        BowelPlaceEntity::class,
        BowelSettingsEntity::class,
        DeletedRecordEntity::class,
    ],
    version = 1,
)
@ColumnTypeConverters(StorageConverters::class)
@ConstructedBy(BowelTrackerDatabaseConstructor::class)
abstract class BowelTrackerDatabase : RoomDatabase() {
    abstract fun entries(): BowelEntryDao

    abstract fun places(): BowelPlaceDao

    abstract fun settings(): BowelSettingsDao

    /** Of both entries and places. */
    abstract fun deletedRecords(): DeletedRecordDao
}

/** Room writes the `actual` for every platform. */
@Suppress("KotlinNoActualForExpect")
expect object BowelTrackerDatabaseConstructor : RoomDatabaseConstructor<BowelTrackerDatabase> {
    override fun initialize(): BowelTrackerDatabase
}
