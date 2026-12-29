package com.konolin.idontknow.addons.boweltracker.ui.place

import com.konolin.idontknow.addons.boweltracker.domain.BowelTrackerError
import com.konolin.idontknow.addons.boweltracker.domain.Outcome
import com.konolin.idontknow.addons.boweltracker.domain.Place
import com.konolin.idontknow.addons.boweltracker.domain.PlaceName
import com.konolin.idontknow.addons.boweltracker.domain.PlaceRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

/** A write that is still running when its dialog is closed, which a screen test can't bring about. */
@OptIn(ExperimentalCoroutinesApi::class)
class PlaceDialogViewModelTest {
    /** Stores a place only when it is told to. */
    private class SlowPlaces : PlaceRepository {
        val answer = CompletableDeferred<Place.Own>()

        override val places: Flow<Outcome<List<Place.Own>>> = emptyFlow()

        override suspend fun add(
            name: PlaceName,
            builtInNames: Collection<String>,
        ): Outcome<Place.Own> = Outcome.Success(answer.await())

        override suspend fun rename(
            id: Uuid,
            name: PlaceName,
            builtInNames: Collection<String>,
        ): BowelTrackerError? = null

        override suspend fun delete(id: Uuid): BowelTrackerError? = null
    }

    private val name = checkNotNull(PlaceName.of("Gym"))

    @BeforeTest
    fun setMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `AC-94 the place is handed to the dialog that asked for it`() =
        runTest {
            val places = SlowPlaces()
            val viewModel = PlaceDialogViewModel(places)
            val place = Place.Own(Uuid.random(), name)

            viewModel.save(name, builtInNames = emptyList(), renamed = null)
            assertEquals(PlaceDialogState(saving = true), viewModel.state.value)
            places.answer.complete(place)

            assertEquals(PlaceDialogState(stored = place), viewModel.state.value)
        }

    @Test
    fun `AC-94 a place that is stored after its dialog closed doesn't reach the next one`() =
        runTest {
            val places = SlowPlaces()
            val viewModel = PlaceDialogViewModel(places)

            viewModel.save(name, builtInNames = emptyList(), renamed = null)
            viewModel.clear()
            places.answer.complete(Place.Own(Uuid.random(), name))

            assertEquals(PlaceDialogState(), viewModel.state.value)
        }
}
