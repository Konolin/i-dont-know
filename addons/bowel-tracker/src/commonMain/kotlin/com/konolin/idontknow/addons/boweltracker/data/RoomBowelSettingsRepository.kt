package com.konolin.idontknow.addons.boweltracker.data

import androidx.room3.withWriteTransaction
import co.touchlab.kermit.Logger
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettings
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.BowelTrackerError
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.answerStorageFailure
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.uuid.Uuid

class RoomBowelSettingsRepository(
    private val database: AddonDatabaseHolder<BowelTrackerDatabase>,
    private val clock: Clock,
    private val log: Logger,
) : BowelSettingsRepository {
    override val settings: Flow<Outcome<BowelSettings>> =
        database
            .observe(empty = null) { it.settings().observe() }
            .map<_, Outcome<BowelSettings>> { Outcome.Success(it?.toDomain() ?: BowelSettings()) }
            .answerStorageFailure(log, "settings: read", failed = Outcome.Failure(BowelTrackerError.StorageFailed))

    override suspend fun change(edit: (BowelSettings) -> BowelSettings): BowelTrackerError? =
        answerStorageFailure(log, "settings: change", failed = BowelTrackerError.StorageFailed) {
            database.write { it.withWriteTransaction { it.changeSettings(edit) } }
            null
        }

    private suspend fun BowelTrackerDatabase.changeSettings(edit: (BowelSettings) -> BowelSettings) {
        val stored = settings().find()
        val before = stored?.toDomain() ?: BowelSettings()
        val after = edit(before)
        // Without a real change there is no row, so there is nothing to export either (AC-42).
        if (after == before) return
        if (stored == null) {
            val now = clock.now()
            settings().insert(after.toEntity(Uuid.random(), createdAt = now, updatedAt = now))
        } else {
            settings().update(after.toEntity(stored.id, stored.createdAt, clock.nowAfter(stored.updatedAt)))
        }
    }
}

/** The settings as they are stored now, for a rule that needs them inside a transaction. */
internal suspend fun BowelTrackerDatabase.readSettings(): BowelSettings =
    settings().find()?.toDomain() ?: BowelSettings()
