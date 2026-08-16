package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = BrandPrimaryDark,
    onPrimary = Color(0xFF0B1120),
    primaryContainer = BrandPrimaryContainerDark,
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = BrandSecondaryDark,
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = BrandSecondaryContainerDark,
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = BrandTertiaryDark,
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = BrandTertiaryContainerDark,
    onTertiaryContainer = Color(0xFFFEF3C7),
    background = BrandBackgroundDark,
    onBackground = Color(0xFFF1F5F9),
    surface = BrandSurfaceDark,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = BrandSurfaceVariantDark,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = BrandOutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = Color.White,
    primaryContainer = BrandPrimaryContainer,
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = BrandSecondary,
    onSecondary = Color.White,
    secondaryContainer = BrandSecondaryContainer,
    onSecondaryContainer = Color(0xFF134E4A),
    tertiary = BrandTertiary,
    onTertiary = Color.White,
    tertiaryContainer = BrandTertiaryContainer,
    onTertiaryContainer = Color(0xFF78350F),
    background = BrandBackgroundLight,
    onBackground = Color(0xFF0F172A),
    surface = BrandSurfaceLight,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = BrandSurfaceVariantLight,
    onSurfaceVariant = Color(0xFF334155),
    outline = BrandOutlineLight
)

@Composable
fun DeliveryPlatformTheme(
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
