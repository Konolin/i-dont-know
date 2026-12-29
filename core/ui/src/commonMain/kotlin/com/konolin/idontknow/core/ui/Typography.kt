package com.konolin.idontknow.core.ui

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.konolin.idontknow.core.ui.resources.Res
import com.konolin.idontknow.core.ui.resources.outfit
import org.jetbrains.compose.resources.Font

/**
 * The type scale of `docs/design/direction.md` in Material's slots: `headlineMedium` for a title, `titleLarge` for a
 * section, `titleMedium` for the first line of a row, `bodyLarge` for text, `bodyMedium` for a secondary line,
 * `labelLarge` on a button and `labelMedium` for a label.
 */
@Composable
internal fun appTypography(): Typography {
    // One file holds every weight (ADR-0025).
    val family =
        FontFamily(
            Font(Res.font.outfit, FontWeight.Normal),
            Font(Res.font.outfit, FontWeight.Medium),
            Font(Res.font.outfit, FontWeight.SemiBold),
            Font(Res.font.outfit, FontWeight.Bold),
        )
    return remember(family) {
        fun style(
            size: Int,
            weight: FontWeight,
        ) = TextStyle(fontFamily = family, fontSize = size.sp, fontWeight = weight, lineHeight = 1.3.em)

        val title = style(size = 28, FontWeight.SemiBold)
        val section = style(size = 20, FontWeight.SemiBold)
        val body = style(size = 16, FontWeight.Normal)
        val label = style(size = 14, FontWeight.Medium)
        val small = style(size = 13, FontWeight.Normal)
        // All fifteen slots, so a Material component never falls back to another font.
        Typography(
            displayLarge = title,
            displayMedium = title,
            displaySmall = title,
            headlineLarge = title,
            headlineMedium = title,
            headlineSmall = section,
            titleLarge = section,
            titleMedium = body.copy(fontWeight = FontWeight.Bold),
            titleSmall = label,
            bodyLarge = body,
            bodyMedium = small,
            bodySmall = small,
            labelLarge = style(size = 18, FontWeight.SemiBold),
            labelMedium = label,
            labelSmall = small,
        )
    }
}
