package com.roytech.roadguard.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val RoadGuardColorScheme = darkColorScheme(
    primary          = RgRed,
    onPrimary        = RgWhite,
    primaryContainer = RgRedDark,
    onPrimaryContainer = RgWhite,
    secondary        = RgTextSecondary,
    onSecondary      = RgBgPrimary,
    background       = RgBgPrimary,
    onBackground     = RgWhite,
    surface          = RgBgSecondary,
    onSurface        = RgWhite,
    surfaceVariant   = RgCard,
    onSurfaceVariant = RgTextSecondary,
    outline          = RgBorder,
    error            = RgError,
    onError          = RgWhite
)

@Composable
fun RoadGuardTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RoadGuardColorScheme,
        typography = RgTypography,
        content = content
    )
}