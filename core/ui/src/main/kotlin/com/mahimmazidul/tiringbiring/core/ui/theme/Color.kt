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
 * The paper is warm and the sage leans olive rather than blue: on screen the two read as a page
 * and a green ink, which is the whole idea. Faint text is a shade darker than it used to be so
 * that the small labels stay legible on the lighter stock.
 *
 * `chrome` is the one translucent surface: it is for things that float over content, so what is
 * scrolling underneath stays faintly visible and the bar reads as a material rather than a lid.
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
    val lineStrong: Color,
    val raised: Color,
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
    val sageSoft: Color = sage,
) {
    /**
     * The surface for anything that floats over content — the navigation pill, the mini timer.
     * Translucent enough to show a hint of what is behind it, opaque enough that a label on it is
     * still a label. A lid would be `card`.
     */
    val chrome: Color get() = card.copy(alpha = CHROME_ALPHA)
}

/** Opaque-looking, not opaque: 0.88 keeps small type crisp while letting the page show through. */
private const val CHROME_ALPHA = 0.88f

/** Light: warm paper, sage accent, ember kept for live things only. */
private object Paper {
    val Base = Color(0xFFF6F1E6)
    val Card = Color(0xFFFEFBF4)
    val Sunk = Color(0xFFEDE6D7)
    val Ink = Color(0xFF211F19)
    val Soft = Color(0xFF5B5546)
    val Faint = Color(0xFF847C69)
    val Line = Color(0xFFE8E1CE)
    val LineStrong = Color(0xFFD3CAB3)
    val Raised = Color(0xFFFFFEFC)

    val Sage = Color(0xFF5E7154)
    val Ember = Color(0xFFE2522D)
    val Tomato = Color(0xFFEE5B37)
    val Sun = Color(0xFFF3B52F)
    val Rose = Color(0xFFE9799C)
    val Lake = Color(0xFF4A86BC)
    val Leaf = Color(0xFF4FA066)

    val TintSage = Color(0xFFDEE5D5)
    val TintSand = Color(0xFFEFE4CC)
    val TintClay = Color(0xFFF3DDD4)
    val TintSlate = Color(0xFFDBE4E9)
    val TintMoss = Color(0xFFE7E5D3)
    val SageSoft = Color(0xFFE8EBDF)

    val OnLake = Color(0xFF10161C)
    val InkOnLight = Color(0xFF211F19)
    val Danger = Color(0xFFC2412B)
}

/** Dark: the same room at night. Sage lifts, ember softens to coral. */
private object Night {
    val Paper = Color(0xFF14130F)
    val Card = Color(0xFF1C1A15)
    val Sunk = Color(0xFF100F0C)
    val Ink = Color(0xFFF1ECDF)
    val Soft = Color(0xFFB5AE9C)
    val Faint = Color(0xFF8A8372)
    val Line = Color(0xFF2B2823)
    val LineStrong = Color(0xFF3D3A31)
    val Raised = Color(0xFF232019)

    val Sage = Color(0xFFA6BE9E)
    val Ember = Color(0xFFFF8767)
    val Tomato = Color(0xFFFF6B47)
    val Sun = Color(0xFFF7C14B)
    val Rose = Color(0xFFF08DAB)
    val Lake = Color(0xFF6BA3D6)
    val Leaf = Color(0xFF6BBB82)

    val TintSage = Color(0xFF2A3327)
    val TintSand = Color(0xFF37311F)
    val TintClay = Color(0xFF3C2A23)
    val TintSlate = Color(0xFF24313A)
    val TintMoss = Color(0xFF2F3126)
    val SageSoft = Color(0xFF232E24)

    val OnLake = Color(0xFF10161C)
    val InkOnLight = Color(0xFF14130F)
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
    val LineStrong = Color(0xFFC6C6C6)
    val Raised = Color(0xFFFFFFFF)

    val Mark = Color(0xFF1B1B1B)
    val Tint1 = Color(0xFFDCDCDC)
    val Tint2 = Color(0xFFE6E6E6)
    val Tint3 = Color(0xFFD3D3D3)
    val Tint4 = Color(0xFFECECEC)
    val Tint5 = Color(0xFFCBCBCB)
    val SageSoft = Color(0xFFE5E5E5)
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
    val LineStrong = Color(0xFF3A3A3A)
    val Raised = Color(0xFF202020)

    val Mark = Color(0xFFE6E6E6)
    val Tint1 = Color(0xFF2A2A2A)
    val Tint2 = Color(0xFF333333)
    val Tint3 = Color(0xFF242424)
    val Tint4 = Color(0xFF3A3A3A)
    val Tint5 = Color(0xFF2E2E2E)
    val SageSoft = Color(0xFF262626)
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

val TiringLightColors: TiringColors = TiringColors(
    isDark = false,
    ink = Paper.Ink,
    accent = Paper.Sage,
    danger = Paper.Danger,
    paper = Paper.Base,
    card = Paper.Card,
    sunk = Paper.Sunk,
    soft = Paper.Soft,
    faint = Paper.Faint,
    line = Paper.Line,
    lineStrong = Paper.LineStrong,
    raised = Paper.Raised,
    tomato = Paper.Tomato,
    sun = Paper.Sun,
    rose = Paper.Rose,
    lake = Paper.Lake,
    leaf = Paper.Leaf,
    onAccent = Paper.InkOnLight,
    onLake = Paper.OnLake,
    sage = Paper.Sage,
    ember = Paper.Ember,
    tintSage = Paper.TintSage,
    tintSand = Paper.TintSand,
    tintClay = Paper.TintClay,
    tintSlate = Paper.TintSlate,
    tintMoss = Paper.TintMoss,
    sageSoft = Paper.SageSoft,
)

val TiringDarkColors: TiringColors = TiringColors(
    isDark = true,
    ink = Night.Ink,
    accent = Night.Sage,
    danger = Night.Danger,
    paper = Night.Paper,
    card = Night.Card,
    sunk = Night.Sunk,
    soft = Night.Soft,
    faint = Night.Faint,
    line = Night.Line,
    lineStrong = Night.LineStrong,
    raised = Night.Raised,
    tomato = Night.Tomato,
    sun = Night.Sun,
    rose = Night.Rose,
    lake = Night.Lake,
    leaf = Night.Leaf,
    onAccent = Night.InkOnLight,
    onLake = Night.OnLake,
    sage = Night.Sage,
    ember = Night.Ember,
    tintSage = Night.TintSage,
    tintSand = Night.TintSand,
    tintClay = Night.TintClay,
    tintSlate = Night.TintSlate,
    tintMoss = Night.TintMoss,
    sageSoft = Night.SageSoft,
)

val TiringMonoLightColors: TiringColors = TiringColors(
    isDark = false,
    ink = Mono.Ink,
    accent = Mono.Mark,
    danger = Mono.Mark,
    paper = Mono.Base,
    card = Mono.Card,
    sunk = Mono.Sunk,
    soft = Mono.Soft,
    faint = Mono.Faint,
    line = Mono.Line,
    lineStrong = Mono.LineStrong,
    raised = Mono.Raised,
    tomato = Mono.Mark,
    sun = Mono.Mark,
    rose = Mono.Mark,
    lake = Mono.Mark,
    leaf = Mono.Mark,
    onAccent = Mono.Card,
    onLake = Mono.Card,
    sage = Mono.Mark,
    ember = Mono.Mark,
    tintSage = Mono.Tint1,
    tintSand = Mono.Tint2,
    tintClay = Mono.Tint3,
    tintSlate = Mono.Tint4,
    tintMoss = Mono.Tint5,
    sageSoft = Mono.SageSoft,
)

val TiringMonoDarkColors: TiringColors = TiringColors(
    isDark = true,
    ink = MonoNight.Ink,
    accent = MonoNight.Mark,
    danger = MonoNight.Mark,
    paper = MonoNight.Base,
    card = MonoNight.Card,
    sunk = MonoNight.Sunk,
    soft = MonoNight.Soft,
    faint = MonoNight.Faint,
    line = MonoNight.Line,
    lineStrong = MonoNight.LineStrong,
    raised = MonoNight.Raised,
    tomato = MonoNight.Mark,
    sun = MonoNight.Mark,
    rose = MonoNight.Mark,
    lake = MonoNight.Mark,
    leaf = MonoNight.Mark,
    onAccent = MonoNight.Base,
    onLake = MonoNight.Base,
    sage = MonoNight.Mark,
    ember = MonoNight.Mark,
    tintSage = MonoNight.Tint1,
    tintSand = MonoNight.Tint2,
    tintClay = MonoNight.Tint3,
    tintSlate = MonoNight.Tint4,
    tintMoss = MonoNight.Tint5,
    sageSoft = MonoNight.SageSoft,
)

/**
 * The mark's own sage, fixed rather than themed: the launcher tile, the top bar logo and the social
 * card all use this one value, so the app is recognisably the same thing wherever it appears. It is
 * the night palette's sage, because a tile has to read on somebody else's home screen, not ours.
 */
val BrandSage: Color = Color(0xFFA6BE9E)

/** The ink on [BrandSage]: the same near-black the launcher's face is drawn in. */
val BrandInk: Color = Color(0xFF211F19)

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
