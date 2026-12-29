package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.waitUntilDoesNotExist
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.boweltracker.data.AT_WORK
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.data.rating
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntry
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettings
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettingsRepository
import com.konolin.idontknow.addons.boweltracker.domain.Currency
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.HourlyPay
import com.konolin.idontknow.addons.boweltracker.domain.Minutes
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.PayAmount
import com.konolin.idontknow.addons.boweltracker.domain.PayPeriod
import com.konolin.idontknow.addons.boweltracker.domain.PaySettings
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_currency_other
import com.konolin.idontknow.addons.boweltracker.resources.bowel_currency_pick
import com.konolin.idontknow.addons.boweltracker.resources.bowel_detail_earned
import com.konolin.idontknow.addons.boweltracker.resources.bowel_discard
import com.konolin.idontknow.addons.boweltracker.resources.bowel_earned_none_saved
import com.konolin.idontknow.addons.boweltracker.resources.bowel_earned_set_pay
import com.konolin.idontknow.addons.boweltracker.resources.bowel_earned_unknown
import com.konolin.idontknow.addons.boweltracker.resources.bowel_edit
import com.konolin.idontknow.addons.boweltracker.resources.bowel_form_edit_title
import com.konolin.idontknow.addons.boweltracker.resources.bowel_hours_less
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_hour
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_month
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pull
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_less
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_save
import com.konolin.idontknow.addons.boweltracker.resources.bowel_settings
import com.konolin.idontknow.addons.boweltracker.resources.bowel_settings_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tag_home
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tag_work
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FlowTest
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import com.konolin.idontknow.core.testing.changeDatabase
import com.konolin.idontknow.core.testing.runAddonFlowTest
import kotlinx.coroutines.flow.first
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

/** The pay, from the settings to what a sitting earned on the form, the detail screen and in the database file. */
@OptIn(ExperimentalTestApi::class)
class PayFlowTest {
    private val addon = BowelTrackerAddon()

    @Test
    fun `AC-22 AC-84 AC-88 and AC-100 an entry keeps the pay it was saved with until it leaves Work`() =
        runFlow {
            launchApp {
                openSettings()
                amountField().performTextInput("18")
                waitUntilExactlyOneExists(hasText("€0.30 a minute") and hasText("8 minutes make €2.40"), 5_000)
                assertTapTargetsAreAccessible()
                pressBack()
                addAtWork(Res.string.bowel_rating_less, earns = "€3.00")
            }

            launchApp {
                openSettings()
                amountField().performTextReplacement("20")
                waitUntilExactlyOneExists(hasText("8 minutes make €2.67", substring = true), 5_000)
                pressBack()
                addAtWork(Res.string.bowel_rating_more, earns = "€3.33")
            }

            launchApp { koin ->
                val pays = koin.entries().sortedBy { it.rating.halfPoints }.map { it.pay?.tenThousandths }
                assertEquals(listOf<Long?>(180_000, 200_000), pays)

                openEntry("4.5 of 5")
                waitUntilExactlyOneExists(earnedOnDetail("€3.00"), 5_000)
                // Editing it at Work shows its own pay, not today's.
                edit()
                shown("You earned €3.00")
                tap(Res.string.bowel_tag_home)
                waitUntilDoesNotExist(hasText("You earned €3.00"), 5_000)
                save()
                waitUntilDoesNotExist(hasText(getString(Res.string.bowel_detail_earned), substring = true), 5_000)
                // Back at Work it takes today's.
                edit()
                tap(Res.string.bowel_tag_work)
                shown("You earned €3.33")
                save()
                waitUntilExactlyOneExists(earnedOnDetail("€3.33"), 5_000)
            }

            launchApp { koin ->
                assertEquals(List(2) { HourlyPay(200_000, Currency.EUR) }, koin.entries().map { it.pay })
            }
        }

    @Test
    fun `AC-88 the form says why nothing is counted`() =
        runFlow {
            launchApp { koin ->
                koin.add(EntryDraft(NOW, rating(8), place = AT_WORK, minutes = Minutes.of(10)))
            }

            launchApp { koin ->
                openForm()
                tap(Res.string.bowel_tag_work)
                shown(Res.string.bowel_earned_unknown)
                onNodeWithText(getString(Res.string.bowel_earned_set_pay)).assertExists()
                pressBack()
                tap(Res.string.bowel_discard)

                // With a pay now, the entry that was saved without one stays without.
                koin.pay { it.copy(amount = PayAmount.of("12")) }
                openEntry("4 of 5")
                onNodeWithText(getString(Res.string.bowel_detail_earned), substring = true).assertDoesNotExist()
                edit()
                shown(Res.string.bowel_earned_none_saved)
            }
        }

    @Test
    fun `AC-97 and AC-98 a month with a comma converts to the hour and back`() =
        runFlow {
            launchApp {
                openSettings()
                tap(Res.string.bowel_pay_month)
                amountField().performTextInput("3500,0")
                waitUntilExactlyOneExists(hasText("€0.34 a minute") and hasText("That is €20.19 an hour"), 5_000)
                // What doesn't fit isn't taken.
                amountField().performTextInput("x")
                amountField().performTextInput("55")
                waitUntilExactlyOneExists(hasSetTextAction() and hasText("3500,0", substring = true), 5_000)

                tap(Res.string.bowel_pay_hour)
                waitUntilExactlyOneExists(hasSetTextAction() and hasText("20.19", substring = true), 5_000)
                tap(Res.string.bowel_pay_month)
                waitUntilExactlyOneExists(hasSetTextAction() and hasText("3500", substring = true), 5_000)

                onNodeWithContentDescription(getString(Res.string.bowel_hours_less)).performScrollTo().performClick()
                shown("7 hours a day")
                waitUntilExactlyOneExists(hasText("That is €23.08 an hour", substring = true), 5_000)
            }

            launchApp { koin ->
                val pay = koin.settings().pay
                assertEquals(PayPeriod.MONTH, pay.period)
                assertEquals(350_000, pay.amount?.hundredths)
                assertEquals(7, pay.hoursPerDay.value)
                openSettings()
                waitUntilExactlyOneExists(hasSetTextAction() and hasText("3500", substring = true), 5_000)
            }
        }

    @Test
    fun `AC-97 another currency is picked from the list and keeps the number`() =
        runFlow {
            launchApp {
                openSettings()
                amountField().performTextInput("30")
                waitUntilExactlyOneExists(hasText("€0.50 a minute", substring = true), 5_000)
                tap(Res.string.bowel_currency_other)
                shown(Res.string.bowel_currency_pick)
                val franc = hasText("CHF") and isSelectable()
                onNode(franc).performScrollTo().performClick()
                waitUntilDoesNotExist(hasText(getString(Res.string.bowel_currency_pick)), 5_000)
                waitUntilExactlyOneExists(hasText("0.50 CHF a minute", substring = true), 5_000)
                onNode(hasText("CHF") and isSelectable()).assertIsSelected()
            }

            launchApp { koin ->
                val pay = koin.settings().pay
                assertEquals(Currency.CHF, pay.currency)
                assertEquals(3_000, pay.amount?.hundredths)

                // Emptied, there is no pay.
                openSettings()
                amountField().performTextReplacement("")
                waitUntilDoesNotExist(hasText("a minute", substring = true), 5_000)
                assertNull(koin.settings().pay.amount)
            }
        }

    @Test
    fun `AC-96 a pay that can't be saved says so`() =
        runFlow {
            launchApp { koin -> koin.add(EntryDraft(NOW, rating(8))) }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER refuse BEFORE INSERT ON bowel_settings BEGIN SELECT RAISE(ABORT, 'no'); END",
            )

            launchApp { koin ->
                openSettings()
                amountField().performTextInput("9")
                shown(Res.string.bowel_settings_failed)
                assertNull(koin.settings().pay.amount)
            }
        }

    private fun runFlow(test: FlowTest.() -> Unit) =
        withPhoneIn("UTC") { runAddonFlowTest(addon, FakeClock(NOW), test) }

    private suspend fun Koin.add(draft: EntryDraft) {
        assertIs<Outcome.Success<*>>(get<BowelEntryRepository>().add(draft, TimeZone.UTC))
    }

    private suspend fun Koin.pay(edit: (PaySettings) -> PaySettings) {
        assertNull(get<BowelSettingsRepository>().change { it.copy(pay = edit(it.pay)) })
    }

    private suspend fun Koin.settings(): BowelSettings {
        val settings = get<BowelSettingsRepository>().settings.first()
        return assertIs<Outcome.Success<BowelSettings>>(settings).value
    }

    private suspend fun Koin.entries(): List<BowelEntry> {
        val entries = get<BowelEntryRepository>().entries.first()
        return assertIs<Outcome.Success<List<BowelEntry>>>(entries).value
    }

    private suspend fun ComposeUiTest.openForm() {
        tap(Res.string.bowel_pull)
        shown(Res.string.bowel_rating_none)
    }

    /** A new entry of 10 minutes at Work, rated with one tap on [rate]. */
    private suspend fun ComposeUiTest.addAtWork(
        rate: StringResource,
        earns: String,
    ) {
        openForm()
        onNodeWithContentDescription(getString(rate)).performScrollTo().performClick()
        tap(Res.string.bowel_tag_work)
        val more = onNodeWithContentDescription(getString(Res.string.bowel_sat_more))
        repeat(2) { more.performScrollTo().performClick() }
        shown("You earned $earns")
        save()
    }

    private suspend fun ComposeUiTest.openSettings() {
        val gear = hasContentDescription(getString(Res.string.bowel_settings))
        waitUntilExactlyOneExists(gear, timeoutMillis = 5_000)
        onNode(gear).performClick()
        shown(Res.string.bowel_pay)
    }

    private suspend fun ComposeUiTest.openEntry(rating: String) {
        openList()
        val row = hasText(rating) and hasClickAction()
        waitUntilExactlyOneExists(row, timeoutMillis = 5_000)
        onNode(row).performClick()
        waitUntilExactlyOneExists(hasText(getString(Res.string.bowel_edit)) and hasClickAction(), 5_000)
    }

    private suspend fun ComposeUiTest.edit() {
        tap(Res.string.bowel_edit)
        shown(Res.string.bowel_form_edit_title)
        waitUntilExactlyOneExists(hasSetTextAction(), timeoutMillis = 5_000)
    }

    private suspend fun earnedOnDetail(money: String) =
        hasText(getString(Res.string.bowel_detail_earned)) and hasText(money)

    private fun ComposeUiTest.amountField() = onNode(hasSetTextAction())

    private fun ComposeUiTest.shown(text: String) = waitUntilExactlyOneExists(hasText(text), timeoutMillis = 5_000)

    private suspend fun ComposeUiTest.shown(text: StringResource) = shown(getString(text))

    private suspend fun ComposeUiTest.tap(text: StringResource) {
        val label = hasText(getString(text))
        val button = label and (hasClickAction() or isToggleable() or isSelectable())
        waitUntilExactlyOneExists(button, timeoutMillis = 5_000)
        val node = onNode(button)
        runCatching { node.performScrollTo() }
        node.performClick()
    }

    private suspend fun ComposeUiTest.save() {
        tap(Res.string.bowel_save)
        waitUntilDoesNotExist(hasText(getString(Res.string.bowel_save)), timeoutMillis = 5_000)
    }
}
