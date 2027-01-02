// The tier list of the places, from docs/design/bathroom/screens/stats-tier-list.html.
package com.konolin.idontknow.addons.boweltracker.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.isSameAs
import com.konolin.idontknow.addons.boweltracker.domain.stats.RatedPlace
import com.konolin.idontknow.addons.boweltracker.domain.stats.Tier
import com.konolin.idontknow.addons.boweltracker.domain.stats.TierList
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_rating_value
import com.konolin.idontknow.addons.boweltracker.resources.bowel_staff_judge
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_average
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_empty
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_minutes
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_unranked
import com.konolin.idontknow.addons.boweltracker.resources.bowel_tier_visits
import com.konolin.idontknow.addons.boweltracker.ui.drawing.DuckDrawing
import com.konolin.idontknow.addons.boweltracker.ui.drawing.StaffDuck
import com.konolin.idontknow.addons.boweltracker.ui.drawing.bathroomColors
import com.konolin.idontknow.addons.boweltracker.ui.hasLargeText
import com.konolin.idontknow.addons.boweltracker.ui.label
import com.konolin.idontknow.addons.boweltracker.ui.text
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val LETTER_SCALE = 2f

private val ListShape = RoundedCornerShape(16.dp)
private val ChipShape = RoundedCornerShape(12.dp)
private val CardShape = RoundedCornerShape(20.dp)
private val LetterWidth = 60.dp
private val RowHeight = 72.dp
private val RowGap = 3.dp
private val ChipHeight = 56.dp
private val SmallDuckWidth = 36.dp
private val BadgeWidth = 104.dp
private val BadgeHeight = 124.dp
private val NoteMinWidth = 120.dp

/** The judge, a row for every tier and the places without a rank (AC-112). A tap on a place shows it below. */
@Composable
internal fun TierListTab(
    list: TierList,
    shown: RatedPlace?,
    onShow: (Place) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
        // The judge stands on the list.
        Column {
            StaffDuck(
                Res.drawable.bowel_staff_judge,
                stringResource(judgeLine(shown)),
                paper = MaterialTheme.colorScheme.surfaceContainer,
                ink = MaterialTheme.colorScheme.onSurface,
            )
            // The gaps between the rows let the tiles through.
            Column(Modifier.clip(ListShape), verticalArrangement = Arrangement.spacedBy(RowGap)) {
                list.tiers.forEach { (tier, places) -> TierRow(tier, places, shown, onShow) }
            }
        }
        if (list.unranked.isNotEmpty()) Unranked(list.unranked, shown, onShow)
    }
}

@Composable
private fun TierRow(
    tier: Tier,
    places: List<RatedPlace>,
    shown: RatedPlace?,
    onShow: (Place) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier =
                Modifier
                    .width(LetterWidth)
                    .fillMaxHeight()
                    .heightIn(min = RowHeight)
                    .background(bathroomColors.tiers[tier.ordinal]),
        ) {
            Text(tier.name, color = bathroomColors.inkOnPaper, style = MaterialTheme.typography.headlineMedium)
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            itemVerticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
                    .padding(MaterialTheme.spacing.small),
        ) {
            if (places.isEmpty()) {
                Text(
                    stringResource(Res.string.bowel_tier_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = MaterialTheme.spacing.small),
                )
            }
            places.forEach { Chip(it, shown, onShow) }
        }
    }
}

@Composable
private fun Unranked(
    places: List<RatedPlace>,
    shown: RatedPlace?,
    onShow: (Place) -> Unit,
) {
    Surface(shape = ListShape, color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            itemVerticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(MaterialTheme.spacing.medium),
        ) {
            places.forEach { Chip(it, shown, onShow) }
            Text(
                stringResource(Res.string.bowel_tier_unranked),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f).widthIn(min = NoteMinWidth),
            )
        }
    }
}

/** A place with its average and a duck that says how it was. */
@Composable
private fun Chip(
    place: RatedPlace,
    shown: RatedPlace?,
    onShow: (Place) -> Unit,
) {
    val selected = shown != null && place.place.isSameAs(shown.place)
    val colors = MaterialTheme.colorScheme
    Row(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .heightIn(min = ChipHeight)
                .clip(ChipShape)
                .background(if (selected) colors.primaryContainer else bathroomColors.chip)
                .selectable(selected = selected, role = Role.RadioButton) { onShow(place.place) }
                .padding(MaterialTheme.spacing.small),
    ) {
        DuckDrawing(
            Duck.CLASSIC,
            Modifier.width(SmallDuckWidth),
            mood = place.tier.mood,
            facesLeft = place.tier.turnsToTheWall,
        )
        Column {
            Text(place.place.text(), color = colors.onSurface, fontWeight = FontWeight.Bold)
            Text(
                stringResource(Res.string.bowel_rating_value, oneDecimal(place.averageTenths)),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** What there is to tell about one place (AC-113). */
@Composable
internal fun PlaceCard(
    place: RatedPlace,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        val inside = Modifier.padding(MaterialTheme.spacing.large)
        // Large text needs the whole width for the words.
        if (hasLargeText()) {
            Column(inside, verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
                Badge(place.tier, Modifier.fillMaxWidth(), letterScale = 1f)
                Facts(place)
            }
        } else {
            Row(
                inside,
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // As wide as its longest word needs, so that none is broken (AC-60).
                Badge(
                    place.tier,
                    Modifier.width(IntrinsicSize.Min).widthIn(min = BadgeWidth).heightIn(min = BadgeHeight),
                )
                Facts(place, Modifier.weight(1f))
            }
        }
    }
}

/** The letter and the name of the tier, or a question mark. */
@Composable
private fun Badge(
    tier: Tier?,
    modifier: Modifier,
    /** How much larger than a title the letter is. */
    letterScale: Float = LETTER_SCALE,
) {
    val colors = bathroomColors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier =
            modifier
                .clip(ListShape)
                .background(if (tier == null) colors.unranked else colors.tiers[tier.ordinal])
                .padding(MaterialTheme.spacing.small),
    ) {
        val letter = MaterialTheme.typography.displayLarge
        Text(
            tier?.name ?: "?",
            color = colors.inkOnPaper,
            style = letter.copy(fontSize = letter.fontSize * letterScale, lineHeight = letter.lineHeight * letterScale),
        )
        Text(
            stringResource(tier.label),
            color = colors.inkOnPaper,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun Facts(
    place: RatedPlace,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(place.place.text(), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(Res.string.bowel_tier_average, oneDecimal(place.averageTenths)))
        val visits = pluralStringResource(Res.plurals.bowel_tier_visits, place.visits, place.visits)
        val minutes = place.minutes
        Text(
            if (minutes == null) {
                visits
            } else {
                pluralStringResource(Res.plurals.bowel_tier_minutes, place.visits, visits, minutes)
            },
        )
        val kind = place.kind
        Text(
            if (kind == null) {
                stringResource(place.time.mostlyAt)
            } else {
                stringResource(place.time.mostly, stringResource(kind.label).lowercase())
            },
        )
    }
}
