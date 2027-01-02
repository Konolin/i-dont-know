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
        onlyToday: Boolean = false,
    ): LeavingHomeError?

    /** Puts a thing from Yours onto a list, set up as when it was last removed (AC-13). */
    suspend fun addToList(
        listId: Uuid,
        ownId: Uuid,
        onlyToday: Boolean = false,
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

    /**
     * Puts a ready-made [thing] on the list, set up as it was when it was last removed (AC-13, AC-20). Only a thing to
     * take can be [onlyToday].
     */
    suspend fun addThing(
        listId: Uuid,
        thing: ReadyThing,
        onlyToday: Boolean = false,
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

/** The check of a list while it is open. Every change is stored at once (AC-38). */
interface CheckRepository {
    /** The open check of a list now and after every change, null while nothing of one is stored. */
    fun open(listId: Uuid): Flow<Outcome<OpenCheck?>>

    /** Ticks a thing with the present time, also one that was skipped (AC-42). */
    suspend fun tick(
        listId: Uuid,
        itemId: Uuid,
    ): LeavingHomeError?

    /** Takes the tick away and keeps the note (AC-42). */
    suspend fun untick(
        listId: Uuid,
        itemId: Uuid,
    ): LeavingHomeError?

    /** Marks a thing as skipped, which takes its tick away, or takes that mark away (AC-45). */
    suspend fun setSkipped(
        listId: Uuid,
        itemId: Uuid,
        isSkipped: Boolean,
    ): LeavingHomeError?

    /** Stores the note of a thing, or removes it with null (AC-46). */
    suspend fun setNote(
        listId: Uuid,
        itemId: Uuid,
        note: CheckNote?,
    ): LeavingHomeError?

    suspend fun setStayHome(
        listId: Uuid,
        stayHome: Boolean,
    ): LeavingHomeError?

    /** Deletes what the open check holds about things that are off the list for good (AC-52). */
    suspend fun tidy(listId: Uuid): LeavingHomeError?
}

/** Ends open checks: the user leaves with one, or the app closes it. */
interface CheckEndingRepository {
    /** The list of the check that hasn't ended, now and after every change, or null while there is none (AC-40). */
    val openList: Flow<Outcome<Uuid?>>

    /**
     * Finishes the check of a list with the present time and a copy of everything counted, so that later changes of the
     * list don't change it (AC-57), and takes what is only today off the list (AC-36). Leaving with nothing ticked is
     * possible. Nothing happens if nothing is counted (AC-49). The answer is the id of the check if it got a stamp to
     * show (AC-58), and null otherwise.
     */
    suspend fun finish(listId: Uuid): Outcome<Uuid?>

    /** Closes the open check of a list as not finished, or removes it if there is nothing to keep (AC-40, AC-59). */
    suspend fun close(listId: Uuid): LeavingHomeError?

    /** Closes every open check whose first change is 12 hours ago or longer (AC-59). */
    suspend fun closeOld(): LeavingHomeError?
}

/** The checks that have ended. */
interface CheckHistoryRepository {
    /** The check the user left with last, now and after every change, or null while there is none (AC-60). */
    val lastLeft: Flow<Outcome<LastLeft?>>

    /** Every check that has ended, finished and closed, now and after every change, the newest first (AC-63). */
    val all: Flow<Outcome<List<EndedCheck>>>

    /** A check that has ended, now and after every change, or null if there is none with this id. */
    fun ended(id: Uuid): Flow<Outcome<EndedCheck?>>

    /** Stops the summaries of what has ended from showing by themselves (AC-60, AC-62). */
    suspend fun putSummariesAway(): LeavingHomeError?

    /** Deletes a check with its items and proof records, and remembers its id (AC-121). */
    suspend fun delete(id: Uuid): LeavingHomeError?

    /** Deletes the checks that have been kept as long as the settings say (AC-105). */
    suspend fun deleteOld(): LeavingHomeError?
}

/** The addon's settings (AC-103). */
interface SettingsRepository {
    /** The settings now and after every change. */
    val settings: Flow<Outcome<Settings>>

    suspend fun setStamps(isOn: Boolean): LeavingHomeError?

    /** Stores how long to keep earlier checks and deletes at once those that are older (AC-105, AC-106). */
    suspend fun setHistoryDays(days: Int?): LeavingHomeError?
}
