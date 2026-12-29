package com.konolin.idontknow.addons.addontemplate.data

import androidx.room3.withWriteTransaction
import co.touchlab.kermit.Logger
import com.konolin.idontknow.addons.addontemplate.domain.AddonTemplateError
import com.konolin.idontknow.addons.addontemplate.domain.NoteRepository
import com.konolin.idontknow.addons.addontemplate.domain.NoteText
import com.konolin.idontknow.addons.addontemplate.domain.Notes
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.DeletedRecordEntity
import com.konolin.idontknow.core.storage.answerStorageFailure
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.Uuid

class RoomNoteRepository(
    private val database: AddonDatabaseHolder<AddonTemplateDatabase>,
    private val clock: Clock,
    private val log: Logger,
) : NoteRepository {
    override val notes: Flow<Notes> =
        database
            .observe(empty = emptyList()) { it.notes().observeAll() }
            .map<_, Notes> { rows -> Notes.Loaded(rows.map { it.toDomain() }) }
            .answerStorageFailure(log, "notes: read", failed = Notes.Failed(AddonTemplateError.StorageFailed))

    override suspend fun add(text: NoteText): AddonTemplateError? =
        change("notes: save") {
            val now = clock.now()
            it.notes().insert(NoteEntity(Uuid.random(), text.value, createdAt = now, updatedAt = now))
        }

    override suspend fun delete(id: Uuid): AddonTemplateError? =
        change("notes: delete") { database ->
            database.withWriteTransaction {
                val note = database.notes().find(id) ?: return@withWriteTransaction
                database.notes().delete(id)
                // Later than the last change even if the phone's clock was set back since (ADR-0023).
                val deletedAt = maxOf(clock.now(), note.updatedAt + 1.milliseconds)
                database.deletedRecords().insert(DeletedRecordEntity(id, deletedAt))
            }
        }

    private suspend fun change(
        task: String,
        block: suspend (AddonTemplateDatabase) -> Unit,
    ): AddonTemplateError? =
        answerStorageFailure(log, task, failed = AddonTemplateError.StorageFailed) {
            database.write(block)
            null
        }
}
