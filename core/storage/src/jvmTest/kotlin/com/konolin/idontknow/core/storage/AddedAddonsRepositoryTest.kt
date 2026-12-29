package com.konolin.idontknow.core.storage

import app.cash.turbine.test
import co.touchlab.kermit.Logger
import com.konolin.idontknow.core.addonapi.AddonId
import com.konolin.idontknow.core.logging.loggingModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path.Companion.toOkioPath
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import org.koin.dsl.koinApplication
import kotlin.test.Test
import kotlin.test.assertEquals

class AddedAddonsRepositoryTest {
    @get:Rule
    val directory = TemporaryFolder()

    private val file get() = directory.root.toOkioPath() / "added-addons.json"

    @Test
    fun `AC-23 added addons keep their order across restarts`() {
        startApp { addons ->
            assertEquals(AddedAddons.Loaded(emptyList()), addons.addons.first())
            listOf("meals", "bowel-tracker", "accounting").forEach {
                assertEquals(SaveResult.SAVED, addons.add(AddonId(it)))
            }
        }

        startApp { addons ->
            assertEquals(AddedAddons.Loaded(listOf("meals", "bowel-tracker", "accounting")), addons.addons.first())
            assertEquals(SaveResult.SAVED, addons.remove(AddonId("bowel-tracker")))
            addons.add(AddonId("bowel-tracker"))
        }

        startApp { addons ->
            assertEquals(AddedAddons.Loaded(listOf("meals", "accounting", "bowel-tracker")), addons.addons.first())
        }
    }

    @Test
    fun `adding an addon twice keeps one entry in its place`() =
        startApp { addons ->
            addons.add(AddonId("meals"))
            addons.add(AddonId("accounting"))
            addons.add(AddonId("meals"))

            assertEquals(AddedAddons.Loaded(listOf("meals", "accounting")), addons.addons.first())
        }

    @Test
    fun `AC-24 an id this version doesn't know stays in the list when others change`() {
        write("""["from-a-later-version","meals"]""")

        startApp { addons ->
            addons.add(AddonId("accounting"))
            addons.remove(AddonId("meals"))

            assertEquals(AddedAddons.Loaded(listOf("from-a-later-version", "accounting")), addons.addons.first())
        }
    }

    @Test
    fun `AC-59 a move swaps an addon with the next shown one and the ids between them stay`() {
        val shown = listOf("meals", "accounting", "bowel-tracker").map(::AddonId)
        write("""["meals","later-1","later-2","accounting","bowel-tracker"]""")

        startApp { addons ->
            assertEquals(SaveResult.SAVED, addons.move(AddonId("accounting"), MoveDirection.EARLIER, shown))
            assertEquals(
                AddedAddons.Loaded(listOf("accounting", "later-1", "later-2", "meals", "bowel-tracker")),
                addons.addons.first(),
            )

            addons.move(AddonId("meals"), MoveDirection.LATER, shown)
            assertEquals(
                AddedAddons.Loaded(listOf("accounting", "later-1", "later-2", "bowel-tracker", "meals")),
                addons.addons.first(),
            )
        }
    }

    @Test
    fun `AC-59 a move without a shown addon in that direction changes nothing`() {
        val shown = listOf("meals", "accounting", "not-added").map(::AddonId)
        val stored = listOf("later-1", "meals", "accounting", "later-2")
        write("""["later-1","meals","accounting","later-2"]""")

        startApp { addons ->
            addons.move(AddonId("meals"), MoveDirection.EARLIER, shown)
            addons.move(AddonId("accounting"), MoveDirection.LATER, shown)
            addons.move(AddonId("not-added"), MoveDirection.LATER, shown)

            assertEquals(AddedAddons.Loaded(stored), addons.addons.first())
        }
    }

    @Test
    fun `AC-44 a damaged list is reported as corrupt until an addon is added again`() {
        listOf("""["meals",""", "", "null", """{"ids":["meals"]}""", "\u0000\u0000").forEach { damaged ->
            write(damaged)
            startApp { addons ->
                assertEquals(AddedAddons.Corrupt, addons.addons.first(), "content: $damaged")
                addons.remove(AddonId("meals"))
                addons.move(AddonId("meals"), MoveDirection.LATER, shown = listOf(AddonId("accounting")))
                assertEquals(AddedAddons.Corrupt, addons.addons.first(), "after a change: $damaged")
            }
        }

        startApp { addons ->
            assertEquals(SaveResult.SAVED, addons.add(AddonId("meals")))
            assertEquals(AddedAddons.Loaded(listOf("meals")), addons.addons.first())
        }
        startApp { addons -> assertEquals(AddedAddons.Loaded(listOf("meals")), addons.addons.first()) }
    }

    @Test
    fun `AC-44 a list that can't be read is unavailable and never overwritten and works again later`() {
        write("""["meals"]""")
        startApp { addons ->
            // Reading a directory fails the way a locked file does: an I/O error, not damaged content.
            val hidden = file.parent!! / "hidden"
            FileSystem.SYSTEM.atomicMove(file, hidden)
            FileSystem.SYSTEM.createDirectories(file)

            assertEquals(AddedAddons.Unavailable, addons.addons.first())
            assertEquals(SaveResult.FAILED, addons.add(AddonId("accounting")))

            FileSystem.SYSTEM.delete(file)
            FileSystem.SYSTEM.atomicMove(hidden, file)
            assertEquals(AddedAddons.Loaded(listOf("meals")), addons.addons.first())
        }
    }

    @Test
    fun `AC-45 when saving fails the stored list stays as it was`() {
        write("""["meals"]""")
        startApp { addons ->
            addons.addons.test {
                assertEquals(AddedAddons.Loaded(listOf("meals")), awaitItem())
                blockWrites()

                assertEquals(SaveResult.FAILED, addons.add(AddonId("accounting")))
                assertEquals(SaveResult.FAILED, addons.remove(AddonId("meals")))

                expectNoEvents()
                cancel()
            }
            assertEquals(AddedAddons.Loaded(listOf("meals")), addons.addons.first())
        }
        assertEquals("""["meals"]""", FileSystem.SYSTEM.read(file) { readUtf8() })
    }

    /** DataStore writes to a temporary file first. A directory in its place refuses that, like a full disk. */
    private fun blockWrites() {
        FileSystem.SYSTEM.createDirectories(file.parent!! / "added-addons.json.tmp" / "in-the-way")
    }

    private fun write(content: String) {
        FileSystem.SYSTEM.write(file) { writeUtf8(content) }
    }

    private fun startApp(test: suspend TestScope.(AddedAddonsRepository) -> Unit) =
        runTest {
            val files = ProtectedFiles(directory.root.toOkioPath(), Dispatchers.IO)
            val log = koinApplication { modules(loggingModule(emptyList())) }.koin.get<Logger>()
            try {
                test(AddedAddonsRepository(files, log))
            } finally {
                files.close()
            }
        }
}
