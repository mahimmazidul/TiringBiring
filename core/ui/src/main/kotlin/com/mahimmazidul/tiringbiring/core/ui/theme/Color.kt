package com.mahimmazidul.tiringbiring.core.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * The palette is paper and ink: warm off-white stock, near-black type, and five saturated
 * accents that each own a section of the app. Nothing is translucent, nothing glows — borders
 * do the work that shadows would do in a softer design.
 *
 * The fields below `onAccent` are the original names the screens were written against. They are
 * kept as aliases so the palette can change without a rename sweep through every feature.
 */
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
    val paper: Color,
    val card: Color,
    val sunk: Color,
    val soft: Color,
    val faint: Color,
    val line: Color,
    val tomato: Color,
    val sun: Color,
    val rose: Color,
    val lake: Color,
    val leaf: Color,
    val onAccent: Color,
    val onLake: Color,
)

private object Paper {
    val Paper = Color(0xFFF1ECE0)
    val Card = Color(0xFFFBF8F1)
    val Sunk = Color(0xFFE8E2D2)
    val Ink = Color(0xFF1C1A15)
    val Soft = Color(0xFF5B5546)
    val Faint = Color(0xFF8C846F)
    val Line = Color(0xFFDAD2BF)

    val Tomato = Color(0xFFEE5B37)
    val Sun = Color(0xFFF3B52F)
    val Rose = Color(0xFFE9799C)
    val Lake = Color(0xFF4A86BC)
    val Leaf = Color(0xFF4FA066)

    val OnLake = Color(0xFF10161C)
    val Danger = Color(0xFFC2412B)
}

private object Night {
    val Paper = Color(0xFF14130F)
    val Card = Color(0xFF1D1B16)
    val Sunk = Color(0xFF0F0E0B)
    val Ink = Color(0xFFF3EEE2)
    val Soft = Color(0xFFB5AE9C)
    val Faint = Color(0xFF7D7767)
    val Line = Color(0xFF34312A)

    val Tomato = Color(0xFFFF6B47)
    val Sun = Color(0xFFF7C14B)
    val Rose = Color(0xFFF08DAB)
    val Lake = Color(0xFF6BA3D6)
    val Leaf = Color(0xFF6BBB82)

    val OnLake = Color(0xFF10161C)
    val Danger = Color(0xFFFF8A73)
}

/** Which section of the app is on screen, and therefore which accent the chrome wears. */
enum class TiringSection {
    TODAY,
    TASKS,
    TIMERS,
    PEOPLE,
    QUOTES,
    REMINDERS,
}

private fun base(isDark: Boolean): TiringColors {
    val paper = if (isDark) Night.Paper else Paper.Paper
    val card = if (isDark) Night.Card else Paper.Card
    val sunk = if (isDark) Night.Sunk else Paper.Sunk
    val ink = if (isDark) Night.Ink else Paper.Ink
    val soft = if (isDark) Night.Soft else Paper.Soft
    val faint = if (isDark) Night.Faint else Paper.Faint
    val line = if (isDark) Night.Line else Paper.Line
    val tomato = if (isDark) Night.Tomato else Paper.Tomato
    val sun = if (isDark) Night.Sun else Paper.Sun
    val rose = if (isDark) Night.Rose else Paper.Rose
    val lake = if (isDark) Night.Lake else Paper.Lake
    val leaf = if (isDark) Night.Leaf else Paper.Leaf

    return TiringColors(
        isDark = isDark,
        ink = ink,
        mist = soft,
        background = paper,
        sidebar = sunk,
        surface = card,
        surfaceElevated = sunk,
        glassTint = card,
        outline = line,
        accent = tomato,
        accentDeep = tomato,
        onAmber = Paper.OnLake,
        danger = if (isDark) Night.Danger else Paper.Danger,
        sage = leaf,
        lavender = rose,
        ringTrack = line,
        gradientStart = paper,
        gradientEnd = paper,
        paper = paper,
        card = card,
        sunk = sunk,
        soft = soft,
        faint = faint,
        line = line,
        tomato = tomato,
        sun = sun,
        rose = rose,
        lake = lake,
        leaf = leaf,
        onAccent = Color(0xFF1C1A15),
        onLake = Paper.OnLake,
    )
}

val TiringDarkColors: TiringColors = base(isDark = true)

val TiringLightColors: TiringColors = base(isDark = false)

/** Repaints the accent for the section that is on screen — today and tasks share the tomato. */
fun TiringColors.forSection(section: TiringSection): TiringColors {
    val sectionAccent = when (section) {
        TiringSection.TODAY, TiringSection.TASKS -> tomato
        TiringSection.TIMERS -> sun
        TiringSection.PEOPLE -> rose
        TiringSection.QUOTES -> lake
        TiringSection.REMINDERS -> leaf
    }
    return copy(accent = sectionAccent, accentDeep = sectionAccent)
}

internal fun TiringColors.toMaterialScheme() = if (isDark) {
    darkColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = card,
        onPrimaryContainer = ink,
        secondary = leaf,
        onSecondary = onAccent,
        tertiary = rose,
        onTertiary = onAccent,
        background = paper,
        onBackground = ink,
        surface = card,
        onSurface = ink,
        surfaceVariant = sunk,
        onSurfaceVariant = soft,
        surfaceContainer = card,
        surfaceContainerHigh = sunk,
        outline = line,
        outlineVariant = line,
        error = danger,
        onError = onAccent,
        scrim = Color(0xCC0C0B08),
    )
} else {
    lightColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = card,
        onPrimaryContainer = ink,
        secondary = leaf,
        onSecondary = onAccent,
        tertiary = rose,
        onTertiary = onAccent,
        background = paper,
        onBackground = ink,
        surface = card,
        onSurface = ink,
        surfaceVariant = sunk,
        onSurfaceVariant = soft,
        surfaceContainer = card,
        surfaceContainerHigh = sunk,
        outline = line,
        outlineVariant = line,
        error = danger,
        onError = Color(0xFFFBF8F1),
        scrim = Color(0x66000000),
    )
}

val LocalTiringColors = staticCompositionLocalOf { TiringLightColors }
