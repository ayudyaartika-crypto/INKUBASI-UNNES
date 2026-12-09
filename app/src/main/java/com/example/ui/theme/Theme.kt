package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = UnnesPurpleDark,
    onPrimary = Color.White,
    primaryContainer = UnnesPurpleLight,
    onPrimaryContainer = UnnesPurpleDark,
    secondary = UnnesGold,
    onSecondary = Slate900,
    secondaryContainer = UnnesGoldLight,
    onSecondaryContainer = Slate900,
    background = Color(0xFFF8FAFC),
    surface = Color.White,
    onBackground = Slate900,
    onSurface = Slate900,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Slate700,
    outline = Slate300
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Maintain consistent high-contrast UNNES light UI across devices
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
