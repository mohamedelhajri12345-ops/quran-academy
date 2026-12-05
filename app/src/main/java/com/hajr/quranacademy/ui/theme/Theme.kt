package com.hajr.quranacademy.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = Palette.Primary,
    onPrimary = Palette.Card,
    primaryContainer = Palette.Secondary,
    onPrimaryContainer = Palette.Card,
    secondary = Palette.Gold,
    onSecondary = Palette.Navy,
    secondaryContainer = Palette.SurfaceSunken,
    onSecondaryContainer = Palette.TextPrimary,
    tertiary = Palette.Teal,
    onTertiary = Palette.Card,
    background = Palette.Background,
    onBackground = Palette.TextPrimary,
    surface = Palette.Card,
    onSurface = Palette.TextPrimary,
    surfaceVariant = Palette.SurfaceSunken,
    onSurfaceVariant = Palette.TextSecondary,
    outline = Palette.Divider,
    outlineVariant = Palette.Divider,
    error = Palette.Error,
    onError = Palette.Card
)

private val DarkColors = darkColorScheme(
    primary = Palette.DarkEmerald,
    onPrimary = Palette.DarkBackground,
    primaryContainer = Palette.Secondary,
    onPrimaryContainer = Palette.DarkTextPrimary,
    secondary = Palette.DarkGold,
    onSecondary = Palette.DarkBackground,
    secondaryContainer = Palette.DarkCard,
    onSecondaryContainer = Palette.DarkTextPrimary,
    tertiary = Palette.Teal,
    onTertiary = Palette.DarkBackground,
    background = Palette.DarkBackground,
    onBackground = Palette.DarkTextPrimary,
    surface = Palette.DarkSurface,
    onSurface = Palette.DarkTextPrimary,
    surfaceVariant = Palette.DarkCard,
    onSurfaceVariant = Palette.DarkTextSecondary,
    outline = Palette.DarkDivider,
    outlineVariant = Palette.DarkDivider,
    error = Palette.Error,
    onError = Palette.DarkTextPrimary
)

/**
 * Root theme. Arabic RTL is enforced for the whole composition regardless of
 * the device language, because every string in the app is Arabic.
 */
@Composable
fun QuranAcademyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val view = LocalContext.current as? Activity

    SideEffect {
        view?.window?.let { window ->
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            // The reader is a white page: status bar icons must be dark to stay visible.
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colors,
            typography = AppTypography,
            content = content
        )
    }
}
