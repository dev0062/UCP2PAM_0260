package com.example.myapplication.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Palet Minimalis Modern (Clean Slate + Muted Sage Emerald + Warm Sand)
val SlatePrimary = Color(0xFF0F172A)
val ForestGreenPrimary = Color(0xFF15803D)
val ForestGreenContainer = Color(0xFFECFDF5)
val TealAccent = Color(0xFF0F766E)
val TealContainer = Color(0xFFF0FDFA)
val AmberAccent = Color(0xFFB45309)
val AmberContainer = Color(0xFFFFFBEB)
val IndigoAccent = Color(0xFF334155)
val IndigoContainer = Color(0xFFF1F5F9)
val SoftBackground = Color(0xFFF8FAFC)
val SurfaceMuted = Color(0xFFEEF2F6)
val BorderSubtle = Color(0xFFE2E8F0)
val CardSurface = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF0F172A)
val TextSecondary = Color(0xFF64748B)
val DangerRed = Color(0xFFDC2626)
val DangerContainer = Color(0xFFFEF2F2)
val EmeraldHeaderStart = Color(0xFF0F172A)
val TealHeaderEnd = Color(0xFF1E293B)

private val TernakColorScheme = lightColorScheme(
    primary = SlatePrimary,
    onPrimary = Color.White,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = SlatePrimary,
    secondary = ForestGreenPrimary,
    onSecondary = Color.White,
    secondaryContainer = ForestGreenContainer,
    onSecondaryContainer = Color(0xFF14532D),
    tertiary = TealAccent,
    onTertiary = Color.White,
    tertiaryContainer = TealContainer,
    onTertiaryContainer = Color(0xFF134E4A),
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
        typography = Typography,
        content = content
    )
}