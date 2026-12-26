package com.example.journalx

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.journalx.data.JournalEntry
import com.example.journalx.ui.DetailViewModel
import com.example.journalx.ui.EntryDetailScreen
import com.example.journalx.ui.theme.JournalXTheme

/**
 * Detailed view of one entry. Receives the entry id via [EXTRA_ENTRY_ID], lets the user
 * share the text with other apps, jump to [EditEntryActivity], or delete the entry.
 * When the entry is deleted the observed stream emits `null` and the activity closes.
 */
class EntryDetailActivity : ComponentActivity() {

    private val entryId: Long by lazy { intent.getLongExtra(EXTRA_ENTRY_ID, 0L) }
    private val viewModel: DetailViewModel by viewModels {
        DetailViewModel.factory(application, entryId)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JournalXTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(state.deleted) {
                    if (state.deleted) finish()
                }
                EntryDetailScreen(
                    state = state,
                    onBack = { finish() },
                    onEdit = { startActivity(EditEntryActivity.intent(this, entryId)) },
                    onDelete = viewModel::delete,
                    onShare = ::shareEntry,
                )
            }
        }
    }

    /** Hands the entry to another app through an implicit ACTION_SEND intent. */
    private fun shareEntry(entry: JournalEntry) {
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, entry.title)
            putExtra(Intent.EXTRA_TEXT, "${entry.title}\n\n${entry.body}\n\n— shared from JournalX")
        }
        startActivity(Intent.createChooser(share, "Share entry"))
    }

    companion object {
        const val EXTRA_ENTRY_ID = "extra_entry_id"

        /** Builds the intent that opens this activity for [entryId]. */
        fun intent(context: Context, entryId: Long): Intent =
            Intent(context, EntryDetailActivity::class.java).putExtra(EXTRA_ENTRY_ID, entryId)
    }
}
