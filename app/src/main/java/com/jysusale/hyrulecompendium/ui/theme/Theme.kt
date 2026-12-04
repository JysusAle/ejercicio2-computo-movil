package com.jysusale.hyrulecompendium.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = ForestGreen,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = ForestContainer,
    onPrimaryContainer = DeepForest,
    secondary = MutedGold,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    tertiary = Clay,
    onTertiary = androidx.compose.ui.graphics.Color.White,
    background = Parchment,
    onBackground = Ink,
    surface = SurfaceCream,
    onSurface = Ink,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = MutedInk,
    outline = Outline
)

private val DarkColors = darkColorScheme(
    primary = ForestGreenDark,
    onPrimary = DeepForest,
    primaryContainer = ForestContainerDark,
    onPrimaryContainer = LightInk,
    secondary = MutedGoldDark,
    onSecondary = DeepForest,
    tertiary = ClayDark,
    onTertiary = DeepForest,
    background = DeepForest,
    onBackground = LightInk,
    surface = DeepSurface,
    onSurface = LightInk,
    surfaceVariant = DeepSurfaceVariant,
    onSurfaceVariant = LightMutedInk,
    outline = DarkOutline
)

private val BaseTypography = Typography()
private val HyruleTypography = Typography(
    displayLarge = BaseTypography.displayLarge.copy(fontFamily = FontFamily.Serif),
    displayMedium = BaseTypography.displayMedium.copy(fontFamily = FontFamily.Serif),
    headlineLarge = BaseTypography.headlineLarge.copy(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold
    ),
    headlineSmall = BaseTypography.headlineSmall.copy(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold
    ),
    headlineMedium = BaseTypography.headlineMedium.copy(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold
    ),
    titleLarge = BaseTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
)

private val HyruleShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun HyruleCompendiumTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = HyruleTypography,
        shapes = HyruleShapes,
        content = content
    )
}
