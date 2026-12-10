package com.example.myapplication.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ForestGreenPrimary = Color(0xFF1B5E20)
val ForestGreenContainer = Color(0xFFD8F3DC)
val TealAccent = Color(0xFF0E7490)
val TealContainer = Color(0xFFE0F2FE)
val AmberAccent = Color(0xFFD97706)
val AmberContainer = Color(0xFFFEF3C7)
val IndigoAccent = Color(0xFF4338CA)
val IndigoContainer = Color(0xFFE0E7FF)
val SoftBackground = Color(0xFFF3F6FA)
val CardSurface = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF141B24)
val TextSecondary = Color(0xFF5B6675)
val DangerRed = Color(0xFFDC2626)
val DangerContainer = Color(0xFFFEE2E2)
val EmeraldHeaderStart = Color(0xFF14532D)
val TealHeaderEnd = Color(0xFF0E7490)

private val TernakColorScheme = lightColorScheme(
    primary = ForestGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = ForestGreenContainer,
    onPrimaryContainer = Color(0xFF081C15),
    secondary = AmberAccent,
    onSecondary = Color.White,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = TealAccent,
    onTertiary = Color.White,
    tertiaryContainer = TealContainer,
    onTertiaryContainer = Color(0xFF083344),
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