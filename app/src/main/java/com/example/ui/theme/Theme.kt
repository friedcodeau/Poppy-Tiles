package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightPoppyColors = lightColorScheme(
    primary = CandyBerry,
    onPrimary = Color.White,
    primaryContainer = CandyBerryLight,
    onPrimaryContainer = DeepPlumInk,
    secondary = GrapeSpark,
    onSecondary = Color.White,
    secondaryContainer = GrapeSparkContainer,
    onSecondaryContainer = DeepPlumInk,
    tertiary = MintPop,
    onTertiary = Color.White,
    tertiaryContainer = MintPopContainer,
    onTertiaryContainer = DeepPlumInk,
    background = WarmCreamSky,
    onBackground = DeepPlumInk,
    surface = SoftCloudWhite,
    onSurface = DeepPlumInk,
    surfaceVariant = SoftBlushSurface,
    onSurfaceVariant = SoftPlumMuted,
    outline = PastelOutline
)

val PoppyShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

/**
 * Locked to bright sunny pastel LightPoppyColors so toddler surfaces, modals, and
 * pastel backdrops always stay visually harmonious even on devices using system dark mode.
 */
@Composable
fun PoppyTilesTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightPoppyColors,
        typography = PoppyTypography,
        shapes = PoppyShapes,
        content = content
    )
}
