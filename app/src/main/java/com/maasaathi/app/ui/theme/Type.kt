package com.maasaathi.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Bloom type: editorial serif display (platform Serif — no bundled font,
 * falls back gracefully for non-Latin scripts) + warm humanist sans body.
 * Body starts at 17sp; critical labels 15–20sp; sp honours system font size.
 */
val BloomSerifFamily: FontFamily = FontFamily.Serif
val BloomSansFamily: FontFamily = FontFamily.SansSerif
val MaaFontFamily: FontFamily = BloomSansFamily

private fun serif(size: Int, lineHeight: Int, weight: FontWeight = FontWeight.SemiBold) = TextStyle(
    fontFamily = BloomSerifFamily, fontSize = size.sp,
    lineHeight = lineHeight.sp, fontWeight = weight,
)
private fun sans(size: Int, lineHeight: Int, weight: FontWeight) = TextStyle(
    fontFamily = BloomSansFamily, fontSize = size.sp,
    lineHeight = lineHeight.sp, fontWeight = weight,
)

val BloomTypography = Typography(
    displayLarge = serif(44, 50),
    displayMedium = serif(36, 42),
    displaySmall = serif(32, 38),
    headlineLarge = serif(32, 38),
    headlineMedium = serif(28, 34),
    headlineSmall = serif(24, 30),
    titleLarge = sans(20, 27, FontWeight.Bold),
    titleMedium = sans(17, 24, FontWeight.Bold),
    titleSmall = sans(15, 21, FontWeight.Bold),
    bodyLarge = sans(17, 26, FontWeight.Normal),
    bodyMedium = sans(16, 24, FontWeight.Normal),
    bodySmall = sans(14, 20, FontWeight.Medium),
    labelLarge = sans(17, 22, FontWeight.Bold),
    labelMedium = sans(15, 21, FontWeight.Bold),
    labelSmall = sans(14, 20, FontWeight.Medium),
)
val MaaTypography = BloomTypography
