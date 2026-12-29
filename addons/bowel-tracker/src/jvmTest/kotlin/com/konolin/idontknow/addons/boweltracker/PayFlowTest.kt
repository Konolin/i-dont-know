package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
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
import androidx.compose.ui.text.AnnotatedString
import com.konolin.idontknow.addons.boweltracker.data.AT_HOME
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
import com.konolin.idontknow.addons.boweltracker.resources.bowel_cancel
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
import com.konolin.idontknow.addons.boweltracker.resources.bowel_hours_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_hint
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_hour
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_month
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_new_only
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pay_private
import com.konolin.idontknow.addons.boweltracker.resources.bowel_pull
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_less
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_less
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_more
import com.konolin.idontknow.addons.boweltracker.resources.bowel_sat_unset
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
                amountShows("3500,0")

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

    @Test
    fun `AC-96 a pay that can't be saved shows the stored amount again`() =
        runFlow {
            launchApp { koin -> koin.pay { it.copy(amount = PayAmount.of("12")) } }
            changeDatabase(
                addon.id,
                "CREATE TRIGGER refuse BEFORE UPDATE ON bowel_settings BEGIN SELECT RAISE(ABORT, 'no'); END",
            )

            launchApp { koin ->
                openSettings()
                amountShows("12")
                amountField().performTextReplacement("9")
                shown(Res.string.bowel_settings_failed)
                waitForIdle()
                assertEquals(1_200, koin.storedAmount())
                amountField().assert(hasEditableText("12"))
            }
        }

    @Test
    fun `AC-96 and AC-98 a switch that can't be saved doesn't lose the earlier amount`() =
        runFlow {
            launchApp { koin ->
                openSettings()
                tap(Res.string.bowel_pay_month)
                amountField().performTextInput("3500")
                shown("That is €20.19 an hour")
                switchTo(Res.string.bowel_pay_hour, shows = "20.19")

                changeDatabase(
                    addon.id,
                    "CREATE TRIGGER refuse BEFORE UPDATE ON bowel_settings BEGIN SELECT RAISE(ABORT, 'no'); END",
                )
                tap(Res.string.bowel_pay_month)
                shown(Res.string.bowel_settings_failed)

                changeDatabase(addon.id, "DROP TRIGGER refuse")
                // Converted back from the hour it would be 3499.6.
                switchTo(Res.string.bowel_pay_month, shows = "3500")
                assertEquals(350_000, koin.storedAmount())
            }
        }

    @Test
    fun `AC-97 and AC-98 the settings start in euro per hour and say who a pay counts for`() =
        runFlow {
            launchApp {
                openSettings()
                amountShows("")
                onNode(hasText("€") and isSelectable()).assertIsSelected()
                onNode(hasText(getString(Res.string.bowel_pay_hour)) and isSelectable()).assertIsSelected()
                listOf(
                    Res.string.bowel_pay_line,
                    Res.string.bowel_pay_hint,
                    Res.string.bowel_pay_new_only,
                    Res.string.bowel_pay_private,
                ).forEach { text -> onNodeWithText(getString(text)).assertExists() }
                // Without a pay there is nothing a minute makes, and per hour there are no hours in a day to set.
                onNode(hasText("a minute", substring = true)).assertDoesNotExist()
                onNodeWithContentDescription(getString(Res.string.bowel_hours_less)).assertDoesNotExist()
            }
        }

    @Test
    fun `AC-97 and AC-98 each currency button keeps the number and closing the list changes nothing`() =
        runFlow {
            launchApp {
                openSettings()
                amountField().performTextInput("30")
                shown("€0.50 a minute")
                listOf("$" to "$0.50", "£" to "£0.50", "€" to "€0.50", "lei" to "0.50 lei").forEach { (button, money) ->
                    onNode(hasText(button) and isSelectable()).performScrollTo().performClick()
                    shown("$money a minute")
                    amountShows("30")
                }
                tap(Res.string.bowel_currency_other)
                shown(Res.string.bowel_currency_pick)
                tap(Res.string.bowel_cancel)
                waitUntilDoesNotExist(hasText(getString(Res.string.bowel_currency_pick)), 5_000)
            }

            launchApp { koin ->
                val pay = koin.settings().pay
                assertEquals(Currency.RON, pay.currency)
                assertEquals(3_000, pay.amount?.hundredths)
                openSettings()
                onNode(hasText("lei") and isSelectable()).assertIsSelected()
            }
        }

    @Test
    fun `AC-97 an amount typed key by key keeps its dot or comma and takes nothing that doesn't fit`() =
        runFlow {
            launchApp { koin ->
                openSettings()
                // A 0 is no pay yet, and it stays in the field to be typed further.
                amountField().performTextInput("0")
                waitForIdle()
                amountShows("0")
                onNode(hasText("a minute", substring = true)).assertDoesNotExist()
                amountField().performTextInput(".")
                amountField().performTextInput("5")
                shown("€0.01 a minute")
                amountShows("0.5")

                amountField().performTextReplacement("12")
                shown("€0.20 a minute")
                amountField().performTextInput(",")
                waitForIdle()
                amountShows("12,")
                amountField().performTextInput("5")
                shown("€0.21 a minute")
                listOf("x", "-", " ", ".", "55").forEach {
                    amountField().performTextInput(it)
                    waitForIdle()
                    amountField().assert(hasEditableText("12,5"))
                }
                assertEquals(1_250, koin.storedAmount())
            }

            launchApp {
                openSettings()
                amountShows("12.50")
            }
        }

    @Test
    fun `AC-97 the hours in a day stay from 1 to 16`() =
        runFlow {
            launchApp {
                openSettings()
                tap(Res.string.bowel_pay_month)
                shown("8 hours a day")
                val more = onNodeWithContentDescription(getString(Res.string.bowel_hours_more))
                val less = onNodeWithContentDescription(getString(Res.string.bowel_hours_less))
                // One tap more than it takes: the next tap the other way shows that it didn't count.
                repeat(9) { more.performScrollTo().performClick() }
                shown("16 hours a day")
                less.performScrollTo().performClick()
                shown("15 hours a day")
                repeat(15) { less.performScrollTo().performClick() }
                shown("1 hour a day")
                more.performScrollTo().performClick()
                shown("2 hours a day")
            }

            launchApp { koin -> assertEquals(2, koin.storedHours()) }
        }

    @Test
    fun `AC-98 the earlier amount returns only if neither the amount nor the hours changed in between`() =
        runFlow {
            launchApp { koin ->
                openSettings()
                amountField().performTextInput("20")
                shown("€0.33 a minute")
                switchTo(Res.string.bowel_pay_month, shows = "3466.67")
                switchTo(Res.string.bowel_pay_hour, shows = "20")
                switchTo(Res.string.bowel_pay_month, shows = "3466.67")

                // A new amount is converted, not replaced by the one from before.
                amountField().performTextReplacement("5200")
                shown("That is €30.00 an hour")
                switchTo(Res.string.bowel_pay_hour, shows = "30")
                switchTo(Res.string.bowel_pay_month, shows = "5200")

                // So are new hours.
                onNodeWithContentDescription(getString(Res.string.bowel_hours_less)).performScrollTo().performClick()
                shown("7 hours a day")
                switchTo(Res.string.bowel_pay_hour, shows = "34.29")

                // Tapping the picked period and changing the currency change neither.
                tap(Res.string.bowel_pay_hour)
                waitForIdle()
                onNode(hasText("$") and isSelectable()).performScrollTo().performClick()
                shown("$0.57 a minute")
                switchTo(Res.string.bowel_pay_month, shows = "5200")
                assertEquals(520_000, koin.storedAmount())
            }
        }

    @Test
    fun `AC-84 and AC-88 without minutes nothing is earned until they are set`() =
        runFlow {
            launchApp { koin ->
                koin.pay { it.copy(amount = PayAmount.of("12")) }
                koin.add(EntryDraft(NOW, rating(8), place = AT_WORK))
                koin.pay { it.copy(amount = PayAmount.of("30")) }
            }

            launchApp {
                openEntry("4 of 5")
                onNodeWithText(getString(Res.string.bowel_detail_earned), substring = true).assertDoesNotExist()
                edit()
                shown(Res.string.bowel_sat_unset)
                assertNothingAboutMoney()
                // The first tap sets 8 minutes, counted with the pay the entry has and not with today's.
                onNodeWithContentDescription(getString(Res.string.bowel_sat_more)).performScrollTo().performClick()
                shown("You earned €1.60")
                save()
                waitUntilExactlyOneExists(earnedOnDetail("€1.60"), 5_000)
            }

            launchApp {
                // A new entry starts with the guess of 8 minutes, which can be taken away.
                openForm()
                tap(Res.string.bowel_tag_work)
                shown("You earned €4.00")
                val less = onNodeWithContentDescription(getString(Res.string.bowel_sat_less))
                repeat(8) { less.performScrollTo().performClick() }
                shown(Res.string.bowel_sat_unset)
                assertNothingAboutMoney()
            }
        }

    @Test
    fun `AC-88 and AC-100 the form tells an entry that moves to Work from one that was there without pay`() =
        runFlow {
            launchApp { koin ->
                koin.add(EntryDraft(NOW, rating(6), place = AT_HOME, minutes = Minutes.of(10)))
                koin.add(EntryDraft(NOW, rating(8), place = AT_WORK, minutes = Minutes.of(10)))
            }

            launchApp {
                openEntry("3 of 5")
                edit()
                tap(Res.string.bowel_tag_work)
                shown(Res.string.bowel_earned_unknown)
                onNodeWithText(getString(Res.string.bowel_earned_set_pay)).assertExists()
                onNodeWithText(getString(Res.string.bowel_earned_none_saved)).assertDoesNotExist()
            }

            launchApp { koin ->
                koin.pay { it.copy(amount = PayAmount.of("12")) }
                openEntry("4 of 5")
                edit()
                shown(Res.string.bowel_earned_none_saved)
                tap(Res.string.bowel_tag_home)
                waitUntilDoesNotExist(hasText(getString(Res.string.bowel_earned_none_saved)), 5_000)
                assertNothingAboutMoney()
                // It was never stored away from Work, so it is still the old one.
                tap(Res.string.bowel_tag_work)
                shown(Res.string.bowel_earned_none_saved)
                save()
            }

            launchApp { koin -> assertEquals(listOf<HourlyPay?>(null, null), koin.entries().map { it.pay }) }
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

    private suspend fun Koin.storedAmount(): Long? {
        val pay = settings().pay
        return pay.amount?.hundredths
    }

    private suspend fun Koin.storedHours(): Int {
        val pay = settings().pay
        return pay.hoursPerDay.value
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

    /** What is typed in the field, which is not the text around it. */
    private fun hasEditableText(text: String) =
        SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString(text))

    private fun ComposeUiTest.amountShows(text: String) =
        waitUntilExactlyOneExists(hasSetTextAction() and hasEditableText(text), timeoutMillis = 5_000)

    private suspend fun ComposeUiTest.switchTo(
        period: StringResource,
        shows: String,
    ) {
        tap(period)
        amountShows(shows)
        waitForIdle()
    }

    /** None of the three things the form can say below the minutes (AC-88). */
    private suspend fun ComposeUiTest.assertNothingAboutMoney() {
        listOf(
            Res.string.bowel_detail_earned,
            Res.string.bowel_earned_unknown,
            Res.string.bowel_earned_none_saved,
        ).forEach { onNodeWithText(getString(it), substring = true).assertDoesNotExist() }
    }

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
