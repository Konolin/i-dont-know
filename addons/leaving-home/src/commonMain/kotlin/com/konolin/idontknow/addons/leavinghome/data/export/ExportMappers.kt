package com.konolin.idontknow.addons.leavinghome.data.export

import com.konolin.idontknow.addons.leavinghome.data.CheckEntity
import com.konolin.idontknow.addons.leavinghome.data.CheckItemEntity
import com.konolin.idontknow.addons.leavinghome.data.ItemEntity
import com.konolin.idontknow.addons.leavinghome.data.ListEntity
import com.konolin.idontknow.addons.leavinghome.data.OwnThingEntity
import com.konolin.idontknow.addons.leavinghome.data.ReminderEntity
import com.konolin.idontknow.addons.leavinghome.data.SettingsEntity
import kotlin.time.Instant

private fun Instant.millis() = toEpochMilliseconds()

internal fun ListEntity.toExport() =
    ListExportV1(id.toString(), name, starterCode, position, createdAt.millis(), updatedAt.millis())

internal fun ItemEntity.toExport() =
    ItemExportV1(
        id = id.toString(),
        listId = listId?.toString(),
        catalogCode = catalogCode,
        ownId = ownId?.toString(),
        isTake = isTake,
        name = name,
        picture = picture,
        kind = kind,
        wordReady = wordReady,
        wordOther = wordOther,
        temperature = temperature,
        state = state,
        roomCode = roomCode,
        roomText = roomText,
        alwaysPhoto = alwaysPhoto,
        onlyWhenEmpty = onlyWhenEmpty,
        onlyToday = onlyToday,
        position = position,
        createdAt = createdAt.millis(),
        updatedAt = updatedAt.millis(),
    )

internal fun OwnThingEntity.toExport() =
    OwnThingExportV1(
        id = id.toString(),
        isTake = isTake,
        name = name,
        picture = picture,
        kind = kind,
        wordReady = wordReady,
        wordOther = wordOther,
        temperature = temperature,
        state = state,
        roomCode = roomCode,
        roomText = roomText,
        alwaysPhoto = alwaysPhoto,
        onlyWhenEmpty = onlyWhenEmpty,
        createdAt = createdAt.millis(),
        updatedAt = updatedAt.millis(),
    )

internal fun ReminderEntity.toExport() =
    ReminderExportV1(
        id = id.toString(),
        isWeekly = isWeekly,
        date = date,
        days = days,
        leavingMinute = leavingMinute,
        minutesBefore = minutesBefore,
        listId = listId.toString(),
        enabled = enabled,
        createdAt = createdAt.millis(),
        updatedAt = updatedAt.millis(),
    )

/** [items] are those of this check, which has ended. */
internal fun CheckEntity.toExport(
    endedAt: Instant,
    items: List<CheckItemEntity>,
) = CheckExportV1(
    id = id.toString(),
    listId = listId.toString(),
    listName = listName,
    listCode = listCode,
    timeZoneId = timeZoneId,
    startedAt = startedAt.millis(),
    endedAt = endedAt.millis(),
    isClosed = isClosed,
    stamp = stamp,
    summaryDismissed = summaryDismissed,
    items = items.map { it.toExport() },
    createdAt = createdAt.millis(),
    updatedAt = updatedAt.millis(),
)

private fun CheckItemEntity.toExport() =
    CheckItemExportV1(
        id = id.toString(),
        itemId = itemId.toString(),
        catalogCode = catalogCode,
        ownId = ownId?.toString(),
        isTake = isTake,
        position = position,
        tickedAt = tickedAt?.millis(),
        skipped = skipped,
        note = note,
        name = name,
        picture = picture,
        kind = kind,
        wordReady = wordReady,
        wordOther = wordOther,
        temperature = temperature,
        state = state,
        roomCode = roomCode,
        roomText = roomText,
        createdAt = createdAt.millis(),
        updatedAt = updatedAt.millis(),
    )

internal fun SettingsEntity.toExport() =
    SettingsExportV1(
        id = id.toString(),
        nudge = nudge,
        proofDays = proofDays,
        historyDays = historyDays,
        stamps = stamps,
        createdAt = createdAt.millis(),
        updatedAt = updatedAt.millis(),
    )
