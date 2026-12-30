package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HelicaseDarkColorScheme = darkColorScheme(
    primary = BioCyan,
    onPrimary = AbyssBackground,
    primaryContainer = BioCyanDark,
    onPrimaryContainer = BioCyanGlow,
    secondary = BioEmerald,
    onSecondary = AbyssBackground,
    secondaryContainer = BioEmeraldDark,
    onSecondaryContainer = BioEmeraldGlow,
    tertiary = BioAmber,
    onTertiary = AbyssBackground,
    tertiaryContainer = BioAmberDark,
    onTertiaryContainer = BioAmberGlow,
    background = AbyssBackground,
    onBackground = TextPrimary,
    surface = LabSurfaceSolid,
    onSurface = TextPrimary,
    surfaceVariant = LabSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = BoardSubstrate,
    surfaceContainerLow = LabSurfaceSolid,
    surfaceContainer = LabSurfaceElevated,
    surfaceContainerHigh = LabSurfaceHighest,
    surfaceContainerHighest = LabBorder,
    outline = LabBorder,
    outlineVariant = BoardGridLine,
    error = BioCoral,
    onError = AbyssBackground,
    errorContainer = BioCoralDark,
    onErrorContainer = BioCoralGlow
)

val HelicaseShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun HelicaseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HelicaseDarkColorScheme,
        typography = HelicaseTypography,
        shapes = HelicaseShapes,
        content = content
    )
}
