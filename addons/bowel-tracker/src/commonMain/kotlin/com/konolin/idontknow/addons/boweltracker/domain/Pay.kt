package com.konolin.idontknow.addons.boweltracker.domain

import kotlin.jvm.JvmInline

private const val TEN_THOUSANDTHS_IN_A_HUNDREDTH = 100
private const val MONTHS_IN_A_YEAR = 12
private const val HUNDREDTHS_IN_A_UNIT = 100

/** 52 weeks of 5 days (AC-98). */
private const val WORKDAYS_IN_A_YEAR = 260

/** What the user earns in an hour, as an entry at Work keeps it. */
data class HourlyPay(
    /** Of one unit of [currency], and more than 0: 20.1923 is 201923. */
    val tenThousandths: Long,
    val currency: Currency,
) {
    init {
        require(tenThousandths > 0) { "No pay is null, not 0" }
    }
}

/** What the settings say about the user's pay. */
data class PaySettings(
    /** Null without pay. */
    val amount: PayAmount? = null,
    val currency: Currency = Currency.EUR,
    val period: PayPeriod = PayPeriod.HOUR,
    /** Only counts when paid per month. */
    val hoursPerDay: HoursPerDay = HoursPerDay.DEFAULT,
)

/** An amount of money as the user types it, with at most two decimals. */
@JvmInline
value class PayAmount private constructor(
    val hundredths: Long,
) {
    /** As the field shows it: "3500" or "20.19". */
    fun text(): String {
        val whole = hundredths / HUNDREDTHS_IN_A_UNIT
        val rest = hundredths % HUNDREDTHS_IN_A_UNIT
        return if (rest == 0L) "$whole" else "$whole.${rest.toString().padStart(2, '0')}"
    }

    companion object {
        /** 999,999,999.99 */
        const val MAX = 99_999_999_999

        /** Digits with at most one dot or comma and two decimals: up to [MAX] and nothing else. */
        private val typed = Regex("([0-9]{0,9})([.,]([0-9]{0,2}))?")

        /** Whether [text] may stand in the field for the amount (AC-97). */
        fun fits(text: String): Boolean = typed.matches(text)

        /** The amount that [text] says, or null if it says no pay or doesn't fit. */
        fun of(text: String): PayAmount? {
            val (whole, _, decimals) = (typed.matchEntire(text) ?: return null).destructured
            val units = whole.ifEmpty { "0" }.toLong()
            return ofHundredths(units * HUNDREDTHS_IN_A_UNIT + decimals.padEnd(2, '0').toLong())
        }

        /** Null for 0, which means that there is no pay, for less and for more than 999,999,999.99 (AC-97). */
        fun ofHundredths(hundredths: Long): PayAmount? = hundredths.takeIf { it in 1..MAX }?.let(::PayAmount)
    }
}

/** What the amount is paid for. */
enum class PayPeriod {
    // The names are stored and exported: never change one.
    HOUR,
    MONTH,
}

/** How long the user works in a day. */
@JvmInline
value class HoursPerDay private constructor(
    val value: Int,
) {
    companion object {
        private val range = 1..16

        val DEFAULT = HoursPerDay(8)

        /** Null outside 1 to 16. */
        fun of(value: Int): HoursPerDay? = value.takeIf { it in range }?.let(::HoursPerDay)
    }
}

/** The pay for an hour, or null if there is none or it rounds to nothing (AC-98). */
fun PaySettings.hourlyPay(): HourlyPay? {
    val paid = (amount ?: return null).hundredths * TEN_THOUSANDTHS_IN_A_HUNDREDTH
    val tenThousandths =
        when (period) {
            PayPeriod.HOUR -> paid
            PayPeriod.MONTH -> divideHalfUp(paid * MONTHS_IN_A_YEAR, by = WORKDAYS_IN_A_YEAR * hoursPerDay.value)
        }
    return if (tenThousandths == 0L) null else HourlyPay(tenThousandths, currency)
}

/**
 * These settings for being paid per [period], with the amount converted, rounded to two decimals and at most the
 * highest one (AC-98). An amount that rounds to nothing is no pay.
 */
fun PaySettings.paidPer(period: PayPeriod): PaySettings {
    val hundredths = amount?.hundredths
    if (period == this.period || hundredths == null) return copy(period = period)
    val hoursAYear = WORKDAYS_IN_A_YEAR * hoursPerDay.value
    val converted =
        when (period) {
            PayPeriod.HOUR -> divideHalfUp(hundredths * MONTHS_IN_A_YEAR, by = hoursAYear)
            PayPeriod.MONTH -> divideHalfUp(hundredths * hoursAYear, by = MONTHS_IN_A_YEAR)
        }
    return copy(period = period, amount = PayAmount.ofHundredths(converted.coerceAtMost(PayAmount.MAX)))
}

private fun divideHalfUp(
    amount: Long,
    by: Int,
): Long = (amount * 2 + by) / (by * 2)

/**
 * The pay to store with an entry at [place] (AC-100). [previous] is the entry before it was edited, or null for a new
 * one. An entry that stays at Work keeps what it was saved with, also when that is none.
 */
fun payFor(
    previous: BowelEntry?,
    place: Place?,
    settings: BowelSettings,
): HourlyPay? {
    val work = Place.BuiltIn(PlaceTag.WORK)
    return when {
        place != work -> null
        previous?.place == work -> previous.pay
        else -> settings.pay.hourlyPay()
    }
}
