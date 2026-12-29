package com.konolin.idontknow.addons.leavinghome.ui.form

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.konolin.idontknow.addons.leavinghome.resources.Res
import com.konolin.idontknow.addons.leavinghome.resources.leaving_temp_less
import com.konolin.idontknow.addons.leavinghome.resources.leaving_temp_more
import com.konolin.idontknow.core.ui.AppTheme
import org.jetbrains.compose.resources.getString
import kotlin.test.Test

/** A screen 320 dp wide, less the form's margins. */
private val NARROW = 280.dp

@OptIn(ExperimentalTestApi::class)
class NarrowScreenTest {
    @Test
    fun `AC-126 both temperature buttons keep their size on a narrow screen`() =
        runComposeUiTest {
            setContent { AppTheme { Box(Modifier.width(NARROW)) { TemperaturePicker(18) {} } } }

            listOf(Res.string.leaving_temp_less, Res.string.leaving_temp_more).forEach {
                val button = onNode(hasContentDescription(getString(it)) and hasClickAction())
                button.assertWidthIsAtLeast(48.dp)
                button.assertHeightIsAtLeast(48.dp)
            }
        }
}
