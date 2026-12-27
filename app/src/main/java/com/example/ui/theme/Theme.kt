package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RoyalTabletopColorScheme = darkColorScheme(
    primary = RoyalGold,
    onPrimary = EspressoDark,
    primaryContainer = WalnutElevated,
    onPrimaryContainer = RoyalGoldBright,
    secondary = LudoRed,
    onSecondary = IvoryText,
    secondaryContainer = WalnutElevated,
    onSecondaryContainer = IvoryText,
    tertiary = LudoGreen,
    onTertiary = IvoryText,
    background = EspressoDark,
    onBackground = IvoryText,
    surface = WalnutSurface,
    onSurface = IvoryText,
    surfaceVariant = WalnutElevated,
    onSurfaceVariant = MutedSand,
    outline = WalnutBorder,
    outlineVariant = WalnutBorder.copy(alpha = 0.5f)
)

private val RoyalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun LudoRoyalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RoyalTabletopColorScheme,
        typography = Typography,
        shapes = RoyalShapes,
        content = content
    )
}
