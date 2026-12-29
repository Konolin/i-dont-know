package com.konolin.idontknow.addons.leavinghome.data

import com.konolin.idontknow.addons.leavinghome.LeavingHomeUnderTest
import com.konolin.idontknow.addons.leavinghome.endedCheck
import com.konolin.idontknow.core.addonapi.Exportable
import com.konolin.idontknow.core.addonapi.TodayStatus
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.Uuid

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
    fun `AC-8 every starter list and thing has the same id on every phone, dated 1 January 2026`() =
        storageTest {
            lists.ensureStarterLists()

            val stored = database.read(emptyList()) { it.lists().lists() }
            val items = database.read(emptyList()) { it.lists().items() }
            assertEquals(
                listOf(
                    "00000000-0000-4000-8000-000000001000 EVERYDAY position=0",
                    "00000000-0000-4000-8000-000000002000 AWAY position=1",
                ),
                stored.map { "${it.id} ${it.starterCode} position=${it.position}" },
            )
            // id and list, then code, check or take with its place there, kind, state, room, alone, temperature.
            assertEquals(
                listOf(
                    "000000001001 in 1000: oven check 0 ON_OFF OFF KITCHEN false null",
                    "000000001002 in 1000: hob check 1 ON_OFF OFF KITCHEN false null",
                    "000000001003 in 1000: window check 2 OPEN CLOSED null true null",
                    "000000001004 in 1000: lights check 3 ON_OFF OFF null true null",
                    "000000001005 in 1000: keys take 0 null null null false null",
                    "000000001006 in 1000: wallet take 1 null null null false null",
                    "000000001007 in 1000: phone take 2 null null null false null",
                    "000000002001 in 2000: fridge check 0 OPEN CLOSED KITCHEN false null",
                    "000000002002 in 2000: window check 1 OPEN CLOSED null true null",
                    "000000002003 in 2000: thermostat check 2 TEMPERATURE TEMPERATURE LIVING true 16",
                    "000000002004 in 2000: main check 3 OPEN CLOSED null true null",
                    "000000002005 in 2000: plants check 4 DONE DONE null false null",
                    "000000002006 in 2000: keys take 0 null null null false null",
                    "000000002007 in 2000: wallet take 1 null null null false null",
                    "000000002008 in 2000: phone take 2 null null null false null",
                    "000000002009 in 2000: charger take 3 null null null false null",
                    "000000002010 in 2000: id take 4 null null null false null",
                ),
                items
                    .sortedBy { it.id.toString() }
                    .map {
                        "${it.id.toString().takeLast(12)} in ${it.listId.toString().takeLast(4)}: " +
                            "${it.catalogCode} ${if (it.isTake) "take" else "check"} ${it.position} " +
                            "${it.kind} ${it.state} ${it.roomCode} ${it.onlyWhenEmpty} ${it.temperature}"
                    },
            )
            assertEquals(setOf("00000000-0000-4000-8000-"), items.map { it.id.toString().dropLast(12) }.toSet())
            assertEquals(
                setOf(Instant.parse("2026-01-01T00:00:00Z")),
                (stored.map { it.updatedAt } + items.map { it.updatedAt }).toSet(),
            )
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
}
