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

val JakartaFamily = FontFamily(
    Font(R.font.plus_jakarta_sans_variable, FontWeight.Light),
    Font(R.font.plus_jakarta_sans_variable, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_variable, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_variable, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_variable, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_variable, FontWeight.ExtraBold),
)

val LoraFamily = FontFamily(
    Font(R.font.lora_variable, FontWeight.Normal),
    Font(R.font.lora_variable, FontWeight.Medium),
    Font(R.font.lora_variable, FontWeight.SemiBold),
    Font(R.font.lora_variable, FontWeight.Bold),
    Font(R.font.lora_italic_variable, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.lora_italic_variable, FontWeight.Medium, FontStyle.Italic),
)

private val TrimmedLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun TextStyle.trimmed(): TextStyle = copy(lineHeightStyle = TrimmedLineHeight)

val DisplayLarge = TextStyle(
    fontFamily = LoraFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 48.sp,
    lineHeight = 54.sp,
    letterSpacing = (-1).sp,
)

val DisplayMedium = TextStyle(
    fontFamily = LoraFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 38.sp,
    lineHeight = 44.sp,
    letterSpacing = (-0.8).sp,
)

val DisplaySmall = TextStyle(
    fontFamily = LoraFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 30.sp,
    lineHeight = 38.sp,
)

val HeadlineLarge = TextStyle(
    fontFamily = LoraFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 28.sp,
    lineHeight = 36.sp,
)

val HeadlineMedium = TextStyle(
    fontFamily = LoraFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 24.sp,
    lineHeight = 32.sp,
)

val HeadlineSmall = TextStyle(
    fontFamily = LoraFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 21.sp,
    lineHeight = 28.sp,
)

val TitleLarge = TextStyle(
    fontFamily = JakartaFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 20.sp,
    lineHeight = 26.sp,
)

val TitleMedium = TextStyle(
    fontFamily = JakartaFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 17.sp,
    lineHeight = 24.sp,
)

val TitleSmall = TextStyle(
    fontFamily = JakartaFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 15.sp,
    lineHeight = 21.sp,
)

val BodyLarge = TextStyle(
    fontFamily = JakartaFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 16.sp,
    lineHeight = 24.sp,
)

val BodyMedium = TextStyle(
    fontFamily = JakartaFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 21.sp,
)

val BodySmall = TextStyle(
    fontFamily = JakartaFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 13.sp,
    lineHeight = 19.sp,
)

val LabelLarge = TextStyle(
    fontFamily = JakartaFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 14.sp,
    letterSpacing = 0.4.sp,
    lineHeight = 18.sp,
)

val LabelMedium = TextStyle(
    fontFamily = JakartaFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 12.sp,
    letterSpacing = 0.5.sp,
    lineHeight = 16.sp,
)

val LabelSmall = TextStyle(
    fontFamily = JakartaFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 11.sp,
    letterSpacing = 0.6.sp,
    lineHeight = 15.sp,
)

val QuoteText = TextStyle(
    fontFamily = LoraFamily,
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
