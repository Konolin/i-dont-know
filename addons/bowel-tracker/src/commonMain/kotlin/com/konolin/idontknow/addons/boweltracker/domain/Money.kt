package com.konolin.idontknow.addons.boweltracker.domain

/** Pay is counted in ten thousandths, which have four digits behind the dot. */
private const val STORED_DECIMALS = 4
private const val MINUTES_IN_AN_HOUR = 60
private const val DIGIT_STEP = 10L

/** An exact amount of money: [tenThousandths] of one unit of [currency], divided by [per]. */
data class Money(
    val currency: Currency,
    val tenThousandths: Long,
    val per: Int = 1,
)

/** What [minutes] at this pay come to (AC-101). */
fun HourlyPay.earned(minutes: Minutes): Money = Money(currency, tenThousandths * minutes.value, MINUTES_IN_AN_HOUR)

fun HourlyPay.perMinute(): Money = Money(currency, tenThousandths, MINUTES_IN_AN_HOUR)

fun HourlyPay.perHour(): Money = Money(currency, tenThousandths)

/** What this sitting earned, or null if it isn't counted: without pay or without minutes. */
fun BowelEntry.earned(): Money? = minutes?.let { pay?.earned(it) }

/**
 * As it is shown: "€6.33", "6.33 lei" or "6.33 CHF", rounded halves up to the decimals of the currency, without
 * separators for thousands (AC-101).
 */
fun Money.text(): String {
    val divisor = per * tenTo(STORED_DECIMALS - currency.decimals)
    val units = (tenThousandths * 2 + divisor) / (divisor * 2)
    val scale = tenTo(currency.decimals)
    val whole = (units / scale).toString()
    val number =
        if (currency.decimals == 0) {
            whole
        } else {
            "$whole.${(units % scale).toString().padStart(currency.decimals, '0')}"
        }
    return if (currency.symbolFirst) currency.symbol + number else "$number ${currency.symbol}"
}

private fun tenTo(power: Int): Long = (1..power).fold(1L) { product, _ -> product * DIGIT_STEP }
