package com.konolin.idontknow.addons.leavinghome.ui.hall

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konolin.idontknow.addons.leavinghome.domain.ListRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The addon's start screen. Until 004 T8 builds the hall, it only creates the starter lists. */
class HallViewModel(
    lists: ListRepository,
) : ViewModel() {
    init {
        // A failure is tried again on the next entry. 004 T3 shows it where the lists are shown.
        // NonCancellable: leaving the screen at once must not lose the write.
        viewModelScope.launch { withContext(NonCancellable) { lists.ensureStarterLists() } }
    }
}
