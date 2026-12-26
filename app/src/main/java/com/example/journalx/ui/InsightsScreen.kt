package com.example.journalx.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.journalx.data.EntryMood
import com.example.journalx.ui.components.EntryCard
import com.example.journalx.ui.components.SectionTitle
import com.example.journalx.ui.theme.accent

/**
 * Insights dashboard: totals, writing streak, mood distribution bars, top tags and an
 * "On this day" flashback section. All numbers come from [InsightsUiState].
 */
@Composable
fun InsightsScreen(
    state: InsightsUiState,
    onBack: () -> Unit,
    onOpenEntry: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
        InsightsContent(state = state, onBack = onBack, onOpenEntry = onOpenEntry)
    }
}

/** Scrollable body of [InsightsScreen]; hosted in a themed [Surface] for the right text colour. */
@Composable
private fun InsightsContent(
    state: InsightsUiState,
    onBack: () -> Unit,
    onOpenEntry: (Long) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) { Text("Back") }
            Text(
                text = "Insights",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            // Balances the row so the title stays centred.
            Spacer(Modifier.width(56.dp))
        }

        if (state.loading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 64.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@Column
        }

        val stats = state.stats
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 36.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SummaryCard("${stats.totalEntries}", if (stats.totalEntries == 1) "entry" else "entries", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                SummaryCard("${stats.totalWords}", "words", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                SummaryCard("${stats.currentStreak}", "day streak", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
            }

            Spacer(Modifier.height(22.dp))
            SectionTitle("Writing streak")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 1.dp,
            ) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${stats.currentStreak}",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (stats.currentStreak == 1) "day in a row" else "days in a row",
                            modifier = Modifier.padding(bottom = 6.dp),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (stats.totalEntries == 0) {
                            "Write an entry today to start a streak."
                        } else {
                            "Longest streak so far: ${stats.longestStreak} " +
                                if (stats.longestStreak == 1) "day." else "days."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (state.onThisDay.isNotEmpty()) {
                Spacer(Modifier.height(22.dp))
                SectionTitle("On this day")
                state.onThisDay.forEach { entry ->
                    EntryCard(
                        entry = entry,
                        onClick = { onOpenEntry(entry.id) },
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionTitle("Mood mix")
            if (stats.moodCounts.isEmpty()) {
                Text(
                    text = "Tag your entries with a mood and the mix appears here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val total = stats.moodCounts.sumOf { it.second }
                val maxCount = stats.moodCounts.maxOf { it.second }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    stats.moodCounts.forEach { (mood, count) ->
                        MoodBarRow(mood = mood, count = count, maxCount = maxCount, total = total)
                    }
                }
            }

            if (stats.topTags.isNotEmpty()) {
                Spacer(Modifier.height(22.dp))
                SectionTitle("Top tags")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    stats.topTags.forEach { (tag, count) ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ) {
                            Text(
                                text = "#$tag · $count",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Compact coloured tile with a number and its label. */
@Composable
private fun SummaryCard(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = accent.copy(alpha = 0.14f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = accent,
                fontWeight = FontWeight.Black,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** One mood row: label, count and share of entries, plus a proportional accent bar. */
@Composable
private fun MoodBarRow(
    mood: EntryMood,
    count: Int,
    maxCount: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val accent = mood.accent()
    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = mood.label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "$count · ${count * 100 / total}%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((count.toFloat() / maxCount).coerceAtLeast(0.06f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(accent),
            )
        }
    }
}
