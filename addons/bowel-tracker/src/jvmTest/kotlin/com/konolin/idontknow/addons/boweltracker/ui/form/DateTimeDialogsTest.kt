package com.konolin.idontknow.addons.boweltracker.ui.form

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import com.konolin.idontknow.addons.boweltracker.assertTextsAreWhole
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_cancel
import com.konolin.idontknow.addons.boweltracker.resources.bowel_date_change
import com.konolin.idontknow.addons.boweltracker.resources.bowel_picker_done
import com.konolin.idontknow.addons.boweltracker.resources.bowel_time_change
import com.konolin.idontknow.core.testing.assertTapTargetsAreAccessible
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import java.util.Locale
import java.util.TimeZone
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The days and numbers of Material's pickers are found by the words it gives them, so the language is fixed here.
 * The phone's time zone is set per test, because the machine that runs them is usually on UTC.
 */
private const val HOURS = 0
private const val MINUTES = 1

@OptIn(ExperimentalTestApi::class)
class DateTimeDialogsTest {
    private val locale = Locale.getDefault()
    private val timeZone = TimeZone.getDefault()
    private val dates = mutableListOf<LocalDate>()
    private val times = mutableListOf<LocalTime>()
    private var dismissed = 0

    @BeforeTest
    fun useEnglish() = Locale.setDefault(Locale.US)

    @AfterTest
    fun restore() {
        Locale.setDefault(locale)
        TimeZone.setDefault(timeZone)
    }

    @Test
    fun `AC-13 west of UTC the date picker gives the day it shows`() = assertPicksTheDayShown("America/Los_Angeles")

    @Test
    fun `AC-13 east of UTC the date picker gives the day it shows`() = assertPicksTheDayShown("Pacific/Auckland")

    @Test
    fun `AC-13 the dates go from 2 January 1970 on`() =
        runComposeUiTest {
            showDate(date = LocalDate(1970, 1, 5))

            day("January 1, 1970").assertIsNotEnabled()
            day("January 2, 1970").assertIsEnabled()
            day("January 16, 1970").assertIsEnabled()
        }

    @Test
    fun `AC-13 a date can be picked in another year`() =
        runComposeUiTest {
            showDate(date = LocalDate(2025, 12, 10))

            // Material's own button.
            onNodeWithContentDescription("Change to next month").performClick()
            day("January 15, 2026").performClick()
            button(Res.string.bowel_picker_done).performClick()

            assertEquals(listOf(LocalDate(2026, 1, 15)), dates)
        }

    @Test
    fun `AC-13 cancel closes the date picker without a change`() =
        runComposeUiTest {
            showDate(date = LocalDate(2026, 12, 7))
            onNodeWithText(getString(Res.string.bowel_date_change)).assertExists()

            day("December 9, 2026").performClick()
            button(Res.string.bowel_cancel).performClick()

            assertEquals(1, dismissed)
            assertEquals(emptyList(), dates)
        }

    @Test
    fun `AC-13 the time picker gives the hours and minutes it shows`() =
        runComposeUiTest {
            showTime(LocalTime(17, 26))

            button(Res.string.bowel_picker_done).performClick()
            type(HOURS, "21")
            type(MINUTES, "40")
            button(Res.string.bowel_picker_done).performClick()

            assertEquals(listOf(LocalTime(17, 26), LocalTime(21, 40)), times)
        }

    @Test
    fun `AC-13 cancel closes the time picker without a change`() =
        runComposeUiTest {
            showTime(LocalTime(17, 26))
            onNodeWithText(getString(Res.string.bowel_time_change)).assertExists()

            type(HOURS, "21")
            button(Res.string.bowel_cancel).performClick()

            assertEquals(1, dismissed)
            assertEquals(emptyList(), times)
        }

    @Test
    fun `AC-60 with large text the date picker breaks no number on a small phone`() =
        onASmallPhoneWithLargeText {
            showDate(date = LocalDate(2026, 12, 7))

            assertTextsAreWhole()
            assertTapTargetsAreAccessible()
            // The text of the picker stops growing where it still fits in Material's boxes.
            day("December 10, 2026").assertIsDisplayed()
        }

    @Test
    fun `AC-46 and AC-60 with large text the time can be read and typed on a small phone`() =
        onASmallPhoneWithLargeText {
            showTime(LocalTime(17, 26))

            assertTextsAreWhole()
            assertTapTargetsAreAccessible()
            type(HOURS, "9")
            button(Res.string.bowel_picker_done).performClick()
            assertEquals(listOf(LocalTime(9, 26)), times)
        }

    private fun onASmallPhoneWithLargeText(test: suspend SkikoComposeUiTest.() -> Unit) =
        runSkikoComposeUiTest(size = Size(360f, 640f), density = Density(1f, fontScale = 2f)) { test() }

    private fun assertPicksTheDayShown(zone: String) {
        TimeZone.setDefault(TimeZone.getTimeZone(zone))
        runComposeUiTest {
            showDate(date = LocalDate(2026, 12, 7))

            button(Res.string.bowel_picker_done).performClick()
            day("December 9, 2026").performClick()
            button(Res.string.bowel_picker_done).performClick()

            assertEquals(listOf(LocalDate(2026, 12, 7), LocalDate(2026, 12, 9)), dates)
        }
    }

    private fun ComposeUiTest.showDate(date: LocalDate) =
        setContent { DateDialog(date, onPick = { dates += it }, onDismiss = { dismissed++ }) }

    private fun ComposeUiTest.showTime(time: LocalTime) =
        setContent { TimeDialog(time, onPick = { times += it }, onDismiss = { dismissed++ }) }

    /** Into one of the two fields of the time, the hours before the minutes. */
    private fun ComposeUiTest.type(
        field: Int,
        text: String,
    ) {
        onAllNodes(hasSetTextAction())[field].performTextReplacement(text)
    }

    private fun ComposeUiTest.day(date: String) = onNodeWithText(date, substring = true)

    private suspend fun ComposeUiTest.button(text: StringResource) = onNodeWithText(getString(text))
}
