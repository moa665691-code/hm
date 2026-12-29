package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FramesDarkColorScheme = darkColorScheme(
    primary = BurntOrange,
    onPrimary = OnPosterPrimary,
    primaryContainer = BurntOrangeContainer,
    onPrimaryContainer = EspressoInk,
    secondary = BurntOrangeBright,
    onSecondary = OnPosterPrimary,
    secondaryContainer = CreamSurface,
    onSecondaryContainer = EspressoInk,
    tertiary = SageOlive,
    onTertiary = CinemaCharcoal,
    tertiaryContainer = SageContainer,
    onTertiaryContainer = EspressoInk,
    background = IvoryCanvas,
    onBackground = EspressoInk,
    surface = PaperElevated,
    onSurface = EspressoInk,
    surfaceVariant = CreamSurface,
    onSurfaceVariant = EspressoMuted,
    surfaceContainerLowest = CinemaCharcoal,
    surfaceContainerLow = IvorySubtle,
    surfaceContainer = PaperElevated,
    surfaceContainerHigh = CreamSurface,
    surfaceContainerHighest = WarmSand,
    outline = WarmHairline,
    outlineVariant = WarmSand,
    error = TerracottaRose,
    onError = OnPosterPrimary,
    errorContainer = TerracottaContainer,
    onErrorContainer = EspressoInk,
)

// OpenDesign radius tiers: tighter on micro-badges/controls, softer on cards & sheets
val FramesShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun FramesTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = FramesDarkColorScheme,
        typography = FramesTypography,
        shapes = FramesShapes,
        content = content,
    )
}
