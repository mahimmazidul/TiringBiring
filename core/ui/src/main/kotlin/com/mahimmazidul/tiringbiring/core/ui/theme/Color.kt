package com.mahimmazidul.tiringbiring.core.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * The palette is paper and ink with sage leading: warm off-white stock, near-black type, and one
 * green that most of the app is allowed to rest on. Ember is not a second accent — it is reserved
 * for what is *live* (a running session, a high priority), so a screen that has nothing live on it
 * has no warm colour at all.
 *
 * `accent` is whichever section is on screen; everything else is absolute, so a screen only ever
 * names one moving colour.
 *
 * Four palettes exist: paper (light), night (dark), and a hue-free twin of each. The monochrome
 * twins keep every contrast relationship and drop every hue, so a reader who wants no colour at
 * night gets the same hierarchy in greys.
 */
@Immutable
data class TiringColors(
    val isDark: Boolean,
    val ink: Color,
    val accent: Color,
    val danger: Color,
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
    val sage: Color,
    val ember: Color,
    val tintSage: Color,
    val tintSand: Color,
    val tintClay: Color,
    val tintSlate: Color,
    val tintMoss: Color,
)

/** Light: warm paper, sage accent, ember kept for live things only. */
private object Paper {
    val Base = Color(0xFFF1ECE0)
    val Card = Color(0xFFFBF8F1)
    val Sunk = Color(0xFFE8E2D2)
    val Ink = Color(0xFF1C1A15)
    val Soft = Color(0xFF5B5546)
    val Faint = Color(0xFF8C846F)
    val Line = Color(0xFFDAD2BF)

    val Sage = Color(0xFF4F6E5E)
    val Ember = Color(0xFFE2522D)
    val Tomato = Color(0xFFEE5B37)
    val Sun = Color(0xFFF3B52F)
    val Rose = Color(0xFFE9799C)
    val Lake = Color(0xFF4A86BC)
    val Leaf = Color(0xFF4FA066)

    val TintSage = Color(0xFFDBE4D9)
    val TintSand = Color(0xFFECE1C9)
    val TintClay = Color(0xFFF1DBD1)
    val TintSlate = Color(0xFFD9E2E7)
    val TintMoss = Color(0xFFE4E2D0)

    val OnLake = Color(0xFF10161C)
    val InkOnLight = Color(0xFF1C1A15)
    val Danger = Color(0xFFC2412B)
}

/** Dark: the same room at night. Sage lifts, ember softens to coral. */
private object Night {
    val Paper = Color(0xFF14130F)
    val Card = Color(0xFF1D1B16)
    val Sunk = Color(0xFF0F0E0B)
    val Ink = Color(0xFFF3EEE2)
    val Soft = Color(0xFFB5AE9C)
    val Faint = Color(0xFF7D7767)
    val Line = Color(0xFF34312A)

    val Sage = Color(0xFF9DBCAA)
    val Ember = Color(0xFFFF8767)
    val Tomato = Color(0xFFFF6B47)
    val Sun = Color(0xFFF7C14B)
    val Rose = Color(0xFFF08DAB)
    val Lake = Color(0xFF6BA3D6)
    val Leaf = Color(0xFF6BBB82)

    val TintSage = Color(0xFF26332B)
    val TintSand = Color(0xFF37311F)
    val TintClay = Color(0xFF3C2A23)
    val TintSlate = Color(0xFF24313A)
    val TintMoss = Color(0xFF2F3126)

    val OnLake = Color(0xFF10161C)
    val InkOnLight = Color(0xFF1C1A15)
    val Danger = Color(0xFFFF8A73)
}

/** Monochrome light: the hierarchy of paper, none of its hue. */
private object Mono {
    val Base = Color(0xFFF2F2F0)
    val Card = Color(0xFFFAFAFA)
    val Sunk = Color(0xFFE8E8E6)
    val Ink = Color(0xFF1B1B1B)
    val Soft = Color(0xFF575757)
    val Faint = Color(0xFF6B6B6B)
    val Line = Color(0xFFDEDEDE)

    val Mark = Color(0xFF1B1B1B)
    val Tint1 = Color(0xFFDCDCDC)
    val Tint2 = Color(0xFFE6E6E6)
    val Tint3 = Color(0xFFD3D3D3)
    val Tint4 = Color(0xFFECECEC)
    val Tint5 = Color(0xFFCBCBCB)
}

/** Monochrome night: greys on near-black, every contrast step preserved. */
private object MonoNight {
    val Base = Color(0xFF121212)
    val Card = Color(0xFF1A1A1A)
    val Sunk = Color(0xFF0E0E0E)
    val Ink = Color(0xFFE6E6E6)
    val Soft = Color(0xFFA8A8A8)
    val Faint = Color(0xFF858585)
    val Line = Color(0xFF2A2A2A)

    val Mark = Color(0xFFE6E6E6)
    val Tint1 = Color(0xFF2A2A2A)
    val Tint2 = Color(0xFF333333)
    val Tint3 = Color(0xFF242424)
    val Tint4 = Color(0xFF3A3A3A)
    val Tint5 = Color(0xFF2E2E2E)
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

private fun hiFi(isDark: Boolean): TiringColors {
    val paper = if (isDark) Night.Paper else Paper.Base
    val card = if (isDark) Night.Card else Paper.Card
    val sunk = if (isDark) Night.Sunk else Paper.Sunk
    val ink = if (isDark) Night.Ink else Paper.Ink
    val soft = if (isDark) Night.Soft else Paper.Soft
    val faint = if (isDark) Night.Faint else Paper.Faint
    val line = if (isDark) Night.Line else Paper.Line
    val sage = if (isDark) Night.Sage else Paper.Sage
    val ember = if (isDark) Night.Ember else Paper.Ember
    val tomato = if (isDark) Night.Tomato else Paper.Tomato
    val sun = if (isDark) Night.Sun else Paper.Sun
    val rose = if (isDark) Night.Rose else Paper.Rose
    val lake = if (isDark) Night.Lake else Paper.Lake
    val leaf = if (isDark) Night.Leaf else Paper.Leaf

    return TiringColors(
        isDark = isDark,
        ink = ink,
        accent = sage,
        danger = if (isDark) Night.Danger else Paper.Danger,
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
        onAccent = Paper.InkOnLight,
        onLake = Paper.OnLake,
        sage = sage,
        ember = ember,
        tintSage = if (isDark) Night.TintSage else Paper.TintSage,
        tintSand = if (isDark) Night.TintSand else Paper.TintSand,
        tintClay = if (isDark) Night.TintClay else Paper.TintClay,
        tintSlate = if (isDark) Night.TintSlate else Paper.TintSlate,
        tintMoss = if (isDark) Night.TintMoss else Paper.TintMoss,
    )
}

private fun hueFree(isDark: Boolean): TiringColors {
    val paper = if (isDark) MonoNight.Base else Mono.Base
    val card = if (isDark) MonoNight.Card else Mono.Card
    val sunk = if (isDark) MonoNight.Sunk else Mono.Sunk
    val ink = if (isDark) MonoNight.Ink else Mono.Ink
    val soft = if (isDark) MonoNight.Soft else Mono.Soft
    val faint = if (isDark) MonoNight.Faint else Mono.Faint
    val line = if (isDark) MonoNight.Line else Mono.Line
    val mark = if (isDark) MonoNight.Mark else Mono.Mark
    val tint1 = if (isDark) MonoNight.Tint1 else Mono.Tint1
    val tint2 = if (isDark) MonoNight.Tint2 else Mono.Tint2
    val tint3 = if (isDark) MonoNight.Tint3 else Mono.Tint3
    val tint4 = if (isDark) MonoNight.Tint4 else Mono.Tint4
    val tint5 = if (isDark) MonoNight.Tint5 else Mono.Tint5

    return TiringColors(
        isDark = isDark,
        ink = ink,
        accent = mark,
        danger = mark,
        paper = paper,
        card = card,
        sunk = sunk,
        soft = soft,
        faint = faint,
        line = line,
        tomato = mark,
        sun = mark,
        rose = mark,
        lake = mark,
        leaf = mark,
        onAccent = if (isDark) MonoNight.Base else Mono.Card,
        onLake = if (isDark) MonoNight.Base else Mono.Card,
        sage = mark,
        ember = mark,
        tintSage = tint1,
        tintSand = tint2,
        tintClay = tint3,
        tintSlate = tint4,
        tintMoss = tint5,
    )
}

val TiringDarkColors: TiringColors = hiFi(isDark = true)

val TiringLightColors: TiringColors = hiFi(isDark = false)

val TiringMonoDarkColors: TiringColors = hueFree(isDark = true)

val TiringMonoLightColors: TiringColors = hueFree(isDark = false)

/**
 * Type that sits on an accent fill, chosen by the fill's own lightness: cream on the deep hues,
 * ink on the pale ones. Hand-picking per palette is how a yellow pill ends up with white words.
 */
fun Color.readableInk(): Color = if (luminance() > READABLE_LIGHT_THRESHOLD) {
    Color(0xFF1C1A15)
} else {
    Color(0xFFF7F6F0)
}

private const val READABLE_LIGHT_THRESHOLD = 0.28f

/**
 * Every room wears the same accent now. The five hues did not disappear — they moved down a level,
 * where they label data instead of chrome: a high priority, a person's blob, a quote card, a
 * completed session. Chrome stays sage, which is what makes walking between rooms feel like one
 * room. The function stays because screens call it, and because a section *could* take its hue
 * back without touching a screen.
 */
@Suppress("UNUSED_PARAMETER")
fun TiringColors.forSection(section: TiringSection): TiringColors =
    copy(accent = sage, onAccent = sage.readableInk())

internal fun TiringColors.toMaterialScheme() = if (isDark) {
    darkColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = card,
        onPrimaryContainer = ink,
        secondary = sage,
        onSecondary = onAccent,
        tertiary = rose,
        onTertiary = onAccent,
        onBackground = ink,
        onSurface = ink,
        surfaceVariant = sunk,
        onSurfaceVariant = soft,
        surfaceContainer = card,
        surfaceContainerHigh = sunk,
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
        secondary = sage,
        onSecondary = onAccent,
        tertiary = rose,
        onTertiary = onAccent,
        onBackground = ink,
        onSurface = ink,
        surfaceVariant = sunk,
        onSurfaceVariant = soft,
        surfaceContainer = card,
        surfaceContainerHigh = sunk,
        outlineVariant = line,
        error = danger,
        onError = Color(0xFFFBF8F1),
        scrim = Color(0x66000000),
    )
}

val LocalTiringColors = staticCompositionLocalOf { TiringLightColors }
