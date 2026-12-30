// The receipt of docs/design/bathroom/screens/stats-company-time-full.html.
package com.konolin.idontknow.addons.boweltracker.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.Money
import com.konolin.idontknow.addons.boweltracker.domain.perHour
import com.konolin.idontknow.addons.boweltracker.domain.stats.CompanyTime
import com.konolin.idontknow.addons.boweltracker.domain.stats.PayRow
import com.konolin.idontknow.addons.boweltracker.domain.stats.Receipt
import com.konolin.idontknow.addons.boweltracker.domain.text
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_average
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_best
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_empty
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_from_to
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_hour
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_keeps
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_only
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_paid
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_refund
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_settings
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_since
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_sittings
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_skipped
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_time
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_total
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_until
import com.konolin.idontknow.addons.boweltracker.resources.bowel_company_year
import com.konolin.idontknow.addons.boweltracker.resources.bowel_staff_accountant
import com.konolin.idontknow.addons.boweltracker.ui.dayAndMonth
import com.konolin.idontknow.addons.boweltracker.ui.drawing.StaffDuck
import com.konolin.idontknow.addons.boweltracker.ui.drawing.TornEdgeHeight
import com.konolin.idontknow.addons.boweltracker.ui.drawing.bathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.drawing.tearLine
import com.konolin.idontknow.addons.boweltracker.ui.drawing.tornEdge
import com.konolin.idontknow.core.ui.spacing
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val ReceiptWidth = 352.dp
private val RollHeight = 42.dp
private val RollShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
private val Rail = 14.dp
private val DashWidth = 1.dp

/** How much larger than a title the sum is. */
private const val SUM_SCALE = 1.8f

/** The paper roll that hangs from a rail, with what the boss has paid printed on it (AC-106). */
@Composable
internal fun CompanyTimeReceipt(
    company: CompanyTime,
    today: LocalDate,
) {
    val colors = bathroomColors
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Box(
            Modifier
                .padding(top = RollHeight - Rail)
                .fillMaxWidth()
                .height(Rail)
                .background(colors.holder, RoundedCornerShape(Rail / 2)),
        )
        Column(
            Modifier
                .padding(
                    horizontal = MaterialTheme.spacing.section + MaterialTheme.spacing.small,
                ).widthIn(max = ReceiptWidth),
        ) {
            Box(Modifier.fillMaxWidth().height(RollHeight).background(colors.paperRoll, RollShape))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(colors.paper)
                        .padding(horizontal = MaterialTheme.spacing.screen)
                        .padding(vertical = MaterialTheme.spacing.large),
            ) {
                Printed(company, today)
                Kept()
            }
            Box(Modifier.fillMaxWidth().height(TornEdgeHeight).tornEdge(colors.paper))
        }
    }
}

/** What is counted, or that nothing is. */
@Composable
private fun Printed(
    company: CompanyTime,
    today: LocalDate,
) {
    val receipt = company.receipt
    if (receipt == null) {
        Clerk()
        Small(stringResource(Res.string.bowel_company_empty), bathroomColors.inkOnPaper)
    } else {
        Sum(receipt)
        Clerk()
        Rows(receipt, today)
        Small(stringResource(Res.string.bowel_company_refund))
    }
    if (company.skipped > 0) {
        Small(pluralStringResource(Res.plurals.bowel_company_skipped, company.skipped, company.skipped))
    }
}

@Composable
private fun Sum(receipt: Receipt) {
    val colors = bathroomColors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.semantics(mergeDescendants = true) {},
    ) {
        Small(stringResource(Res.string.bowel_company_paid))
        // As large as the mockup's if the sum fits on one line, and smaller if it doesn't.
        val title = MaterialTheme.typography.displayMedium
        BasicText(
            receipt.earned.text(),
            style = title.copy(color = colors.inkOnPaper, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
            autoSize =
                TextAutoSize.StepBased(
                    minFontSize = title.fontSize / 2,
                    maxFontSize = title.fontSize * SUM_SCALE,
                ),
            maxLines = 1,
        )
        Small(stringResource(Res.string.bowel_company_time, hoursAndMinutes(receipt.minutes)))
    }
}

@Composable
private fun Clerk() {
    StaffDuck(
        Res.drawable.bowel_staff_accountant,
        stringResource(Res.string.bowel_company_line),
        paper = bathroomColors.paperRoll,
        ink = bathroomColors.inkOnPaper,
        alignment = Alignment.CenterVertically,
    )
}

@Composable
private fun Small(
    text: String,
    color: Color = bathroomColors.mutedOnPaper,
) {
    Text(text, color = color, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
}

@Composable
private fun Rows(
    receipt: Receipt,
    today: LocalDate,
) {
    Column(Modifier.fillMaxWidth()) {
        Line(stringResource(Res.string.bowel_company_sittings), "${receipt.sittings}")
        Line(
            stringResource(Res.string.bowel_company_average),
            sat(receipt.averageMinutes, receipt.average),
        )
        Line(
            stringResource(Res.string.bowel_company_best, receipt.best.date.short(today)),
            sat(receipt.best.minutes, receipt.best.earned),
        )
        receipt.pays.forEachIndexed { index, row ->
            Line(
                row.name(receipt, index, today),
                stringResource(Res.string.bowel_company_hour, row.pay.perHour().text()),
            )
        }
        receipt.year?.let { Line(stringResource(Res.string.bowel_company_year), it.text()) }
        Line(
            stringResource(Res.string.bowel_company_total),
            receipt.totals.joinToString(" + ") { it.text() },
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            last = true,
        )
    }
}

/** "17 min, €5.52". */
@Composable
private fun sat(
    minutes: Int,
    earned: Money,
): String = "${hoursAndMinutes(minutes)}, ${earned.text()}"

/** What the pay of a row is called, after when it was paid (AC-109). */
@Composable
private fun PayRow.name(
    receipt: Receipt,
    index: Int,
    today: LocalDate,
): String =
    when {
        receipt.pays.size == 1 -> {
            stringResource(Res.string.bowel_company_only)
        }

        index == receipt.pays.lastIndex -> {
            stringResource(Res.string.bowel_company_since, first.short(today))
        }

        index == 0 && !receipt.hasEarlierPays -> {
            stringResource(Res.string.bowel_company_until, last.short(today))
        }

        else -> {
            stringResource(Res.string.bowel_company_from_to, first.short(today), last.short(today))
        }
    }

/** "12 Dec", with the year if it isn't this one (AC-67). */
@Composable
private fun LocalDate.short(today: LocalDate): String =
    if (year == today.year) dayAndMonth() else "${dayAndMonth()} $year"

/** A line of the receipt: a name, and its value at the other end, or below it if both don't fit beside each other. */
@Composable
private fun Line(
    name: String,
    value: String,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    last: Boolean = false,
) {
    val colors = bathroomColors
    FlowRow(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier =
            Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {}
                .then(if (last) Modifier else Modifier.tearLine(colors.tearLine, DashWidth))
                .padding(vertical = MaterialTheme.spacing.small),
    ) {
        Text(
            name,
            color = colors.inkOnPaper,
            style = style,
            modifier = Modifier.padding(end = MaterialTheme.spacing.small),
        )
        Text(value, color = colors.inkOnPaper, style = style.copy(fontWeight = FontWeight.Bold))
    }
}

/** What the receipt always says about the pay. */
@Composable
private fun Kept() {
    val colors = bathroomColors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {}
                .background(colors.keptNote, MaterialTheme.shapes.medium)
                .padding(MaterialTheme.spacing.medium),
    ) {
        Text(
            stringResource(Res.string.bowel_company_keeps),
            color = colors.inkOnPaper,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Text(stringResource(Res.string.bowel_company_settings), color = colors.inkOnPaper, textAlign = TextAlign.Center)
    }
}
