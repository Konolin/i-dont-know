package com.konolin.idontknow.core.testing

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.logging.loggingModule
import com.konolin.idontknow.core.storage.AddedAddons
import com.konolin.idontknow.core.storage.AddedAddonsRepository
import com.konolin.idontknow.core.storage.storageModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.dsl.koinApplication
import kotlin.test.Test
import kotlin.test.assertNotSame

/** [runFlowTest] on a tiny app of its own, because every journey test relies on it. */
@OptIn(ExperimentalTestApi::class)
class FlowTestTest {
    @Test
    fun `what a tap stored is on the screen after a restart that keeps nothing in memory`() {
        lateinit var firstStart: AddedAddonsRepository
        flowTest {
            launchApp { app ->
                firstStart = app.get()
                waitUntilExactlyOneExists(hasText("Added: 0"), WAIT)
                onNodeWithText("Add").performClick()
                waitUntilExactlyOneExists(hasText("Added: 1"), WAIT)
            }

            launchApp { app ->
                assertNotSame(firstStart, app.get())
                waitUntilExactlyOneExists(hasText("Added: 1"), WAIT)
            }
        }
    }

    @Test
    fun `every test starts with empty storage`() =
        repeat(2) {
            flowTest {
                launchApp {
                    waitUntilExactlyOneExists(hasText("Added: 0"), WAIT)
                    onNodeWithText("Add").performClick()
                    waitUntilExactlyOneExists(hasText("Added: 1"), WAIT)
                }
            }
        }

    private fun flowTest(test: FlowTest.() -> Unit) =
        runFlowTest(
            start = { files ->
                koinApplication { modules(loggingModule(emptyList()), storageModule(files, Dispatchers.IO)) }
            },
            screen = { koin -> CounterScreen(koin.get()) },
            test = test,
        )

    private companion object {
        const val WAIT = 5_000L
    }
}

@Composable
private fun CounterScreen(repository: AddedAddonsRepository) {
    val addons by repository.addons.collectAsState(null)
    val scope = rememberCoroutineScope()
    Column {
        Text("Added: ${(addons as? AddedAddons.Loaded)?.ids?.size}")
        Button(onClick = { scope.launch { repository.add(AddonId("fake-addon-1")) } }) { Text("Add") }
    }
}
