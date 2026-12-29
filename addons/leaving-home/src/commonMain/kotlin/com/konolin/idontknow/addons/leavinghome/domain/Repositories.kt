package com.konolin.idontknow.addons.leavinghome.domain

import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

/** The user's lists. */
interface ListRepository {
    /**
     * All lists with their things now and after every change, in the order the lists were created. Empty until the
     * starter lists exist. After an [Outcome.Failure] it ends: collect it again to try again.
     */
    val lists: Flow<Outcome<List<LeavingList>>>

    /** Creates the two starter lists if there is no list at all, which is so on the first entry (AC-8). */
    suspend fun ensureStarterLists(): LeavingHomeError?

    /** Stores a new, empty list and answers its id, unless [name] is taken (AC-15, AC-16). */
    suspend fun add(
        name: ListName,
        starterNames: StarterNames,
    ): Outcome<Uuid>

    suspend fun rename(
        id: Uuid,
        name: ListName,
        starterNames: StarterNames,
    ): LeavingHomeError?

    /** Deletes a list with its things, its reminders and its open check, and keeps its earlier checks (AC-18). */
    suspend fun delete(id: Uuid): LeavingHomeError?
}

/** The things the user made, under Yours. */
interface OwnThingRepository {
    /** In the order they were made. */
    val ownThings: Flow<Outcome<List<OwnThing>>>

    /** Makes a thing of [draft], which needs a name: it goes into Yours and onto the list (AC-32). */
    suspend fun create(
        listId: Uuid,
        draft: ItemDraft,
    ): LeavingHomeError?

    /** Puts a thing from Yours onto a list, set up as when it was last removed (AC-13). */
    suspend fun addToList(
        listId: Uuid,
        ownId: Uuid,
    ): LeavingHomeError?

    /** Changes it in Yours only (AC-22). */
    suspend fun change(
        ownId: Uuid,
        draft: ItemDraft,
    ): LeavingHomeError?

    /** Deletes it from Yours and from every list (AC-34). */
    suspend fun delete(ownId: Uuid): LeavingHomeError?
}

/** What is on the lists. */
interface ItemRepository {
    /** Changes it in its list only; a thing of the user's own changes in Yours too (AC-32). */
    suspend fun change(
        itemId: Uuid,
        draft: ItemDraft,
    ): LeavingHomeError?

    /** Puts a ready-made [thing] on the list, set up as it was when it was last removed (AC-13, AC-20). */
    suspend fun addThing(
        listId: Uuid,
        thing: ReadyThing,
    ): LeavingHomeError?

    /** Takes a thing off its list and remembers how it was set up (AC-12, AC-13). */
    suspend fun remove(itemId: Uuid): Outcome<Removal>

    /** Undoes [remove]. */
    suspend fun putBack(removal: Removal): LeavingHomeError?

    /** Stores the order of a list's things to check, which is the order of [itemIds] (AC-11). */
    suspend fun reorder(
        listId: Uuid,
        itemIds: List<Uuid>,
    ): LeavingHomeError?
}

/** The checks that have ended. */
interface CheckHistoryRepository {
    /** Deletes a check with its items and proof records, and remembers its id (AC-121). */
    suspend fun delete(id: Uuid): LeavingHomeError?
}
