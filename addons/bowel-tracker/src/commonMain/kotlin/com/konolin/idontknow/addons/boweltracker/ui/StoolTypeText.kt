package com.konolin.idontknow.addons.boweltracker.ui

import com.konolin.idontknow.addons.boweltracker.domain.StoolType
import com.konolin.idontknow.addons.boweltracker.resources.Res
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_1
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_1_gravel
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_1_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_1_looks
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_2
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_2_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_2_looks
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_2_trail_mix
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_3
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_3_baguette
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_3_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_3_looks
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_4
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_4_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_4_looks
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_4_soft_serve
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_5
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_5_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_5_looks
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_5_nuggets
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_6
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_6_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_6_looks
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_6_porridge
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_7
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_7_line
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_7_looks
import com.konolin.idontknow.addons.boweltracker.resources.bowel_type_7_soup
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

/** What a type is called, how it looks in words, what the waiter says about it, and its drawing. */
internal class StoolTypeText(
    val name: StringResource,
    val looks: StringResource,
    val line: StringResource,
    val drawing: DrawableResource,
)

internal val StoolType.texts: StoolTypeText
    get() =
        when (this) {
            StoolType.GRAVEL -> {
                StoolTypeText(
                    Res.string.bowel_type_1,
                    Res.string.bowel_type_1_looks,
                    Res.string.bowel_type_1_line,
                    Res.drawable.bowel_type_1_gravel,
                )
            }

            StoolType.TRAIL_MIX -> {
                StoolTypeText(
                    Res.string.bowel_type_2,
                    Res.string.bowel_type_2_looks,
                    Res.string.bowel_type_2_line,
                    Res.drawable.bowel_type_2_trail_mix,
                )
            }

            StoolType.BAGUETTE -> {
                StoolTypeText(
                    Res.string.bowel_type_3,
                    Res.string.bowel_type_3_looks,
                    Res.string.bowel_type_3_line,
                    Res.drawable.bowel_type_3_baguette,
                )
            }

            StoolType.SOFT_SERVE -> {
                StoolTypeText(
                    Res.string.bowel_type_4,
                    Res.string.bowel_type_4_looks,
                    Res.string.bowel_type_4_line,
                    Res.drawable.bowel_type_4_soft_serve,
                )
            }

            StoolType.NUGGETS -> {
                StoolTypeText(
                    Res.string.bowel_type_5,
                    Res.string.bowel_type_5_looks,
                    Res.string.bowel_type_5_line,
                    Res.drawable.bowel_type_5_nuggets,
                )
            }

            StoolType.PORRIDGE -> {
                StoolTypeText(
                    Res.string.bowel_type_6,
                    Res.string.bowel_type_6_looks,
                    Res.string.bowel_type_6_line,
                    Res.drawable.bowel_type_6_porridge,
                )
            }

            StoolType.SOUP -> {
                StoolTypeText(
                    Res.string.bowel_type_7,
                    Res.string.bowel_type_7_looks,
                    Res.string.bowel_type_7_line,
                    Res.drawable.bowel_type_7_soup,
                )
            }
        }
