package com.konolin.idontknow

import co.touchlab.kermit.Logger
import co.touchlab.kermit.StaticConfig
import com.konolin.idontknow.core.addonapi.ExportResult
import com.konolin.idontknow.core.security.ExportCipher
import com.konolin.idontknow.core.security.Passphrase
import com.konolin.idontknow.core.security.securityModule
import com.konolin.idontknow.core.storage.DialogFileSaver
import com.konolin.idontknow.core.storage.ProtectedFiles
import com.konolin.idontknow.core.storage.TemporaryExports
import com.konolin.idontknow.core.testing.FakeAddon
import com.konolin.idontknow.core.testing.FakeClock
import com.konolin.idontknow.core.testing.FakeExportCipher
import com.konolin.idontknow.core.testing.FakeSaveDialog
import com.konolin.idontknow.domain.ExportState
import com.konolin.idontknow.domain.Exporter
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path.Companion.toOkioPath
import okio.SYSTEM
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import java.util.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

/** What the whole app doesn't show on demand: encryption that fails, another time zone and two exports at once. */
@OptIn(ExperimentalCoroutinesApi::class)
class ExporterTest {
    @get:Rule
    val directory = TemporaryFolder()

    private val addon = FakeAddon()
    private val dialog = FakeSaveDialog()
    private val log = Logger(StaticConfig(logWriterList = emptyList()))
    private val passphrase = assertNotNull(Passphrase.of(PASSPHRASE_15))

    private val TestScope.disk get() = StandardTestDispatcher(testScheduler)
    private val TestScope.realCipher
        get() = koinApplication { modules(securityModule(disk), module { single { log } }) }.koin.get<ExportCipher>()

    @Test
    fun `AC-29 the file is named after the addon and the day it is where the phone is`() =
        runTest {
            val before = TimeZone.getDefault()
            // At noon in Greenwich the next day has begun there.
            TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Kiritimati"))
            try {
                val saver = saver()
                launch { exporter(saver, realCipher).export(addon, passphrase, onPrepared = {}) }
                runCurrent()

                val name = dialog.openWith
                // Before the check: an open dialog would keep a failing test waiting for ever.
                dialog.cancel(saver)
                assertEquals("idontknow-fake-addon-1-2026-01-16.export", name)
            } finally {
                TimeZone.setDefault(before)
            }
        }

    @Test
    fun `AC-32 when the encryption fails no save dialog opens and the export has failed`() =
        runTest {
            val exporter = exporter(saver(), FakeExportCipher())
            var isPrepared = false

            exporter.export(addon, passphrase, onPrepared = { isPrepared = true })

            assertEquals(ExportState.Outcome.FAILED, exporter.state.value)
            assertTrue(isPrepared, "the passphrase dialog would stay open")
            assertNull(dialog.openWith)
        }

    @Test
    fun `AC-47 a second export is ignored until the first has ended`() =
        runTest {
            val other = FakeAddon(2)
            val saver = saver()
            val exporter = exporter(saver, realCipher)
            var exportsOfOther = 0
            other.data.onExport = { exportsOfOther++ }

            launch { exporter.export(addon, passphrase, onPrepared = {}) }
            runCurrent()
            launch { exporter.export(other, passphrase, onPrepared = {}) }
            runCurrent()
            val exportsMeanwhile = exportsOfOther
            // Before the checks: an open dialog would keep a failing test waiting for ever.
            dialog.cancel(saver)
            runCurrent()
            dialog.cancel(saver)
            assertEquals(0, exportsMeanwhile)

            launch { exporter.export(other, passphrase, onPrepared = {}) }
            runCurrent()
            dialog.cancel(saver)
            assertEquals(1, exportsOfOther)
        }

    @Test
    fun `AC-47 a second request is ignored while the data is still being read`() =
        runTest {
            val exporting = CompletableDeferred<Unit>()
            var exports = 0
            addon.data.onExport = {
                exports++
                exporting.await()
            }
            val saver = saver()
            val exporter = exporter(saver, realCipher)

            launch { exporter.export(addon, passphrase, onPrepared = {}) }
            runCurrent()
            launch { exporter.export(addon, passphrase, onPrepared = {}) }
            runCurrent()
            val exportsMeanwhile = exports
            // Before the check: whatever waits must be let go, or a failing test waits for ever.
            exporting.complete(Unit)
            runCurrent()
            dialog.cancel(saver)
            runCurrent()
            dialog.cancel(saver)

            assertEquals(1, exportsMeanwhile)
        }

    @Test
    fun `AC-49 a file of exactly 20 MB is saved and one byte more is not`() =
        runTest {
            val saver = saver()
            val cipher = realCipher
            val exporter = exporter(saver, cipher)
            // What the header and the encryption add to the data of this addon, whatever its size.
            val overhead = assertNotNull(cipher.encrypt(addon.id, ByteArray(0), passphrase)).size

            addon.data.exportAnswer = ExportResult.Success(ByteArray(20_000_000 - overhead))
            launch { exporter.export(addon, passphrase, onPrepared = {}) }
            runCurrent()
            val nameAtLimit = dialog.openWith
            val sizeAtLimit = FileSystem.SYSTEM.metadataOrNull(files().exportTemp / "export")?.size
            dialog.cancel(saver)
            runCurrent()

            addon.data.exportAnswer = ExportResult.Success(ByteArray(20_000_001 - overhead))
            launch { exporter.export(addon, passphrase, onPrepared = {}) }
            runCurrent()
            val nameOverLimit = dialog.openWith
            val stateOverLimit = exporter.state.value
            dialog.cancel(saver)

            assertNotNull(nameAtLimit)
            assertEquals(20_000_000L, sizeAtLimit)
            assertNull(nameOverLimit)
            assertEquals(ExportState.Outcome.TOO_LARGE, stateOverLimit)
        }

    @Test
    fun `AC-32 what a failed write leaves of the temporary file is deleted`() =
        runTest {
            // A directory where the file belongs makes the write fail and leaves something behind, like half a file.
            val leftover = files().exportTemp / "export" / "leftover"
            FileSystem.SYSTEM.createDirectories(leftover.parent!!)
            FileSystem.SYSTEM.write(leftover) { writeUtf8("x") }
            val exporter = exporter(saver(), realCipher)

            exporter.export(addon, passphrase, onPrepared = {})

            assertEquals(ExportState.Outcome.FAILED, exporter.state.value)
            assertFalse(FileSystem.SYSTEM.exists(files().exportTemp / "export"))
        }

    private fun TestScope.saver() = DialogFileSaver(files(), log).also { it.attach(dialog) }

    private fun TestScope.exporter(
        saver: DialogFileSaver,
        cipher: ExportCipher,
    ) = Exporter(
        data = { (it as FakeAddon).data },
        cipher = cipher,
        temporary = TemporaryExports(files(), log),
        saver = saver,
        clock = FakeClock(Instant.parse("2026-01-15T12:00:00Z")),
        log = log,
    )

    private fun TestScope.files() = ProtectedFiles(directory.root.toOkioPath(), disk)
}
