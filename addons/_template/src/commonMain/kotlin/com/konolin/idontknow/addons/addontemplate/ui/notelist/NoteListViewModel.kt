package com.konolin.idontknow.addons.addontemplate.ui.notelist

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.addontemplate.domain.AddonTemplateError
import com.konolin.idontknow.addons.addontemplate.domain.Note
import com.konolin.idontknow.addons.addontemplate.domain.NoteRepository
import com.konolin.idontknow.addons.addontemplate.domain.NoteText
import com.konolin.idontknow.addons.addontemplate.domain.Notes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val STOP_AFTER_MILLIS = 5_000L

sealed interface NoteListUiState {
    /** Only until the notes are read. */
    data object Loading : NoteListUiState

    /** The notes can't be read now. */
    data object Failed : NoteListUiState

    data class Loaded(
        /** Newest first. */
        val notes: List<Note>,
        val change: NoteChange = NoteChange.NONE,
    ) : NoteListUiState
}

/** What is known about the last thing the user saved or deleted. */
enum class NoteChange {
    NONE,

    /** It is being stored. Until then nothing else can be changed. */
    RUNNING,
    SAVE_FAILED,
    DELETE_FAILED,
}

class NoteListViewModel(
    private val repository: NoteRepository,
) : ViewModel() {
    /** What the user is typing. It stays until it is saved, so a failure loses nothing. */
    val draft = TextFieldState()

    private val attempts = MutableStateFlow(0)
    private val change = MutableStateFlow(NoteChange.NONE)

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<NoteListUiState> =
        combine(attempts.flatMapLatest { repository.notes }, change) { notes, change ->
            when (notes) {
                is Notes.Loaded -> NoteListUiState.Loaded(notes.notes, change)
                is Notes.Failed -> NoteListUiState.Failed
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), NoteListUiState.Loading)

    fun loadAgain() = attempts.update { it + 1 }

    fun save(text: NoteText) =
        store(NoteChange.SAVE_FAILED) {
            repository.add(text).also { error ->
                // Whatever was typed since is not saved yet.
                if (error == null && NoteText.of(draft.text.toString()) == text) draft.clearText()
            }
        }

    fun delete(note: Note) = store(NoteChange.DELETE_FAILED) { repository.delete(note.id) }

    /** The user has been told that something failed. */
    fun failureShown() = change.update { if (it == NoteChange.RUNNING) it else NoteChange.NONE }

    private fun store(
        failed: NoteChange,
        write: suspend () -> AddonTemplateError?,
    ) {
        if (change.value == NoteChange.RUNNING) return
        change.value = NoteChange.RUNNING
        viewModelScope.launch {
            // Leaving the screen right after a tap must not undo what the user did. It takes milliseconds, so a failure
            // that nobody is left to see goes to the log only.
            val error = withContext(NonCancellable) { write() }
            change.value = if (error == null) NoteChange.NONE else failed
        }
    }
}
