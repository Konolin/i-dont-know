package com.konolin.idontknow.addons.leavinghome.ui.form

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.leavinghome.data.storageTest
import com.konolin.idontknow.addons.leavinghome.domain.Outcome
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class FormSaveTest {
    @Test
    fun `AC-32 a second tap on Save while the first is being stored makes no second thing`() =
        storageTest {
            Dispatchers.setMain(UnconfinedTestDispatcher())
            try {
                lists.ensureStarterLists()
                val everyday = Uuid.parse("00000000-0000-4000-8000-000000001000")
                val viewModel = ItemFormViewModel(everyday, FormTarget.New(false), lists, items, ownThings)
                viewModel.state.first { it is ItemFormUiState.Editing }
                viewModel.name.setTextAndPlaceCursorAtEnd("Test thing")

                viewModel.save()
                viewModel.save()
                viewModel.state.first { it == ItemFormUiState.Done }
                viewModel.viewModelScope.coroutineContext.job.children
                    .forEach { it.join() }

                val yours = assertIs<Outcome.Success<*>>(ownThings.ownThings.first()).value as List<*>
                assertEquals(1, yours.size)
                viewModel.viewModelScope.coroutineContext.job
                    .cancelAndJoin()
            } finally {
                Dispatchers.resetMain()
            }
        }
}
