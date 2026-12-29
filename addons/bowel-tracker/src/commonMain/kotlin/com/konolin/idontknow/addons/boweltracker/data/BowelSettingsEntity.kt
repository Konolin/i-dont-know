package com.konolin.idontknow.addons.boweltracker.data

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * The settings of this addon: one row, or none while nothing was ever changed. They are here and not in DataStore
 * because they are exported and deleted together with the entries.
 */
@Entity(tableName = "bowel_settings")
data class BowelSettingsEntity(
    @PrimaryKey val id: Uuid,
    /** Name of a `Duck`. */
    val duck: String?,
    val payAmountHundredths: Long?,
    val payCurrency: String,
    /** Name of a `PayPeriod`. */
    val payPeriod: String,
    val hoursPerDay: Int,
    val guessMinutes: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
)

@Dao
interface BowelSettingsDao {
    @Insert
    suspend fun insert(settings: BowelSettingsEntity)

    @Update
    suspend fun update(settings: BowelSettingsEntity)

    @Query("SELECT * FROM bowel_settings")
    suspend fun find(): BowelSettingsEntity?

    @Query("SELECT * FROM bowel_settings")
    fun observe(): Flow<BowelSettingsEntity?>
}
