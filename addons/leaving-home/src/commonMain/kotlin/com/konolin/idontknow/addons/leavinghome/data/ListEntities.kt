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

    @Update
    suspend fun updateList(list: ListEntity)

    @Query("SELECT * FROM leaving_list ORDER BY position, createdAt, id")
    fun observeLists(): Flow<List<ListEntity>>

    @Query("SELECT * FROM leaving_list WHERE id = :id")
    suspend fun findList(id: Uuid): ListEntity?

    @Query("DELETE FROM leaving_list WHERE id = :id")
    suspend fun deleteList(id: Uuid)

    @Query("SELECT * FROM leaving_list ORDER BY position, createdAt, id")
    suspend fun lists(): List<ListEntity>
}

/** The things on the lists, the remembered setups and the things the user made. */
@Dao
interface ItemDao {
    @Insert
    suspend fun insertItem(item: ItemEntity)

    @Update
    suspend fun updateItem(item: ItemEntity)

    /** The things on the lists, without the remembered setups. */
    @Query("SELECT * FROM leaving_item WHERE listId IS NOT NULL ORDER BY listId, isTake, position, createdAt, id")
    fun observeItems(): Flow<List<ItemEntity>>

    @Query("SELECT * FROM leaving_item WHERE id = :id")
    suspend fun findItem(id: Uuid): ItemEntity?

    @Query("SELECT * FROM leaving_item WHERE listId = :listId ORDER BY isTake, position, createdAt, id")
    suspend fun itemsOf(listId: Uuid): List<ItemEntity>

    /** How the ready-made thing with this code was set up when it was last removed (AC-13). */
    @Query("SELECT * FROM leaving_item WHERE listId IS NULL AND catalogCode = :code")
    suspend fun remembered(code: String): List<ItemEntity>

    /** The same for a thing the user made. */
    @Query("SELECT * FROM leaving_item WHERE listId IS NULL AND ownId = :ownId")
    suspend fun rememberedOwn(ownId: Uuid): List<ItemEntity>

    @Query("DELETE FROM leaving_item WHERE id = :id")
    suspend fun deleteItem(id: Uuid)

    @Query("SELECT * FROM leaving_item ORDER BY listId, isTake, position, createdAt, id")
    suspend fun items(): List<ItemEntity>

    /** The copies of a thing of the user's, on lists and remembered. */
    @Query("SELECT * FROM leaving_item WHERE ownId = :ownId")
    suspend fun ofOwn(ownId: Uuid): List<ItemEntity>
}

/** The things the user made. */
@Dao
interface OwnThingDao {
    @Insert
    suspend fun insert(thing: OwnThingEntity)

    @Update
    suspend fun update(thing: OwnThingEntity)

    @Query("SELECT * FROM leaving_own ORDER BY createdAt, id")
    fun observe(): Flow<List<OwnThingEntity>>

    @Query("SELECT * FROM leaving_own WHERE id = :id")
    suspend fun find(id: Uuid): OwnThingEntity?

    @Query("DELETE FROM leaving_own WHERE id = :id")
    suspend fun delete(id: Uuid)

    @Query("SELECT * FROM leaving_own ORDER BY createdAt, id")
    suspend fun all(): List<OwnThingEntity>
}
