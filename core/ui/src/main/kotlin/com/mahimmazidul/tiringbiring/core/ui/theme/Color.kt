package com.mahimmazidul.tiringbiring.core.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class TiringColors(
    val isDark: Boolean,
    val ink: Color,
    val mist: Color,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val glassTint: Color,
    val outline: Color,
    val amber: Color,
    val amberDeep: Color,
    val onAmber: Color,
    val ember: Color,
    val sage: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
)

private object Palette {
    val Navy950 = Color(0xFF0B1120)
    val Navy900 = Color(0xFF101B30)
    val Navy850 = Color(0xFF141E33)
    val Navy800 = Color(0xFF1B2740)
    val Navy700 = Color(0xFF243352)
    val Navy600 = Color(0xFF2A3A57)
    val Slate400 = Color(0xFF9AA8BF)

    val Amber400 = Color(0xFFF2B544)
    val Amber600 = Color(0xFFC8871F)
    val Amber700 = Color(0xFFB8761A)
    val AmberOn = Color(0xFF1A1206)
    val AmberOnLight = Color(0xFFFFF8EC)

    val Cream100 = Color(0xFFF4EFE6)
    val Paper50 = Color(0xFFFBF7F0)
    val Paper100 = Color(0xFFF3EDE3)
    val PaperOutline = Color(0xFFDDD4C6)
    val Ink900 = Color(0xFF172033)
    val Slate500 = Color(0xFF5D6B80)

    val Ember400 = Color(0xFFE2645A)
    val Ember600 = Color(0xFFB3402F)
    val Sage300 = Color(0xFF6FBF8B)
    val Sage600 = Color(0xFF2F7D53)

    val GlassDark = Color(0x99202840)
    val GlassLight = Color(0xB3FFFFFF)
}

val TiringDarkColors = TiringColors(
    isDark = true,
    ink = Palette.Cream100,
    mist = Palette.Slate400,
    background = Palette.Navy950,
    surface = Palette.Navy850,
    surfaceElevated = Palette.Navy800,
    glassTint = Palette.GlassDark,
    outline = Palette.Navy600,
    amber = Palette.Amber400,
    amberDeep = Palette.Amber600,
    onAmber = Palette.AmberOn,
    ember = Palette.Ember400,
    sage = Palette.Sage300,
    gradientStart = Palette.Navy900,
    gradientEnd = Palette.Navy950,
)

val TiringLightColors = TiringColors(
    isDark = false,
    ink = Palette.Ink900,
    mist = Palette.Slate500,
    background = Palette.Paper50,
    surface = Color.White,
    surfaceElevated = Palette.Paper100,
    glassTint = Palette.GlassLight,
    outline = Palette.PaperOutline,
    amber = Palette.Amber700,
    amberDeep = Palette.Amber600,
    onAmber = Palette.AmberOnLight,
    ember = Palette.Ember600,
    sage = Palette.Sage600,
    gradientStart = Color(0xFFFFF9F0),
    gradientEnd = Palette.Paper100,
)

internal val TiringDarkScheme = darkColorScheme(
    primary = Palette.Amber400,
    onPrimary = Palette.AmberOn,
    primaryContainer = Palette.Navy700,
    onPrimaryContainer = Palette.Amber400,
    secondary = Palette.Amber600,
    onSecondary = Palette.AmberOn,
    tertiary = Palette.Sage300,
    onTertiary = Palette.Navy950,
    background = Palette.Navy950,
    onBackground = Palette.Cream100,
    surface = Palette.Navy850,
    onSurface = Palette.Cream100,
    surfaceVariant = Palette.Navy800,
    onSurfaceVariant = Palette.Slate400,
    surfaceContainer = Palette.Navy800,
    surfaceContainerHigh = Palette.Navy700,
    outline = Palette.Navy600,
    outlineVariant = Palette.Navy700,
    error = Palette.Ember400,
    onError = Palette.Navy950,
    scrim = Color(0xCC05080F),
)

internal val TiringLightScheme = lightColorScheme(
    primary = Palette.Amber700,
    onPrimary = Palette.AmberOnLight,
    primaryContainer = Palette.Paper100,
    onPrimaryContainer = Palette.Amber700,
    secondary = Palette.Amber600,
    onSecondary = Palette.AmberOnLight,
    tertiary = Palette.Sage600,
    onTertiary = Color.White,
    background = Palette.Paper50,
    onBackground = Palette.Ink900,
    surface = Color.White,
    onSurface = Palette.Ink900,
    surfaceVariant = Palette.Paper100,
    onSurfaceVariant = Palette.Slate500,
    surfaceContainer = Palette.Paper100,
    surfaceContainerHigh = Palette.Paper100,
    outline = Palette.PaperOutline,
    outlineVariant = Palette.PaperOutline,
    error = Palette.Ember600,
    onError = Color.White,
    scrim = Color(0x66000000),
)

val LocalTiringColors = staticCompositionLocalOf { TiringDarkColors }
