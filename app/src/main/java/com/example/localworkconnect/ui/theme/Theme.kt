package com.example.localworkconnect.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = ForestGreenDark,
    onPrimaryContainer = HarvestGoldLight,
    secondary = FoliageGreen,
    onSecondary = Color.White,
    secondaryContainer = ForestGreenLight,
    onSecondaryContainer = SageSurface,
    tertiary = HarvestGold,
    onTertiary = TextForest,
    tertiaryContainer = TerracottaDark,
    onTertiaryContainer = TerracottaLight,
    background = DarkBackground,
    onBackground = CreamBackground,
    surface = DarkSurface,
    onSurface = CreamBackground,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = HarvestGoldLight,
    outline = ForestGreenLight
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = SageSurface,
    onPrimaryContainer = ForestGreen,
    secondary = FoliageGreen,
    onSecondary = Color.White,
    secondaryContainer = HarvestGoldLight,
    onSecondaryContainer = ForestGreen,
    tertiary = HarvestGold,
    onTertiary = TextForest,
    tertiaryContainer = TerracottaLight,
    onTertiaryContainer = TerracottaDark,
    background = CreamBackground,
    onBackground = TextForest,
    surface = Color.White,
    onSurface = TextForest,
    surfaceVariant = CreamSurface,
    onSurfaceVariant = TextMuted,
    outline = BorderLight
)

@Composable
fun LocalWorkConnectTheme(
    darkTheme: Boolean = false, // KaamSetu uses its signature brand cream palette
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
