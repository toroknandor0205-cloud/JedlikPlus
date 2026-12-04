package com.jedlik.plus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val JedlikColorScheme = darkColorScheme(
    primary = JedlikAccent,
    onPrimary = JedlikWhite,
    primaryContainer = JedlikAccentLight,
    onPrimaryContainer = JedlikWhite,
    secondary = JedlikSecondaryText,
    onSecondary = JedlikPrimaryDark,
    background = JedlikPrimary,
    onBackground = JedlikWhite,
    surface = JedlikPrimaryDark,
    onSurface = JedlikWhite,
    surfaceVariant = JedlikSurface,
    onSurfaceVariant = JedlikSecondaryText,
    error = JedlikAccent,
    onError = JedlikWhite,
    outline = JedlikGlassBorder
)

@Composable
fun JedlikPlusTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JedlikColorScheme,
        typography = JedlikTypography,
        content = content
    )
}
