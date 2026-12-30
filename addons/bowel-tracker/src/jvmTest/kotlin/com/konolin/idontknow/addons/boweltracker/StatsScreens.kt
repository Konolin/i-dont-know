package com.konolin.idontknow.addons.boweltracker

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.addons.boweltracker.data.NOW
import com.konolin.idontknow.addons.boweltracker.data.rating
import com.konolin.idontknow.addons.boweltracker.domain.BowelEntryRepository
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.Minutes
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.StoolType
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_judge_none
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_calendar
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_tiers
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_empty
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.Koin
import kotlin.test.assertIs

// What the flow tests of the stats share.

/** An entry made [back] ago. */
internal fun entry(
    back: kotlin.time.Duration,
    halves: Int = 8,
    minutes: Int? = null,
    kinds: Set<EntryKind> = emptySet(),
    type: StoolType? = null,
) = EntryDraft(
    occurredAt = NOW - back,
    rating = rating(halves),
    kinds = kinds,
    stoolType = type,
    minutes = minutes?.let { checkNotNull(Minutes.of(it)) },
)

internal suspend fun Koin.add(
    draft: EntryDraft,
    zone: TimeZone = TimeZone.UTC,
) {
    assertIs<Outcome.Success<*>>(get<BowelEntryRepository>().add(draft, zone))
}

/** Through the mirror of the room. */
@OptIn(ExperimentalTestApi::class)
internal suspend fun ComposeUiTest.openStats() {
    val mirror = hasText(getString(Res.string.bowel_stats)) and hasClickAction()
    waitUntilExactlyOneExists(mirror, timeoutMillis = 5_000)
    onNode(mirror).performClick()
    waitUntilExactlyOneExists(statsTab(Res.string.bowel_stats_calendar), timeoutMillis = 5_000)
}

internal suspend fun statsTab(label: StringResource) = hasText(getString(label)) and isSelectable()

internal suspend fun ComposeUiTest.shown(text: StringResource) = shown(getString(text))

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.shown(text: String) = waitUntilExactlyOneExists(hasText(text), timeoutMillis = 5_000)

/** The third tab says that it failed to load, and judges nothing. */
@OptIn(ExperimentalTestApi::class)
internal suspend fun ComposeUiTest.assertNoTierList() {
    onNode(statsTab(Res.string.bowel_stats_tiers)).performClick()
    shown(Res.string.bowel_load_failed)
    onNodeWithText(getString(Res.string.bowel_tier_empty)).assertDoesNotExist()
    onNodeWithText(getString(Res.string.bowel_judge_none)).assertDoesNotExist()
}
