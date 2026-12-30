package com.konolin.idontknow.addons.leavinghome.data

import co.touchlab.kermit.Logger
import com.konolin.idontknow.addons.leavinghome.domain.ItemDraft
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.MAX_ITEMS
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.OwnThing
import com.konolin.idontknow.addons.leavinghome.domain.OwnThingRepository
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.answerStorageFailure
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

class RoomOwnThingRepository(
    private val database: AddonDatabaseHolder<LeavingHomeDatabase>,
    private val clock: Clock,
    private val log: Logger,
) : OwnThingRepository {
    override val ownThings: Flow<Outcome<List<OwnThing>>> =
        database
            .observe(empty = emptyList()) { rows ->
                rows.ownThings().observe().map { things -> things.map { it.toDomain() } }
            }.map<_, Outcome<List<OwnThing>>> { Outcome.Success(it) }
            .answerStorageFailure(log, "own: read", failed = Outcome.Failure(LeavingHomeError.StorageFailed))

    override suspend fun create(
        listId: Uuid,
        draft: ItemDraft,
        onlyToday: Boolean,
    ): LeavingHomeError? {
        val name = checkNotNull(draft.name) { "A thing of the user's has a name" }
        return database.change(log, "own: create") { rows ->
            val now = clock.now()
            // Checked first, so that nothing is made that can't go onto the list.
            if (rows.lists().findList(listId) == null) return@change LeavingHomeError.NotFound
            if (rows.items().itemsOf(listId).size >= MAX_ITEMS) return@change LeavingHomeError.ListFull
            val own = draft.asOwn(name.value, now)
            rows.ownThings().insert(own)
            rows.addCopy(listId, emptyList(), now, onlyToday) { own.asItem(now) }
        }
    }

    override suspend fun addToList(
        listId: Uuid,
        ownId: Uuid,
        onlyToday: Boolean,
    ): LeavingHomeError? =
        database.change(log, "own: add") { rows ->
            val own = rows.ownThings().find(ownId) ?: return@change LeavingHomeError.NotFound
            val now = clock.now()
            rows.addCopy(listId, rows.items().rememberedOwn(ownId), now, onlyToday) { own.asItem(now) }
        }

    override suspend fun change(
        ownId: Uuid,
        draft: ItemDraft,
    ): LeavingHomeError? = database.change(log, "own: change") { rows -> rows.changeOwn(ownId, draft, clock.now()) }

    override suspend fun delete(ownId: Uuid): LeavingHomeError? =
        database.change(log, "own: delete") { rows ->
            // Gone already is what the user wanted.
            val own = rows.ownThings().find(ownId) ?: return@change null
            val now = clock.now()
            rows.items().ofOwn(ownId).forEach { rows.forget(it, now) }
            rows.ownThings().delete(ownId)
            rows.deletedRecords().insert(deleted(ownId, own.updatedAt, now))
            null
        }
}

/** A new thing under Yours, as [draft] has it. A thing without a check setup is something to take. */
private fun ItemDraft.asOwn(
    name: String,
    now: Instant,
) = OwnThingEntity(
    id = Uuid.random(),
    isTake = check == null,
    name = name,
    picture = picture,
    kind = null,
    wordReady = null,
    wordOther = null,
    temperature = null,
    state = null,
    roomCode = null,
    roomText = null,
    alwaysPhoto = false,
    onlyWhenEmpty = false,
    createdAt = now,
    updatedAt = now,
).with(this)

/** A copy of a thing under Yours, before it has a place on a list. */
private fun OwnThingEntity.asItem(now: Instant) =
    ItemEntity(
        id = Uuid.random(),
        listId = null,
        catalogCode = null,
        ownId = id,
        isTake = isTake,
        name = name,
        picture = picture,
        kind = kind,
        wordReady = wordReady,
        wordOther = wordOther,
        temperature = temperature,
        state = state,
        roomCode = roomCode,
        roomText = roomText,
        alwaysPhoto = alwaysPhoto,
        onlyWhenEmpty = onlyWhenEmpty,
        onlyToday = false,
        position = 0,
        createdAt = now,
        updatedAt = now,
    )
