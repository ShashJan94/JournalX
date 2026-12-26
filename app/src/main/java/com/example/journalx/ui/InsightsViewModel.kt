package com.example.journalx.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.journalx.JournalXApplication
import com.example.journalx.data.JournalEntry
import com.example.journalx.domain.JournalAnalytics
import com.example.journalx.domain.JournalStats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * State of the insights dashboard.
 *
 * @property stats Aggregated analytics over all entries.
 * @property onThisDay Entries written on this calendar day in previous years.
 * @property loading `true` until the first database emission arrives.
 */
data class InsightsUiState(
    val stats: JournalStats = JournalStats(),
    val onThisDay: List<JournalEntry> = emptyList(),
    val loading: Boolean = true,
)

/** View model behind [InsightsActivity]; derives analytics reactively from the entry stream. */
class InsightsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as JournalXApplication).container.repository

    val uiState: StateFlow<InsightsUiState> = repository.observeEntries()
        .map { entries ->
            InsightsUiState(
                stats = JournalAnalytics.stats(entries),
                onThisDay = JournalAnalytics.onThisDay(entries),
                loading = false,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = InsightsUiState(),
        )
}
