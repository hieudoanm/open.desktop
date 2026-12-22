package org.open.desktop.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import org.open.desktop.core.AccentColour
import org.open.desktop.core.ThemeMode
import org.open.desktop.core.WallpaperStyle

private fun accent(colour: AccentColour): Color =
    when (colour) {
        AccentColour.RED -> Color(0xFFE12B26)
        AccentColour.WHITE -> Color(0xFFF5F5F5)
    }

private fun openDesktopColorScheme(
    dark: Boolean,
    selectedAccent: Color,
): ColorScheme {
    val accentIsLight = selectedAccent == Color(0xFFF5F5F5)
    val onAccent = if (accentIsLight) Color(0xFF111111) else Color(0xFFFFFFFF)
    return if (dark) {
        darkColorScheme(
            primary = selectedAccent,
            onPrimary = onAccent,
            primaryContainer = selectedAccent,
            onPrimaryContainer = onAccent,
            secondaryContainer = selectedAccent.copy(alpha = 0.28f),
            onSecondaryContainer = Color(0xFFF5F5F5),
            background = Color(0xFF000000),
            surface = Color(0xFF0D0D0D),
            surfaceVariant = Color(0xFF1A1A1A),
            onBackground = Color(0xFFF5F5F5),
            onSurface = Color(0xFFF5F5F5),
            outline = Color(0xFF2E2E2E),
        )
    } else {
        lightColorScheme(
            primary = if (accentIsLight) Color(0xFF111111) else selectedAccent,
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = if (accentIsLight) Color(0xFF111111) else selectedAccent,
            onPrimaryContainer = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFE12B26),
            onSecondaryContainer = Color(0xFFFFFFFF),
            background = Color(0xFFFAFAFA),
            surface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFEEEEEE),
            onBackground = Color(0xFF111111),
            onSurface = Color(0xFF111111),
            outline = Color(0xFFD8D8D8),
        )
    }
}

@Composable
private fun OpenDesktopMaterialTheme(
    dark: Boolean,
    accentColour: AccentColour,
    content: @Composable () -> Unit,
) {
    val scheme = openDesktopColorScheme(dark, accent(accentColour))
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalContentColor provides scheme.onBackground, content = content)
    }
}

@Composable
fun OpenDesktopTheme(
    themeMode: ThemeMode,
    accentColour: AccentColour,
    content: @Composable () -> Unit,
) {
    val dark =
        when (themeMode) {
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
    OpenDesktopMaterialTheme(dark = dark, accentColour = accentColour, content = content)
}

@Composable
fun OpenDesktopDesktopTheme(
    accentColour: AccentColour,
    content: @Composable () -> Unit,
) {
    OpenDesktopMaterialTheme(dark = true, accentColour = accentColour, content = content)
}

fun wallpaperBrush(style: WallpaperStyle): Brush =
    when (style) {
        WallpaperStyle.ONYX -> Brush.linearGradient(listOf(Color(0xFF000000), Color(0xFF000000), Color(0xFF000000)))
        WallpaperStyle.GRAPHITE -> Brush.linearGradient(listOf(Color(0xFF0A0A0A), Color(0xFF1C1C1C), Color(0xFF000000)))
        WallpaperStyle.CARBON -> Brush.linearGradient(listOf(Color(0xFF141414), Color(0xFF2A2A2A), Color(0xFF0D0D0D)))
        WallpaperStyle.SIGNAL -> Brush.linearGradient(listOf(Color(0xFF000000), Color(0xFF1A0505), Color(0xFF330A0A)))
    }
