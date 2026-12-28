package com.konolin.idontknow

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.konolin.idontknow.resources.Res
import com.konolin.idontknow.resources.app_title
import org.jetbrains.compose.resources.getString
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppTest {
    @Test
    fun `app starts and shows its name from the string resources`() =
        runComposeUiTest {
            setContent { App() }

            onNodeWithText(getString(Res.string.app_title)).assertIsDisplayed()
        }
}
