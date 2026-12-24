package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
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

private val DarkPoppyColors = darkColorScheme(
    primary = Color(0xFFFF75A5),
    onPrimary = DeepPlumInk,
    primaryContainer = Color(0xFF6B1E41),
    onPrimaryContainer = Color(0xFFFFD8E6),
    secondary = Color(0xFFB394FF),
    onSecondary = DeepPlumInk,
    secondaryContainer = Color(0xFF422C75),
    onSecondaryContainer = Color(0xFFEDE4FF),
    tertiary = Color(0xFF4CE5BE),
    onTertiary = DeepPlumInk,
    tertiaryContainer = Color(0xFF104F40),
    onTertiaryContainer = Color(0xFFD1FAF0),
    background = TwilightCanvas,
    onBackground = TwilightOnSurface,
    surface = TwilightSurface,
    onSurface = TwilightOnSurface,
    surfaceVariant = TwilightContainer,
    onSurfaceVariant = TwilightMuted,
    outline = Color(0xFF524075)
)

val PoppyShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun PoppyTilesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkPoppyColors else LightPoppyColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PoppyTypography,
        shapes = PoppyShapes,
        content = content
    )
}
