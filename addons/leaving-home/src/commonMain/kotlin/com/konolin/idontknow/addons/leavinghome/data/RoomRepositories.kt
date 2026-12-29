package com.konolin.idontknow.addons.leavinghome.data

import androidx.room3.withWriteTransaction
import co.touchlab.kermit.Logger
import com.konolin.idontknow.addons.leavinghome.domain.CheckHistoryRepository
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.DeletedRecordEntity
import com.konolin.idontknow.core.storage.answerStorageFailure
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant
import kotlin.uuid.Uuid

class RoomListRepository(
    private val database: AddonDatabaseHolder<LeavingHomeDatabase>,
    private val log: Logger,
) : ListRepository {
    override suspend fun ensureStarterLists(): LeavingHomeError? =
        answerStorageFailure(log, "lists: start", failed = LeavingHomeError.StorageFailed) {
            database.write { rows ->
                rows.withWriteTransaction {
                    if (rows.lists().lists().isEmpty()) {
                        val starter = StarterRows()
                        starter.lists.forEach { rows.lists().insertList(it) }
                        starter.items.forEach { rows.lists().insertItem(it) }
                    }
                }
            }
            null
        }
}

/** Later than the last change even if the phone's clock was set back since (ADR-0023). */
private fun deleted(
    id: Uuid,
    updatedAt: Instant,
    now: Instant,
) = DeletedRecordEntity(id, maxOf(now, updatedAt + 1.milliseconds))

class RoomCheckHistoryRepository(
    private val database: AddonDatabaseHolder<LeavingHomeDatabase>,
    private val clock: Clock,
    private val log: Logger,
) : CheckHistoryRepository {
    override suspend fun delete(id: Uuid): LeavingHomeError? =
        answerStorageFailure(log, "check: delete", failed = LeavingHomeError.StorageFailed) {
            database.write { rows ->
                rows.withWriteTransaction {
                    val check = rows.checks().find(id) ?: return@withWriteTransaction
                    // The export has each item with its own id, so each is remembered too (AC-121).
                    val items = rows.checks().itemsOf(id)
                    rows.checks().deleteProofOf(id)
                    rows.checks().deleteItemsOf(id)
                    rows.checks().delete(id)
                    val now = clock.now()
                    items.forEach { rows.deletedRecords().insert(deleted(it.id, it.updatedAt, now)) }
                    rows.deletedRecords().insert(deleted(id, check.updatedAt, now))
                }
            }
            null
        }
}
