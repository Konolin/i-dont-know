package com.konolin.idontknow.core.testing

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.konolin.idontknow.core.storage.ProtectedFiles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.setMain
import okio.Path
import okio.Path.Companion.toOkioPath
import org.koin.core.Koin
import org.koin.core.KoinApplication
import java.nio.file.Files
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively

private const val DISK_THREADS = 4
private const val DISK_SECONDS = 10L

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
    screen: @Composable (KoinApplication) -> Unit,
    test: FlowTest.() -> Unit,
) {
    val directory = Files.createTempDirectory("flow-test")
    // ViewModels need a main dispatcher, which the JVM doesn't have.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    // It stays installed afterwards, as a phone's does: work that a closed screen left on another thread still ends
    // by looking for it, and without one it would fail whichever test runs then.
    try {
        FlowTest(directory.toOkioPath(), start, screen).test()
    } finally {
        directory.deleteRecursively()
    }
}

/** Starts and stops the app of one [runFlowTest], always on the same files. */
public class FlowTest internal constructor(
    /** Where the app stores everything. Between two launches a test may damage files here. */
    public val root: Path,
    private val start: (ProtectedFiles) -> KoinApplication,
    private val screen: @Composable (KoinApplication) -> Unit,
) {
    private var backButton = DirectNavigationEventInput()
    private var process: Process? = null

    /** Whether [pressBack] had nothing left to close since the last [launchApp], so the phone would leave the app. */
    public var hasLeftApp: Boolean = false
        private set

    /** Uses the phone's own back button or gesture. */
    public fun pressBack(): Unit = backButton.backCompleted()

    /** Opens another app over this one, which keeps running. */
    public fun leaveApp(): Unit = moveTo(Lifecycle.State.CREATED)

    /** Comes back to the app after [leaveApp]. */
    public fun returnToApp(): Unit = moveTo(Lifecycle.State.RESUMED)

    private fun moveTo(state: Lifecycle.State) {
        checkNotNull(process) { "The app isn't running" }.lifecycle.currentState = state
    }

    /**
     * Starts the app, runs [use] on the screen of a small phone, and ends it as if the process stopped: nothing in
     * memory is kept.
     */
    @OptIn(ExperimentalTestApi::class)
    public fun launchApp(use: suspend ComposeUiTest.(Koin) -> Unit) {
        runComposeUiTest {
            val disk = Executors.newFixedThreadPool(DISK_THREADS)
            val files = ProtectedFiles(root, disk.asCoroutineDispatcher())
            val app = start(files)
            val process = Process(onLeave = { hasLeftApp = true })
            this@FlowTest.process = process
            hasLeftApp = false
            backButton = DirectNavigationEventInput().also(process.navigationEventDispatcher::addInput)
            var isShown by mutableStateOf(true)
            setContent {
                if (isShown) {
                    CompositionLocalProvider(
                        LocalViewModelStoreOwner provides process,
                        LocalNavigationEventDispatcherOwner provides process,
                        LocalLifecycleOwner provides process,
                    ) {
                        Box(Modifier.size(width = 360.dp, height = 640.dp)) { screen(app) }
                    }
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
                // What was still reading ends now, before the files are used or deleted.
                disk.shutdown()
                check(disk.awaitTermination(DISK_SECONDS, TimeUnit.SECONDS)) { "Something still uses the files" }
            }
        }
    }
}

/** What Android gives a screen besides its content. */
private class Process(
    onLeave: () -> Unit,
) : ViewModelStoreOwner,
    NavigationEventDispatcherOwner,
    LifecycleOwner {
    // Not bound to a main thread, which the JVM doesn't have.
    override val lifecycle = LifecycleRegistry.createUnsafe(this).apply { currentState = Lifecycle.State.RESUMED }
    override val viewModelStore = ViewModelStore()
    override val navigationEventDispatcher = NavigationEventDispatcher(onBackCompletedFallback = onLeave)
}
