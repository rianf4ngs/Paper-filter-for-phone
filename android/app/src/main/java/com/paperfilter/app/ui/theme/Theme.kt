package com.paperfilter.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF8A5A2B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE0B8),
    onPrimaryContainer = Color(0xFF3A2500),
    secondary = Color(0xFF6B5B45),
    background = Color(0xFFFDF8F0),
    surface = Color(0xFFFFFBF4),
    onBackground = Color(0xFF201B14),
    onSurface = Color(0xFF201B14)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFC98A),
    onPrimary = Color(0xFF3A2500),
    primaryContainer = Color(0xFF5C3F16),
    onPrimaryContainer = Color(0xFFFFE0B8),
    secondary = Color(0xFFD8C3A6),
    background = Color(0xFF17130E),
    surface = Color(0xFF1E1A14),
    onBackground = Color(0xFFEDE1D4),
    onSurface = Color(0xFFEDE1D4)
)

@Composable
fun PaperFilterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
