package com.konolin.idontknow.addons.addontemplate.ui.notelist

import androidx.lifecycle.ViewModelStore
import com.konolin.idontknow.addons.addontemplate.domain.AddonTemplateError
import com.konolin.idontknow.addons.addontemplate.domain.NoteRepository
import com.konolin.idontknow.addons.addontemplate.domain.NoteText
import com.konolin.idontknow.addons.addontemplate.domain.Notes
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class NoteListViewModelTest {
    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `leaving the screen while a note is being saved doesn't lose it`() =
        runTest {
            val repository = SlowNoteRepository()
            val viewModel = NoteListViewModel(repository)
            val screen = ViewModelStore().apply { put("notes", viewModel) }
            viewModel.save(checkNotNull(NoteText.of("Test note 1")))

            screen.clear()
            repository.disk.complete(Unit)

            assertEquals(listOf("Test note 1"), repository.saved)
        }
}

/** A fake, because a real database can't be held in the middle of a save. */
private class SlowNoteRepository : NoteRepository {
    val disk = CompletableDeferred<Unit>()
    val saved = mutableListOf<String>()

    override val notes = MutableStateFlow(Notes.Loaded(emptyList()))

    override suspend fun add(text: NoteText): AddonTemplateError? {
        disk.await()
        saved += text.value
        return null
    }

    override suspend fun delete(id: Uuid): AddonTemplateError? = null
}
