package com.konolin.idontknow.core.testing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.konolin.idontknow.core.storage.ProtectedFiles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okio.Path
import okio.Path.Companion.toOkioPath
import org.koin.core.Koin
import org.koin.core.KoinApplication
import java.nio.file.Files
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively

/**
 * Tests one user journey on the real parts of the app: its Koin modules, storage and screens, on files in a temporary
 * directory (DEC-0013). [start] builds the app the way a cold start does, and [screen] shows it.
 *
 * Tap and type in one [FlowTest.launchApp], and check what the user sees in the next one: that proves it was stored.
 * Storage works on real threads, so wait with `waitUntilExactlyOneExists(hasText(…))` instead of expecting it at once.
 */
@OptIn(ExperimentalCoroutinesApi::class, ExperimentalPathApi::class)
public fun runFlowTest(
    start: (ProtectedFiles) -> KoinApplication,
    screen: @Composable (Koin) -> Unit,
    test: FlowTest.() -> Unit,
) {
    val directory = Files.createTempDirectory("flow-test")
    // ViewModels need a main dispatcher, which the JVM doesn't have.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    try {
        FlowTest(directory.toOkioPath(), start, screen).test()
    } finally {
        Dispatchers.resetMain()
        directory.deleteRecursively()
    }
}

/** Starts and stops the app of one [runFlowTest], always on the same files. */
public class FlowTest internal constructor(
    /** Where the app stores everything. Between two launches a test may damage files here. */
    public val root: Path,
    private val start: (ProtectedFiles) -> KoinApplication,
    private val screen: @Composable (Koin) -> Unit,
) {
    /** Starts the app, runs [use] on its screen, and ends it as if the process stopped: nothing in memory is kept. */
    @OptIn(ExperimentalTestApi::class)
    public fun launchApp(use: suspend ComposeUiTest.(Koin) -> Unit) {
        runComposeUiTest {
            val files = ProtectedFiles(root, Dispatchers.IO)
            val app = start(files)
            val process =
                object : ViewModelStoreOwner {
                    override val viewModelStore = ViewModelStore()
                }
            var isShown by mutableStateOf(true)
            setContent {
                if (isShown) {
                    CompositionLocalProvider(LocalViewModelStoreOwner provides process) { screen(app.koin) }
                }
            }
            try {
                use(app.koin)
            } finally {
                // First everything that reads, then the files: a screen that is still there would open them again.
                isShown = false
                waitForIdle()
                process.viewModelStore.clear()
                files.close()
                app.close()
            }
        }
    }
}
