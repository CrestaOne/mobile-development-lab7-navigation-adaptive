package com.example.mycity.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MyCityColors = lightColorScheme(
    primary = Color(0xFF006A60),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFA2F2E6),
    onPrimaryContainer = Color(0xFF00201C),
    secondary = Color(0xFF7A5900),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDEA6),
    onSecondaryContainer = Color(0xFF261A00),
    tertiary = Color(0xFF4D635C),
    background = Color(0xFFF6FAF8),
    onBackground = Color(0xFF171D1B),
    surface = Color(0xFFF6FAF8),
    onSurface = Color(0xFF171D1B),
    surfaceVariant = Color(0xFFDBE5E1),
    onSurfaceVariant = Color(0xFF3F4946),
    outlineVariant = Color(0xFFBEC9C4)
)

@Composable
fun MyCityTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MyCityColors,
        content = content
    )
}
