package com.hajr.quranacademy.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Quran Academy 2.0 palette — single source of truth.
 * Light theme follows the specification exactly; dark theme is a separately
 * designed green-black scheme, never an inversion of the light one.
 */
object Palette {
    // Light
    val Primary = Color(0xFF075B46)          // deep emerald
    val Secondary = Color(0xFF103D35)        // forest green
    val Navy = Color(0xFF172C3A)
    val Teal = Color(0xFF6D9E91)             // soft muted teal
    val Gold = Color(0xFFB89A5A)             // muted gold (sparingly)
    val Background = Color(0xFFF1F5F4)       // cool neutral, not cream
    val SurfaceSunken = Color(0xFFE8EFEC)
    val Card = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF1B2C2A)
    val TextSecondary = Color(0xFF64736F)
    val Divider = Color(0xFFDCE5E1)
    val Success = Color(0xFF367A5D)
    val Warning = Color(0xFFB98535)
    val Error = Color(0xFFB84E4E)

    // Dark (deep green-black)
    val DarkBackground = Color(0xFF0C1A17)
    val DarkSurface = Color(0xFF12241F)
    val DarkCard = Color(0xFF17302A)
    val DarkTextPrimary = Color(0xFFE9F1EE)
    val DarkTextSecondary = Color(0xFF9DB2AC)
    val DarkDivider = Color(0xFF254038)
    val DarkEmerald = Color(0xFF54AE90)
    val DarkGold = Color(0xFFCDB078)
}

// Legacy names kept so existing screens keep compiling without edits.
val Emerald = Palette.Primary
val EmeraldDark = Palette.Secondary
val Navy = Palette.Navy
val Ivory = Palette.Background
val IvoryDeep = Palette.SurfaceSunken
val Gold = Palette.Gold
val GoldSoft = Color(0xFFE3D6B6)
val Teal = Palette.Teal
val White = Palette.Card
val DarkSurface = Palette.DarkBackground
val DarkCard = Palette.DarkCard
val DarkText = Palette.DarkTextPrimary
