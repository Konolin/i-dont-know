package com.konolin.idontknow.addons.leavinghome.data

import androidx.room3.ColumnTypeConverters
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import com.konolin.idontknow.core.storage.DeletedRecordEntity
import com.konolin.idontknow.core.storage.StorageConverters

@Database(
    entities = [
        ListEntity::class,
        ItemEntity::class,
        OwnThingEntity::class,
        CheckEntity::class,
        CheckItemEntity::class,
        ProofEntity::class,
        ReminderEntity::class,
        SettingsEntity::class,
        DeletedRecordEntity::class,
    ],
    version = 1,
)
@ColumnTypeConverters(StorageConverters::class)
@ConstructedBy(LeavingHomeDatabaseConstructor::class)
abstract class LeavingHomeDatabase : RoomDatabase() {
    abstract fun lists(): ListDao

    abstract fun items(): ItemDao

    abstract fun ownThings(): OwnThingDao

    abstract fun checks(): CheckDao

    abstract fun openChecks(): OpenCheckDao

    abstract fun endedChecks(): EndedCheckDao

    abstract fun proofs(): ProofDao

    abstract fun reminders(): ReminderDao

    abstract fun deletedRecords(): LeavingDeletedRecordDao
}

/** Room writes the `actual` for every platform. */
@Suppress("KotlinNoActualForExpect")
expect object LeavingHomeDatabaseConstructor : RoomDatabaseConstructor<LeavingHomeDatabase> {
    override fun initialize(): LeavingHomeDatabase
}
