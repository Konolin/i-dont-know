package com.konolin.idontknow.addons.addontemplate.data

import co.touchlab.kermit.Logger
import com.konolin.idontknow.core.addonapi.AddonData
import com.konolin.idontknow.core.addonapi.AddonDataFailure
import com.konolin.idontknow.core.addonapi.DeleteResult
import com.konolin.idontknow.core.addonapi.ExportResult
import com.konolin.idontknow.core.addonapi.Exportable
import com.konolin.idontknow.core.addonapi.TodayStatus
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.answerStorageFailure
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.Json
import kotlin.time.Clock

class AddonTemplateAddonData(
    private val database: AddonDatabaseHolder<AddonTemplateDatabase>,
    private val clock: Clock,
    private val log: Logger,
) : AddonData {
    override suspend fun exportable(): Exportable =
        answerStorageFailure(log, "exportable", failed = Exportable.UNKNOWN) {
            if (database.read(empty = false) { it.notes().hasAny() }) Exportable.YES else Exportable.NOTHING
        }

    override suspend fun export(): ExportResult =
        answerStorageFailure(log, "export", failed = ExportResult.Failure(AddonDataFailure.STORAGE)) {
            val notes = database.read(empty = emptyList()) { it.notes().all() }
            val export = NotesExportV1(FORMAT_VERSION, notes.map { it.toExport() })
            ExportResult.Success(Json.encodeToString(export).encodeToByteArray())
        }

    override suspend fun deleteAllData(): DeleteResult =
        answerStorageFailure(log, "delete all", failed = DeleteResult.Failure(AddonDataFailure.STORAGE)) {
            database.closeAndDelete()
            DeleteResult.Deleted
        }

    override suspend fun today(): TodayStatus =
        answerStorageFailure(log, "today", failed = TodayStatus.Unknown) {
            val timeZone = TimeZoneContext.System.currentTimeZone()
            val today = clock.now().toLocalDateTime(timeZone).date
            val start = today.atStartOfDayIn(timeZone)
            val end = today.plus(1, DateTimeUnit.DAY).atStartOfDayIn(timeZone)
            val latest = database.read(empty = null) { it.notes().latestBetween(start, end) }
            if (latest == null) TodayStatus.NotYet else TodayStatus.Done(latest)
        }
}
