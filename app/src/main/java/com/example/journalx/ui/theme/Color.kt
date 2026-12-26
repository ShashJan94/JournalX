package com.example.journalx.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.journalx.data.EntryMood

// ---------------------------------------------------------------------------
// JournalX brand palette — deliberately vivid, kept constant in light and dark
// so mood accents stay recognisable everywhere.
// ---------------------------------------------------------------------------
val VividViolet = Color(0xFF5B2EFF)
val VividPink = Color(0xFFFF3D7F)
val VividCoral = Color(0xFFFF5A36)
val VividAmber = Color(0xFFFFB703)
val VividTeal = Color(0xFF00C2A8)
val VividSky = Color(0xFF2BB8F0)
val VividIndigo = Color(0xFF5C7CFA)

// Light surfaces — warm paper tint instead of pure white.
val LightBackground = Color(0xFFFFF7FB)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF3E9FF)
val LightOnBackground = Color(0xFF1B1233)
val LightOnSurfaceVariant = Color(0xFF5B5273)
val LightOutline = Color(0xFFB7A9DA)
val LightOutlineVariant = Color(0xFFE6DCF8)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFFFFBFF)
val LightSurfaceContainer = Color(0xFFF9F1FF)
val LightSurfaceContainerHigh = Color(0xFFF2E8FF)

// Dark surfaces — deep indigo night.
val DarkBackground = Color(0xFF120C26)
val DarkSurface = Color(0xFF1B1338)
val DarkSurfaceVariant = Color(0xFF2A1F52)
val DarkOnBackground = Color(0xFFF3EDFF)
val DarkOnSurfaceVariant = Color(0xFFCFC3F0)
val DarkOutline = Color(0xFF7D6DB0)
val DarkOutlineVariant = Color(0xFF3A2C63)
val DarkSurfaceContainerLowest = Color(0xFF0E0820)
val DarkSurfaceContainerLow = Color(0xFF181030)
val DarkSurfaceContainer = Color(0xFF1F1640)
val DarkSurfaceContainerHigh = Color(0xFF2A2050)

/** Accent colour associated with each mood — used for badges, bars and the date tile. */
fun EntryMood.accent(): Color = when (this) {
    EntryMood.JOYFUL -> VividAmber
    EntryMood.GRATEFUL -> VividPink
    EntryMood.CALM -> VividSky
    EntryMood.EXCITED -> VividCoral
    EntryMood.REFLECTIVE -> VividViolet
    EntryMood.MELANCHOLY -> VividIndigo
}

/**
 * Contrast-safe content colour for a vivid accent background: dark ink on bright
 * accents (amber, sky, teal) and white on deep accents (violet, pink, indigo).
 */
fun Color.onAccent(): Color = if (luminance() > 0.35f) Color(0xFF1B1233) else Color.White
