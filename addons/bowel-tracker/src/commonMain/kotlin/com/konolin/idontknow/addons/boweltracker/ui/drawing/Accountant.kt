package com.konolin.idontknow.addons.boweltracker.ui.drawing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_staff_accountant
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.painterResource

private val StaffWidth = 92.dp
private val TailLength = 13.dp
private val TailBase = 18.dp

/**
 * The duck that counts the pay, with what it says in a bubble of [paper] beside it, or below it if the longest word
 * doesn't fit beside it, as with large text.
 */
@Composable
internal fun Accountant(
    line: String,
    paper: Color,
    ink: Color,
    modifier: Modifier = Modifier,
    /** Where the bubble stands beside the duck. */
    alignment: Alignment.Vertical = Alignment.Top,
) {
    val painter = painterResource(Res.drawable.bowel_staff_accountant)
    Layout(
        content = {
            Canvas(Modifier.width(StaffWidth).aspectRatio(DuckBody.width / DuckBody.height)) {
                drawDuckFrame(painter)
            }
            Text(
                line,
                color = ink,
                fontWeight = FontWeight.SemiBold,
                modifier =
                    Modifier
                        .background(paper, MaterialTheme.shapes.medium)
                        .padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.medium),
            )
            Tail(paper)
        },
        modifier = modifier,
    ) { (duckPart, bubblePart, tailPart), constraints ->
        val duck = duckPart.measure(Constraints())
        val length = TailLength.roundToPx()
        val base = TailBase.roundToPx()
        val beside = (constraints.maxWidth - duck.width - length).coerceAtLeast(0)
        val below = bubblePart.minIntrinsicWidth(Constraints.Infinity) > beside
        val bubble = bubblePart.measure(Constraints(maxWidth = if (below) constraints.maxWidth else beside))
        // The point of the bubble, towards the duck.
        val tail = tailPart.measure(if (below) Constraints.fixed(base, length) else Constraints.fixed(length, base))
        if (below) {
            val width = maxOf(duck.width, bubble.width)
            layout(width, duck.height + length + bubble.height) {
                duck.place((width - duck.width) / 2, 0)
                tail.place(width / 2 - base / 2, duck.height)
                bubble.place((width - bubble.width) / 2, duck.height + length)
            }
        } else {
            val height = maxOf(duck.height, bubble.height)
            val top = alignment.align(bubble.height, height)
            layout(duck.width + length + bubble.width, height) {
                duck.place(0, alignment.align(duck.height, height))
                tail.place(duck.width, top + bubble.height / 2 - base / 2)
                bubble.place(duck.width + length, top)
            }
        }
    }
}

/** A triangle: it points left if it is taller than wide, and up otherwise. */
@Composable
private fun Tail(paper: Color) {
    Canvas(Modifier) {
        val path =
            Path().apply {
                if (size.height > size.width) {
                    moveTo(size.width, 0f)
                    lineTo(0f, size.height)
                } else {
                    moveTo(0f, size.height)
                    lineTo(0f, 0f)
                }
                lineTo(size.width, size.height)
                close()
            }
        drawPath(path, paper)
    }
}
