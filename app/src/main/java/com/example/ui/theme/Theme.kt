package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KalaDarkColorScheme = darkColorScheme(
    primary = AmberGold,
    onPrimary = AmberOnPrimary,
    primaryContainer = AmberGoldDark,
    onPrimaryContainer = AmberGoldBright,
    secondary = StudioCyan,
    onSecondary = CyanOnSecondary,
    secondaryContainer = StudioCyanDark,
    onSecondaryContainer = StudioCyanBright,
    tertiary = StudioCoral,
    onTertiary = ObsidianBg,
    tertiaryContainer = StudioCoralDark,
    onTertiaryContainer = StudioCoral,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = StudioSurface,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioSurfaceElevated,
    surfaceContainerHigh = StudioSurfaceHigh,
    surfaceContainerHighest = StudioSurfaceHighest,
    outline = StudioBorder,
    outlineVariant = StudioBorderSubtle,
    error = StatusErrorRed,
    onError = ObsidianBg,
    errorContainer = StatusErrorBg,
    onErrorContainer = StatusErrorRed
)

private val KalaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KalaStudioTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = KalaDarkColorScheme,
        typography = AppTypography,
        shapes = KalaShapes,
        content = content
    )
}
