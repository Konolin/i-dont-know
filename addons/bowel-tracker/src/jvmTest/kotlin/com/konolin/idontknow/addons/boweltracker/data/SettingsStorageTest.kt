package com.konolin.idontknow.addons.boweltracker.data

import androidx.room3.useReaderConnection
import com.konolin.idontknow.addons.boweltracker.BowelTrackerUnderTest
import com.konolin.idontknow.addons.boweltracker.domain.BowelSettings
import com.konolin.idontknow.addons.boweltracker.domain.Currency
import com.konolin.idontknow.addons.boweltracker.domain.Duck
import com.konolin.idontknow.addons.boweltracker.domain.HoursPerDay
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.PayAmount
import com.konolin.idontknow.addons.boweltracker.domain.PayPeriod
import com.konolin.idontknow.addons.boweltracker.domain.PaySettings
import com.konolin.idontknow.core.addonapi.Exportable
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds

class SettingsStorageTest {
    private val defaults =
        BowelSettings(
            duck = null,
            pay = PaySettings(amount = null, currency = Currency.EUR, period = PayPeriod.HOUR, hoursPerDay = hours(8)),
            guessMinutes = true,
        )

    @Test
    fun `AC-99 before anything is changed the settings are the defaults and no file is made`() =
        storageTest {
            assertEquals(defaults, stored())
            assertEquals(emptySet(), files())
        }

    @Test
    fun `AC-42 a change that changes nothing stores no row and leaves nothing to export`() =
        storageTest {
            assertNull(settings.change { it })
            assertNull(settings.change { it.copy(guessMinutes = true) })

            assertNull(database.read(null) { it.settings().find() })
            assertEquals(Exportable.NOTHING, data.exportable())
        }

    @Test
    fun `AC-42 every setting is stored and a changed setting alone can be exported`() =
        storageTest {
            val changed =
                BowelSettings(
                    duck = Duck.NIGHT_OWL,
                    pay =
                        PaySettings(
                            amount = PayAmount.ofHundredths(350_000),
                            currency = Currency.RON,
                            period = PayPeriod.MONTH,
                            hoursPerDay = hours(6),
                        ),
                    guessMinutes = false,
                )

            assertNull(settings.change { changed })

            assertEquals(changed, stored())
            assertEquals(Exportable.YES, data.exportable())
        }

    @Test
    fun `several changes keep one row with its id and creation time`() =
        storageTest {
            assertNull(settings.change { it.copy(guessMinutes = false) })
            val first = row()
            clock.time = NOW + 1.hours

            assertNull(settings.change { it.copy(duck = Duck.KING) })

            assertEquals(1, rowCount())
            assertEquals(first.copy(duck = "KING", updatedAt = NOW + 1.hours), row())
            assertEquals(NOW, row().createdAt)
            assertEquals(BowelSettings(duck = Duck.KING, guessMinutes = false), stored())
        }

    @Test
    fun `updatedAt of the settings never goes back`() =
        storageTest {
            assertNull(settings.change { it.copy(guessMinutes = false) })
            clock.time = NOW - 1.hours

            assertNull(settings.change { it.copy(guessMinutes = true) })
            assertEquals(NOW + 1.milliseconds, row().updatedAt)
            assertNull(settings.change { it.copy(guessMinutes = false) })
            assertEquals(NOW + 2.milliseconds, row().updatedAt)
        }

    @Test
    fun `a change that changes nothing doesn't move updatedAt`() =
        storageTest {
            assertNull(settings.change { it.copy(guessMinutes = false) })
            clock.time = NOW + 1.hours

            assertNull(settings.change { it })

            assertEquals(NOW, row().updatedAt)
        }

    private fun hours(value: Int) = checkNotNull(HoursPerDay.of(value))

    private suspend fun BowelTrackerUnderTest.stored(): BowelSettings =
        (settings.settings.first() as Outcome.Success).value

    private suspend fun BowelTrackerUnderTest.row(): BowelSettingsEntity =
        checkNotNull(database.read(null) { it.settings().find() })

    private suspend fun BowelTrackerUnderTest.rowCount(): Int {
        var count = 0
        database.read(Unit) { rows ->
            rows.useReaderConnection { connection ->
                connection.usePrepared("SELECT COUNT(*) FROM bowel_settings") {
                    it.step()
                    count = it.getLong(0).toInt()
                }
            }
        }
        return count
    }
}
