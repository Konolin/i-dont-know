package com.konolin.idontknow.core.testing

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import com.konolin.idontknow.core.addonapi.Addon
import com.konolin.idontknow.core.addonapi.AddonData
import com.konolin.idontknow.core.addonapi.AddonNavigator
import com.konolin.idontknow.core.addonapi.DeleteResult
import com.konolin.idontknow.core.addonapi.ExportResult
import com.konolin.idontknow.core.addonapi.Exportable
import com.konolin.idontknow.core.addonapi.TodayStatus
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.atStartOfDayIn
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** One addon on empty storage of its own, with what a user would do to it. Each addon writes this for its own tests. */
public interface AddonUnderTest {
    /** The addon itself. */
    public val addon: Addon

    /** The addon's data, built by its real Koin module. The same instance for the whole test, as in the app. */
    public val data: AddonData

    /** Saves a valid made-up record as if the user had made it at [time], and returns its id. */
    public suspend fun addRecord(time: Instant): Uuid

    /** Deletes one record the way the addon's screen does. */
    public suspend fun deleteRecord(id: Uuid)

    /** The ids in the addon's `deleted_record` table (ADR-0023). */
    public suspend fun deletedRecordIds(): Set<Uuid>

    /** The names of all files the addon has now. */
    public fun files(): Set<String>

    /** Closes what the test opened and removes its files. */
    public suspend fun close()
}

/**
 * What the shell counts on for every addon (ADR-0020): subclass it in the addon's `jvmTest`. It checks the promises
 * that lose or leak the user's data when an addon breaks them.
 */
public abstract class AddonContractTests {
    /** Opens the addon on empty storage, reading the time from [clock]. */
    protected abstract fun open(clock: Clock): AddonUnderTest

    @Test
    public fun `every route the addon names has a screen`(): Unit =
        contractTest {
            val screens =
                entryProvider(fallback = { NavEntry(it, contentKey = NO_SCREEN) {} }) {
                    with(addon) { entries(NoNavigation) }
                }

            val routes = listOfNotNull(addon.startRoute, addon.quickAction?.route)

            val withoutScreen = routes.filter { screens(it).contentKey == NO_SCREEN }
            assertEquals(emptyList(), withoutScreen, "Tapping these would crash the app")
        }

    @Test
    public fun `an addon that was never used has nothing to export and creates no file by being asked`(): Unit =
        contractTest {
            assertEquals(Exportable.NOTHING, data.exportable())
            assertEquals(TodayStatus.NotYet, data.today())
            exportedJson()
            assertEquals(emptySet(), files())

            assertEquals(DeleteResult.Deleted, data.deleteAllData())
            assertEquals(emptySet(), files())
        }

    @Test
    public fun `the export holds every record`(): Unit =
        contractTest {
            val ids = listOf(NOW, NOW - 1.hours, NOW - 400.days).map { addRecord(it) }

            assertEquals(Exportable.YES, data.exportable())
            val json = exportedJson()
            assertContains(json, "\"formatVersion\"")
            ids.forEach { assertContains(json, it.toString()) }
        }

    @Test
    public fun `a deleted record leaves the export and keeps only its id`(): Unit =
        contractTest {
            val deleted = addRecord(NOW)
            val kept = addRecord(NOW)

            deleteRecord(deleted)

            val json = exportedJson()
            assertFalse(deleted.toString() in json)
            assertContains(json, kept.toString())
            assertEquals(setOf(deleted), deletedRecordIds())
        }

    @Test
    public fun `with its only record deleted there is nothing to export and nothing done today`(): Unit =
        contractTest {
            deleteRecord(addRecord(NOW))

            assertEquals(Exportable.NOTHING, data.exportable())
            assertEquals(TodayStatus.NotYet, data.today())
        }

    @Test
    public fun `deleting everything leaves no file and can be repeated`(): Unit =
        contractTest {
            deleteRecord(addRecord(NOW))
            addRecord(NOW)
            assertNotEquals(emptySet(), files(), "files() must see the addon's files, or this test proves nothing")

            assertEquals(DeleteResult.Deleted, data.deleteAllData())
            assertEquals(emptySet(), files())
            assertEquals(DeleteResult.Deleted, data.deleteAllData())
            assertEquals(Exportable.NOTHING, data.exportable())
            assertEquals(TodayStatus.NotYet, data.today())
            exportedJson()
            assertEquals(emptySet(), files())
        }

    @Test
    public fun `after deleting everything the addon works again and starts empty`(): Unit =
        contractTest {
            deleteRecord(addRecord(NOW))
            val erased = addRecord(NOW)
            data.deleteAllData()

            val added = addRecord(NOW)

            val json = exportedJson()
            assertFalse(erased.toString() in json)
            assertContains(json, added.toString())
            assertEquals(emptySet(), deletedRecordIds())
        }

    @Test
    public fun `today gives the time of the latest record of today`(): Unit =
        contractTest {
            addRecord(NOW - 1.hours)
            addRecord(NOW)
            addRecord(NOW - 2.hours)

            assertEquals(TodayStatus.Done(latest = NOW), data.today())
        }

    @Test
    public fun `a record of an earlier day doesn't count as done today`(): Unit =
        contractTest {
            // 13 hours before noon is the evening before, less than a day ago.
            addRecord(NOW - 13.hours)

            assertEquals(TodayStatus.NotYet, data.today())
        }

    private suspend fun AddonUnderTest.exportedJson(): String =
        assertIs<ExportResult.Success>(data.export()).json.decodeToString()

    private fun contractTest(test: suspend AddonUnderTest.() -> Unit) {
        runTest {
            val subject = open(FakeClock(NOW))
            try {
                subject.test()
            } finally {
                subject.close()
            }
        }
    }

    private object NoNavigation : AddonNavigator {
        override fun open(route: NavKey) = Unit

        override fun back() = Unit
    }

    private companion object {
        const val NO_SCREEN = "no screen"

        /** Noon on the phone, so that a few hours either way stay on a known side of midnight in any time zone. */
        val NOW = LocalDate(2026, 1, 15).atStartOfDayIn(TimeZoneContext.System.currentTimeZone()) + 12.hours
    }
}
