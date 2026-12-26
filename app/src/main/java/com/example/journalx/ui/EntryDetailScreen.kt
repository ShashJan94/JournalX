package com.example.journalx.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.journalx.data.JournalEntry
import com.example.journalx.domain.DateFormats
import com.example.journalx.ui.components.DateBadge
import com.example.journalx.ui.components.MoodBadge
import com.example.journalx.ui.components.RememberPhoto
import com.example.journalx.ui.components.TagRow
import com.example.journalx.ui.components.photoFile
import com.example.journalx.ui.theme.accent

/**
 * Detailed view of a single entry: full body, mood, tags, photos, timestamps and the
 * edit/share/delete actions. Delete asks for confirmation in an [AlertDialog].
 */
@Composable
fun EntryDetailScreen(
    state: DetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onShare: (JournalEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val entry = state.entry
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
        EntryDetailContent(state = state, onBack = onBack, onEdit = onEdit, onDelete = onDelete, onShare = onShare)
    }
}

/** Scrollable body of [EntryDetailScreen]; hosted in a themed [Surface] for the right text colour. */
@Composable
private fun EntryDetailContent(
    state: DetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onShare: (JournalEntry) -> Unit,
) {
    val entry = state.entry
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) { Text("Back") }
            Spacer(Modifier.weight(1f))
            if (entry != null) {
                TextButton(onClick = { onShare(entry) }) { Text("Share") }
                TextButton(onClick = onEdit) { Text("Edit") }
            }
        }
        when {
            state.loading -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 64.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }

            entry == null -> Text(
                text = "This entry is no longer available.",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 48.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            else -> DetailContent(entry = entry, onDelete = onDelete)
        }
    }
}

/** Scrollable body of the detail screen for an existing entry. */
@Composable
private fun DetailContent(
    entry: JournalEntry,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 36.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DateBadge(epochMillis = entry.createdAt, accent = entry.mood.accent())
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    text = DateFormats.fullDate(entry.createdAt),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "${DateFormats.relative(entry.createdAt)} · ${DateFormats.time(entry.createdAt)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = entry.title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(12.dp))
        MoodBadge(entry.mood)
        if (entry.tags.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            TagRow(tags = entry.tags)
        }
        if (entry.photos.isNotEmpty()) {
            Spacer(Modifier.height(18.dp))
            entry.photos.forEach { name ->
                RememberPhoto(
                    file = photoFile(context, name),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .padding(bottom = 10.dp),
                    contentDescription = "Photo attached to ${entry.title}",
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(18.dp))
        Text(
            text = entry.body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(24.dp))
        val edited = entry.updatedAt != entry.createdAt
        Text(
            text = buildString {
                append("Created ${DateFormats.shortDate(entry.createdAt)} at ${DateFormats.time(entry.createdAt)}")
                if (edited) {
                    append(" · Edited ${DateFormats.shortDate(entry.updatedAt)} at ${DateFormats.time(entry.updatedAt)}")
                }
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        OutlinedButton(
            onClick = { showDeleteDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
        ) {
            Text("Delete entry", fontWeight = FontWeight.SemiBold)
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete this entry?") },
            text = { Text("This memory will be removed from your journal. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDelete()
                }) {
                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            },
        )
    }
}
