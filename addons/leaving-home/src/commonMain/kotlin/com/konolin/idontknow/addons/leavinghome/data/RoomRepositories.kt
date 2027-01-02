package com.konolin.idontknow.addons.leavinghome.data

import com.konolin.idontknow.core.storage.DeletedRecordEntity
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal fun deleted(
    id: Uuid,
    updatedAt: Instant,
    now: Instant,
) = DeletedRecordEntity(id, later(now, updatedAt))
