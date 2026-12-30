package com.konolin.idontknow.addons.leavinghome.ui.collection

import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.leavinghome.data.storageTest
import com.konolin.idontknow.addons.leavinghome.domain.ReadyThing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class CollectionCountsTest {
    @Test
    fun `AC-21 the counts cover the checks and the things to take of this list only`() =
        storageTest {
            Dispatchers.setMain(UnconfinedTestDispatcher())
            try {
                lists.ensureStarterLists()
                val everyday = Uuid.parse("00000000-0000-4000-8000-000000001000")
                items.addThing(everyday, ReadyThing.KEYS)

                val viewModel = CollectionViewModel(everyday, false, lists, ownThings, items)

                val state = viewModel.state.filterIsInstance<CollectionUiState.Loaded>().first()

                // It watches the database, which the test closes next.
                viewModel.viewModelScope.coroutineContext.job
                    .cancelAndJoin()

                // What is only on Away for days, such as the fridge, has no count.
                assertEquals(
                    mapOf(
                        ReadyThing.OVEN to 1,
                        ReadyThing.HOB to 1,
                        ReadyThing.WINDOW to 1,
                        ReadyThing.LIGHTS to 1,
                        ReadyThing.KEYS to 2,
                        ReadyThing.WALLET to 1,
                        ReadyThing.PHONE to 1,
                    ),
                    state.counts,
                )
                assertEquals(0, state.added)
            } finally {
                Dispatchers.resetMain()
            }
        }
}
