package com.example.journalx.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.journalx.JournalXApplication
import com.example.journalx.data.JournalEntry
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * State of the detail screen.
 *
 * @property entry The displayed entry, or `null` while loading or after deletion.
 * @property loading `true` until the first database emission arrives.
 * @property deleted `true` once the entry no longer exists; the activity then closes.
 */
data class DetailUiState(
    val entry: JournalEntry? = null,
    val loading: Boolean = true,
    val deleted: Boolean = false,
)

/**
 * View model behind [EntryDetailActivity]; observes exactly one entry and handles deletion.
 */
class DetailViewModel(
    application: Application,
    private val entryId: Long,
) : AndroidViewModel(application) {

    private val repository = (application as JournalXApplication).container.repository

    val uiState: StateFlow<DetailUiState> = repository.observeEntry(entryId)
        .map { entry -> DetailUiState(entry = entry, loading = false, deleted = entry == null) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailUiState(),
        )

    /** Deletes the displayed entry; the stream then emits `null` and the screen closes. */
    fun delete() {
        viewModelScope.launch { repository.delete(entryId) }
    }

    companion object {
        /** Factory that injects the entry id from the launching intent. */
        fun factory(application: Application, entryId: Long): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { DetailViewModel(application, entryId) }
            }
    }
}
