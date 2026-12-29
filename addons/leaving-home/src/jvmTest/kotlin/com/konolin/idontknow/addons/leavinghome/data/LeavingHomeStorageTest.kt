package com.konolin.idontknow.addons.leavinghome.data

import com.konolin.idontknow.addons.leavinghome.LeavingHomeUnderTest
import com.konolin.idontknow.addons.leavinghome.endedCheck
import com.konolin.idontknow.core.addonapi.ExportResult
import com.konolin.idontknow.core.addonapi.Exportable
import com.konolin.idontknow.core.addonapi.TodayStatus
import com.konolin.idontknow.core.testing.FakeClock
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val NOW = Instant.parse("2026-12-29T12:00:00Z")

class LeavingHomeStorageTest {
    @Test
    fun `AC-8 the two starter lists hold the things of the table in its order`() =
        storageTest {
            lists.ensureStarterLists()

            val (everyday, away) = database.read(emptyList()) { it.lists().lists() }
            assertEquals(listOf("EVERYDAY", "AWAY"), listOf(everyday.starterCode, away.starterCode))
            assertEquals(listOf("oven", "hob", "window", "lights"), codes(everyday.id, take = false))
            assertEquals(listOf("keys", "wallet", "phone"), codes(everyday.id, take = true))
            assertEquals(listOf("fridge", "window", "thermostat", "main", "plants"), codes(away.id, take = false))
            assertEquals(listOf("keys", "wallet", "phone", "charger", "id"), codes(away.id, take = true))
        }

    @Test
    fun `AC-8 the starter lists have the same ids and date on every phone`() =
        storageTest {
            lists.ensureStarterLists()

            val stored = database.read(emptyList()) { it.lists().lists() }
            val items = database.read(emptyList()) { it.lists().items() }
            assertEquals("00000000-0000-4000-8000-000000001000", stored.first().id.toString())
            assertEquals(
                setOf(Instant.parse("2026-01-01T00:00:00Z")),
                (stored.map { it.updatedAt } + items.map { it.updatedAt }).toSet(),
            )
            val thermostat = items.single { it.catalogCode == "thermostat" }
            assertEquals(16, thermostat.temperature)
        }

    @Test
    fun `AC-8 entering again doesn't add the lists a second time`() =
        storageTest {
            lists.ensureStarterLists()
            lists.ensureStarterLists()

            assertEquals(2, database.read(emptyList()) { it.lists().lists() }.size)
        }

    @Test
    fun `AC-119 the untouched starter lists don't offer an export, a changed thing does`() =
        storageTest {
            lists.ensureStarterLists()
            assertEquals(Exportable.NOTHING, data.exportable())

            database.write { rows ->
                val added =
                    rows
                        .lists()
                        .items()
                        .first()
                        .copy(id = Uuid.random())
                rows.lists().insertItem(added)
            }

            assertEquals(Exportable.YES, data.exportable())
        }

    @Test
    fun `AC-117 the export holds the lists and things with every key`() =
        storageTest {
            lists.ensureStarterLists()

            val json = exported()

            assertEquals("1", json.getValue("formatVersion").jsonPrimitive.content)
            assertEquals(2, json.getValue("lists").jsonArray.size)
            assertEquals(17, json.getValue("items").jsonArray.size)
            assertEquals(JsonNull, json.getValue("settings"))
            val list =
                json
                    .getValue("lists")
                    .jsonArray
                    .first()
                    .jsonObject
            assertEquals(setOf("id", "name", "starterCode", "position", "createdAt", "updatedAt"), list.keys)
            val item =
                json
                    .getValue("items")
                    .jsonArray
                    .first()
                    .jsonObject
            assertEquals(20, item.size)
        }

    @Test
    fun `AC-117 an open check is not in the export`() =
        storageTest {
            val open = endedCheck(NOW).copy(endedAt = null)
            val ended = endedCheck(NOW)
            database.write {
                it.checks().insertCheck(open)
                it.checks().insertCheck(ended)
            }

            val checks = exported().getValue("checks").jsonArray

            assertEquals(
                listOf(ended.id.toString()),
                checks.map {
                    it.jsonObject
                        .getValue("id")
                        .jsonPrimitive.content
                },
            )
        }

    @Test
    fun `AC-114 a check the app closed doesn't count as done today`() =
        storageTest {
            database.write { it.checks().insertCheck(endedCheck(NOW, closed = true)) }

            assertEquals(TodayStatus.NotYet, data.today())
        }

    private suspend fun LeavingHomeUnderTest.codes(
        listId: Uuid,
        take: Boolean,
    ): List<String?> =
        database
            .read(emptyList()) { it.lists().items() }
            .filter { it.listId == listId && it.isTake == take }
            .map { it.catalogCode }

    private suspend fun LeavingHomeUnderTest.exported(): JsonObject {
        val result = assertIs<ExportResult.Success>(data.export())
        return Json.parseToJsonElement(result.json.decodeToString()).jsonObject
    }

    private fun storageTest(test: suspend LeavingHomeUnderTest.() -> Unit) =
        runTest {
            val subject = LeavingHomeUnderTest(FakeClock(NOW))
            try {
                subject.test()
            } finally {
                subject.close()
            }
        }
}
