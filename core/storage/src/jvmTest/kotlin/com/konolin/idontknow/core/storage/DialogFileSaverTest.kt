package com.konolin.idontknow.core.storage

import app.cash.turbine.test
import co.touchlab.kermit.Logger
import co.touchlab.kermit.StaticConfig
import com.konolin.idontknow.core.testing.FakePickedPlace
import com.konolin.idontknow.core.testing.FakeSaveDialog
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.ForwardingSink
import okio.IOException
import okio.Path
import okio.Path.Companion.toOkioPath
import okio.SYSTEM
import okio.Sink
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import kotlin.coroutines.CoroutineContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class DialogFileSaverTest {
    @get:Rule
    val directory = TemporaryFolder()

    private val root get() = directory.root.toOkioPath()
    private val file get() = root / "export"
    private val target get() = root / "picked"
    private val dialog = FakeSaveDialog()

    @Test
    fun `a longer file at the picked place is replaced as a whole`() =
        saverTest { saver ->
            write(target, "x".repeat(100_000))
            write(file, "Test export 1")
            val result = async { saver.save(file, "test-1.export") }
            runCurrent()
            assertEquals("test-1.export", dialog.openWith)

            dialog.pick(saver, FakePickedPlace(target))

            assertEquals(FileSaveResult.SAVED, result.await())
            assertEquals("Test export 1", read(target))
            assertEquals("Test export 1", read(file))
        }

    @Test
    fun `closing the dialog saves nothing and the next save works`() =
        saverTest { saver ->
            write(file, "Test export 1")
            val first = async { saver.save(file, "test-1.export") }
            runCurrent()
            dialog.cancel(saver)
            assertEquals(FileSaveResult.CANCELLED, first.await())

            val second = async { saver.save(file, "test-1.export") }
            runCurrent()
            dialog.pick(saver, FakePickedPlace(target))
            assertEquals(FileSaveResult.SAVED, second.await())
        }

    @Test
    fun `when the disk is full halfway no incomplete file is left`() =
        saverTest { saver ->
            write(file, "x".repeat(100_000))
            val result = async { saver.save(file, "test-1.export") }
            runCurrent()

            dialog.pick(saver, FakePickedPlace(target, space = 50_000))

            assertEquals(FileSaveResult.FAILED, result.await())
            assertFalse(FileSystem.SYSTEM.exists(target))
        }

    @Test
    fun `when the file is gone the empty one at the picked place goes too`() =
        saverTest { saver ->
            val result = async { saver.save(file, "test-1.export") }
            runCurrent()
            // Android's dialog creates the file before it answers.
            write(target, "")

            dialog.pick(saver, FakePickedPlace(target))

            assertEquals(FileSaveResult.FAILED, result.await())
            assertFalse(FileSystem.SYSTEM.exists(target))
        }

    @Test
    fun `an older backup stays when there is nothing to replace it with`() =
        saverTest { saver ->
            write(target, "Test export 0")
            val result = async { saver.save(file, "test-1.export") }
            runCurrent()

            dialog.pick(saver, FakePickedPlace(target))

            assertEquals(FileSaveResult.FAILED, result.await())
            assertEquals("Test export 0", read(target))
        }

    @Test
    fun `an older backup stays when its place can't be opened`() =
        saverTest { saver ->
            write(target, "Test export 0")
            write(file, "Test export 1")
            val result = async { saver.save(file, "test-1.export") }
            runCurrent()

            val offline =
                object : PickedPlace by FakePickedPlace(target) {
                    override fun write(): Sink = throw IOException("offline")
                }
            dialog.pick(saver, offline)

            assertEquals(FileSaveResult.FAILED, result.await())
            assertEquals("Test export 0", read(target))
        }

    @Test
    fun `a file that has another size than at the start isn't saved`() =
        saverTest { saver ->
            write(file, "Test export 1")
            val result = async { saver.save(file, "test-1.export") }
            runCurrent()

            val shortening =
                object : PickedPlace by FakePickedPlace(target) {
                    override fun write(): Sink {
                        write(file, "Test")
                        return FileSystem.SYSTEM.sink(target)
                    }
                }
            dialog.pick(saver, shortening)

            assertEquals(FileSaveResult.FAILED, result.await())
            assertFalse(FileSystem.SYSTEM.exists(target))
        }

    @Test
    fun `a place picked in the moment the save is given up is reported as lost`() =
        saverTest { saver ->
            write(file, "Test export 1")
            val save = launch { saver.save(file, "test-1.export") }
            runCurrent()
            write(target, "")

            dialog.pick(saver, FakePickedPlace(target))
            save.cancelAndJoin()

            saver.lostSaves.test {
                awaitItem()
                assertFalse(FileSystem.SYSTEM.exists(target))
                cancel()
            }
        }

    @Test
    fun `a place picked right after the save is given up is reported as lost`() =
        saverTest { saver ->
            write(file, "Test export 1")
            val save = launch { saver.save(file, "test-1.export") }
            runCurrent()
            write(target, "")

            // The save has not noticed it yet when the answer arrives.
            save.cancel()
            dialog.pick(saver, FakePickedPlace(target))
            save.join()

            saver.lostSaves.test {
                awaitItem()
                assertFalse(FileSystem.SYSTEM.exists(target))
                cancel()
            }
        }

    @Test
    fun `an older backup picked for a save of an earlier run stays`() =
        saverTest { saver ->
            write(target, "Test export 0")

            dialog.pick(saver, FakePickedPlace(target))

            saver.lostSaves.test {
                awaitItem()
                assertEquals("Test export 0", read(target))
                cancel()
            }
        }

    @Test
    fun `on a phone without a save dialog the save fails`() =
        saverTest { saver ->
            write(file, "Test export 1")
            dialog.exists = false
            assertEquals(FileSaveResult.FAILED, saver.save(file, "test-1.export"))
        }

    @Test
    fun `while the app isn't visible the dialog waits, and opens when the user comes back`() =
        saverTest { saver ->
            write(file, "Test export 1")
            saver.detach(dialog)
            val save = async { saver.save(file, "test-1.export") }
            runCurrent()
            assertNull(dialog.openWith)

            saver.attach(dialog)
            runCurrent()
            assertEquals("test-1.export", dialog.openWith)
            dialog.pick(saver, FakePickedPlace(target))
            assertEquals(FileSaveResult.SAVED, save.await())
        }

    @Test
    fun `the empty file of a save of an earlier run is deleted and reported once somebody asks`() =
        saverTest { saver ->
            write(target, "")

            dialog.pick(saver, FakePickedPlace(target))

            saver.lostSaves.test {
                awaitItem()
                assertFalse(FileSystem.SYSTEM.exists(target))
                expectNoEvents()
                cancel()
            }
        }

    @Test
    fun `of two places picked for no save neither keeps an empty file`() =
        saverTest { saver ->
            val second = root / "picked-2"
            write(target, "")
            write(second, "")

            dialog.pick(saver, FakePickedPlace(target))
            dialog.pick(saver, FakePickedPlace(second))

            saver.lostSaves.test {
                awaitItem()
                awaitItem()
                assertFalse(FileSystem.SYSTEM.exists(target))
                assertFalse(FileSystem.SYSTEM.exists(second))
                cancel()
            }
        }

    @Test
    fun `a dialog closed after a restart is nothing to report`() =
        saverTest { saver ->
            dialog.cancel(saver)

            saver.lostSaves.test {
                // An event would have to pass the disk's dispatcher first.
                runCurrent()
                expectNoEvents()
                cancel()
            }
        }

    @Test
    fun `a place picked after the save was given up is reported as lost`() =
        saverTest { saver ->
            write(file, "Test export 1")
            val save = launch { saver.save(file, "test-1.export") }
            runCurrent()
            save.cancelAndJoin()
            write(target, "")

            dialog.pick(saver, FakePickedPlace(target))

            saver.lostSaves.test {
                awaitItem()
                assertFalse(FileSystem.SYSTEM.exists(target))
                cancel()
            }
        }

    @Test
    fun `turning the phone while the dialog is open doesn't end the save`() =
        saverTest { saver ->
            write(file, "Test export 1")
            val save = async { saver.save(file, "test-1.export") }
            runCurrent()

            saver.detach(dialog)
            saver.attach(FakeSaveDialog())
            dialog.pick(saver, FakePickedPlace(target))

            assertEquals(FileSaveResult.SAVED, save.await())
        }

    @Test
    fun `closing the app with the dialog open ends the save`() =
        saverTest { saver ->
            write(file, "Test export 1")
            val save = async { saver.save(file, "test-1.export") }
            runCurrent()

            // Android closes the screen, and no answer comes.
            saver.detach(dialog)
            saver.onPicked(null)

            assertEquals(FileSaveResult.CANCELLED, save.await())
        }

    @Test
    fun `turning the phone keeps the dialog of the new screen`() =
        saverTest { saver ->
            write(file, "Test export 1")
            val newDialog = FakeSaveDialog()
            saver.attach(newDialog)
            saver.detach(dialog)

            val save = launch { saver.save(file, "test-1.export") }
            runCurrent()

            assertNull(dialog.openWith)
            assertEquals("test-1.export", newDialog.openWith)
            save.cancelAndJoin()
        }

    @Test
    fun `AC-32 an incomplete file that can't be deleted still ends in a failed save`() =
        saverTest { saver ->
            write(file, "x".repeat(100_000))
            val result = async { saver.save(file, "test-1.export") }
            runCurrent()

            val full = FakePickedPlace(target, space = 50_000)
            val undeletable =
                object : PickedPlace by full {
                    override fun delete(): Unit = throw IOException("not deleted")
                }
            dialog.pick(saver, undeletable)

            assertEquals(FileSaveResult.FAILED, result.await())
        }

    @Test
    fun `AC-32 when the place fails only on closing no file is left`() =
        saverTest { saver ->
            write(file, "Test export 1")
            val result = async { saver.save(file, "test-1.export") }
            runCurrent()

            // A cloud drive may refuse only once the file is closed.
            val refusingAtTheEnd =
                object : PickedPlace by FakePickedPlace(target) {
                    override fun write(): Sink =
                        object : ForwardingSink(FileSystem.SYSTEM.sink(target)) {
                            override fun close() {
                                super.close()
                                throw IOException("not uploaded")
                            }
                        }
                }
            dialog.pick(saver, refusingAtTheEnd)

            assertEquals(FileSaveResult.FAILED, result.await())
            assertFalse(FileSystem.SYSTEM.exists(target))
        }

    @Test
    fun `AC-30 a save given up after the place was picked still writes the whole file`() =
        runTest {
            // The disk does nothing until told to, so that the copy can be held back.
            val disk = HeldDispatcher()
            val saver = saver(ProtectedFiles(root, disk))
            write(file, "Test export 1")
            val save = launch { saver.save(file, "test-1.export") }
            runCurrent()
            write(target, "")
            dialog.pick(saver, FakePickedPlace(target))
            runCurrent()

            save.cancel()
            disk.run()
            save.join()

            assertEquals("Test export 1", read(target))
        }

    @Test
    fun `a second save opens its dialog only after the first has its answer`() =
        saverTest { saver ->
            write(file, "Test export 1")
            val first = async { saver.save(file, "test-1.export") }
            val second = async { saver.save(file, "test-2.export") }
            runCurrent()
            assertEquals("test-1.export", dialog.openWith)

            dialog.pick(saver, FakePickedPlace(target))
            assertEquals(FileSaveResult.SAVED, first.await())
            runCurrent()
            assertEquals("test-2.export", dialog.openWith)

            dialog.cancel(saver)
            assertEquals(FileSaveResult.CANCELLED, second.await())
        }

    private class HeldDispatcher : CoroutineDispatcher() {
        private val held = mutableListOf<Runnable>()

        override fun dispatch(
            context: CoroutineContext,
            block: Runnable,
        ) {
            held += block
        }

        fun run() {
            while (held.isNotEmpty()) held.removeFirst().run()
        }
    }

    private fun saverTest(test: suspend TestScope.(DialogFileSaver) -> Unit) =
        runTest {
            test(saver(ProtectedFiles(root, StandardTestDispatcher(testScheduler))))
        }

    private fun saver(files: ProtectedFiles) =
        DialogFileSaver(files, Logger(StaticConfig(logWriterList = emptyList()))).also { it.attach(dialog) }

    private fun write(
        path: Path,
        text: String,
    ) = FileSystem.SYSTEM.write(path) { writeUtf8(text) }

    private fun read(path: Path) = FileSystem.SYSTEM.read(path) { readUtf8() }
}
