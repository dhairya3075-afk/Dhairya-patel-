package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = GoldAccentLight,
    onPrimary = GoldPrimaryDark,
    primaryContainer = GoldPrimary,
    onPrimaryContainer = GoldAccentLight,
    secondary = GoldAccent,
    onSecondary = GoldPrimaryDark,
    secondaryContainer = DarkCardBg,
    onSecondaryContainer = GoldAccentLight,
    tertiary = GoldPrimaryLight,
    background = DarkCanvasBg,
    onBackground = TextPrimaryLight,
    surface = DarkSurfaceBg,
    onSurface = TextPrimaryLight,
    surfaceVariant = DarkCardBg,
    onSurfaceVariant = TextSecondaryLight,
    outline = DarkBorder
)

private val LightColorScheme = lightColorScheme(
    primary = GoldPrimary,
    onPrimary = WarmCreamBg,
    primaryContainer = GoldPrimaryLight,
    onPrimaryContainer = WarmCreamBg,
    secondary = GoldAccent,
    onSecondary = WarmCreamBg,
    secondaryContainer = WarmCardBg,
    onSecondaryContainer = GoldPrimary,
    tertiary = GoldAccentDark,
    background = WarmCreamBg,
    onBackground = TextPrimaryDark,
    surface = WarmCreamSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = WarmCardBg,
    onSurfaceVariant = TextSecondaryDark,
    outline = WarmBorder
)

@Composable
fun MyApplicationTheme(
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
