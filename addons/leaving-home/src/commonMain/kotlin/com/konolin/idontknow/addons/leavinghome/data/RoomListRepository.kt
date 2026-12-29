package com.konolin.idontknow.addons.leavinghome.data

import co.touchlab.kermit.Logger
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
import com.konolin.idontknow.addons.leavinghome.domain.ListName
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.addons.leavinghome.domain.MAX_LISTS
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.StarterList
import com.konolin.idontknow.addons.leavinghome.domain.StarterNames
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.answerStorageFailure
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

class RoomListRepository(
    private val database: AddonDatabaseHolder<LeavingHomeDatabase>,
    private val clock: Clock,
    private val log: Logger,
) : ListRepository {
    override val lists: Flow<Outcome<List<LeavingList>>> =
        database
            .observe(empty = emptyList()) { rows ->
                combine(rows.lists().observeLists(), rows.items().observeItems(), ::toLists)
            }.map<_, Outcome<List<LeavingList>>> { Outcome.Success(it) }
            .answerStorageFailure(log, "lists: read", failed = Outcome.Failure(LeavingHomeError.StorageFailed))

    override suspend fun ensureStarterLists(): LeavingHomeError? =
        database.change(log, "lists: start") { rows ->
            if (rows.lists().lists().isEmpty()) {
                val starter = StarterRows()
                starter.lists.forEach { rows.lists().insertList(it) }
                starter.items.forEach { rows.items().insertItem(it) }
            }
            null
        }

    override suspend fun add(
        name: ListName,
        starterNames: StarterNames,
    ): Outcome<Uuid> {
        val id = Uuid.random()
        val error =
            database.change(log, "lists: add") { rows ->
                val lists = rows.lists().lists()
                when {
                    lists.size >= MAX_LISTS -> {
                        LeavingHomeError.TooManyLists
                    }

                    lists.isCalled(name, starterNames) -> {
                        LeavingHomeError.NameTaken
                    }

                    else -> {
                        val now = clock.now()
                        val position = (lists.maxOfOrNull { it.position } ?: -1) + 1
                        rows.lists().insertList(ListEntity(id, name.value, null, position, null, now, now))
                        null
                    }
                }
            }
        return if (error == null) Outcome.Success(id) else Outcome.Failure(error)
    }

    override suspend fun rename(
        id: Uuid,
        name: ListName,
        starterNames: StarterNames,
    ): LeavingHomeError? =
        database.change(log, "lists: rename") { rows ->
            val list = rows.lists().findList(id)
            val others = rows.lists().lists().filter { it.id != id }
            when {
                list == null -> {
                    LeavingHomeError.NotFound
                }

                // Saved as it was: nothing changed, so a starter list stays untouched (AC-119).
                name.value == list.shownName(starterNames) -> {
                    null
                }

                others.isCalled(name, starterNames) -> {
                    LeavingHomeError.NameTaken
                }

                else -> {
                    val renamed = list.copy(name = name.value, updatedAt = later(clock.now(), list.updatedAt))
                    rows.lists().updateList(renamed)
                    null
                }
            }
        }

    override suspend fun delete(id: Uuid): LeavingHomeError? =
        database.change(log, "lists: delete") { rows ->
            // Gone already is what the user wanted.
            val list = rows.lists().findList(id) ?: return@change null
            val now = clock.now()

            suspend fun remember(
                deletedId: Uuid,
                updatedAt: Instant,
            ) = rows.deletedRecords().insert(deleted(deletedId, updatedAt, now))

            rows.items().itemsOf(id).forEach {
                rows.items().deleteItem(it.id)
                remember(it.id, it.updatedAt)
            }
            rows.reminders().ofList(id).forEach {
                rows.reminders().delete(it.id)
                remember(it.id, it.updatedAt)
            }
            // An open check isn't exported, so nothing of it has to be remembered.
            rows.checks().openOf(id).forEach {
                rows.proofs().deleteProofOf(it.id)
                rows.checks().deleteItemsOf(it.id)
                rows.checks().delete(it.id)
            }
            rows.lists().deleteList(id)
            remember(id, list.updatedAt)
            null
        }
}

private fun List<ListEntity>.isCalled(
    name: ListName,
    starterNames: StarterNames,
): Boolean = any { it.shownName(starterNames).equals(name.value, ignoreCase = true) }

/** The name the user sees: their own, or the one of a starter list in the app's language. */
private fun ListEntity.shownName(starterNames: StarterNames): String? =
    name ?: starterNames[StarterList.entries.find { it.name == starterCode }]
