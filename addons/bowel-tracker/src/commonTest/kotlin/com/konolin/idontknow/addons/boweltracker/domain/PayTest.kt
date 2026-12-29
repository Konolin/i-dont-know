package com.konolin.idontknow.addons.boweltracker.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlin.uuid.Uuid

class PayTest {
    @Test
    fun `AC-98 the pay for an hour is the amount itself whatever the hours`() {
        assertEquals(HourlyPay(250_000, Currency.RON), perHour(2_500).copy(currency = Currency.RON).hourlyPay())
        assertEquals(HourlyPay(250_000, Currency.EUR), perHour(2_500).copy(hoursPerDay = hours(1)).hourlyPay())
        assertEquals(HourlyPay(100, Currency.EUR), perHour(1).hourlyPay())
    }

    @Test
    fun `AC-98 the pay by the month is 12 amounts over 260 days of work`() {
        // 3500.00 * 12 / (260 * 8) = 20.19230...
        assertEquals(HourlyPay(201_923, Currency.EUR), perMonth(350_000, hours = 8).hourlyPay())
    }

    @Test
    fun `AC-98 the pay by the month is rounded to ten-thousandths with halves up`() {
        // In ten-thousandths: 0.57, 3.46 and exactly 7.5.
        assertEquals(1, perMonth(1, hours = 8).hourlyPay()?.tenThousandths)
        assertEquals(3, perMonth(6, hours = 8).hourlyPay()?.tenThousandths)
        assertEquals(8, perMonth(13, hours = 8).hourlyPay()?.tenThousandths)
    }

    @Test
    fun `AC-98 an amount that rounds to nothing is no pay`() {
        // 0.01 a month at 16 hours is 0.29 ten-thousandths.
        assertNull(perMonth(1, hours = 16).hourlyPay())
    }

    @Test
    fun `AC-98 the largest amount doesn't overflow`() {
        assertEquals(9_999_999_999_900, perHour(99_999_999_999).hourlyPay()?.tenThousandths)
        assertEquals(461_538_461_534, perMonth(99_999_999_999, hours = 1).hourlyPay()?.tenThousandths)
    }

    @Test
    fun `AC-97 without an amount there is no pay`() {
        assertNull(PaySettings().hourlyPay())
    }

    @Test
    fun `an hourly pay of nothing can't be built`() {
        assertFailsWith<IllegalArgumentException> { HourlyPay(0, Currency.EUR) }
    }

    @Test
    fun `AC-100 a new entry has the pay of the settings only at Work`() {
        val settings = BowelSettings(pay = perHour(2_500))

        assertEquals(HourlyPay(250_000, Currency.EUR), payFor(null, work, settings))
        assertNull(payFor(null, Place.BuiltIn(PlaceTag.HOME), settings))
        assertNull(payFor(null, Place.BuiltIn(PlaceTag.FRIENDS_HOME), settings))
        assertNull(payFor(null, Place.Own(Uuid.random(), checkNotNull(PlaceName.of("Test office"))), settings))
        assertNull(payFor(null, null, settings))
        assertNull(payFor(null, work, BowelSettings()))
    }

    @Test
    fun `AC-100 an entry that stays at Work keeps its pay also none`() {
        val settings = BowelSettings(pay = perHour(3_000))
        val before = HourlyPay(250_000, Currency.RON)

        assertEquals(before, payFor(entry(work, before), work, settings))
        assertEquals(before, payFor(entry(work, before), work, BowelSettings()))
        assertNull(payFor(entry(work, null), work, settings))
    }

    @Test
    fun `AC-100 leaving Work removes the pay and coming to Work takes today's`() {
        val settings = BowelSettings(pay = perHour(3_000))
        val home = Place.BuiltIn(PlaceTag.HOME)

        assertNull(payFor(entry(work, HourlyPay(250_000, Currency.EUR)), home, settings))
        assertNull(payFor(entry(work, HourlyPay(250_000, Currency.EUR)), null, settings))
        assertEquals(HourlyPay(300_000, Currency.EUR), payFor(entry(home, null), work, settings))
        assertEquals(HourlyPay(300_000, Currency.EUR), payFor(entry(null, null), work, settings))
    }

    private val work = Place.BuiltIn(PlaceTag.WORK)

    @Test
    fun `AC-84 and AC-101 only a sitting with both a pay and minutes earned something`() {
        val work = Place.BuiltIn(PlaceTag.WORK)
        val pay = HourlyPay(120_000, Currency.EUR)
        val tenMinutes = Minutes.of(10)

        assertEquals("€2.00", entry(work, pay, tenMinutes).earned()?.text())
        assertNull(entry(work, pay, minutes = null).earned())
        assertNull(entry(work, pay = null, tenMinutes).earned())
    }

    private fun hours(value: Int) = checkNotNull(HoursPerDay.of(value))

    private fun perHour(hundredths: Long) =
        PaySettings(amount = PayAmount.ofHundredths(hundredths), period = PayPeriod.HOUR)

    private fun perMonth(
        hundredths: Long,
        hours: Int,
    ) = PaySettings(
        amount = PayAmount.ofHundredths(hundredths),
        period = PayPeriod.MONTH,
        hoursPerDay = hours(hours),
    )

    private fun entry(
        place: Place?,
        pay: HourlyPay?,
        minutes: Minutes? = null,
    ) = BowelEntry(
        id = Uuid.random(),
        occurredAt = Instant.fromEpochMilliseconds(0),
        timeZoneId = "UTC",
        rating = checkNotNull(Rating.ofHalfPoints(6)),
        kinds = emptySet(),
        stoolType = null,
        minutes = minutes,
        place = place,
        pay = pay,
        location = null,
        description = EntryDescription.EMPTY,
        createdAt = Instant.fromEpochMilliseconds(0),
        updatedAt = Instant.fromEpochMilliseconds(0),
    )
}
