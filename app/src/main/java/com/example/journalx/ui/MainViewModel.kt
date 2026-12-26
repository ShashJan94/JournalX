package com.example.journalx.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.journalx.JournalXApplication
import com.example.journalx.data.EntryMood
import com.example.journalx.data.JournalEntry
import com.example.journalx.domain.EntryFilter
import com.example.journalx.domain.JournalAnalytics
import com.example.journalx.domain.JournalStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * Immutable state rendered by the overview screen.
 *
 * @property entries Entries after search and mood filtering, in display order.
 * @property totalEntries Number of entries in the journal before filtering.
 * @property query Current search text.
 * @property moodFilter Selected mood filter, or `null` for "All".
 * @property stats Aggregated numbers for the header.
 * @property loading `true` until the first database emission arrives.
 */
data class MainUiState(
    val entries: List<JournalEntry> = emptyList(),
    val totalEntries: Int = 0,
    val query: String = "",
    val moodFilter: EntryMood? = null,
    val stats: JournalStats = JournalStats(),
    val loading: Boolean = true,
)

/**
 * View model behind [MainActivity]. It observes the repository's entry stream and
 * combines it with the transient search text and mood filter (unidirectional data flow).
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as JournalXApplication).container.repository

    private val query = MutableStateFlow("")
    private val moodFilter = MutableStateFlow<EntryMood?>(null)

    /** Single stream of UI state; survives configuration changes while the screen is active. */
    val uiState: StateFlow<MainUiState> = combine(
        repository.observeEntries(),
        query,
        moodFilter,
    ) { allEntries, currentQuery, currentMood ->
        MainUiState(
            entries = EntryFilter.apply(allEntries, currentQuery, currentMood),
            totalEntries = allEntries.size,
            query = currentQuery,
            moodFilter = currentMood,
            stats = JournalAnalytics.stats(allEntries),
            loading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    /** Updates the search query. */
    fun onQueryChange(value: String) {
        query.value = value
    }

    /** Selects a mood filter; `null` shows all moods. */
    fun onMoodFilterChange(mood: EntryMood?) {
        moodFilter.value = mood
    }
}
