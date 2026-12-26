package com.example.journalx

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.journalx.ui.InsightsScreen
import com.example.journalx.ui.InsightsViewModel
import com.example.journalx.ui.theme.JournalXTheme

/**
 * Insights dashboard: writing streak, mood distribution, top tags and "On this day".
 * Tapping a flashback card opens [EntryDetailActivity].
 */
class InsightsActivity : ComponentActivity() {

    private val viewModel: InsightsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JournalXTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                InsightsScreen(
                    state = state,
                    onBack = { finish() },
                    onOpenEntry = { id -> startActivity(EntryDetailActivity.intent(this, id)) },
                )
            }
        }
    }
}
