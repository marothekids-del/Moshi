package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val MoshiDarkColorScheme = darkColorScheme(
    primary = MoshiPrimary,
    onPrimary = Color.White,
    primaryContainer = MoshiSurfaceElevated,
    onPrimaryContainer = MoshiPrimaryVariant,
    secondary = MoshiSecondary,
    onSecondary = Color.Black,
    secondaryContainer = MoshiSurfaceLight,
    onSecondaryContainer = MoshiSecondary,
    background = MoshiBackground,
    onBackground = MoshiTextPrimary,
    surface = MoshiSurface,
    onSurface = MoshiTextPrimary,
    surfaceVariant = MoshiSurfaceElevated,
    onSurfaceVariant = MoshiTextSecondary,
    outline = MoshiBorder,
    tertiary = MoshiAccentOrange,
    onTertiary = Color.White
)

val MoshiLightColorScheme = lightColorScheme(
    primary = MoshiPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = MoshiPrimary,
    secondary = Color(0xFF0891B2),
    onSecondary = Color.White,
    background = Color(0xFFF8F7FC),
    onBackground = Color(0xFF13101E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF13101E),
    surfaceVariant = Color(0xFFF1EFF8),
    onSurfaceVariant = Color(0xFF555068),
    outline = Color(0xFFD6D1E6),
    tertiary = MoshiAccentOrange
)

@Composable
fun MoshiTheme(
    darkTheme: Boolean = true, // Default to dark creative suite theme
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MoshiDarkColorScheme else MoshiLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// Backward-compatible alias
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) = MoshiTheme(darkTheme = darkTheme, content = content)
