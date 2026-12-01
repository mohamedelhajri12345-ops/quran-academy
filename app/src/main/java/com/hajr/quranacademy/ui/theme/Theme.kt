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
    primary = Emerald,
    onPrimary = White,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = White,
    secondary = Gold,
    onSecondary = Navy,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = Navy,
    tertiary = Teal,
    onTertiary = White,
    background = Ivory,
    onBackground = Navy,
    surface = White,
    onSurface = Navy,
    surfaceVariant = IvoryDeep,
    onSurfaceVariant = Navy,
    outline = Teal
)

private val DarkColors = darkColorScheme(
    primary = Teal,
    onPrimary = DarkSurface,
    primaryContainer = Emerald,
    onPrimaryContainer = White,
    secondary = Gold,
    onSecondary = DarkSurface,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = Navy,
    tertiary = GoldSoft,
    onTertiary = DarkSurface,
    background = DarkSurface,
    onBackground = DarkText,
    surface = DarkCard,
    onSurface = DarkText,
    surfaceVariant = DarkCard,
    onSurfaceVariant = DarkText,
    outline = Teal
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
            window.statusBarColor = colors.primary.toArgb()
            WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false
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
