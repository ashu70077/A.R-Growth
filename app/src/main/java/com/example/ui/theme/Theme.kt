package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ARGrowthDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color(0xFF031A0D),
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = VipGold,
    onSecondary = Color(0xFF281800),
    secondaryContainer = VipGoldContainer,
    onSecondaryContainer = VipGoldLight,
    tertiary = EmeraldLight,
    onTertiary = Color(0xFF00220F),
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = DarkCardBorder,
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun ARGrowthTheme(
    darkTheme: Boolean = true, // Default to premium dark fintech theme
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ARGrowthDarkColorScheme,
        typography = Typography,
        content = content
    )
}
