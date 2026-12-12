package ru.jcdesign.habitimer.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Dark Chronograph — "Обсидиан и золото"
internal val DarkChronoBg = Color(0xFF0E1016)
internal val DarkChronoSurface = Color(0xFF171B24)
internal val DarkChronoSurfaceHigh = Color(0xFF202634)
internal val DarkChronoBorder = Color(0xFF2B3242)
internal val DarkChronoAccent = Color(0xFFE6B566)
internal val DarkChronoAccentText = Color(0xFFE6B566)
internal val DarkChronoAccentSoft = Color(0x26E6B566)
internal val DarkChronoAccentGlow = Color(0xFFFFD891)
internal val DarkChronoAccentTip = Color(0xFFFFE4AE)
internal val DarkChronoSuccess = Color(0xFF6CD4B8)
internal val DarkChronoSuccessSoft = Color(0x266CD4B8)
internal val DarkChronoText = Color(0xFFF3F4F8)
internal val DarkChronoMuted = Color(0xFF8C95AA)
internal val DarkChronoError = Color(0xFFE57373)
internal val DarkChronoOnError = Color(0xFF2B0A0A)

// Light Chronograph — "Фарфор и бронза"
internal val LightChronoBg = Color(0xFFF4F1EA)
internal val LightChronoSurface = Color(0xFFFFFFFF)
internal val LightChronoSurfaceHigh = Color(0xFFEBE6DC)
internal val LightChronoBorder = Color(0xFFDFD8C9)
internal val LightChronoAccent = Color(0xFFB57F2A)
internal val LightChronoAccentText = Color(0xFF8C5E14)
internal val LightChronoAccentSoft = Color(0x1DB57F2A)
internal val LightChronoAccentGlow = Color(0xFFD6A24C)
internal val LightChronoAccentTip = Color(0xFF8C5E14)
internal val LightChronoSuccess = Color(0xFF1F8A6E)
internal val LightChronoSuccessSoft = Color(0x1A1F8A6E)
internal val LightChronoText = Color(0xFF191C24)
internal val LightChronoMuted = Color(0xFF666C7A)
internal val LightChronoError = Color(0xFFC84B4B)
internal val LightChronoOnError = Color(0xFFFFFFFF)

@Immutable
data class ChronoColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val border: Color,
    val accent: Color,
    val accentText: Color,
    val accentSoft: Color,
    val accentGlow: Color,
    val accentTip: Color,
    val success: Color,
    val successSoft: Color,
    val text: Color,
    val muted: Color,
    val danger: Color,
    val actionContainer: Color,
    val actionContent: Color,
    val actionBorder: Color,
    val actionIcon: Color,
)

internal val DarkChronoPalette = ChronoColors(
    isDark = true,
    background = DarkChronoBg,
    surface = DarkChronoSurface,
    surfaceHigh = DarkChronoSurfaceHigh,
    border = DarkChronoBorder,
    accent = DarkChronoAccent,
    accentText = DarkChronoAccentText,
    accentSoft = DarkChronoAccentSoft,
    accentGlow = DarkChronoAccentGlow,
    accentTip = DarkChronoAccentTip,
    success = DarkChronoSuccess,
    successSoft = DarkChronoSuccessSoft,
    text = DarkChronoText,
    muted = DarkChronoMuted,
    danger = DarkChronoError,
    actionContainer = DarkChronoAccent,
    actionContent = DarkChronoBg,
    actionBorder = DarkChronoAccent,
    actionIcon = DarkChronoBg,
)

internal val LightChronoPalette = ChronoColors(
    isDark = false,
    background = LightChronoBg,
    surface = LightChronoSurface,
    surfaceHigh = LightChronoSurfaceHigh,
    border = LightChronoBorder,
    accent = LightChronoAccent,
    accentText = LightChronoAccentText,
    accentSoft = LightChronoAccentSoft,
    accentGlow = LightChronoAccentGlow,
    accentTip = LightChronoAccentTip,
    success = LightChronoSuccess,
    successSoft = LightChronoSuccessSoft,
    text = LightChronoText,
    muted = LightChronoMuted,
    danger = LightChronoError,
    // Matches the porcelain PIN-dial key style in Light Theme
    actionContainer = LightChronoSurface,
    actionContent = LightChronoText,
    actionBorder = LightChronoBorder,
    actionIcon = LightChronoAccent,
)
