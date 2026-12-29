package com.konolin.idontknow.core.testing

import com.konolin.idontknow.core.addonapi.AddonData
import com.konolin.idontknow.core.addonapi.DeleteResult
import com.konolin.idontknow.core.addonapi.ExportResult
import com.konolin.idontknow.core.addonapi.Exportable
import com.konolin.idontknow.core.addonapi.TodayStatus
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Keeps made-up records in memory and answers from them the way a real addon does. Set one of the `…Answer` properties
 * to force an answer that a real addon gives only when its storage fails; null goes back to answering from the records.
 */
public class FakeAddonData(
    private val clock: Clock = Clock.System,
) : AddonData {
    private val records = mutableMapOf<Uuid, Instant>()
    private val deleted = mutableSetOf<Uuid>()

    /** Forces the answer of [exportable]. */
    public var exportableAnswer: Exportable? = null

    /** Forces the answer of [export]. */
    public var exportAnswer: ExportResult? = null

    /** Forces the answer of [deleteAllData]. Nothing is deleted while it is a failure. */
    public var deleteAnswer: DeleteResult.Failure? = null

    /** Runs before anything is deleted. Suspend in it to look at the app while that takes long. */
    public var onDelete: suspend () -> Unit = {}

    /** Runs before anything is exported. Suspend in it to look at the app while that takes long. */
    public var onExport: suspend () -> Unit = {}

    /** Forces the answer of [today]. */
    public var todayAnswer: TodayStatus? = null

    /** The ids of deleted records, which a real addon keeps in its `deleted_record` table (ADR-0023). */
    public val deletedRecordIds: Set<Uuid> get() = deleted.toSet()

    /** Whether a real addon would have a database file now: from the first record until everything is deleted. */
    public var hasFile: Boolean = false
        private set

    /** Saves a record as if the user had made it at [time], and returns its id. */
    public fun add(time: Instant = clock.now()): Uuid =
        Uuid.random().also { id ->
            hasFile = true
            records[id] = time
        }

    /** Deletes one record the way a user does, leaving its id behind. */
    public fun delete(id: Uuid) {
        if (records.remove(id) != null) deleted += id
    }

    override suspend fun exportable(): Exportable =
        exportableAnswer ?: if (records.isEmpty()) Exportable.NOTHING else Exportable.YES

    override suspend fun export(): ExportResult {
        onExport()
        return exportAnswer ?: ExportResult.Success(recordsAsJson().encodeToByteArray())
    }

    override suspend fun deleteAllData(): DeleteResult {
        onDelete()
        deleteAnswer?.let { return it }
        records.clear()
        deleted.clear()
        hasFile = false
        return DeleteResult.Deleted
    }

    override suspend fun today(): TodayStatus {
        todayAnswer?.let { return it }
        val latest = records.values.filter { it.localDate() == clock.now().localDate() }.maxOrNull()
        return if (latest == null) TodayStatus.NotYet else TodayStatus.Done(latest)
    }

    private fun recordsAsJson(): String =
        records.entries.joinToString(prefix = """{"formatVersion":1,"entries":[""", postfix = "]}") { (id, time) ->
            """{"id":"$id","time":${time.toEpochMilliseconds()}}"""
        }

    private fun Instant.localDate() = toLocalDateTime(TimeZoneContext.System.currentTimeZone()).date
}
