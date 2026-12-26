package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RecapHoodAmoledColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = AmoledBlack,
    primaryContainer = GraphiteElevated,
    onPrimaryContainer = PureWhite,
    secondary = PlatinumLight,
    onSecondary = AmoledBlack,
    secondaryContainer = CarbonSurface,
    onSecondaryContainer = PlatinumLight,
    tertiary = AmberFeatured,
    onTertiary = AmoledBlack,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberFeatured,
    background = AmoledBlack,
    onBackground = PureWhite,
    surface = ObsidianSurface,
    onSurface = PureWhite,
    surfaceVariant = CarbonSurface,
    onSurfaceVariant = SilverText,
    surfaceContainerLowest = AmoledBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = CarbonSurface,
    surfaceContainerHigh = GraphiteElevated,
    surfaceContainerHighest = GraphiteElevated,
    outline = PlatinumStroke,
    outlineVariant = SubtleGlassStroke,
    error = CrimsonAlert,
    onError = PureWhite,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonAlert,
)

val RecapHoodShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun RecapHoodTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = RecapHoodAmoledColorScheme,
        typography = Typography,
        shapes = RecapHoodShapes,
        content = content,
    )
}
