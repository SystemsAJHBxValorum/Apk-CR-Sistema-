package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = BaseAzure,
    secondary = CosmicIris,
    tertiary = BrightTeal,
    background = GhostWhite,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = DeepSlate,
    onBackground = DeepSlate,
    onSurface = DeepSlate,
    surfaceVariant = LightAzure,
    onSurfaceVariant = DeepSlate
)

private val DarkColorScheme = darkColorScheme(
    primary = BaseAzure,
    secondary = CosmicIris,
    tertiary = BrightTeal,
    background = DarkCharcoal,
    surface = Color(0xFF1E1E1E),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // standard uniform branding
    content: @Composable () -> Unit
) {
    // We enforce the beautiful Light-Pure dashboard layout as requested,
    // which has soft moving neural constellations.
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
