package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val ClockDarkColorScheme = darkColorScheme(
    primary = AmberOrange,
    onPrimary = Obsidian,
    primaryContainer = AmberOrangeDim,
    onPrimaryContainer = AmberOrangeSoft,
    secondary = SilverText,
    onSecondary = Obsidian,
    secondaryContainer = ObsidianElevated,
    onSecondaryContainer = IvoryText,
    tertiary = EmeraldStart,
    onTertiary = Obsidian,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldStart,
    error = CrimsonStop,
    onError = IvoryText,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonStop,
    background = Obsidian,
    onBackground = IvoryText,
    surface = ObsidianSurface,
    onSurface = IvoryText,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = SilverText,
    surfaceContainerLowest = Obsidian,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianElevated,
    surfaceContainerHighest = SlateCircle,
    outline = HairlineOutline,
    outlineVariant = SubtleOutline
)

private val ClockShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ClockTheme(content: @Composable () -> Unit) {
    // Always uses the signature dark horology theme with amber accents,
    // matching .preferredColorScheme(.dark) and .tint(.orange) from the design.
    MaterialTheme(
        colorScheme = ClockDarkColorScheme,
        typography = ClockTypography,
        shapes = ClockShapes,
        content = content
    )
}
