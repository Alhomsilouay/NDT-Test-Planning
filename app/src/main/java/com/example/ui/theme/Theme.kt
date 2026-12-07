package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Navy950,
    primaryContainer = Navy800,
    onPrimaryContainer = Blue100,
    secondary = Amber500,
    onSecondary = Navy950,
    secondaryContainer = Color(0xFF451A03),
    onSecondaryContainer = Amber100,
    tertiary = Emerald600,
    onTertiary = Color.White,
    background = Navy950,
    onBackground = Slate100,
    surface = Navy900,
    onSurface = Slate100,
    surfaceVariant = Navy800,
    onSurfaceVariant = Slate300,
    outline = Slate600,
    error = Red600,
    onError = Color.White,
)

private val LightColorScheme = lightColorScheme(
    primary = Blue600,
    onPrimary = Color.White,
    primaryContainer = Blue50,
    onPrimaryContainer = Navy900,
    secondary = Amber600,
    onSecondary = Color.White,
    secondaryContainer = Amber50,
    onSecondaryContainer = Navy900,
    tertiary = Emerald600,
    onTertiary = Color.White,
    background = Slate100,
    onBackground = Navy900,
    surface = Color.White,
    onSurface = Navy900,
    surfaceVariant = Slate50,
    onSurfaceVariant = Slate700,
    outline = Slate300,
    error = Red600,
    onError = Color.White,
)

@Composable
fun NdtInspectorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NdtTypography,
        content = content,
    )
}
