package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MonUnoColorScheme = darkColorScheme(
    primary = ChampionGold,
    onPrimary = DialogueInk,
    primaryContainer = StadiumElevated,
    onPrimaryContainer = InkLight,
    secondary = WaterBlue,
    onSecondary = InkLight,
    secondaryContainer = StadiumCard,
    onSecondaryContainer = InkLight,
    tertiary = FireRed,
    onTertiary = InkLight,
    background = StadiumDeep,
    onBackground = InkLight,
    surface = StadiumSurface,
    onSurface = InkLight,
    surfaceVariant = StadiumCard,
    onSurfaceVariant = InkMuted,
    outline = StadiumBorder,
    error = HpRed,
    onError = InkLight
)

@Composable
fun MonUnoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MonUnoColorScheme,
        typography = MonUnoTypography,
        content = content
    )
}
