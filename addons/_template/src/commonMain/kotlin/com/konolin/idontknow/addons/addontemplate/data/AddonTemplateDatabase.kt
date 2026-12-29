package com.konolin.idontknow.addons.addontemplate.data

import androidx.room3.ColumnTypeConverters
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import com.konolin.idontknow.core.storage.DeletedRecordDao
import com.konolin.idontknow.core.storage.DeletedRecordEntity
import com.konolin.idontknow.core.storage.StorageConverters

@Database(entities = [NoteEntity::class, DeletedRecordEntity::class], version = 1)
@ColumnTypeConverters(StorageConverters::class)
@ConstructedBy(AddonTemplateDatabaseConstructor::class)
abstract class AddonTemplateDatabase : RoomDatabase() {
    abstract fun notes(): NoteDao

    abstract fun deletedRecords(): DeletedRecordDao
}

/** Room writes the `actual` for every platform. */
@Suppress("KotlinNoActualForExpect")
expect object AddonTemplateDatabaseConstructor : RoomDatabaseConstructor<AddonTemplateDatabase> {
    override fun initialize(): AddonTemplateDatabase
}
