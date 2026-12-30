package com.konolin.idontknow.addons.leavinghome.ui.form

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.leavinghome.domain.DEFAULT_TEMPERATURE
import com.konolin.idontknow.addons.leavinghome.domain.ItemRepository
import com.konolin.idontknow.addons.leavinghome.domain.ItemRoom
import com.konolin.idontknow.addons.leavinghome.domain.ItemState
import com.konolin.idontknow.addons.leavinghome.domain.Kind
import com.konolin.idontknow.addons.leavinghome.domain.LeavingHomeError
import com.konolin.idontknow.addons.leavinghome.domain.LeavingList
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import com.konolin.idontknow.addons.leavinghome.domain.OwnThingRepository
import com.konolin.idontknow.addons.leavinghome.domain.TEMPERATURES
import com.konolin.idontknow.addons.leavinghome.domain.states
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.uuid.Uuid

/** What the form was opened for. */
sealed interface FormTarget {
    /** A new thing of the user's, for a list (AC-23). */
    data class New(
        val isTake: Boolean,
        /** Made from the things to take only today, so the copy on the list leaves it again. */
        val onlyToday: Boolean = false,
    ) : FormTarget

    /** A thing on a list (AC-14). */
    data class OnList(
        val itemId: Uuid,
    ) : FormTarget

    /** A thing under Yours, which is changed there only (AC-22). */
    data class Own(
        val ownId: Uuid,
    ) : FormTarget
}

/** What is chosen in the form. The texts that are typed are in the view model's fields. */
data class FormChoices(
    val picture: String,
    val kind: Kind = Kind.ON_OFF,
    val state: ItemState = ItemState.OFF,
    val temperature: Int = DEFAULT_TEMPERATURE,
    val room: ItemRoom? = null,
    val alwaysPhoto: Boolean = false,
    val onlyWhenEmpty: Boolean = false,
)

sealed interface ItemFormUiState {
    /** Only until what is edited is read. */
    data object Loading : ItemFormUiState

    data object Failed : ItemFormUiState

    /** Stored, deleted, or gone already: the form closes. */
    data object Done : ItemFormUiState

    data class Editing(
        val target: FormTarget,
        val isTake: Boolean,
        /** Whether it is the user's own thing, which can be deleted from Yours (AC-34). */
        val ownId: Uuid?,
        /** Null when the form was opened for Yours only. */
        val list: LeavingList?,
        /** The rooms the user typed before, for the things on the lists (AC-30). */
        val typedRooms: List<String>,
        val choices: FormChoices,
        /** As the form was opened. */
        val opened: FormChoices,
        /** Why the last save or delete did nothing. */
        val error: LeavingHomeError? = null,
        val deleteFailed: Boolean = false,
        /** A save or delete is running: leaving now couldn't stop it. */
        val isStoring: Boolean = false,
    ) : ItemFormUiState
}

class ItemFormViewModel(
    private val listId: Uuid,
    private val target: FormTarget,
    private val lists: ListRepository,
    private val items: ItemRepository,
    private val ownThings: OwnThingRepository,
) : ViewModel() {
    val name = TextFieldState()
    val wordReady = TextFieldState()
    val wordOther = TextFieldState()

    private val mutableState = MutableStateFlow<ItemFormUiState>(ItemFormUiState.Loading)
    val state: StateFlow<ItemFormUiState> = mutableState.asStateFlow()

    private var opened = Opened(ItemFormUiState.Loading)

    /** The name as the form was opened, whatever has been typed since. */
    val openedName: String get() = opened.texts.name

    init {
        viewModelScope.launch {
            opened = openForm(listId, target, lists.lists.first(), ownThings.ownThings.first())
            name.setTextAndPlaceCursorAtEnd(opened.texts.name)
            wordReady.setTextAndPlaceCursorAtEnd(opened.texts.ready)
            wordOther.setTextAndPlaceCursorAtEnd(opened.texts.other)
            mutableState.value = opened.state
        }
    }

    private fun typed() = Texts(name.text.toString(), wordReady.text.toString(), wordOther.text.toString())

    /** Whether there is something that would be lost by leaving (AC-33). */
    fun isChanged(editing: ItemFormUiState.Editing): Boolean =
        editing.choices != editing.opened || typed() != opened.texts

    /** Whether everything that is asked for is there (AC-26, AC-29). */
    fun canSave(editing: ItemFormUiState.Editing): Boolean = draftOf(editing, typed(), opened.defaults) != null

    fun choose(choices: FormChoices) = edit { it.copy(choices = choices) }

    /** The first state of a kind is picked when the kind is chosen (AC-27), not when it is tapped again. */
    fun chooseKind(kind: Kind) =
        edit {
            val chosen = it.choices.copy(kind = kind, state = kind.states.first())
            it.copy(choices = if (kind == it.choices.kind) it.choices else chosen)
        }

    fun changeTemperature(by: Int) =
        edit {
            val next = (it.choices.temperature + by).coerceIn(TEMPERATURES.first, TEMPERATURES.last)
            it.copy(choices = it.choices.copy(temperature = next))
        }

    fun errorShown() = edit { it.copy(error = null, deleteFailed = false) }

    fun save() {
        val editing = state.value as? ItemFormUiState.Editing ?: return
        val draft = draftOf(editing, typed(), opened.defaults) ?: return
        write({ it.copy(error = this) }) {
            when (target) {
                is FormTarget.New -> ownThings.create(listId, draft, target.onlyToday)
                is FormTarget.OnList -> items.change(target.itemId, draft)
                is FormTarget.Own -> ownThings.change(target.ownId, draft)
            }
        }
    }

    fun deleteOwn() {
        val ownId = (state.value as? ItemFormUiState.Editing)?.ownId ?: return
        write({ it.copy(deleteFailed = true) }) { ownThings.delete(ownId) }
    }

    /** One write at a time: a second tap while it runs does nothing, or it would make two things. */
    private fun write(
        failed: LeavingHomeError.(ItemFormUiState.Editing) -> ItemFormUiState.Editing,
        store: suspend () -> LeavingHomeError?,
    ) {
        if ((state.value as? ItemFormUiState.Editing)?.isStoring != false) return
        edit { it.copy(isStoring = true) }
        viewModelScope.launch {
            // NonCancellable: leaving the screen at once must not lose the write.
            val error = withContext(NonCancellable) { store() }
            if (error == null) {
                mutableState.value = ItemFormUiState.Done
            } else {
                edit { error.failed(it).copy(isStoring = false) }
            }
        }
    }

    private fun edit(change: (ItemFormUiState.Editing) -> ItemFormUiState.Editing) =
        mutableState.update { if (it is ItemFormUiState.Editing) change(it) else it }
}
