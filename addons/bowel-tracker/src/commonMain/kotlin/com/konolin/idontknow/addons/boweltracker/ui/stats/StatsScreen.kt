// The top of the stats, from docs/design/bathroom/screens/stats-calendar-full.html.
package com.konolin.idontknow.addons.boweltracker.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_load_failed
import com.konolin.idontknow.addons.boweltracker.resources.bowel_not_medical_advice
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_calendar
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_company
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_empty
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_since
import com.konolin.idontknow.addons.boweltracker.resources.bowel_stats_tiers
import com.konolin.idontknow.addons.boweltracker.ui.dayAndMonth
import com.konolin.idontknow.addons.boweltracker.ui.drawing.WallScreen
import com.konolin.idontknow.addons.boweltracker.ui.drawing.bathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.hasLargeText
import com.konolin.idontknow.addons.boweltracker.ui.settings.Card
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val COMPANY_SHARE = 1.35f

private val PageMaxWidth = 440.dp

/** Below this height the card of a place doesn't stay in place, and above it takes at most this share. */
private val LowPage = 480.dp
private const val CARD_SHARE = 0.4f
private val TabShape = RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp)
private val TabHeight = 52.dp
private val Stripe = 4.dp
private val StripeFromBottom = 6.dp
private val Rail = 8.dp

@Composable
internal fun StatsScreen(
    onBack: () -> Unit,
    viewModel: StatsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val calendar = CalendarActions(viewModel::previousMonth, viewModel::nextMonth, viewModel::pick)
    StatsContent(state, onBack, onTab = viewModel::open, calendar = calendar, onPlace = viewModel::show)
}

@Composable
internal fun StatsContent(
    state: StatsUiState,
    onBack: () -> Unit,
    onTab: (StatsTab) -> Unit,
    calendar: CalendarActions,
    onPlace: (Place) -> Unit,
) {
    val content = state.content
    WallScreen(stringResource(Res.string.bowel_stats), onBack, subtitle = content.subtitle()) {
        BoxWithConstraints(Modifier.widthIn(max = PageMaxWidth).fillMaxSize()) {
            // The card of a place stays below the list. Where the page is low, or its text large, it would leave no
            // room for the list, so it scrolls with it there.
            val pinned = maxHeight >= LowPage * LocalDensity.current.fontScale
            val cardMaxHeight = maxHeight * CARD_SHARE
            val place = (content as? StatsData.Loaded)?.place?.takeIf { state.tab == StatsTab.TIERS }
            Column(Modifier.fillMaxSize()) {
                Tabs(state.tab, onTab)
                // Every tab starts at its top.
                key(state.tab) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                        modifier =
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = MaterialTheme.spacing.screen),
                    ) {
                        Tab(state.tab, content, calendar, onPlace)
                        if (place != null && !pinned) {
                            PlaceCard(place, Modifier.padding(horizontal = MaterialTheme.spacing.large))
                        }
                    }
                }
                // Below the list and not over it, so that it never covers something to tap.
                if (place != null && pinned) {
                    // Another place starts at its top again.
                    key(place.place) {
                        PlaceCard(
                            place,
                            Modifier
                                .padding(horizontal = MaterialTheme.spacing.large)
                                .padding(bottom = MaterialTheme.spacing.large)
                                .heightIn(max = cardMaxHeight)
                                .verticalScroll(rememberScrollState()),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Tab(
    tab: StatsTab,
    content: StatsData,
    calendar: CalendarActions,
    onPlace: (Place) -> Unit,
) {
    val inset = Modifier.padding(horizontal = MaterialTheme.spacing.screen)
    when (content) {
        StatsData.Loading -> {}

        StatsData.Failed -> {
            Card(inset) { Text(stringResource(Res.string.bowel_load_failed)) }
        }

        is StatsData.Loaded -> {
            if (tab == StatsTab.COMPANY) {
                CompanyTimeReceipt(content.company, content.today)
            } else if (tab == StatsTab.TIERS) {
                TierListTab(content.tierList, content.place, onPlace, inset)
            } else {
                // Closer to the edges than the other cards: see CalendarCard.
                val wide = Modifier.padding(horizontal = MaterialTheme.spacing.tiny)
                CalendarCard(content.calendar, content.duck, calendar, wide)
                Column(inset, verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
                    content.allTime?.let { AllTimeCards(it, content.duck, content.today) }
                    Text(
                        stringResource(Res.string.bowel_not_medical_advice),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

/** "29 entries since 21 Nov" (AC-102). */
@Composable
private fun StatsData.subtitle(): String? = if (this is StatsData.Loaded) since() else null

@Composable
private fun StatsData.Loaded.since(): String {
    val oldest = since ?: return stringResource(Res.string.bowel_stats_empty)
    val date = if (oldest.year == today.year) oldest.dayAndMonth() else "${oldest.dayAndMonth()} ${oldest.year}"
    return pluralStringResource(Res.plurals.bowel_stats_since, entries, entries, date)
}

private val StatsTab.label: StringResource
    get() =
        when (this) {
            StatsTab.CALENDAR -> Res.string.bowel_stats_calendar
            StatsTab.COMPANY -> Res.string.bowel_stats_company
            StatsTab.TIERS -> Res.string.bowel_stats_tiers
        }

/** How much of the row each tab gets, after how long its name is. */
private val StatsTab.share: Float
    get() = if (this == StatsTab.COMPANY) COMPANY_SHARE else 1f

/** Three tabs hanging from a rail. */
@Composable
private fun Tabs(
    open: StatsTab,
    onTab: (StatsTab) -> Unit,
) {
    Box {
        Box(
            Modifier
                .padding(horizontal = MaterialTheme.spacing.small, vertical = MaterialTheme.spacing.medium)
                .fillMaxWidth()
                .height(Rail)
                .background(bathroomColors.holder, RoundedCornerShape(Rail / 2)),
        )
        // Large text would break the names in the middle, so the tabs take the width they need and scroll sideways.
        val large = hasLargeText()
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            modifier =
                Modifier
                    .then(if (large) Modifier.horizontalScroll(rememberScrollState()) else Modifier)
                    .padding(horizontal = MaterialTheme.spacing.screen)
                    .padding(top = MaterialTheme.spacing.medium)
                    // All as high as the one with the most text.
                    .height(IntrinsicSize.Min)
                    .selectableGroup(),
        ) {
            StatsTab.entries.forEach { tab ->
                val selected = tab == open
                val width = if (large) Modifier else Modifier.weight(tab.share)
                Tab(stringResource(tab.label), selected, width.fillMaxHeight()) { onTab(tab) }
            }
        }
    }
}

@Composable
private fun Tab(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val stripe = if (selected) colors.inversePrimary else bathroomColors.towel
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            modifier
                .heightIn(min = TabHeight)
                .clip(TabShape)
                .background(if (selected) colors.primary else colors.background)
                .selectable(selected = selected, role = Role.Tab, onClick = onClick),
    ) {
        Text(
            label,
            color = if (selected) colors.onPrimary else colors.onSurface,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelLarge,
            modifier =
                Modifier.padding(horizontal = MaterialTheme.spacing.tiny, vertical = MaterialTheme.spacing.medium),
        )
        // As wide as the tab, which may be only as wide as its name.
        Box(Modifier.matchParentSize(), contentAlignment = Alignment.BottomCenter) {
            Box(
                Modifier
                    .padding(bottom = StripeFromBottom)
                    .fillMaxWidth()
                    .height(Stripe)
                    .background(stripe),
            )
        }
    }
}
