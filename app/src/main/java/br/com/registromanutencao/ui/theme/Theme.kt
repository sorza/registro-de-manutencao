package br.com.registromanutencao.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = CpsRedOnDark,
    onPrimary = CpsRedDark,
    primaryContainer = CpsRedContainerDark,
    onPrimaryContainer = CpsRedLight,
    secondary = Color(0xFFD0C5C9),
    onSecondary = Color(0xFF352F32),
    tertiary = Color(0xFFE0B6C2),
    onTertiary = Color(0xFF482832),
    background = CpsBackgroundDark,
    onBackground = Color(0xFFEAE3E6),
    surface = CpsSurfaceDark,
    onSurface = Color(0xFFEAE3E6),
    surfaceVariant = CpsSurfaceVariantDark,
    onSurfaceVariant = Color(0xFFD0C4C8),
    outline = Color(0xFF9A8D92)
)

private val LightColorScheme = lightColorScheme(
    primary = CpsRed,
    onPrimary = Color.White,
    primaryContainer = CpsRedLight,
    onPrimaryContainer = CpsRedDark,
    secondary = CpsCharcoal,
    onSecondary = Color.White,
    tertiary = Color(0xFF76515D),
    onTertiary = Color.White,
    background = CpsBackground,
    onBackground = Color(0xFF211B1E),
    surface = Color.White,
    onSurface = Color(0xFF211B1E),
    surfaceVariant = CpsSurfaceVariant,
    onSurfaceVariant = Color(0xFF51464A),
    outline = Color(0xFF817478)
)

@Composable
fun RegistroDeManutençãoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}