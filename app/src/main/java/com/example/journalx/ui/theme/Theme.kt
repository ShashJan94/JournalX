package com.example.journalx.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/** Material 3 colour scheme assembled from the vivid JournalX palette (light). */
private val LightColors = lightColorScheme(
    primary = VividViolet,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6DCFF),
    onPrimaryContainer = Color(0xFF1D0A6B),
    secondary = VividCoral,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDAD0),
    onSecondaryContainer = Color(0xFF5C1400),
    tertiary = VividTeal,
    onTertiary = Color(0xFF00251F),
    tertiaryContainer = Color(0xFFB4FFF1),
    onTertiaryContainer = Color(0xFF00382F),
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = Color(0xFFD7263D),
    onError = Color.White,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
)

/** Material 3 colour scheme assembled from the vivid JournalX palette (dark). */
private val DarkColors = darkColorScheme(
    primary = Color(0xFFC7B5FF),
    onPrimary = Color(0xFF2A0C8A),
    primaryContainer = Color(0xFF4423C9),
    onPrimaryContainer = Color(0xFFE6DCFF),
    secondary = Color(0xFFFFB199),
    onSecondary = Color(0xFF5C1400),
    secondaryContainer = Color(0xFF8A2A10),
    onSecondaryContainer = Color(0xFFFFDAD0),
    tertiary = Color(0xFF6FE6D2),
    onTertiary = Color(0xFF00382F),
    tertiaryContainer = Color(0xFF00574A),
    onTertiaryContainer = Color(0xFFB4FFF1),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = Color(0xFFFF8A9B),
    onError = Color(0xFF5C0013),
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
)

/**
 * JournalX theme: Material 3 with the brand's vivid colours.
 *
 * Dynamic colour (Android 12+ wallpaper palette) is supported but off by default so
 * every screen keeps the vivid JournalX identity.
 */
@Composable
fun JournalXTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
