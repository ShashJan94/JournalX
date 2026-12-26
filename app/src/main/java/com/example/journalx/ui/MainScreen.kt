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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.journalx.data.EntryMood
import com.example.journalx.ui.components.EmptyJournalState
import com.example.journalx.ui.components.EntryCard
import com.example.journalx.ui.components.FilterPill
import com.example.journalx.ui.components.NoMatchesState
import com.example.journalx.ui.components.VividHeader
import com.example.journalx.ui.theme.accent

/**
 * Overview screen: gradient header with totals, search field, mood filter pills and
 * the list of all journal entries. Purely stateless — every event is reported upward.
 */
@Composable
fun MainScreen(
    state: MainUiState,
    onQueryChange: (String) -> Unit,
    onMoodFilterChange: (EntryMood?) -> Unit,
    onNewEntry: () -> Unit,
    onOpenEntry: (Long) -> Unit,
    onOpenInsights: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewEntry,
                modifier = Modifier.navigationBarsPadding(),
                shape = RoundedCornerShape(22.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Text(
                    text = "+  New entry",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 112.dp),
        ) {
            item(key = "header") {
                VividHeader(stats = state.stats, onOpenInsights = onOpenInsights)
            }
            item(key = "filters") {
                SearchAndFilters(
                    query = state.query,
                    moodFilter = state.moodFilter,
                    onQueryChange = onQueryChange,
                    onMoodFilterChange = onMoodFilterChange,
                )
            }
            when {
                state.loading -> item(key = "loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                state.totalEntries == 0 -> item(key = "empty") {
                    EmptyJournalState(onNewEntry = onNewEntry)
                }

                state.entries.isEmpty() -> item(key = "no-matches") {
                    NoMatchesState(onClearFilters = {
                        onQueryChange("")
                        onMoodFilterChange(null)
                    })
                }

                else -> items(items = state.entries, key = { it.id }) { entry ->
                    EntryCard(
                        entry = entry,
                        onClick = { onOpenEntry(entry.id) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

/** Search box plus horizontally scrolling mood filter pills. */
@Composable
private fun SearchAndFilters(
    query: String,
    moodFilter: EntryMood?,
    onQueryChange: (String) -> Unit,
    onMoodFilterChange: (EntryMood?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(top = 18.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            placeholder = { Text("Search titles, memories, tags") },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            trailingIcon = if (query.isNotEmpty()) {
                {
                    TextButton(onClick = { onQueryChange("") }) {
                        Text("Clear", style = MaterialTheme.typography.labelMedium)
                    }
                }
            } else {
                null
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterPill(
                label = "All",
                selected = moodFilter == null,
                accent = MaterialTheme.colorScheme.primary,
                onClick = { onMoodFilterChange(null) },
            )
            EntryMood.entries.forEach { mood ->
                FilterPill(
                    label = mood.label,
                    selected = moodFilter == mood,
                    accent = mood.accent(),
                    onClick = { onMoodFilterChange(if (moodFilter == mood) null else mood) },
                )
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}
