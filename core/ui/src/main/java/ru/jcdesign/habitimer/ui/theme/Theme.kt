package ru.jcdesign.habitimer.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val DarkColorScheme = darkColorScheme(
    primary = DarkChronoAccent,
    onPrimary = DarkChronoBg,
    primaryContainer = DarkChronoAccentSoft,
    onPrimaryContainer = DarkChronoAccent,
    secondary = DarkChronoSuccess,
    onSecondary = DarkChronoBg,
    background = DarkChronoBg,
    onBackground = DarkChronoText,
    surface = DarkChronoSurface,
    onSurface = DarkChronoText,
    surfaceVariant = DarkChronoSurfaceHigh,
    onSurfaceVariant = DarkChronoMuted,
    surfaceContainerLow = DarkChronoBg,
    surfaceContainer = DarkChronoSurface,
    surfaceContainerHigh = DarkChronoSurfaceHigh,
    outline = DarkChronoBorder,
    outlineVariant = DarkChronoBorder,
    error = DarkChronoError,
    onError = DarkChronoOnError,
)

private val LightColorScheme = lightColorScheme(
    primary = LightChronoAccent,
    onPrimary = LightChronoSurface,
    primaryContainer = LightChronoAccentSoft,
    onPrimaryContainer = LightChronoAccentText,
    secondary = LightChronoSuccess,
    onSecondary = LightChronoSurface,
    background = LightChronoBg,
    onBackground = LightChronoText,
    surface = LightChronoSurface,
    onSurface = LightChronoText,
    surfaceVariant = LightChronoSurfaceHigh,
    onSurfaceVariant = LightChronoMuted,
    surfaceContainerLow = LightChronoBg,
    surfaceContainer = LightChronoSurface,
    surfaceContainerHigh = LightChronoSurfaceHigh,
    outline = LightChronoBorder,
    outlineVariant = LightChronoBorder,
    error = LightChronoError,
    onError = LightChronoOnError,
)

val LocalChronoColors = staticCompositionLocalOf { DarkChronoPalette }

object HabiTimerTheme {
    val colors: ChronoColors
        @Composable
        @ReadOnlyComposable
        get() = LocalChronoColors.current
}

@Composable
fun HabiTimerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val chronoPalette = if (darkTheme) DarkChronoPalette else LightChronoPalette

    CompositionLocalProvider(LocalChronoColors provides chronoPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
