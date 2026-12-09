package com.example.myapplication.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ForestGreenPrimary = Color(0xFF1B5E20)
val ForestGreenContainer = Color(0xFFD8F3DC)
val AmberAccent = Color(0xFFD97706)
val SoftBackground = Color(0xFFF5F7F6)
val CardSurface = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF1A1C1E)
val TextSecondary = Color(0xFF5C6460)
val DangerRed = Color(0xFFDC2626)

private val TernakColorScheme = lightColorScheme(
    primary = ForestGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = ForestGreenContainer,
    onPrimaryContainer = Color(0xFF081C15),
    secondary = AmberAccent,
    onSecondary = Color.White,
    background = SoftBackground,
    surface = CardSurface,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    error = DangerRed
)

@Composable
fun TernakKUTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TernakColorScheme,
        content = content
    )
}