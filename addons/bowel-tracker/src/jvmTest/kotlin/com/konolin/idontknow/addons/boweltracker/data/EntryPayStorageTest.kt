package com.konolin.idontknow.addons.boweltracker.data

import com.konolin.idontknow.addons.boweltracker.domain.Currency
import com.konolin.idontknow.addons.boweltracker.domain.HourlyPay
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** AC-100, through the repository. */
class EntryPayStorageTest {
    private val first = HourlyPay(250_000, Currency.EUR)
    private val raised = HourlyPay(300_000, Currency.EUR)

    @Test
    fun `AC-100 a new entry at Work stores the pay of that moment`() =
        storageTest {
            payPerHour(2_500)

            val id = addEntry(draft(place = AT_WORK))

            assertEquals(first, entry(id).pay)
        }

    @Test
    fun `AC-100 without pay, or away from Work, a new entry stores none`() =
        storageTest {
            val unpaid = addEntry(draft(place = AT_WORK))
            payPerHour(2_500)
            val atHome = addEntry(draft(place = AT_HOME))
            val nowhere = addEntry(draft())
            val atOwnPlace = addEntry(draft(place = addPlace("Test office")))

            listOf(unpaid, atHome, nowhere, atOwnPlace).forEach { assertNull(entry(it).pay) }
        }

    @Test
    fun `AC-100 a later change of the pay changes no stored entry`() =
        storageTest {
            payPerHour(2_500)
            val id = addEntry(draft(place = AT_WORK))

            payPerHour(3_000)
            assertEquals(first, entry(id).pay)
            payPerHour(null)
            assertEquals(first, entry(id).pay)
        }

    @Test
    fun `AC-100 an edit that stays at Work keeps the stored pay`() =
        storageTest {
            payPerHour(2_500)
            val id = addEntry(draft(place = AT_WORK))
            payPerHour(3_000)

            assertNull(entries.update(id, draft(place = AT_WORK, halfPoints = 2)))

            assertEquals(first, entry(id).pay)
        }

    @Test
    fun `AC-100 an edit that stays at Work keeps having no pay`() =
        storageTest {
            val id = addEntry(draft(place = AT_WORK))
            payPerHour(2_500)

            assertNull(entries.update(id, draft(place = AT_WORK, halfPoints = 2)))

            assertNull(entry(id).pay)
        }

    @Test
    fun `AC-100 leaving Work removes the pay and coming back takes the pay of that moment`() =
        storageTest {
            payPerHour(2_500)
            val id = addEntry(draft(place = AT_WORK))

            assertNull(entries.update(id, draft(place = AT_HOME)))
            assertNull(entry(id).pay)

            payPerHour(3_000)
            assertNull(entries.update(id, draft(place = AT_WORK)))
            assertEquals(raised, entry(id).pay)
        }
}
