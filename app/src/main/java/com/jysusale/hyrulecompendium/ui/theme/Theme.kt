package com.jysusale.hyrulecompendium.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = ForestGreen,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = Moss,
    background = Parchment,
    surface = Parchment
)

private val DarkColors = darkColorScheme(
    primary = ForestGreenDark,
    onPrimary = DeepForest,
    secondary = MossDark,
    background = DeepForest,
    surface = DeepSurface
)

@Composable
fun HyruleCompendiumTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
