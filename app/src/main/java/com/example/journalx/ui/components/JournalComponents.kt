package com.example.journalx.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.journalx.data.EntryMood
import com.example.journalx.data.JournalEntry
import com.example.journalx.domain.DateFormats
import com.example.journalx.domain.JournalStats
import com.example.journalx.ui.theme.VividCoral
import com.example.journalx.ui.theme.VividPink
import com.example.journalx.ui.theme.VividViolet
import com.example.journalx.ui.theme.accent
import com.example.journalx.ui.theme.onAccent

/**
 * Small pill showing an entry's mood: a coloured dot plus its label.
 * Built from plain shapes and text — no icon resources.
 */
@Composable
fun MoodBadge(mood: EntryMood, modifier: Modifier = Modifier) {
    val accent = mood.accent()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.width(6.dp))
            Text(
                text = mood.label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** Selectable pill used for the mood filter row on the overview screen. */
@Composable
fun FilterPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = if (selected) accent else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (selected) accent.onAccent() else MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/**
 * Grid of mood pills used by the editor. Selection tints the pill with the mood's accent.
 */
@Composable
fun MoodPicker(
    selected: EntryMood,
    onSelect: (EntryMood) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        EntryMood.entries.chunked(3).forEach { rowMoods ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowMoods.forEach { mood ->
                    val isSelected = mood == selected
                    val accent = mood.accent()
                    val content = if (isSelected) accent.onAccent() else MaterialTheme.colorScheme.onSurfaceVariant
                    Surface(
                        onClick = { onSelect(mood) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) accent else MaterialTheme.colorScheme.surfaceContainerLowest,
                        contentColor = content,
                        border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Box(
                                Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) content else accent),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = mood.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
                // Keep the last row aligned with full rows.
                repeat(3 - rowMoods.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Calendar-style date tile: big day number over an upper-case month. */
@Composable
fun DateBadge(
    epochMillis: Long,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .size(width = 54.dp, height = 60.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(accent.copy(alpha = 0.18f)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = DateFormats.dayNumber(epochMillis),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = accent,
        )
        Text(
            text = DateFormats.monthShort(epochMillis),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
            color = accent,
        )
    }
}

/**
 * Overview card for one journal entry: date tile, title, two-line preview,
 * mood badge and tags. Tapping it opens the detail screen.
 */
@Composable
fun EntryCard(
    entry: JournalEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = entry.mood.accent()
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 1.dp,
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            DateBadge(epochMillis = entry.createdAt, accent = accent)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = entry.title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = DateFormats.relative(entry.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = entry.body.replace('\n', ' '),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MoodBadge(entry.mood)
                    if (entry.tags.isNotEmpty()) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = entry.tags.joinToString(" ") { "#$it" },
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (entry.photos.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (entry.photos.size == 1) "1 photo attached" else "${entry.photos.size} photos attached",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
        }
    }
}

/** Row of tag pills; scrolls horizontally so long tag lists never wrap awkwardly. */
@Composable
fun TagRow(tags: List<String>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        tags.forEach { tag ->
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Text(
                    text = "#$tag",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

/** Vivid gradient hero at the top of the overview: greeting, streak and totals. */
@Composable
fun VividHeader(
    stats: JournalStats,
    onOpenInsights: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
            .background(
                Brush.linearGradient(listOf(VividViolet, VividPink, VividCoral)),
            ),
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 18.dp, bottom = 24.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "JOURNALX",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 3.sp),
                        color = Color.White.copy(alpha = 0.82f),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Collect today's memory",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                    )
                }
                Surface(
                    onClick = onOpenInsights,
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.22f),
                    contentColor = Color.White,
                ) {
                    Text(
                        text = "Insights",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                HeaderStat("${stats.totalEntries}", if (stats.totalEntries == 1) "entry" else "entries", Modifier.weight(1f))
                HeaderStat("${stats.currentStreak}", "day streak", Modifier.weight(1f))
                HeaderStat("${stats.totalWords}", "words written", Modifier.weight(1f))
            }
        }
    }
}

/** One number-plus-label block inside [VividHeader]. */
@Composable
private fun HeaderStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            fontWeight = FontWeight.Black,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f),
        )
    }
}

/** Bold section heading used on the insights screen. */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(bottom = 10.dp),
        style = MaterialTheme.typography.titleLarge,
    )
}

/** Shown when the journal has no entries at all. */
@Composable
fun EmptyJournalState(onNewEntry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 44.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(112.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(Brush.linearGradient(listOf(VividViolet, VividPink))),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Jx",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = Color.White,
            )
        }
        Spacer(Modifier.height(22.dp))
        Text(
            text = "Your first memory starts here",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Capture a thought, a small win or a whole adventure. Everything you write stays on this device.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(20.dp))
        Surface(
            onClick = onNewEntry,
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Text(
                text = "Write your first entry",
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

/** Shown when search or mood filters hide every entry. */
@Composable
fun NoMatchesState(onClearFilters: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 44.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "No memories match",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Try another word or clear the mood filter.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        Surface(
            onClick = onClearFilters,
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.primary,
        ) {
            Text(
                text = "Clear filters",
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
