package com.example.journalx

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.journalx.ui.EditEntryScreen
import com.example.journalx.ui.EditViewModel
import com.example.journalx.ui.theme.JournalXTheme

/**
 * Editor activity for creating an entry (no extra) or updating one ([EXTRA_ENTRY_ID]).
 * Photos are picked through the system photo picker, so no storage permission is needed.
 * Closes itself as soon as the entry has been saved.
 */
class EditEntryActivity : ComponentActivity() {

    private val entryId: Long by lazy { intent.getLongExtra(EXTRA_ENTRY_ID, 0L) }
    private val viewModel: EditViewModel by viewModels {
        EditViewModel.factory(application, entryId)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JournalXTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val photoPicker = rememberLauncherForActivityResult(
                    ActivityResultContracts.PickVisualMedia(),
                ) { uri -> if (uri != null) viewModel.addPhoto(uri) }

                LaunchedEffect(state.saved) {
                    if (state.saved) finish()
                }
                EditEntryScreen(
                    state = state,
                    onTitleChange = viewModel::onTitleChange,
                    onBodyChange = viewModel::onBodyChange,
                    onMoodSelect = viewModel::onMoodSelect,
                    onTagsChange = viewModel::onTagsChange,
                    onAddPhoto = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    onRemovePhoto = viewModel::removePhoto,
                    onSave = viewModel::save,
                    onCancel = { finish() },
                )
            }
        }
    }

    companion object {
        const val EXTRA_ENTRY_ID = "extra_entry_id"

        /** Builds the intent that opens this activity; pass `0` to create a new entry. */
        fun intent(context: Context, entryId: Long): Intent =
            Intent(context, EditEntryActivity::class.java).putExtra(EXTRA_ENTRY_ID, entryId)
    }
}
