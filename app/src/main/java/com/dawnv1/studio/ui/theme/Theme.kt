package com.dawnv1.studio.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Palet lembut sesuai blueprint: sage, biru abu, lavender, krem.
private val Sage = Color(0xFF6B8F71)
private val SageDark = Color(0xFF48664E)
private val DuskBlue = Color(0xFF5B7FA6)
private val Lavender = Color(0xFF8E7CC3)
private val Cream = Color(0xFFF5F1E8)
private val Ink = Color(0xFF26302A)

private val LightColors = lightColorScheme(
    primary = Sage,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE8DC),
    secondary = DuskBlue,
    tertiary = Lavender,
    background = Cream,
    surface = Color(0xFFFBF9F4),
    onBackground = Ink,
    onSurface = Ink,
)

private val DarkColors = darkColorScheme(
    primary = Sage,
    onPrimary = Color.White,
    primaryContainer = SageDark,
    secondary = DuskBlue,
    tertiary = Lavender,
    background = Color(0xFF1E2420),
    surface = Color(0xFF26302A),
    onBackground = Color(0xFFE6EAE4),
    onSurface = Color(0xFFE6EAE4),
)

@Composable
fun DawnTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
