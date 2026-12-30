package com.konolin.idontknow.addons.boweltracker.domain.stats

import com.konolin.idontknow.addons.boweltracker.domain.HourlyPay
import com.konolin.idontknow.addons.boweltracker.domain.Money
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceTag
import com.konolin.idontknow.addons.boweltracker.domain.earned
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/** The last few pays are listed. */
private const val PAYS_SHOWN = 5
private const val DAYS_IN_A_YEAR = 365

/** With fewer days than these, a year can't be told yet. */
private const val DAYS_BEFORE_A_YEAR = 14

/** Sums stop here, far above any pay, so that a year of them still fits in a Long. */
private const val MOST_SUMMED = Long.MAX_VALUE / 1000

/** A pay, and the days on which the first and the last sitting with it were created, on the phone's clock. */
data class PayRow(
    val pay: HourlyPay,
    val first: LocalDate,
    val last: LocalDate,
)

/** The sitting that earned most, and the date of its entry. */
data class BestPaid(
    val date: LocalDate,
    val minutes: Int,
    val earned: Money,
)

/**
 * What the counted sittings come to: those at Work with minutes and a stored pay. Everything but [pays] and [totals]
 * is about the sittings in the currency of the one created last, because money is never converted (AC-110).
 */
data class Receipt(
    val earned: Money,
    val minutes: Int,
    val sittings: Int,
    /** Rounded halves up. */
    val averageMinutes: Int,
    val average: Money,
    val best: BestPaid,
    /** Null while the sittings span too few days (AC-111). */
    val year: Money?,
    /** In the order the sittings were created, neighbours with the same pay as one, at most the last five (AC-109). */
    val pays: List<PayRow>,
    /** Whether earlier pays are left out of [pays]. */
    val hasEarlierPays: Boolean,
    /** A sum for each currency, that of [earned] first and the others in the order they were first used. */
    val totals: List<Money>,
)

/** The company time tab: the receipt, and the sittings at Work that aren't on it (AC-106, AC-111). */
data class CompanyTime(
    /** Null without a counted sitting. */
    val receipt: Receipt?,
    /** Entries at Work without minutes or without a stored pay. */
    val skipped: Int,
) {
    companion object {
        /** [today] and the days on which the entries were created are those of the phone's [zone]. */
        fun of(
            entries: List<LocalEntry>,
            today: LocalDate,
            zone: TimeZone,
        ): CompanyTime {
            val atWork = entries.filter { it.entry.place == Place.BuiltIn(PlaceTag.WORK) }
            val counted =
                atWork
                    .mapNotNull { it.counted() }
                    .sortedWith(compareBy<Sitting> { it.created }.thenBy { it.occurred })
            return CompanyTime(
                receipt = if (counted.isEmpty()) null else receipt(counted, today, zone),
                skipped = atWork.size - counted.size,
            )
        }
    }
}

/** A counted sitting. */
private data class Sitting(
    val pay: HourlyPay,
    val minutes: Int,
    val earned: Money,
    val date: LocalDate,
    val occurred: Instant,
    val created: Instant,
)

private fun LocalEntry.counted(): Sitting? {
    val pay = entry.pay
    val minutes = entry.minutes
    if (pay == null || minutes == null) return null
    return Sitting(pay, minutes.value, pay.earned(minutes), at.date, entry.occurredAt, entry.createdAt)
}

/** [counted] is in the order of creation, and not empty. */
private fun receipt(
    counted: List<Sitting>,
    today: LocalDate,
    zone: TimeZone,
): Receipt {
    val currency = counted.last().pay.currency
    val own = counted.filter { it.pay.currency == currency }
    val earned = own.sum()
    val minutes = own.sumOf { it.minutes }
    val best = own.maxWith(compareBy<Sitting> { it.earned.tenThousandths }.thenBy { it.occurred }.thenBy { it.created })
    val days = (own.minOf { it.date }.daysUntil(today) + 1).coerceAtLeast(1)
    val pays = payRows(counted, zone)
    val others = counted.map { it.pay.currency }.distinct() - currency
    return Receipt(
        earned = earned,
        minutes = minutes,
        sittings = own.size,
        averageMinutes = (2 * minutes + own.size) / (2 * own.size),
        average = earned.copy(per = earned.per * own.size),
        best = BestPaid(best.date, best.minutes, best.earned),
        year =
            Money(currency, earned.tenThousandths * DAYS_IN_A_YEAR, earned.per * days)
                .takeIf { days >= DAYS_BEFORE_A_YEAR },
        pays = pays.takeLast(PAYS_SHOWN),
        hasEarlierPays = pays.size > PAYS_SHOWN,
        totals = listOf(earned) + others.map { other -> counted.filter { it.pay.currency == other }.sum() },
    )
}

/** What the sittings earned together. They are of one currency, and there is at least one. */
private fun List<Sitting>.sum(): Money {
    val first = first().earned
    val total = fold(0L) { sum, sitting -> (sum + sitting.earned.tenThousandths).coerceAtMost(MOST_SUMMED) }
    return first.copy(tenThousandths = total)
}

private fun payRows(
    counted: List<Sitting>,
    zone: TimeZone,
): List<PayRow> =
    counted.fold(emptyList()) { rows, sitting ->
        val created = sitting.created.toLocalDateTime(zone).date
        val last = rows.lastOrNull()
        if (last?.pay == sitting.pay) {
            rows.dropLast(1) + last.copy(last = created)
        } else {
            rows + PayRow(sitting.pay, first = created, last = created)
        }
    }
