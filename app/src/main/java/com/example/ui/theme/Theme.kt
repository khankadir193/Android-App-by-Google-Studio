package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.data.preferences.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8FD5C2),
    onPrimary = Color(0xFF00372F),
    primaryContainer = NaturalSagePrimaryDark,
    onPrimaryContainer = Color(0xFFD7E5E0),
    secondary = Color(0xFFB6CCC4),
    onSecondary = Color(0xFF21352E),
    secondaryContainer = Color(0xFF384A43),
    onSecondaryContainer = Color(0xFFDCE8E3),
    tertiary = Color(0xFFECC195),
    onTertiary = Color(0xFF492900),
    tertiaryContainer = NaturalTertiaryClayDark,
    onTertiaryContainer = Color(0xFFFBE0C8),
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = OutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = NaturalSagePrimary,
    onPrimary = Color.White,
    primaryContainer = NaturalSecondaryLight,
    onPrimaryContainer = Color(0xFF00201A),
    secondary = NaturalSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE8E3),
    onSecondaryContainer = Color(0xFF0C1D18),
    tertiary = NaturalTertiaryClay,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFBE0C8),
    onTertiaryContainer = Color(0xFF2E1500),
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineLight
)

@Composable
fun LifePilotTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
