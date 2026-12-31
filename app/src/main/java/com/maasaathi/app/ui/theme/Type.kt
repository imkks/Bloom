package com.maasaathi.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.maasaathi.app.R

/**
 * Bloom type — the editorial identity, now actually bundled:
 * Playfair Display (display/headline, Medium + SemiBold) and
 * Plus Jakarta Sans (title/body/label, Regular + Medium + Bold),
 * both SIL OFL 1.1 (licences in assets/licenses/, static instances
 * cut from the Google Fonts variable TTFs). Neither family carries
 * Devanagari: Compose falls back per-glyph to the platform font for
 * Hindi, so mixed-script lines keep working offline.
 *
 * Refined scale (loop R5): body 16/15sp, labels 15/13sp; sp honours the system
 * font size and the in-app text-scale preference. Sentence case,
 * no tracked uppercase, no italic emphasis.
 */
val BloomSerifFamily: FontFamily = FontFamily(
    Font(R.font.playfair_display_medium, FontWeight.Medium),
    Font(R.font.playfair_display_semibold, FontWeight.SemiBold),
    // Bold display requests resolve to the SemiBold cut, never synthetic.
    Font(R.font.playfair_display_semibold, FontWeight.Bold),
)
val BloomSansFamily: FontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
)
val MaaFontFamily: FontFamily = BloomSansFamily

private fun serif(size: Int, lineHeight: Int, weight: FontWeight = FontWeight.SemiBold) = TextStyle(
    fontFamily = BloomSerifFamily, fontSize = size.sp,
    lineHeight = lineHeight.sp, fontWeight = weight,
    letterSpacing = (-0.25).sp,
)
private fun sans(size: Int, lineHeight: Int, weight: FontWeight) = TextStyle(
    fontFamily = BloomSansFamily, fontSize = size.sp,
    lineHeight = lineHeight.sp, fontWeight = weight,
)

val BloomTypography = Typography(
    displayLarge = serif(40, 46),
    displayMedium = serif(32, 38),
    displaySmall = serif(28, 34),
    headlineLarge = serif(28, 34),
    headlineMedium = serif(25, 31),
    headlineSmall = serif(22, 28, FontWeight.Medium),
    titleLarge = sans(18, 24, FontWeight.Bold),
    titleMedium = sans(16, 22, FontWeight.Bold),
    titleSmall = sans(14, 19, FontWeight.Bold),
    bodyLarge = sans(16, 24, FontWeight.Normal),
    bodyMedium = sans(15, 22, FontWeight.Normal),
    bodySmall = sans(13, 18, FontWeight.Medium),
    labelLarge = sans(15, 20, FontWeight.Bold),
    labelMedium = sans(13, 18, FontWeight.Bold),
    labelSmall = sans(12, 16, FontWeight.Medium),
)
val MaaTypography = BloomTypography
