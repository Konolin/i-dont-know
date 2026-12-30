package com.konolin.idontknow.addons.boweltracker.domain.stats

import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.Currency
import com.konolin.idontknow.addons.boweltracker.domain.EntryDescription
import com.konolin.idontknow.addons.boweltracker.domain.HourlyPay
import com.konolin.idontknow.addons.boweltracker.domain.Minutes
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.domain.Rating
import com.konolin.idontknow.addons.boweltracker.domain.text
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

private val TODAY = LocalDate(2026, 12, 29)

@OptIn(ExperimentalUuidApi::class)
class CompanyTimeTest {
    @Test
    fun `AC-106 AC-111 only sittings at Work with minutes and a pay count and the others at Work are named`() {
        val company =
            company(
                sitting(minutes = 10),
                sitting(minutes = null),
                sitting(hourly = null),
                sitting(place = Place.BuiltIn(PlaceTag.HOME), hourly = null),
                sitting(place = null, hourly = null),
            )

        assertEquals(1, assertNotNull(company.receipt).sittings)
        assertEquals(2, company.skipped)
    }

    @Test
    fun `AC-106 there is no receipt without a counted sitting`() {
        assertNull(company().receipt)
        assertEquals(1, company(sitting(hourly = null)).skipped)
        assertNull(company(sitting(hourly = null)).receipt)
    }

    @Test
    fun `AC-106 the sum the average and the best paid sitting are worked out`() {
        val receipt =
            receipt(
                sitting("2026-12-20T09:00", minutes = 10),
                // As much as the next one, which is newer.
                sitting("2026-12-21T09:00", minutes = 30),
                sitting("2026-12-22T09:00", minutes = 30),
                sitting("2026-12-23T09:00", minutes = 3),
            )

        assertEquals("€21.90", receipt.earned.text())
        assertEquals(73, receipt.minutes)
        assertEquals(4, receipt.sittings)
        assertEquals(18, receipt.averageMinutes)
        assertEquals("€5.48", receipt.average.text())
        assertEquals(LocalDate(2026, 12, 22), receipt.best.date)
        assertEquals(30, receipt.best.minutes)
        assertEquals("€9.00", receipt.best.earned.text())
    }

    @Test
    fun `AC-109 neighbours with the same pay are one row in the order they were created`() {
        val receipt =
            receipt(
                sitting("2026-12-10T09:00", created = "2026-12-10T09:00", hourly = anHour(18)),
                sitting("2026-12-12T09:00", created = "2026-12-12T09:00", hourly = anHour(18)),
                sitting("2026-12-13T09:00", created = "2026-12-13T09:00", hourly = anHour(20)),
                // An older entry that became Work later stands where it was created, with the pay it got.
                sitting("2026-12-01T09:00", created = "2026-12-14T09:00", hourly = anHour(18)),
            )

        assertEquals(
            listOf(18 to (10 to 12), 20 to (13 to 13), 18 to (14 to 14)),
            receipt.pays.map { it.pay.hourly() to (it.first.day to it.last.day) },
        )
        assertEquals(false, receipt.hasEarlierPays)
    }

    @Test
    fun `AC-109 only the last five pays are listed`() {
        val entries = (1..6).map { sitting("2026-12-0${it}T09:00", hourly = anHour(10 + it)) }

        val receipt = receipt(*entries.toTypedArray())

        assertEquals(listOf(12, 13, 14, 15, 16), receipt.pays.map { it.pay.hourly() })
        assertEquals(true, receipt.hasEarlierPays)
        assertEquals(false, receipt(*entries.take(5).toTypedArray()).hasEarlierPays)
    }

    @Test
    fun `AC-109 the dates of a pay are those of the phone when the sitting was created`() {
        val entries = listOf(sitting("2026-12-10T23:30", created = "2026-12-10T23:30"))

        val company = CompanyTime.of(entries, TODAY, TimeZone.of("Europe/Berlin"))

        assertEquals(LocalDate(2026, 12, 11), assertNotNull(company.receipt).pays.single().first)
    }

    @Test
    fun `AC-110 the numbers are about the currency of the last sitting and each currency has its total`() {
        val receipt =
            receipt(
                sitting("2026-12-10T09:00", hourly = anHour(18, Currency.USD), minutes = 60),
                sitting("2026-12-11T09:00", hourly = anHour(18, Currency.RON), minutes = 30),
                sitting("2026-12-12T09:00", hourly = anHour(18, Currency.EUR), minutes = 20),
                sitting("2026-12-13T09:00", hourly = anHour(18, Currency.RON), minutes = 60),
            )

        assertEquals(Currency.RON, receipt.earned.currency)
        assertEquals(2, receipt.sittings)
        assertEquals(90, receipt.minutes)
        assertEquals("27.00 lei", receipt.earned.text())
        assertEquals(listOf("27.00 lei", "$18.00", "€6.00"), receipt.totals.map { it.text() })
        assertEquals(4, receipt.pays.size)
    }

    @Test
    fun `AC-111 a year is told from 14 days on counted from the earliest sitting to today`() {
        // 16 to 29 December are 14 days, 17 to 29 are 13.
        assertNull(receipt(sitting("2026-12-17T09:00", minutes = 60)).year)
        val year = assertNotNull(receipt(sitting("2026-12-16T09:00", minutes = 60)).year)

        // 18 euro in 14 days.
        assertEquals("€469.29", year.text())
    }

    @Test
    fun `AC-101 sums of an absurd pay stop instead of turning negative`() {
        val absurd = HourlyPay(999_999_999_9900, Currency.EUR)
        val entries = List(20) { sitting(hourly = absurd, minutes = 180) }

        val receipt = receipt(*entries.toTypedArray())

        assertEquals(true, receipt.earned.tenThousandths > 0)
        assertEquals(true, assertNotNull(receipt.totals.single()).tenThousandths > 0)
    }

    private fun HourlyPay.hourly() = (tenThousandths / 10_000).toInt()

    private fun company(vararg entries: LocalEntry) = CompanyTime.of(entries.toList(), TODAY, TimeZone.UTC)

    private fun receipt(vararg entries: LocalEntry) = assertNotNull(company(*entries).receipt)

    private fun anHour(
        amount: Int,
        currency: Currency = Currency.EUR,
    ) = HourlyPay(amount * 10_000L, currency)

    /** A sitting of [minutes] at Work, paid [hourly]. */
    private fun sitting(
        at: String = "2026-12-07T09:00",
        created: String = at,
        minutes: Int? = 10,
        hourly: HourlyPay? = anHour(18),
        place: Place? = Place.BuiltIn(PlaceTag.WORK),
    ): LocalEntry {
        val local = LocalDateTime.parse(at)
        val instant = local.toInstant(TimeZone.UTC)
        val createdAt = LocalDateTime.parse(created).toInstant(TimeZone.UTC)
        val entry =
            BowelEntry(
                id = Uuid.random(),
                occurredAt = instant,
                timeZoneId = "UTC",
                rating = checkNotNull(Rating.ofHalfPoints(6)),
                kinds = emptySet(),
                stoolType = null,
                minutes = minutes?.let { checkNotNull(Minutes.of(it)) },
                place = place,
                pay = hourly,
                location = null,
                description = EntryDescription.EMPTY,
                createdAt = createdAt,
                updatedAt = createdAt,
            )
        return LocalEntry(entry, instant.toLocalDateTime(TimeZone.UTC))
    }
}
