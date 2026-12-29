package com.konolin.idontknow.addons.boweltracker.data

import androidx.room3.withReadTransaction
import co.touchlab.kermit.Logger
import com.konolin.idontknow.addons.boweltracker.data.export.BowelExportV1
import com.konolin.idontknow.addons.boweltracker.data.export.toExport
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

class BowelTrackerAddonData(
    private val database: AddonDatabaseHolder<BowelTrackerDatabase>,
    private val clock: Clock,
    /** The phone's time zone at the moment of the call. */
    private val currentTimeZone: () -> TimeZone,
    private val log: Logger,
) : AddonData {
    override suspend fun exportable(): Exportable =
        answerStorageFailure(log, "exportable", failed = Exportable.UNKNOWN) {
            val hasAny =
                database.read(empty = false) {
                    it.entries().hasAny() || it.places().hasAny() || it.settings().find() != null
                }
            if (hasAny) Exportable.YES else Exportable.NOTHING
        }

    override suspend fun export(): ExportResult =
        answerStorageFailure(log, "export", failed = ExportResult.Failure(AddonDataFailure.STORAGE)) {
            val export =
                database.read(empty = NOTHING) { rows ->
                    // One transaction, so that an entry never refers to a place that is not in the file.
                    rows.withReadTransaction {
                        BowelExportV1(
                            BowelExportV1.FORMAT_VERSION,
                            settings = rows.settings().find()?.toExport(),
                            places = rows.places().all().map { it.toExport() },
                            entries = rows.entries().all().map { it.toExport() },
                        )
                    }
                }
            ExportResult.Success(Json.encodeToString(export).encodeToByteArray())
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
            val latest = database.read(empty = null) { it.entries().latestBetween(start, end) }
            if (latest == null) TodayStatus.NotYet else TodayStatus.Done(latest)
        }

    private companion object {
        val NOTHING =
            BowelExportV1(
                BowelExportV1.FORMAT_VERSION,
                settings = null,
                places = emptyList(),
                entries = emptyList(),
            )
    }
}
