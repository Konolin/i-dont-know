package com.konolin.idontknow.addons.leavinghome.data

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** A reminder, once or weekly. */
@Entity(tableName = "leaving_reminder")
data class ReminderEntity(
    @PrimaryKey val id: Uuid,
    val isWeekly: Boolean,
    /** For a reminder once: the date of the leaving time, such as 2026-12-29. */
    val date: String?,
    /** For a weekly one: one bit for each day, Monday the lowest. */
    val days: Int,
    /** The leaving time on the clock, in minutes after midnight (AC-94). */
    val leavingMinute: Int,
    val minutesBefore: Int,
    val listId: Uuid,
    val enabled: Boolean,
    /** The date it was last shown, so a weekly one comes once a date (AC-95). */
    val lastShownOn: String?,
    /** The time "In 10 minutes" asked for (AC-90). */
    val putOffUntil: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant,
)

/** The addon's settings: at most one row, with [SETTINGS_ID]. */
@Entity(tableName = "leaving_settings")
data class SettingsEntity(
    @PrimaryKey val id: Uuid,
    val nudge: Boolean,
    val proofDays: Int,
    /** Days to keep earlier checks, or null for never deleting them. */
    val historyDays: Int?,
    val stamps: Boolean,
    /** Whether the user was told about late reminders (AC-97). */
    val exactExplained: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
)

/** The same on every phone, so that an import merges the settings (AC-122). */
internal val SETTINGS_ID: Uuid = Uuid.parse("00000000-0000-4000-8000-000000000400")

@Dao
interface ReminderDao {
    @Insert
    suspend fun insert(reminder: ReminderEntity)

    @Insert
    suspend fun insertSettings(settings: SettingsEntity)

    @Query("SELECT * FROM leaving_reminder ORDER BY createdAt, id")
    suspend fun all(): List<ReminderEntity>

    @Query("SELECT * FROM leaving_reminder WHERE listId = :listId")
    suspend fun ofList(listId: Uuid): List<ReminderEntity>

    @Query("DELETE FROM leaving_reminder WHERE id = :id")
    suspend fun delete(id: Uuid)

    @Query("SELECT * FROM leaving_settings LIMIT 1")
    suspend fun settings(): SettingsEntity?

    @Query("SELECT * FROM leaving_settings LIMIT 1")
    fun observeSettings(): Flow<List<SettingsEntity>>

    @Update
    suspend fun updateSettings(settings: SettingsEntity)
}
