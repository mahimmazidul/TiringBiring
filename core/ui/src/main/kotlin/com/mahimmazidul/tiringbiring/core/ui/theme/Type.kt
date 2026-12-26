package com.mahimmazidul.tiringbiring.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.mahimmazidul.tiringbiring.core.ui.R

/**
 * Three voices, borrowed from the reference design: a tight grotesque for anything structural,
 * a high-contrast serif italic for the one word in a headline that should sing, and a mono for
 * labels, counts and clocks — mono because a number that changes width is a number that jumps.
 */
val BricolageFamily = FontFamily(
    Font(R.font.bricolage_regular, FontWeight.Normal),
    Font(R.font.bricolage_medium, FontWeight.Medium),
    Font(R.font.bricolage_semibold, FontWeight.SemiBold),
    Font(R.font.bricolage_bold, FontWeight.Bold),
    Font(R.font.bricolage_extrabold, FontWeight.ExtraBold),
)

val InstrumentSerifFamily = FontFamily(
    Font(R.font.instrument_serif_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.instrument_serif_italic, FontWeight.Normal, FontStyle.Italic),
)

val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jb_mono_regular, FontWeight.Normal),
    Font(R.font.jb_mono_regular, FontWeight.Medium),
    Font(R.font.jb_mono_bold, FontWeight.Bold),
)

private val TrimmedLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun TextStyle.trimmed(): TextStyle = copy(lineHeightStyle = TrimmedLineHeight)

private val DisplayTracking = (-1.2).sp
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
) {
    companion object {
        val Default = TiringType(
            hero = TextStyle(
                fontFamily = BricolageFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 40.sp,
                lineHeight = 40.sp,
                letterSpacing = DisplayTracking,
            ).trimmed(),
            display = TextStyle(
                fontFamily = BricolageFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 30.sp,
                lineHeight = 32.sp,
                letterSpacing = (-1).sp,
            ).trimmed(),
            title = TextStyle(
                fontFamily = BricolageFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 25.sp,
                letterSpacing = (-0.4).sp,
            ).trimmed(),
            subtitle = TextStyle(
                fontFamily = BricolageFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 21.sp,
            ).trimmed(),
            body = TextStyle(
                fontFamily = BricolageFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                lineHeight = 22.sp,
            ).trimmed(),
            meta = TextStyle(
                fontFamily = BricolageFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            ).trimmed(),
            kicker = TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = KickerTracking,
            ).trimmed(),
            mono = TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            ).trimmed(),
            monoClock = TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 58.sp,
                lineHeight = 60.sp,
                letterSpacing = (-2).sp,
            ).trimmed(),
            serif = TextStyle(
                fontFamily = InstrumentSerifFamily,
                fontWeight = FontWeight.Normal,
                fontStyle = FontStyle.Italic,
                fontSize = 26.sp,
                lineHeight = 29.sp,
            ).trimmed(),
            serifSmall = TextStyle(
                fontFamily = InstrumentSerifFamily,
                fontWeight = FontWeight.Normal,
                fontStyle = FontStyle.Italic,
                fontSize = 19.sp,
                lineHeight = 23.sp,
            ).trimmed(),
        )
    }
}

val LocalTiringType = staticCompositionLocalOf { TiringType.Default }

val TiringTypography = Typography(
    displayLarge = TiringType.Default.hero.trimmed(),
    displayMedium = TiringType.Default.display.trimmed(),
    displaySmall = TextStyle(
        fontFamily = BricolageFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.9).sp,
    ).trimmed(),
    headlineLarge = TiringType.Default.title.trimmed(),
    headlineMedium = TextStyle(
        fontFamily = BricolageFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.3).sp,
    ).trimmed(),
    headlineSmall = TextStyle(
        fontFamily = BricolageFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
    ).trimmed(),
    titleLarge = TiringType.Default.subtitle.trimmed(),
    titleMedium = TextStyle(
        fontFamily = BricolageFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ).trimmed(),
    titleSmall = TextStyle(
        fontFamily = BricolageFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
    ).trimmed(),
    bodyLarge = TextStyle(
        fontFamily = BricolageFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp,
    ).trimmed(),
    bodyMedium = TiringType.Default.body.trimmed(),
    bodySmall = TiringType.Default.meta.trimmed(),
    labelLarge = TextStyle(
        fontFamily = BricolageFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
    ).trimmed(),
    labelMedium = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.6.sp,
    ).trimmed(),
    labelSmall = TiringType.Default.kicker.trimmed(),
)

val QuoteText = TextStyle(
    fontFamily = InstrumentSerifFamily,
    fontStyle = FontStyle.Italic,
    fontWeight = FontWeight.Normal,
    fontSize = 26.sp,
    lineHeight = 30.sp,
).trimmed()
