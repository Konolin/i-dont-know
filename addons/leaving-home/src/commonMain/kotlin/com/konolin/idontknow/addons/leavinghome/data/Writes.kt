package com.konolin.idontknow.addons.leavinghome.data

import androidx.room3.withWriteTransaction
import co.touchlab.kermit.Logger
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.core.storage.AddonDatabaseHolder
import com.konolin.idontknow.core.storage.answerStorageFailure
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

/** Runs [change] in one transaction, and answers what it answers, or that storage failed. */
internal suspend fun AddonDatabaseHolder<LeavingHomeDatabase>.change(
    log: Logger,
    task: String,
    change: suspend (LeavingHomeDatabase) -> LeavingHomeError?,
): LeavingHomeError? =
    answerStorageFailure<LeavingHomeError?>(log, task, failed = LeavingHomeError.StorageFailed) {
        write { rows -> rows.withWriteTransaction { change(rows) } }
    }

/** [now], or later than the last change if the phone's clock was set back since (ADR-0023). */
internal fun later(
    now: Instant,
    updatedAt: Instant,
): Instant = maxOf(now, updatedAt + 1.milliseconds)
