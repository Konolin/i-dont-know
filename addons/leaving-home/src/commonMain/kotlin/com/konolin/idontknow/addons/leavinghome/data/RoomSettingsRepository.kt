package com.konolin.idontknow.addons.leavinghome.data

import co.touchlab.kermit.Logger
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import com.konolin.idontknow.addons.leavinghome.domain.Settings
import com.konolin.idontknow.addons.leavinghome.domain.SettingsRepository
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.answerStorageFailure
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.time.Instant

class RoomSettingsRepository(
    private val database: AddonDatabaseHolder<LeavingHomeDatabase>,
    private val clock: Clock,
    private val log: Logger,
) : SettingsRepository {
    override val settings: Flow<Outcome<Settings>> =
        database
            .observe(empty = Settings()) { rows ->
                rows.reminders().observeSettings().map { it.firstOrNull()?.toSettings() ?: Settings() }
            }.map<_, Outcome<Settings>> { Outcome.Success(it) }
            .answerStorageFailure(log, "settings: read", failed = Outcome.Failure(LeavingHomeError.StorageFailed))

    override suspend fun setStamps(isOn: Boolean): LeavingHomeError? =
        database.change(log, "settings: stamps") { rows ->
            rows.store(clock.now()) { it.copy(stamps = isOn) }
            null
        }

    override suspend fun setHistoryDays(days: Int?): LeavingHomeError? =
        database.change(log, "settings: history") { rows ->
            val now = clock.now()
            rows.store(now) { it.copy(historyDays = days) }
            rows.deleteOldChecks(now)
            null
        }
}

private fun SettingsEntity.toSettings() = Settings(historyDays = historyDays, stamps = stamps)

/** What is stored, or what applies while nothing is. */
internal suspend fun LeavingHomeDatabase.storedSettings(): Settings = reminders().settings()?.toSettings() ?: Settings()

/** Stores the settings as [change] makes them. The first change makes the row. */
private suspend fun LeavingHomeDatabase.store(
    now: Instant,
    change: (SettingsEntity) -> SettingsEntity,
) {
    val stored = reminders().settings()
    if (stored == null) {
        reminders().insertSettings(change(newSettings(now)))
    } else {
        reminders().updateSettings(change(stored).copy(updatedAt = later(now, stored.updatedAt)))
    }
}

/** The row as the settings are before the user changes any. */
private fun newSettings(now: Instant): SettingsEntity {
    val settings = Settings()
    return SettingsEntity(
        id = SETTINGS_ID,
        nudge = true,
        proofDays = PROOF_DAYS,
        historyDays = settings.historyDays,
        stamps = settings.stamps,
        exactExplained = false,
        createdAt = now,
        updatedAt = now,
    )
}

/** Photos and clips are kept this many days until the user says otherwise (AC-78). */
private const val PROOF_DAYS = 7
