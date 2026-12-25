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
    val sidebar: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val glassTint: Color,
    val outline: Color,
    val accent: Color,
    val accentDeep: Color,
    val onAmber: Color,
    val danger: Color,
    val sage: Color,
    val lavender: Color,
    val ringTrack: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
)

private object Palette {
    val MossBlack = Color(0xFF1A1E1B)
    val MossSidebarDark = Color(0xFF141815)
    val MossPanelDark = Color(0xFF222723)
    val MossPanelRaisedDark = Color(0xFF2A3029)
    val MossBorderDark = Color(0xFF343B32)
    val MossBorderSubtleDark = Color(0xFF2E352C)
    val MossInk = Color(0xFFEFEFE7)
    val MossMutedDark = Color(0xFF9BA394)
    val MossAccent = Color(0xFFE8E6B7)
    val MossAccentDark = Color(0xFF303627)
    val MossSageDark = Color(0xFFB4C69C)
    val MossAmberDark = Color(0xFFD4B28B)
    val MossLavenderDark = Color(0xFFC5B7D1)
    val MossDangerDark = Color(0xFFD49A86)
    val MossRingTrackDark = Color(0xFF394134)

    val PaperCanvas = Color(0xFFF4F3EB)
    val PaperSidebar = Color(0xFFEEEEE4)
    val PaperPanel = Color(0xFFFCFCF6)
    val PaperRaised = Color(0xFFEEEEE4)
    val PaperBorder = Color(0xFFDEDFD1)
    val PaperBorderSubtle = Color(0xFFE7E7DC)
    val PaperInk = Color(0xFF30392D)
    val PaperMuted = Color(0xFF79816E)
    val PaperAccent = Color(0xFFD6DBA7)
    val PaperAccentDeep = Color(0xFFC3C993)
    val PaperAccentInk = Color(0xFF34412B)
    val PaperSage = Color(0xFF71835D)
    val PaperAmber = Color(0xFFA47C49)
    val PaperLavender = Color(0xFF8D789C)
    val PaperDanger = Color(0xFFB76F57)
    val PaperRingTrack = Color(0xFFE2E5D5)

    val GlassDark = Color(0xE6222723)
    val GlassLight = Color(0xE6FCFCF6)
}

val TiringDarkColors = TiringColors(
    isDark = true,
    ink = Palette.MossInk,
    mist = Palette.MossMutedDark,
    background = Palette.MossBlack,
    sidebar = Palette.MossSidebarDark,
    surface = Palette.MossPanelDark,
    surfaceElevated = Palette.MossPanelRaisedDark,
    glassTint = Palette.GlassDark,
    outline = Palette.MossBorderDark,
    accent = Palette.MossAccent,
    accentDeep = Palette.MossSageDark,
    onAmber = Palette.MossAccentDark,
    danger = Palette.MossDangerDark,
    sage = Palette.MossSageDark,
    lavender = Palette.MossLavenderDark,
    ringTrack = Palette.MossRingTrackDark,
    gradientStart = Palette.MossPanelDark,
    gradientEnd = Palette.MossBlack,
)

val TiringLightColors = TiringColors(
    isDark = false,
    ink = Palette.PaperInk,
    mist = Palette.PaperMuted,
    background = Palette.PaperCanvas,
    sidebar = Palette.PaperSidebar,
    surface = Palette.PaperPanel,
    surfaceElevated = Palette.PaperRaised,
    glassTint = Palette.GlassLight,
    outline = Palette.PaperBorder,
    accent = Palette.PaperAccent,
    accentDeep = Palette.PaperAccentDeep,
    onAmber = Palette.PaperAccentInk,
    danger = Palette.PaperDanger,
    sage = Palette.PaperSage,
    lavender = Palette.PaperLavender,
    ringTrack = Palette.PaperRingTrack,
    gradientStart = Color(0xFFF7F6EF),
    gradientEnd = Palette.PaperCanvas,
)

internal val TiringDarkScheme = darkColorScheme(
    primary = Palette.MossAccent,
    onPrimary = Palette.MossAccentDark,
    primaryContainer = Palette.MossPanelRaisedDark,
    onPrimaryContainer = Palette.MossAccent,
    secondary = Palette.MossSageDark,
    onSecondary = Palette.MossAccentDark,
    tertiary = Palette.MossLavenderDark,
    onTertiary = Palette.MossBlack,
    background = Palette.MossBlack,
    onBackground = Palette.MossInk,
    surface = Palette.MossPanelDark,
    onSurface = Palette.MossInk,
    surfaceVariant = Palette.MossPanelRaisedDark,
    onSurfaceVariant = Palette.MossMutedDark,
    surfaceContainer = Palette.MossPanelDark,
    surfaceContainerHigh = Palette.MossPanelRaisedDark,
    outline = Palette.MossBorderDark,
    outlineVariant = Palette.MossBorderSubtleDark,
    error = Palette.MossDangerDark,
    onError = Palette.MossBlack,
    scrim = Color(0xCC0C100D),
)

internal val TiringLightScheme = lightColorScheme(
    primary = Palette.PaperAccentInk,
    onPrimary = Palette.PaperPanel,
    primaryContainer = Palette.PaperAccent,
    onPrimaryContainer = Palette.PaperAccentInk,
    secondary = Palette.PaperSage,
    onSecondary = Palette.PaperPanel,
    tertiary = Palette.PaperLavender,
    onTertiary = Palette.PaperPanel,
    background = Palette.PaperCanvas,
    onBackground = Palette.PaperInk,
    surface = Palette.PaperPanel,
    onSurface = Palette.PaperInk,
    surfaceVariant = Palette.PaperRaised,
    onSurfaceVariant = Palette.PaperMuted,
    surfaceContainer = Palette.PaperRaised,
    surfaceContainerHigh = Palette.PaperRaised,
    outline = Palette.PaperBorder,
    outlineVariant = Palette.PaperBorderSubtle,
    error = Palette.PaperDanger,
    onError = Palette.PaperPanel,
    scrim = Color(0x66000000),
)

val LocalTiringColors = staticCompositionLocalOf { TiringDarkColors }
