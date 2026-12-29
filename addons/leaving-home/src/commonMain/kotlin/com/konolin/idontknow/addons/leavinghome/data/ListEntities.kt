package com.konolin.idontknow.addons.leavinghome.data

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Entity(tableName = "leaving_list")
data class ListEntity(
    @PrimaryKey val id: Uuid,
    /** Null while a starter list still has its own name, which [starterCode] gives. */
    val name: String?,
    val starterCode: String?,
    val position: Int,
    /** The date, such as 2026-12-29, on which the user chose "Not today" (AC-91). */
    val silentOn: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
)

/** A thing on a list. With no [listId] it is the remembered setup of a ready-made thing (AC-13). */
@Entity(tableName = "leaving_item")
data class ItemEntity(
    @PrimaryKey val id: Uuid,
    val listId: Uuid?,
    val catalogCode: String?,
    val ownId: Uuid?,
    val isTake: Boolean,
    /** Null while a ready-made thing still has its own name. */
    val name: String?,
    val picture: String,
    val kind: String?,
    /** Null for the words of a ready-made thing. */
    val wordReady: String?,
    val wordOther: String?,
    val temperature: Int?,
    val state: String?,
    val roomCode: String?,
    /** A room the user typed. At most one of this and [roomCode] is set. */
    val roomText: String?,
    val alwaysPhoto: Boolean,
    val onlyWhenEmpty: Boolean,
    val onlyToday: Boolean,
    val position: Int,
    val createdAt: Instant,
    val updatedAt: Instant,
)

/** A thing the user made, under Yours. */
@Entity(tableName = "leaving_own")
data class OwnThingEntity(
    @PrimaryKey val id: Uuid,
    val isTake: Boolean,
    val name: String,
    val picture: String,
    val kind: String?,
    val wordReady: String?,
    val wordOther: String?,
    val temperature: Int?,
    val state: String?,
    val roomCode: String?,
    val roomText: String?,
    val alwaysPhoto: Boolean,
    val onlyWhenEmpty: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
)

@Dao
interface ListDao {
    @Insert
    suspend fun insertList(list: ListEntity)

    @Insert
    suspend fun insertItem(item: ItemEntity)

    @Query("SELECT * FROM leaving_list ORDER BY position, createdAt, id")
    suspend fun lists(): List<ListEntity>

    @Query("SELECT * FROM leaving_item ORDER BY listId, isTake, position, createdAt, id")
    suspend fun items(): List<ItemEntity>

    @Query("SELECT * FROM leaving_own ORDER BY createdAt, id")
    suspend fun ownThings(): List<OwnThingEntity>
}
