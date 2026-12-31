package com.mahimmazidul.tiringbiring.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.mahimmazidul.tiringbiring.core.ui.R

/**
 * Three voices, all of them upright: a display family for anything that should carry a feeling
 * (headlines, names, big numbers, the one word in a sentence that should sing), Roboto for
 * anything structural (labels, buttons, body), and Roboto Mono for counts and clocks — mono
 * because a number that changes width is a number that jumps.
 *
 * The display family is Hind Siliguri, which is a Bengali face with a Latin companion drawn to
 * match. That is the reason it is here: Bahasa and Bengali both have to be able to say "আজ" in the
 * same heading that says "Today", and a font that cannot draw the word is a font that turns it into
 * boxes. Every weight ships as a separate file, so nothing is ever synthesised: a faked bold is
 * a smeared bold, and a faked italic is a lean the designer never drew.
 */
val DisplayFamily = FontFamily(
    Font(R.font.hind_siliguri_regular, FontWeight.Normal),
    Font(R.font.hind_siliguri_medium, FontWeight.Medium),
    Font(R.font.hind_siliguri_semibold, FontWeight.SemiBold),
    Font(R.font.hind_siliguri_bold, FontWeight.Bold),
)

/** Roboto for the words that hold the app together: labels, buttons, body, the small print. */
val UiFamily = FontFamily(
    Font(R.font.roboto_regular, FontWeight.Normal),
    Font(R.font.roboto_medium, FontWeight.Medium),
    Font(R.font.roboto_semibold, FontWeight.SemiBold),
    Font(R.font.roboto_bold, FontWeight.Bold),
)

/** Roboto Mono, for the numbers that would otherwise jitter as they count. */
val MonoFamily = FontFamily(
    Font(R.font.roboto_mono_regular, FontWeight.Normal),
    Font(R.font.roboto_mono_bold, FontWeight.Bold),
)

private val TrimmedLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun TextStyle.trimmed(): TextStyle = copy(lineHeightStyle = TrimmedLineHeight)

private val KickerTracking = 1.5.sp

/** The handful of styles the screens reach for by name rather than through Material's slots. */
@Immutable
data class TiringType(
    val hero: TextStyle,
    val display: TextStyle,
    val title: TextStyle,
    val subtitle: TextStyle,
    val body: TextStyle,
    val meta: TextStyle,
    val kicker: TextStyle,
    val mono: TextStyle,
    val monoClock: TextStyle,
    val serif: TextStyle,
    val serifSmall: TextStyle,
    /** The display family for a passage: a quote, a note that is not an aside. */
    val quote: TextStyle,
    /** The display family with tabular figures, for the one number a card may shout. */
    val number: TextStyle,
    /** The one number a focus screen is allowed to make a hero of. */
    val dial: TextStyle,
) {
    companion object {
        val Default = TiringType(
            hero = TextStyle(
                fontFamily = DisplayFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 32.sp,
                lineHeight = 35.sp,
                letterSpacing = (-0.7).sp,
            ).trimmed(),
            display = TextStyle(
                fontFamily = DisplayFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 30.sp,
                lineHeight = 34.sp,
                letterSpacing = (-0.5).sp,
            ).trimmed(),
            title = TextStyle(
                fontFamily = UiFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 25.sp,
                letterSpacing = (-0.4).sp,
            ).trimmed(),
            subtitle = TextStyle(
                fontFamily = UiFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                lineHeight = 19.sp,
                letterSpacing = (-0.05).sp,
            ).trimmed(),
            body = TextStyle(
                fontFamily = UiFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                lineHeight = 22.sp,
            ).trimmed(),
            meta = TextStyle(
                fontFamily = UiFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            ).trimmed(),
            kicker = TextStyle(
                fontFamily = UiFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.5.sp,
                lineHeight = 14.sp,
                letterSpacing = KickerTracking,
            ).trimmed(),
            mono = TextStyle(
                fontFamily = MonoFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            ).trimmed(),
            monoClock = TextStyle(
                fontFamily = MonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 58.sp,
                lineHeight = 60.sp,
                letterSpacing = (-2).sp,
            ).trimmed(),
            serif = TextStyle(
                fontFamily = DisplayFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 24.sp,
                lineHeight = 28.sp,
            ).trimmed(),
            serifSmall = TextStyle(
                fontFamily = DisplayFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 21.sp,
            ).trimmed(),
            quote = TextStyle(
                fontFamily = DisplayFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 19.sp,
                lineHeight = 27.sp,
                letterSpacing = (-0.15).sp,
                fontFeatureSettings = "\"kern\" 1",
            ).trimmed(),
            number = TextStyle(
                fontFamily = DisplayFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 34.sp,
                lineHeight = 36.sp,
                letterSpacing = (-0.7).sp,
                fontFeatureSettings = "\"tnum\" 1",
            ).trimmed(),
            dial = TextStyle(
                fontFamily = DisplayFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 64.sp,
                lineHeight = 66.sp,
                letterSpacing = (-2).sp,
            ).trimmed(),
        )
    }
}

val LocalTiringType = staticCompositionLocalOf { TiringType.Default }

val TiringTypography = Typography(
    displayLarge = TiringType.Default.hero.trimmed(),
    displayMedium = TiringType.Default.display.trimmed(),
    displaySmall = TextStyle(
        fontFamily = DisplayFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 26.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.4).sp,
    ).trimmed(),
    headlineLarge = TiringType.Default.title.trimmed(),
    headlineMedium = TextStyle(
        fontFamily = UiFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.3).sp,
    ).trimmed(),
    headlineSmall = TextStyle(
        fontFamily = UiFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
    ).trimmed(),
    titleLarge = TiringType.Default.subtitle.trimmed(),
    titleMedium = TextStyle(
        fontFamily = UiFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ).trimmed(),
    titleSmall = TextStyle(
        fontFamily = UiFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
    ).trimmed(),
    bodyLarge = TextStyle(
        fontFamily = UiFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp,
    ).trimmed(),
    bodyMedium = TiringType.Default.body.trimmed(),
    bodySmall = TiringType.Default.meta.trimmed(),
    labelLarge = TextStyle(
        fontFamily = UiFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
    ).trimmed(),
    labelMedium = TextStyle(
        fontFamily = MonoFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.6.sp,
    ).trimmed(),
    labelSmall = TiringType.Default.kicker.trimmed(),
)

val QuoteText = TextStyle(
    fontFamily = DisplayFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 26.sp,
    lineHeight = 30.sp,
).trimmed()
