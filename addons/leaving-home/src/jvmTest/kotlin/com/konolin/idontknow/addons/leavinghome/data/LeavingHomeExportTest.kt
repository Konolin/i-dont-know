package com.konolin.idontknow.addons.leavinghome.data

import com.konolin.idontknow.addons.leavinghome.LeavingHomeUnderTest
import com.konolin.idontknow.addons.leavinghome.endedCheck
import com.konolin.idontknow.core.addonapi.Exportable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals

class LeavingHomeExportTest {
    @Test
    fun `AC-117 the export holds the value of every exported field of every kind of record`() =
        storageTest {
            addOneOfEverything()

            assertEquals(Json.parseToJsonElement(EVERYTHING), exported().sortedById())
        }

    @Test
    fun `AC-117 proof, day-to-day state and the open check are nowhere in the export`() =
        storageTest {
            addOneOfEverything()

            val file = exported().toString()

            val leftOut =
                listOf(
                    // The proof's id and file.
                    "000000000061",
                    "test-proof-file",
                    // The lists' silent days, the reminders' last shown dates and put-off times, AC-97 shown.
                    "2027-01-02",
                    "2027-01-03",
                    "2027-01-04",
                    "2027-01-05",
                    "9000001",
                    "9000002",
                    "silentOn",
                    "lastShownOn",
                    "putOffUntil",
                    "exactExplained",
                    // The open check and what is in it.
                    "000000000043",
                    "000000000054",
                    "Test open",
                )
            assertEquals(emptyList(), leftOut.filter { it in file })
        }

    @Test
    fun `AC-117 the settings keep checks for ever as null, with the other switch off`() =
        storageTest {
            database.write {
                it.reminders().insertSettings(settings(nudge = true, historyDays = null, stamps = false))
            }

            val expected =
                """
                {"id": "00000000-0000-4000-8000-000000000400", "nudge": true, "proofDays": 1,
                 "historyDays": null, "stamps": false, "createdAt": 6001, "updatedAt": 6002}
                """
            assertEquals(Json.parseToJsonElement(expected), exported().getValue("settings"))
        }

    @Test
    fun `AC-119 an own thing alone offers an export`() =
        storageTest {
            lists.ensureStarterLists()
            assertEquals(Exportable.NOTHING, data.exportable())

            addOwnThing(21)

            assertEquals(Exportable.YES, data.exportable())
        }

    @Test
    fun `AC-119 an own thing offers an export before there is any list`() =
        storageTest {
            addOwnThing(21)

            assertEquals(Exportable.YES, data.exportable())
        }

    @Test
    fun `AC-119 a reminder alone offers an export`() =
        storageTest {
            lists.ensureStarterLists()
            assertEquals(Exportable.NOTHING, data.exportable())

            database.write { it.reminders().insert(weekly()) }

            assertEquals(Exportable.YES, data.exportable())
        }

    @Test
    fun `AC-119 a settings row alone offers an export`() =
        storageTest {
            lists.ensureStarterLists()
            assertEquals(Exportable.NOTHING, data.exportable())

            database.write { it.reminders().insertSettings(settings()) }

            assertEquals(Exportable.YES, data.exportable())
        }

    @Test
    fun `AC-119 an ended check alone offers an export`() =
        storageTest {
            lists.ensureStarterLists()
            assertEquals(Exportable.NOTHING, data.exportable())

            database.write { it.checks().insertCheck(endedCheck(NOW)) }

            assertEquals(Exportable.YES, data.exportable())
        }

    @Test
    fun `AC-119 a silent day on an untouched starter list offers no export`() =
        storageTest {
            lists.ensureStarterLists()

            sql("UPDATE leaving_list SET silentOn = '2027-01-02' WHERE starterCode = 'EVERYDAY'")

            assertEquals(listOf("2027-01-02"), column("SELECT silentOn FROM leaving_list WHERE silentOn IS NOT NULL"))
            assertEquals(Exportable.NOTHING, data.exportable())
        }

    @Test
    fun `AC-119 a renamed starter list offers an export`() =
        storageTest {
            lists.ensureStarterLists()

            sql("UPDATE leaving_list SET name = 'Test list' WHERE starterCode = 'EVERYDAY'")

            assertEquals(Exportable.YES, data.exportable())
        }
}

/** Every array of records in order of their ids, which is an order the spec leaves open. */
private fun JsonElement.sortedById(): JsonElement =
    when (this) {
        is JsonObject -> {
            JsonObject(mapValues { it.value.sortedById() })
        }

        is JsonArray -> {
            JsonArray(
                map { it.sortedById() }.sortedBy {
                    it.jsonObject
                        .getValue("id")
                        .jsonPrimitive.content
                },
            )
        }

        else -> {
            this
        }
    }

/** One row of every kind, two or more where a kind has switches, so that no two columns hold the same values. */
private suspend fun LeavingHomeUnderTest.addOneOfEverything() {
    database.write { rows ->
        rows.lists().insertList(list(1, name = "Test list 1", code = null, position = 3, silentOn = "2027-01-02"))
        rows.lists().insertList(list(2, name = null, code = "AWAY", position = 4, silentOn = "2027-01-03"))
        items().forEach { rows.items().insertItem(it) }
        rows.reminders().insert(weekly())
        rows.reminders().insert(once())
        rows.reminders().insertSettings(settings())
        rows.checks().insertCheck(finishedCheck())
        rows.checks().insertCheck(closedCheck())
        rows.checks().insertCheck(closedCheck().copy(id = testId(43), endedAt = null, listName = "Test open list"))
        checkItems().forEach { rows.checks().insertItem(it) }
        rows.checks().insertItem(
            tickedItem().copy(id = testId(54), checkId = testId(43), note = "Test open note"),
        )
    }
    addOwnThing(21)
    addOwnThing(22)
    addOwnThing(23)
    sql(
        "INSERT INTO leaving_proof (id, checkItemId, type, fileName, takenAt, createdAt, updatedAt) VALUES (" +
            "'00000000-0000-4000-9000-000000000061', '00000000-0000-4000-9000-000000000051', " +
            "'PHOTO', 'test-proof-file-61', 8888888, 8888888, 8888888)",
    )
}

/** Own thing 21 has own words, 22 a temperature, and 23 is something to take. */
private suspend fun LeavingHomeUnderTest.addOwnThing(number: Int) {
    val values =
        when (number) {
            21 -> {
                "'00000000-0000-4000-9000-000000000021', 0, 'Test own 21', 'fish', 'WORDS', 'Test ready 21', " +
                    "'Test other 21', NULL, 'WORDS', NULL, 'Test room 21', 1, 0, 2101, 2102"
            }

            22 -> {
                "'00000000-0000-4000-9000-000000000022', 0, 'Test own 22', 'heater', 'TEMPERATURE', NULL, " +
                    "NULL, 22, 'TEMPERATURE', 'BATHROOM', NULL, 0, 1, 2201, 2202"
            }

            else -> {
                "'00000000-0000-4000-9000-000000000023', 1, 'Test own 23', 'umbrella', NULL, NULL, " +
                    "NULL, NULL, NULL, NULL, NULL, 0, 0, 2301, 2302"
            }
        }
    sql(
        "INSERT INTO leaving_own (id, isTake, name, picture, kind, wordReady, wordOther, temperature, state, " +
            "roomCode, roomText, alwaysPhoto, onlyWhenEmpty, createdAt, updatedAt) VALUES ($values)",
    )
}

private fun list(
    number: Int,
    name: String?,
    code: String?,
    position: Int,
    silentOn: String,
) = ListEntity(testId(number), name, code, position, silentOn, at(number * 1000L + 1), at(number * 1000L + 2))

/** 11 is a check item, 12 a remembered setup, 13 is taken only today and 14 every time. */
private fun items(): List<ItemEntity> = listOf(ownItem(), rememberedItem(), todayItem(), alwaysItem())

private fun ownItem() =
    ItemEntity(
        id = testId(11),
        listId = testId(1),
        catalogCode = null,
        ownId = testId(21),
        isTake = false,
        name = "Test thing 11",
        picture = "fish",
        kind = "WORDS",
        wordReady = "Test ready 11",
        wordOther = "Test other 11",
        temperature = null,
        state = "WORDS",
        roomCode = null,
        roomText = "Test room 11",
        alwaysPhoto = true,
        onlyWhenEmpty = false,
        onlyToday = false,
        position = 5,
        createdAt = at(3001),
        updatedAt = at(3002),
    )

private fun rememberedItem() =
    ownItem().copy(
        id = testId(12),
        listId = null,
        catalogCode = "thermostat",
        ownId = null,
        name = "Test thing 12",
        picture = "thermostat",
        kind = "TEMPERATURE",
        wordReady = null,
        wordOther = null,
        temperature = 27,
        state = "TEMPERATURE",
        roomCode = "BEDROOM",
        roomText = null,
        alwaysPhoto = false,
        onlyWhenEmpty = true,
        position = 6,
        createdAt = at(4001),
        updatedAt = at(4002),
    )

private fun todayItem() =
    ownItem().copy(
        id = testId(13),
        listId = testId(2),
        catalogCode = "keys",
        ownId = null,
        isTake = true,
        name = "Test thing 13",
        picture = "keys",
        kind = null,
        wordReady = null,
        wordOther = null,
        state = null,
        roomText = null,
        alwaysPhoto = false,
        onlyToday = true,
        position = 7,
        createdAt = at(4501),
        updatedAt = at(4502),
    )

private fun alwaysItem() =
    todayItem().copy(
        id = testId(14),
        catalogCode = "wallet",
        name = null,
        picture = "wallet",
        onlyToday = false,
        position = 8,
        createdAt = at(4601),
        updatedAt = at(4602),
    )

private fun weekly() =
    ReminderEntity(
        id = testId(31),
        isWeekly = true,
        date = null,
        days = 21,
        leavingMinute = 451,
        minutesBefore = 11,
        listId = testId(1),
        enabled = false,
        lastShownOn = "2027-01-04",
        putOffUntil = at(9_000_001),
        createdAt = at(5001),
        updatedAt = at(5002),
    )

private fun once() =
    ReminderEntity(
        id = testId(32),
        isWeekly = false,
        date = "2027-03-04",
        days = 0,
        leavingMinute = 1002,
        minutesBefore = 32,
        listId = testId(2),
        enabled = true,
        lastShownOn = "2027-01-05",
        putOffUntil = at(9_000_002),
        createdAt = at(5101),
        updatedAt = at(5102),
    )

/** Nothing here is as it is to begin with (AC-103), except the stamps: they differ from the nudge. */
private fun settings(
    nudge: Boolean = false,
    historyDays: Int? = 30,
    stamps: Boolean = true,
) = SettingsEntity(
    id = SETTINGS_ID,
    nudge = nudge,
    proofDays = 1,
    historyDays = historyDays,
    stamps = stamps,
    exactExplained = true,
    createdAt = at(6001),
    updatedAt = at(6002),
)

private fun finishedCheck() =
    CheckEntity(
        id = testId(41),
        listId = testId(1),
        listName = "Test list 41",
        listCode = null,
        timeZoneId = "Pacific/Auckland",
        startedAt = at(7001),
        endedAt = at(7002),
        isClosed = false,
        stamp = "heron",
        summaryDismissed = true,
        stayHome = true,
        changedAt = at(7005),
        nudged = true,
        createdAt = at(7003),
        updatedAt = at(7004),
    )

private fun closedCheck() =
    finishedCheck().copy(
        id = testId(42),
        listId = testId(2),
        listName = null,
        listCode = "AWAY",
        timeZoneId = "America/Lima",
        startedAt = at(7101),
        endedAt = at(7102),
        isClosed = true,
        stamp = null,
        summaryDismissed = false,
        createdAt = at(7103),
        updatedAt = at(7104),
    )

/** Of the finished check: 51 is ticked and has a note, 52 is skipped and 53 is something taken. */
private fun checkItems(): List<CheckItemEntity> = listOf(tickedItem(), skippedItem(), takenItem())

private fun tickedItem() =
    CheckItemEntity(
        id = testId(51),
        checkId = testId(41),
        itemId = testId(11),
        catalogCode = null,
        ownId = testId(21),
        isTake = false,
        position = 9,
        tickedAt = at(8001),
        tickedState = "WORDS",
        skipped = false,
        note = "Test note 51",
        name = "Test thing 51",
        picture = "fish",
        kind = "WORDS",
        wordReady = "Test ready 51",
        wordOther = "Test other 51",
        temperature = null,
        state = "WORDS",
        roomCode = null,
        roomText = "Test room 51",
        createdAt = at(8002),
        updatedAt = at(8003),
    )

private fun skippedItem() =
    tickedItem().copy(
        id = testId(52),
        itemId = testId(12),
        catalogCode = "thermostat",
        ownId = null,
        position = 10,
        tickedAt = null,
        tickedState = null,
        skipped = true,
        note = null,
        name = "Test thing 52",
        picture = "thermostat",
        kind = "TEMPERATURE",
        wordReady = null,
        wordOther = null,
        temperature = 23,
        state = "TEMPERATURE",
        roomCode = "LIVING",
        roomText = null,
        createdAt = at(8102),
        updatedAt = at(8103),
    )

private fun takenItem() =
    tickedItem().copy(
        id = testId(53),
        itemId = testId(13),
        catalogCode = "keys",
        ownId = null,
        isTake = true,
        position = 11,
        tickedAt = at(8201),
        tickedState = null,
        note = null,
        name = "Test thing 53",
        picture = "keys",
        kind = null,
        wordReady = null,
        wordOther = null,
        state = null,
        roomText = null,
        createdAt = at(8202),
        updatedAt = at(8203),
    )

private const val EVERYTHING = """
{
  "formatVersion": 1,
  "lists": [
    {"id": "00000000-0000-4000-9000-000000000001", "name": "Test list 1", "starterCode": null, "position": 3,
     "createdAt": 1001, "updatedAt": 1002},
    {"id": "00000000-0000-4000-9000-000000000002", "name": null, "starterCode": "AWAY", "position": 4,
     "createdAt": 2001, "updatedAt": 2002}
  ],
  "items": [
    {"id": "00000000-0000-4000-9000-000000000011", "listId": "00000000-0000-4000-9000-000000000001",
     "catalogCode": null, "ownId": "00000000-0000-4000-9000-000000000021", "isTake": false,
     "name": "Test thing 11", "picture": "fish", "kind": "WORDS", "wordReady": "Test ready 11",
     "wordOther": "Test other 11", "temperature": null, "state": "WORDS", "roomCode": null,
     "roomText": "Test room 11", "alwaysPhoto": true, "onlyWhenEmpty": false, "onlyToday": false, "position": 5,
     "createdAt": 3001, "updatedAt": 3002},
    {"id": "00000000-0000-4000-9000-000000000012", "listId": null, "catalogCode": "thermostat", "ownId": null,
     "isTake": false, "name": "Test thing 12", "picture": "thermostat", "kind": "TEMPERATURE", "wordReady": null,
     "wordOther": null, "temperature": 27, "state": "TEMPERATURE", "roomCode": "BEDROOM", "roomText": null,
     "alwaysPhoto": false, "onlyWhenEmpty": true, "onlyToday": false, "position": 6,
     "createdAt": 4001, "updatedAt": 4002},
    {"id": "00000000-0000-4000-9000-000000000013", "listId": "00000000-0000-4000-9000-000000000002",
     "catalogCode": "keys", "ownId": null, "isTake": true, "name": "Test thing 13", "picture": "keys",
     "kind": null, "wordReady": null, "wordOther": null, "temperature": null, "state": null, "roomCode": null,
     "roomText": null, "alwaysPhoto": false, "onlyWhenEmpty": false, "onlyToday": true, "position": 7,
     "createdAt": 4501, "updatedAt": 4502},
    {"id": "00000000-0000-4000-9000-000000000014", "listId": "00000000-0000-4000-9000-000000000002",
     "catalogCode": "wallet", "ownId": null, "isTake": true, "name": null, "picture": "wallet",
     "kind": null, "wordReady": null, "wordOther": null, "temperature": null, "state": null, "roomCode": null,
     "roomText": null, "alwaysPhoto": false, "onlyWhenEmpty": false, "onlyToday": false, "position": 8,
     "createdAt": 4601, "updatedAt": 4602}
  ],
  "ownThings": [
    {"id": "00000000-0000-4000-9000-000000000021", "isTake": false, "name": "Test own 21", "picture": "fish",
     "kind": "WORDS", "wordReady": "Test ready 21", "wordOther": "Test other 21", "temperature": null,
     "state": "WORDS", "roomCode": null, "roomText": "Test room 21", "alwaysPhoto": true,
     "onlyWhenEmpty": false, "createdAt": 2101, "updatedAt": 2102},
    {"id": "00000000-0000-4000-9000-000000000022", "isTake": false, "name": "Test own 22", "picture": "heater",
     "kind": "TEMPERATURE", "wordReady": null, "wordOther": null, "temperature": 22, "state": "TEMPERATURE",
     "roomCode": "BATHROOM", "roomText": null, "alwaysPhoto": false, "onlyWhenEmpty": true,
     "createdAt": 2201, "updatedAt": 2202},
    {"id": "00000000-0000-4000-9000-000000000023", "isTake": true, "name": "Test own 23", "picture": "umbrella",
     "kind": null, "wordReady": null, "wordOther": null, "temperature": null, "state": null, "roomCode": null,
     "roomText": null, "alwaysPhoto": false, "onlyWhenEmpty": false, "createdAt": 2301, "updatedAt": 2302}
  ],
  "reminders": [
    {"id": "00000000-0000-4000-9000-000000000031", "isWeekly": true, "date": null, "days": 21,
     "leavingMinute": 451, "minutesBefore": 11, "listId": "00000000-0000-4000-9000-000000000001",
     "enabled": false, "createdAt": 5001, "updatedAt": 5002},
    {"id": "00000000-0000-4000-9000-000000000032", "isWeekly": false, "date": "2027-03-04", "days": 0,
     "leavingMinute": 1002, "minutesBefore": 32, "listId": "00000000-0000-4000-9000-000000000002",
     "enabled": true, "createdAt": 5101, "updatedAt": 5102}
  ],
  "checks": [
    {"id": "00000000-0000-4000-9000-000000000041", "listId": "00000000-0000-4000-9000-000000000001",
     "listName": "Test list 41", "listCode": null, "timeZoneId": "Pacific/Auckland", "startedAt": 7001,
     "endedAt": 7002, "isClosed": false, "stamp": "heron", "summaryDismissed": true,
     "createdAt": 7003, "updatedAt": 7004,
     "items": [
       {"id": "00000000-0000-4000-9000-000000000051", "itemId": "00000000-0000-4000-9000-000000000011",
        "catalogCode": null, "ownId": "00000000-0000-4000-9000-000000000021", "isTake": false, "position": 9,
        "tickedAt": 8001, "skipped": false, "note": "Test note 51", "name": "Test thing 51", "picture": "fish",
        "kind": "WORDS", "wordReady": "Test ready 51", "wordOther": "Test other 51", "temperature": null,
        "state": "WORDS", "roomCode": null, "roomText": "Test room 51", "createdAt": 8002, "updatedAt": 8003},
       {"id": "00000000-0000-4000-9000-000000000052", "itemId": "00000000-0000-4000-9000-000000000012",
        "catalogCode": "thermostat", "ownId": null, "isTake": false, "position": 10, "tickedAt": null,
        "skipped": true, "note": null, "name": "Test thing 52", "picture": "thermostat", "kind": "TEMPERATURE",
        "wordReady": null, "wordOther": null, "temperature": 23, "state": "TEMPERATURE", "roomCode": "LIVING",
        "roomText": null, "createdAt": 8102, "updatedAt": 8103},
       {"id": "00000000-0000-4000-9000-000000000053", "itemId": "00000000-0000-4000-9000-000000000013",
        "catalogCode": "keys", "ownId": null, "isTake": true, "position": 11, "tickedAt": 8201,
        "skipped": false, "note": null, "name": "Test thing 53", "picture": "keys", "kind": null,
        "wordReady": null, "wordOther": null, "temperature": null, "state": null, "roomCode": null,
        "roomText": null, "createdAt": 8202, "updatedAt": 8203}
     ]},
    {"id": "00000000-0000-4000-9000-000000000042", "listId": "00000000-0000-4000-9000-000000000002",
     "listName": null, "listCode": "AWAY", "timeZoneId": "America/Lima", "startedAt": 7101, "endedAt": 7102,
     "isClosed": true, "stamp": null, "summaryDismissed": false, "createdAt": 7103, "updatedAt": 7104,
     "items": []}
  ],
  "settings": {"id": "00000000-0000-4000-8000-000000000400", "nudge": false, "proofDays": 1, "historyDays": 30,
    "stamps": true, "createdAt": 6001, "updatedAt": 6002}
}
"""
