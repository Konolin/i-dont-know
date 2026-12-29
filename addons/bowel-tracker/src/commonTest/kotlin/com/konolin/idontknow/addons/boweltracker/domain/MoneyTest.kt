package com.konolin.idontknow.addons.boweltracker.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MoneyTest {
    @Test
    fun `AC-101 earned is the pay times the minutes over 60`() {
        // 20.1923 an hour for 19 minutes is 6.3942...
        assertEquals("€6.39", HourlyPay(201_923, Currency.EUR).earned(minutes(19)).text())
        assertEquals("€3.00", HourlyPay(180_000, Currency.EUR).earned(minutes(10)).text())
    }

    @Test
    fun `AC-101 money is rounded halves up only when it is shown`() {
        // 0.005 exactly, then a ten-thousandth less.
        assertEquals("€0.01", Money(Currency.EUR, 50).text())
        assertEquals("€0.00", Money(Currency.EUR, 49).text())
        // 0.30 an hour for a minute is half a cent.
        assertEquals("€0.01", HourlyPay(3_000, Currency.EUR).earned(minutes(1)).text())
        assertEquals("€0.00", HourlyPay(2_999, Currency.EUR).earned(minutes(1)).text())
    }

    @Test
    fun `AC-101 each currency stands where and how it is written`() {
        val amount = 63_350L
        assertEquals("€6.34", Money(Currency.EUR, amount).text())
        assertEquals("\$6.34", Money(Currency.USD, amount).text())
        assertEquals("£6.34", Money(Currency.GBP, amount).text())
        assertEquals("6.34 lei", Money(Currency.RON, amount).text())
        assertEquals("6.34 CHF", Money(Currency.CHF, amount).text())
        assertEquals("6 JPY", Money(Currency.JPY, amount).text())
        assertEquals("7 ISK", Money(Currency.ISK, 65_000).text())
        assertEquals("1234567.00 SEK", Money(Currency.SEK, 12_345_670_000).text())
    }

    @Test
    fun `AC-101 the most a sitting can earn is shown to the cent`() {
        val most = HourlyPay(9_999_999_999_900, Currency.EUR)
        assertEquals("€2999999999.97", most.earned(minutes(180)).text())
    }

    @Test
    fun `AC-98 changing the period converts the amount to two decimals`() {
        // 3500 * 12 / (260 * 8) = 20.1923...
        val month = PaySettings(amount = amount(350_000), period = PayPeriod.MONTH)
        assertEquals(2_019, month.paidPer(PayPeriod.HOUR).amount?.hundredths)
        // 20 * 260 * 8 / 12 = 3466.666...
        val hour = PaySettings(amount = amount(2_000))
        assertEquals(346_667, hour.paidPer(PayPeriod.MONTH).amount?.hundredths)
        assertEquals(PayPeriod.MONTH, hour.paidPer(PayPeriod.MONTH).period)
    }

    @Test
    fun `AC-98 a converted amount stays within what can be typed`() {
        val hour = PaySettings(amount = amount(PayAmount.MAX))
        assertEquals(PayAmount.MAX, hour.paidPer(PayPeriod.MONTH).amount?.hundredths)
        // 0.01 a month is less than half a cent an hour.
        val month = PaySettings(amount = amount(1), period = PayPeriod.MONTH)
        assertNull(month.paidPer(PayPeriod.HOUR).amount)
        assertNull(PaySettings().paidPer(PayPeriod.MONTH).amount)
    }

    @Test
    fun `AC-97 an amount is typed with a dot or a comma and two decimals at most`() {
        assertEquals(1_250, PayAmount.of("12.5")?.hundredths)
        assertEquals(1_205, PayAmount.of("12,05")?.hundredths)
        assertEquals(1_200, PayAmount.of("12.")?.hundredths)
        assertEquals(50, PayAmount.of(",5")?.hundredths)
        assertEquals(PayAmount.MAX, PayAmount.of("999999999.99")?.hundredths)
        listOf("", "0", "0.00", ".").forEach { assertNull(PayAmount.of(it), it) }
    }

    @Test
    fun `AC-97 what doesn't fit in the field is not taken`() {
        listOf("", "1", "12.", "12,3", "999999999.99").forEach { assertTrue(PayAmount.fits(it), it) }
        listOf("a", "-1", "1 000", "1.234", "1.2.3", "1,2.3", "1000000000", "1e5", "١").forEach {
            assertFalse(PayAmount.fits(it), it)
        }
    }

    @Test
    fun `AC-97 an amount is shown with decimals only where it has them`() {
        assertEquals("3500", amount(350_000).text())
        assertEquals("20.19", amount(2_019).text())
        assertEquals("0.05", amount(5).text())
    }

    private fun minutes(value: Int) = checkNotNull(Minutes.of(value))

    private fun amount(hundredths: Long) = checkNotNull(PayAmount.ofHundredths(hundredths))
}
