package com.example.journalx

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.journalx.ui.MainScreen
import com.example.journalx.ui.MainViewModel
import com.example.journalx.ui.theme.JournalXTheme

/**
 * Launcher activity: the overview of every journal entry, with search and mood filters.
 *
 * Navigation: the FAB opens [EditEntryActivity] (new entry), tapping a card opens
 * [EntryDetailActivity], and the header button opens [InsightsActivity].
 */
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JournalXTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                MainScreen(
                    state = state,
                    onQueryChange = viewModel::onQueryChange,
                    onMoodFilterChange = viewModel::onMoodFilterChange,
                    onNewEntry = { startActivity(Intent(this, EditEntryActivity::class.java)) },
                    onOpenEntry = { id -> startActivity(EntryDetailActivity.intent(this, id)) },
                    onOpenInsights = { startActivity(Intent(this, InsightsActivity::class.java)) },
                )
            }
        }
    }
}
