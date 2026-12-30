package com.konolin.idontknow.addons.leavinghome.data

import com.konolin.idontknow.addons.leavinghome.LeavingHomeUnderTest
import com.konolin.idontknow.addons.leavinghome.domain.CheckSetup
import com.konolin.idontknow.addons.leavinghome.domain.ItemDraft
import com.konolin.idontknow.addons.leavinghome.domain.ItemName
import com.konolin.idontknow.addons.leavinghome.domain.ItemState
import com.konolin.idontknow.addons.leavinghome.domain.Kind
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

private val EVERYDAY = Uuid.parse("00000000-0000-4000-8000-000000001000")

private val TAKE = ItemDraft(checkNotNull(ItemName.of("Test take thing")), "umbrella", null)
private val CHECK =
    ItemDraft(
        checkNotNull(ItemName.of("Test check thing")),
        "fish",
        CheckSetup(Kind.ON_OFF, ItemState.OFF, null, null, null, false, false),
    )

private suspend fun LeavingHomeUnderTest.everyday(): List<ItemEntity> =
    database.read(emptyList()) { it.items().itemsOf(EVERYDAY) }

/** The things to take in their order, each with whether it is only for today. */
private suspend fun LeavingHomeUnderTest.takes(): List<Pair<String?, Boolean>> =
    everyday().filter { it.isTake }.sortedBy { it.position }.map { (it.name ?: it.catalogCode) to it.onlyToday }

private suspend fun LeavingHomeUnderTest.ownId(): Uuid =
    database.read(emptyList()) { rows -> rows.ownThings().all() }.single().id

private val STARTER_TAKES = listOf("keys" to false, "wallet" to false, "phone" to false)

class OnlyTodayStorageTest {
    @Test
    fun `AC-20 a thing to take added from only today goes to the end as only today`() =
        storageTest {
            lists.ensureStarterLists()

            assertNull(items.addThing(EVERYDAY, ReadyThing.UMBRELLA, onlyToday = true))
            assertNull(items.addThing(EVERYDAY, ReadyThing.CHARGER))

            assertEquals(STARTER_TAKES + listOf("umbrella" to true, "charger" to false), takes())
        }

    @Test
    fun `AC-20 a thing to check is never only today`() =
        storageTest {
            lists.ensureStarterLists()

            items.addThing(EVERYDAY, ReadyThing.KETTLE, onlyToday = true)
            ownThings.create(EVERYDAY, CHECK, onlyToday = true)

            assertEquals(emptyList(), everyday().filter { it.onlyToday })
        }

    @Test
    fun `AC-20 an own thing made or added from only today is only today on that list only once`() =
        storageTest {
            lists.ensureStarterLists()

            assertNull(ownThings.create(EVERYDAY, TAKE, onlyToday = true))
            assertNull(ownThings.addToList(EVERYDAY, ownId()))
            assertNull(ownThings.addToList(EVERYDAY, ownId(), onlyToday = true))

            assertEquals(
                STARTER_TAKES +
                    listOf("Test take thing" to true, "Test take thing" to false, "Test take thing" to true),
                takes(),
            )
        }

    @Test
    fun `AC-13 AC-20 a removed thing does not remember that it was only today`() =
        storageTest {
            lists.ensureStarterLists()
            items.addThing(EVERYDAY, ReadyThing.UMBRELLA, onlyToday = true)

            items.remove(everyday().single { it.catalogCode == "umbrella" }.id)
            items.addThing(EVERYDAY, ReadyThing.UMBRELLA)

            assertEquals(STARTER_TAKES + ("umbrella" to false), takes())
        }

    @Test
    fun `AC-20 a thing added again from only today is only today`() =
        storageTest {
            lists.ensureStarterLists()
            items.addThing(EVERYDAY, ReadyThing.UMBRELLA)

            items.remove(everyday().single { it.catalogCode == "umbrella" }.id)
            items.addThing(EVERYDAY, ReadyThing.UMBRELLA, onlyToday = true)

            assertEquals(STARTER_TAKES + ("umbrella" to true), takes())
        }
}
