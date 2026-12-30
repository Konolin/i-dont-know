package com.konolin.idontknow.addons.boweltracker.ui.drawing

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_staff_accountant
import com.konolin.idontknow.core.ui.spacing
import org.jetbrains.compose.resources.painterResource

private val AccountantWidth = 120.dp
private val AccountantHeight = 96.dp
private val TailWidth = 13.dp
private val TailHalf = 8.dp

/** The duck that counts the pay, with what it says in a bubble of [paper] beside it. */
@Composable
internal fun Accountant(
    line: String,
    paper: Color,
    ink: Color,
    modifier: Modifier = Modifier,
    /** Where the bubble stands beside the duck. */
    alignment: Alignment.Vertical = Alignment.Top,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(TailWidth),
        verticalAlignment = alignment,
        modifier = modifier,
    ) {
        Image(
            painterResource(Res.drawable.bowel_staff_accountant),
            contentDescription = null,
            modifier = Modifier.size(AccountantWidth, AccountantHeight),
        )
        Text(
            line,
            color = ink,
            fontWeight = FontWeight.SemiBold,
            modifier =
                Modifier
                    .background(paper, MaterialTheme.shapes.medium)
                    .drawBehind {
                        // The point of the bubble, towards the duck.
                        val tail =
                            Path().apply {
                                moveTo(0f, size.height / 2 - TailHalf.toPx())
                                lineTo(-TailWidth.toPx(), size.height / 2 + TailHalf.toPx())
                                lineTo(0f, size.height / 2 + TailHalf.toPx())
                                close()
                            }
                        drawPath(tail, paper)
                    }.padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.medium),
        )
    }
}
