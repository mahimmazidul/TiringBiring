package com.mahimmazidul.tiringbiring.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.mahimmazidul.tiringbiring.core.ui.R

val NunitoFamily = FontFamily(
    Font(R.font.nunito_variable, FontWeight.Light),
    Font(R.font.nunito_variable, FontWeight.Normal),
    Font(R.font.nunito_variable, FontWeight.Medium),
    Font(R.font.nunito_variable, FontWeight.SemiBold),
    Font(R.font.nunito_variable, FontWeight.Bold),
    Font(R.font.nunito_variable, FontWeight.ExtraBold),
    Font(R.font.nunito_italic_variable, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.nunito_italic_variable, FontWeight.SemiBold, FontStyle.Italic),
)

val FrauncesFamily = FontFamily(
    Font(R.font.fraunces_variable, FontWeight.Normal),
    Font(R.font.fraunces_variable, FontWeight.Medium),
    Font(R.font.fraunces_variable, FontWeight.SemiBold),
    Font(R.font.fraunces_variable, FontWeight.Bold),
)

private val TrimmedLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun TextStyle.trimmed(): TextStyle = copy(lineHeightStyle = TrimmedLineHeight)

val DisplayLarge = TextStyle(
    fontFamily = FrauncesFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 48.sp,
    lineHeight = 54.sp,
    letterSpacing = (-0.5).sp,
)

val DisplayMedium = TextStyle(
    fontFamily = FrauncesFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 38.sp,
    lineHeight = 44.sp,
    letterSpacing = (-0.25).sp,
)

val DisplaySmall = TextStyle(
    fontFamily = FrauncesFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 30.sp,
    lineHeight = 38.sp,
)

val HeadlineLarge = TextStyle(
    fontFamily = FrauncesFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 28.sp,
    lineHeight = 36.sp,
)

val HeadlineMedium = TextStyle(
    fontFamily = FrauncesFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 24.sp,
    lineHeight = 32.sp,
)

val HeadlineSmall = TextStyle(
    fontFamily = FrauncesFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 21.sp,
    lineHeight = 28.sp,
)

val TitleLarge = TextStyle(
    fontFamily = NunitoFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 20.sp,
    lineHeight = 26.sp,
)

val TitleMedium = TextStyle(
    fontFamily = NunitoFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 17.sp,
    lineHeight = 24.sp,
)

val TitleSmall = TextStyle(
    fontFamily = NunitoFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 15.sp,
    lineHeight = 21.sp,
)

val BodyLarge = TextStyle(
    fontFamily = NunitoFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 16.sp,
    lineHeight = 24.sp,
)

val BodyMedium = TextStyle(
    fontFamily = NunitoFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 21.sp,
)

val BodySmall = TextStyle(
    fontFamily = NunitoFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 13.sp,
    lineHeight = 19.sp,
)

val LabelLarge = TextStyle(
    fontFamily = NunitoFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 14.sp,
    letterSpacing = 0.4.sp,
    lineHeight = 18.sp,
)

val LabelMedium = TextStyle(
    fontFamily = NunitoFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 12.sp,
    letterSpacing = 0.5.sp,
    lineHeight = 16.sp,
)

val LabelSmall = TextStyle(
    fontFamily = NunitoFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 11.sp,
    letterSpacing = 0.6.sp,
    lineHeight = 15.sp,
)

val QuoteText = TextStyle(
    fontFamily = FrauncesFamily,
    fontStyle = FontStyle.Italic,
    fontWeight = FontWeight.Normal,
    fontSize = 24.sp,
    lineHeight = 34.sp,
)

val TiringTypography = Typography(
    displayLarge = DisplayLarge.trimmed(),
    displayMedium = DisplayMedium.trimmed(),
    displaySmall = DisplaySmall.trimmed(),
    headlineLarge = HeadlineLarge.trimmed(),
    headlineMedium = HeadlineMedium.trimmed(),
    headlineSmall = HeadlineSmall.trimmed(),
    titleLarge = TitleLarge.trimmed(),
    titleMedium = TitleMedium.trimmed(),
    titleSmall = TitleSmall.trimmed(),
    bodyLarge = BodyLarge.trimmed(),
    bodyMedium = BodyMedium.trimmed(),
    bodySmall = BodySmall.trimmed(),
    labelLarge = LabelLarge.trimmed(),
    labelMedium = LabelMedium.trimmed(),
    labelSmall = LabelSmall.trimmed(),
)
