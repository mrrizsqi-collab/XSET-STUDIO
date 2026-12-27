package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = MintPrimary,
    onPrimary = Color.White,
    primaryContainer = MintContainer,
    onPrimaryContainer = OnMintContainer,
    secondary = ChartCyanInk,
    onSecondary = Color.White,
    secondaryContainer = ChartCyanBg,
    onSecondaryContainer = ChartCyanInk,
    tertiary = ChartYellowInk,
    onTertiary = Color.White,
    tertiaryContainer = ChartYellowBg,
    onTertiaryContainer = ChartYellowInk,
    background = CanvasBackground,
    onBackground = InkPrimary,
    surface = CardSurface,
    onSurface = InkPrimary,
    surfaceVariant = CardSurfaceAlt,
    onSurfaceVariant = InkSecondary,
    outline = BorderStrong,
    outlineVariant = BorderHairline,
    error = ChartCoralInk,
    onError = Color.White,
    errorContainer = ChartCoralBg,
    onErrorContainer = ChartCoralInk
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkMintPrimary,
    onPrimary = DarkOnMintPrimary,
    primaryContainer = DarkMintContainer,
    onPrimaryContainer = DarkOnMintContainer,
    secondary = ChartCyan,
    onSecondary = Color(0xFF00344A),
    secondaryContainer = Color(0xFF143C4F),
    onSecondaryContainer = Color(0xFFC2EDFF),
    tertiary = ChartYellow,
    onTertiary = Color(0xFF3E2D00),
    tertiaryContainer = Color(0xFF4F3D0B),
    onTertiaryContainer = Color(0xFFFFE59E),
    background = DarkBackground,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceAlt,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = ChartCoral,
    onError = Color(0xFF450B08),
    errorContainer = Color(0xFF5A1D19),
    onErrorContainer = Color(0xFFFFD1CE)
)

val SetStudioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SetStudioTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = SetStudioShapes,
        content = content
    )
}
