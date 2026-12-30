package com.konolin.idontknow.addons.boweltracker.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.core.ui.spacing

/** The widest the page and the card are drawn. */
private val MaxPageWidth = 480.dp

/** A screen lower than this, at the normal text size, has no room to keep the card in place. */
private val LowPage = 480.dp

private const val CARD_SHARE = 0.5f

/**
 * A page that scrolls, with the card of what was picked on it at its bottom. With large text, or on a low screen, the
 * card goes to the end of the page instead, so that what is above stays in reach (AC-60). The card that keeps its place
 * is told to scroll what doesn't fit in it.
 */
@Composable
internal fun CardPage(
    card: @Composable (scrolls: Boolean, modifier: Modifier) -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = MaterialTheme.spacing
    BoxWithConstraints(Modifier.widthIn(max = MaxPageWidth).fillMaxSize()) {
        val pinned = maxHeight >= LowPage * LocalDensity.current.fontScale
        val cardHeight = maxHeight * CARD_SHARE
        Column(Modifier.fillMaxSize()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(spacing.large),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = spacing.screen, vertical = spacing.medium),
            ) {
                content()
                if (!pinned) card(false, Modifier)
            }
            if (pinned) {
                card(
                    true,
                    Modifier
                        .padding(start = spacing.large, end = spacing.large, bottom = spacing.screen)
                        .heightIn(max = cardHeight),
                )
            }
        }
    }
}
