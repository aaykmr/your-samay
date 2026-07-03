package com.yoursamay.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Primary = Color(0xFF6C63FF)
private val Background = Color(0xFF0F1020)
private val Surface = Color(0xFF1A1B2E)

private val DarkColors = darkColorScheme(
    primary = Primary,
    background = Background,
    surface = Surface,
    onPrimary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

private val LightColors = lightColorScheme(
    primary = Primary,
    background = Color(0xFFF5F5FA),
    surface = Color.White
)

@Composable
fun YourSamayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
