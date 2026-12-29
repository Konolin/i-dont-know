package com.konolin.idontknow.addons.boweltracker.data

import com.konolin.idontknow.addons.boweltracker.BowelTrackerUnderTest
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettings
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.EntryDescription
import com.konolin.idontknow.addons.boweltracker.domain.EntryDraft
import com.konolin.idontknow.addons.boweltracker.domain.EntryKind
import com.konolin.idontknow.addons.boweltracker.domain.EntryLocation
import com.konolin.idontknow.addons.boweltracker.domain.Minutes
import com.konolin.idontknow.addons.boweltracker.domain.PayAmount
import com.konolin.idontknow.addons.boweltracker.domain.PayPeriod
import com.konolin.idontknow.addons.boweltracker.domain.PaySettings
import com.konolin.idontknow.addons.boweltracker.domain.StoolType
import com.konolin.idontknow.core.addonapi.DeleteResult
import com.konolin.idontknow.core.addonapi.ExportResult
import com.konolin.idontknow.core.addonapi.Exportable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

private const val EMPTY_EXPORT = """{"formatVersion":1,"settings":null,"places":[],"entries":[]}"""

class ExportStorageTest {
    @Test
    fun `AC-42 the export has the format of the plan`() =
        storageTest {
            assertNull(
                settings.change {
                    BowelSettings(
                        duck = Duck.NIGHT_OWL,
                        pay = PaySettings(amount = PayAmount.ofHundredths(350_000), period = PayPeriod.MONTH),
                        guessMinutes = true,
                    )
                },
            )
            val settingsId = checkNotNull(database.read(null) { it.settings().find() }).id
            val gym = addPlace("Gym")
            val atWork =
                addEntry(
                    EntryDraft(
                        occurredAt = NOW - 1.hours,
                        rating = rating(7),
                        kinds = setOf(EntryKind.LONG, EntryKind.HARD),
                        stoolType = StoolType.BAGUETTE,
                        minutes = Minutes.of(19),
                        place = AT_WORK,
                    ),
                )
            val atGym =
                addEntry(
                    EntryDraft(
                        occurredAt = NOW - 2.hours,
                        rating = rating(0),
                        place = gym,
                        location = EntryLocation.of(10.5, 20.25, 5.0),
                        description = checkNotNull(EntryDescription.of("Test note")),
                    ),
                )
            // So that updatedAt differs from createdAt.
            clock.time = NOW + 1.minutes
            assertNull(places.rename(gym.id, placeName("Test gym"), BUILT_IN_NAMES))

            assertEquals(
                """{"formatVersion":1,""" +
                    """"settings":{"id":"$settingsId","duck":"NIGHT_OWL","payAmountHundredths":350000,""" +
                    """"payCurrency":"EUR","payPeriod":"MONTH","hoursPerDay":8,"guessMinutes":true,""" +
                    """"createdAt":1796637600000,"updatedAt":1796637600000},""" +
                    """"places":[{"id":"${gym.id}","name":"Test gym",""" +
                    """"createdAt":1796637600000,"updatedAt":1796637660000}],""" +
                    """"entries":[{"id":"$atWork","occurredAt":1796634000000,"timeZoneId":"Europe/Berlin",""" +
                    """"ratingHalfPoints":7,"kinds":["HARD","LONG"],"stoolType":3,"minutes":19,"tag":"WORK",""" +
                    """"placeId":null,"payPerHourTenThousandths":201923,"payCurrency":"EUR",""" +
                    """"latitude":null,"longitude":null,"accuracyMeters":null,"description":"",""" +
                    """"createdAt":1796637600000,"updatedAt":1796637600000},""" +
                    """{"id":"$atGym","occurredAt":1796630400000,"timeZoneId":"Europe/Berlin",""" +
                    """"ratingHalfPoints":0,"kinds":[],"stoolType":null,"minutes":null,"tag":null,""" +
                    """"placeId":"${gym.id}","payPerHourTenThousandths":null,"payCurrency":null,""" +
                    """"latitude":10.5,"longitude":20.25,"accuracyMeters":5.0,"description":"Test note",""" +
                    """"createdAt":1796637600000,"updatedAt":1796637600000}]}""",
                exported(),
            )
        }

    @Test
    fun `AC-42 with nothing stored the export has every key and no file is made`() =
        storageTest {
            assertEquals(EMPTY_EXPORT, exported())
            assertEquals(Exportable.NOTHING, data.exportable())
            assertEquals(emptySet(), files())
        }

    @Test
    fun `AC-42 a place alone can be exported`() =
        storageTest {
            val gym = addPlace("Test gym")

            assertEquals(Exportable.YES, data.exportable())
            assertEquals(
                """{"formatVersion":1,"settings":null,"places":[{"id":"${gym.id}","name":"Test gym",""" +
                    """"createdAt":1796637600000,"updatedAt":1796637600000}],"entries":[]}""",
                exported(),
            )
        }

    @Test
    fun `AC-42 once the last entry and place are deleted there is nothing to export`() =
        storageTest {
            val gym = addPlace("Test gym")
            val id = addEntry()

            assertNull(entries.delete(id))
            assertNull(places.delete(gym.id))

            assertEquals(Exportable.NOTHING, data.exportable())
            assertEquals(EMPTY_EXPORT, exported())
        }

    @Test
    fun `AC-43 deleting everything removes entries, places, settings and every file, and the addon starts empty`() =
        storageTest {
            assertNull(settings.change { it.copy(guessMinutes = false) })
            val gym = addPlace("Test gym")
            val gone = addEntry()
            assertNull(entries.delete(gone))
            addEntry(draft(place = gym))

            assertEquals(DeleteResult.Deleted, data.deleteAllData())

            assertEquals(emptySet(), files())
            assertEquals(EMPTY_EXPORT, exported())

            val added = addEntry()
            assertEquals(listOf(added), listed().map { it.id })
            assertEquals(emptyList(), listedPlaces())
            assertEquals(emptyList(), deletedRecords())
            assertNull(database.read(null) { it.settings().find() })
        }

    private suspend fun BowelTrackerUnderTest.exported(): String =
        assertIs<ExportResult.Success>(data.export()).json.decodeToString()
}
