package com.konolin.idontknow.addons.leavinghome.data

import androidx.room3.withReadTransaction
import co.touchlab.kermit.Logger
import com.konolin.idontknow.addons.leavinghome.data.export.LeavingExportV1
import com.konolin.idontknow.addons.leavinghome.data.export.toExport
import com.konolin.idontknow.core.addonapi.AddonData
import com.konolin.idontknow.core.addonapi.AddonDataFailure
import com.konolin.idontknow.core.addonapi.DeleteResult
import com.konolin.idontknow.core.addonapi.ExportResult
import com.konolin.idontknow.core.addonapi.Exportable
import com.konolin.idontknow.core.addonapi.TodayStatus
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.answerStorageFailure
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.Json
import kotlin.time.Clock

class LeavingHomeAddonData(
    private val database: AddonDatabaseHolder<LeavingHomeDatabase>,
    private val clock: Clock,
    /** The phone's time zone at the moment of the call. */
    private val currentTimeZone: () -> TimeZone,
    private val log: Logger,
) : AddonData {
    /** The starter lists alone are not the user's data, so they don't offer an export (AC-119). */
    override suspend fun exportable(): Exportable =
        answerStorageFailure(log, "exportable", failed = Exportable.UNKNOWN) {
            val hasData = database.read(empty = false) { rows -> rows.withReadTransaction { rows.hasUserData() } }
            if (hasData) Exportable.YES else Exportable.NOTHING
        }

    private suspend fun LeavingHomeDatabase.hasUserData(): Boolean =
        checks().hasEnded() ||
            reminders().all().isNotEmpty() ||
            reminders().settings() != null ||
            hasOwnLists()

    /** Whether the lists and things differ from the ones every phone starts with. */
    private suspend fun LeavingHomeDatabase.hasOwnLists(): Boolean {
        val storedLists = lists().lists()
        val storedItems = lists().items()
        if (storedLists.isEmpty() && storedItems.isEmpty()) return lists().ownThings().isNotEmpty()
        val starter = StarterRows()
        return lists().ownThings().isNotEmpty() ||
            // The day a list is silent is not the user's data: it isn't exported (AC-91).
            storedLists.map { it.copy(silentOn = null) }.toSet() != starter.lists.toSet() ||
            storedItems.toSet() != starter.items.toSet()
    }

    override suspend fun export(): ExportResult =
        answerStorageFailure(log, "export", failed = ExportResult.Failure(AddonDataFailure.STORAGE)) {
            val export =
                database.read(empty = NOTHING) { rows ->
                    // One transaction, so that nothing in the file refers to a record that is not in it.
                    rows.withReadTransaction { rows.toExport() }
                }
            ExportResult.Success(Json.encodeToString(export).encodeToByteArray())
        }

    private suspend fun LeavingHomeDatabase.toExport(): LeavingExportV1 {
        val checkItems = checks().items().groupBy { it.checkId }
        return LeavingExportV1(
            formatVersion = LeavingExportV1.FORMAT_VERSION,
            lists = lists().lists().map { it.toExport() },
            items = lists().items().map { it.toExport() },
            ownThings = lists().ownThings().map { it.toExport() },
            reminders = reminders().all().map { it.toExport() },
            // An open check is left out: it is in the file once it has ended.
            checks =
                checks().ended().mapNotNull { check ->
                    check.endedAt?.let { check.toExport(it, checkItems[check.id].orEmpty()) }
                },
            settings = reminders().settings()?.toExport(),
        )
    }

    override suspend fun deleteAllData(): DeleteResult =
        answerStorageFailure(log, "delete all", failed = DeleteResult.Failure(AddonDataFailure.STORAGE)) {
            database.closeAndDelete()
            DeleteResult.Deleted
        }

    override suspend fun today(): TodayStatus =
        answerStorageFailure(log, "today", failed = TodayStatus.Unknown) {
            val timeZone = currentTimeZone()
            val today = clock.now().toLocalDateTime(timeZone).date
            val start = today.atStartOfDayIn(timeZone)
            val end = today.plus(1, DateTimeUnit.DAY).atStartOfDayIn(timeZone)
            val latest = database.read(empty = null) { it.checks().latestLeft(start, end) }
            if (latest == null) TodayStatus.NotYet else TodayStatus.Done(latest)
        }

    private companion object {
        val NOTHING =
            LeavingExportV1(
                formatVersion = LeavingExportV1.FORMAT_VERSION,
                lists = emptyList(),
                items = emptyList(),
                ownThings = emptyList(),
                reminders = emptyList(),
                checks = emptyList(),
                settings = null,
            )
    }
}
