package com.konolin.idontknow.addons.leavinghome.data.export

import kotlinx.serialization.Serializable

/**
 * The export file of format version 1. Once released it never changes; a new format gets its own classes.
 *
 * No property has a default value: a value equal to its default would be left out of the file, and the import rejects a
 * file with a missing key. Times are milliseconds since 1970, UTC.
 */
@Serializable
@Suppress("LongParameterList") // One for each key of the file.
internal class LeavingExportV1(
    val formatVersion: Int,
    val lists: List<ListExportV1>,
    val items: List<ItemExportV1>,
    val ownThings: List<OwnThingExportV1>,
    val reminders: List<ReminderExportV1>,
    val checks: List<CheckExportV1>,
    val settings: SettingsExportV1?,
) {
    companion object {
        const val FORMAT_VERSION = 1
    }
}

@Serializable
internal class ListExportV1(
    val id: String,
    val name: String?,
    val starterCode: String?,
    val position: Int,
    val createdAt: Long,
    val updatedAt: Long,
)

@Serializable
@Suppress("LongParameterList") // One for each key of the file.
internal class ItemExportV1(
    val id: String,
    val listId: String?,
    val catalogCode: String?,
    val ownId: String?,
    val isTake: Boolean,
    val name: String?,
    val picture: String,
    val kind: String?,
    val wordReady: String?,
    val wordOther: String?,
    val temperature: Int?,
    val state: String?,
    val roomCode: String?,
    val roomText: String?,
    val alwaysPhoto: Boolean,
    val onlyWhenEmpty: Boolean,
    val onlyToday: Boolean,
    val position: Int,
    val createdAt: Long,
    val updatedAt: Long,
)

@Serializable
@Suppress("LongParameterList") // One for each key of the file.
internal class OwnThingExportV1(
    val id: String,
    val isTake: Boolean,
    val name: String,
    val picture: String,
    val kind: String?,
    val wordReady: String?,
    val wordOther: String?,
    val temperature: Int?,
    val state: String?,
    val roomCode: String?,
    val roomText: String?,
    val alwaysPhoto: Boolean,
    val onlyWhenEmpty: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
)

@Serializable
@Suppress("LongParameterList") // One for each key of the file.
internal class ReminderExportV1(
    val id: String,
    val isWeekly: Boolean,
    val date: String?,
    val days: Int,
    val leavingMinute: Int,
    val minutesBefore: Int,
    val listId: String,
    val enabled: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
)

@Serializable
@Suppress("LongParameterList") // One for each key of the file.
internal class CheckExportV1(
    val id: String,
    val listId: String,
    val listName: String?,
    val listCode: String?,
    val timeZoneId: String,
    val startedAt: Long,
    val endedAt: Long,
    val isClosed: Boolean,
    val stamp: String?,
    val summaryDismissed: Boolean,
    val items: List<CheckItemExportV1>,
    val createdAt: Long,
    val updatedAt: Long,
)

@Serializable
@Suppress("LongParameterList") // One for each key of the file.
internal class CheckItemExportV1(
    val id: String,
    val itemId: String,
    val catalogCode: String?,
    val ownId: String?,
    val isTake: Boolean,
    val position: Int,
    val tickedAt: Long?,
    val skipped: Boolean,
    val note: String?,
    val name: String?,
    val picture: String?,
    val kind: String?,
    val wordReady: String?,
    val wordOther: String?,
    val temperature: Int?,
    val state: String?,
    val roomCode: String?,
    val roomText: String?,
    val createdAt: Long,
    val updatedAt: Long,
)

@Serializable
@Suppress("LongParameterList") // One for each key of the file.
internal class SettingsExportV1(
    val id: String,
    val nudge: Boolean,
    val proofDays: Int,
    val historyDays: Int?,
    val stamps: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
)
