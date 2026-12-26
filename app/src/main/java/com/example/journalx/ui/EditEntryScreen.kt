package com.example.journalx.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.journalx.data.EntryMood
import com.example.journalx.domain.EntryValidator
import com.example.journalx.domain.JournalAnalytics
import com.example.journalx.ui.components.MoodPicker
import com.example.journalx.ui.components.RememberPhoto
import com.example.journalx.ui.components.photoFile

/**
 * Editor screen used both for creating a new entry and for updating an existing one.
 * Shows inline validation errors, a mood picker, tag input and photo attachments.
 */
@Composable
fun EditEntryScreen(
    state: EditUiState,
    onTitleChange: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    onMoodSelect: (EntryMood) -> Unit,
    onTagsChange: (String) -> Unit,
    onAddPhoto: () -> Unit,
    onRemovePhoto: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
        EditEntryContent(
            state = state,
            onTitleChange = onTitleChange,
            onBodyChange = onBodyChange,
            onMoodSelect = onMoodSelect,
            onTagsChange = onTagsChange,
            onAddPhoto = onAddPhoto,
            onRemovePhoto = onRemovePhoto,
            onSave = onSave,
            onCancel = onCancel,
        )
    }
}

/** Body of [EditEntryScreen]; hosted in a themed [Surface] so default text colours adapt to dark mode. */
@Composable
private fun EditEntryContent(
    state: EditUiState,
    onTitleChange: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    onMoodSelect: (EntryMood) -> Unit,
    onTagsChange: (String) -> Unit,
    onAddPhoto: () -> Unit,
    onRemovePhoto: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onCancel) { Text("Cancel") }
            Text(
                text = if (state.isEditing) "Edit entry" else "New entry",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onSave,
                enabled = !state.saving && !state.loading && state.fatalError == null,
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(
                    text = if (state.saving) "Saving…" else "Save",
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        when {
            state.loading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }

            state.fatalError != null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("Entry not found", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = state.fatalError,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(20.dp))
                Button(onClick = onCancel, shape = RoundedCornerShape(16.dp)) { Text("Close") }
            }

            else -> EditForm(
                state = state,
                onTitleChange = onTitleChange,
                onBodyChange = onBodyChange,
                onMoodSelect = onMoodSelect,
                onTagsChange = onTagsChange,
                onAddPhoto = onAddPhoto,
                onRemovePhoto = onRemovePhoto,
            )
        }
    }
}

/** The scrollable form with title, mood, body, tags and photos. */
@Composable
private fun EditForm(
    state: EditUiState,
    onTitleChange: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    onMoodSelect: (EntryMood) -> Unit,
    onTagsChange: (String) -> Unit,
    onAddPhoto: () -> Unit,
    onRemovePhoto: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        errorBorderColor = MaterialTheme.colorScheme.error,
    )
    val fieldShape = RoundedCornerShape(18.dp)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 32.dp),
    ) {
        OutlinedTextField(
            value = state.title,
            onValueChange = onTitleChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Title") },
            placeholder = { Text("What's this memory about?") },
            singleLine = true,
            isError = state.titleError != null,
            supportingText = {
                Text(state.titleError ?: "${state.title.length}/${EntryValidator.MAX_TITLE_LENGTH}")
            },
            shape = fieldShape,
            colors = fieldColors,
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = "MOOD",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        MoodPicker(selected = state.mood, onSelect = onMoodSelect)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = state.body,
            onValueChange = onBodyChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Your memory") },
            placeholder = { Text("Write freely — what happened, how it felt…") },
            minLines = 8,
            isError = state.bodyError != null,
            supportingText = {
                Text(state.bodyError ?: "${JournalAnalytics.wordCount(state.body)} words")
            },
            shape = fieldShape,
            colors = fieldColors,
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = state.tagsInput,
            onValueChange = onTagsChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Tags") },
            placeholder = { Text("travel, sunset, friends") },
            singleLine = true,
            supportingText = { Text("Separate with commas or # — up to ${EntryValidator.MAX_TAGS}") },
            shape = fieldShape,
            colors = fieldColors,
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = "PHOTOS ${state.photos.size}/${EntryValidator.MAX_PHOTOS}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        if (state.photos.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                state.photos.forEach { name ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        RememberPhoto(
                            file = photoFile(context, name),
                            modifier = Modifier.size(104.dp),
                            contentDescription = "Attached photo",
                        )
                        TextButton(
                            onClick = { onRemovePhoto(name) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "Remove",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }
        if (state.photoError != null) {
            Text(
                text = state.photoError,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
            )
            Spacer(Modifier.height(6.dp))
        }
        OutlinedButton(
            onClick = onAddPhoto,
            enabled = state.photos.size < EntryValidator.MAX_PHOTOS,
            shape = RoundedCornerShape(16.dp),
        ) {
            Text("+ Add photo")
        }
    }
}
