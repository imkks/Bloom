package com.maasaathi.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Bloom colour tokens — Warm Ivory Plum by day, plum-night after dark.
 * Light palette (approved 2026-12-29) is built around the v2 assets:
 * plum/sage/gold illustrations on warm ivory, so images blend into the
 * surface instead of sitting in harsh white boxes.
 *
 * Colour semantics are enforced, not decorative:
 * - plum (primary)     = primary action / selection / elapsed progress
 * - sage (secondary)   = done / calm-complete ONLY
 * - gold/apricot (tertiary) = current week / milestone ONLY
 * - blush (primaryContainer) = baby
 * - red (error)        = urgent help ONLY
 * Never cycle tints by list index; a colour that means nothing is slop.
 * New code must read colours from MaterialTheme.colorScheme so the dark
 * scheme applies; the raw vals below are the light palette + illustration
 * fills. Legacy V1 names are aliases so files outside the UI layer keep
 * compiling.
 *
 * Contrast (WCAG, computed; locked by DesignTokensTest): every text pair
 * in both schemes is >= 4.5:1. Light: PlumInk/Ivory 12.07,
 * PlumVariant/Ivory 6.36, Plum/Ivory 7.44, White/Plum 8.00,
 * Sage/Ivory 4.86, Gold/Ivory 4.67, Outline/Ivory 3.60 (non-text).
 * GoldBright #C9A227 is 2.25:1 on ivory — decorative fills/rings only,
 * never text; [Gold] is its text-safe sibling.
 * Dark: Ink/Background 15.56, InkVariant/Background 11.03,
 * RosewoodNight/Background 8.75, SageNight/Background 9.25,
 * GoldNight/Background 10.45.
 */
val Ivory = Color(0xFFFBF6EF)
val SurfaceWhite = Color(0xFFFFFDF9)
val SurfaceContainerLow = Color(0xFFF6EBDD)
val SurfaceContainer = Color(0xFFF0E2D0)
val SurfaceContainerHigh = Color(0xFFE9DCC8)
val SurfaceContainerHighest = Color(0xFFE2D0B8)
val PlumInk = Color(0xFF4A2440)
val PlumVariant = Color(0xFF6B5462)
/** Darkened from #A58B96 (2.90:1) so interactive borders clear 3:1. */
val Outline = Color(0xFF9A7B6B)
val OutlineVariant = Color(0xFFE4D5C3)

val Plum = Color(0xFF7C3A5E)
/** Legacy name for [Plum]; prefer the plum name in new code. */
val Rosewood = Plum
val OnRosewood = Color(0xFFFFFFFF)
/** Plum tint container (baby) — warm, asset-matched, not candy pink. */
val Blush = Color(0xFFF3E2EC)
val OnBlush = Color(0xFF4A2440)

val Sage = Color(0xFF5F7161)
val OnSage = Color(0xFFFFFFFF)
val SageContainer = Color(0xFFE0E7D9)
val OnSageContainer = Color(0xFF2E3D30)

/** Text-safe gold (4.67:1 on ivory). */
val Gold = Color(0xFF8A6A2F)
/** Bright asset gold — decorative only, never text on ivory (2.25:1). */
val GoldBright = Color(0xFFC9A227)
val OnGold = Color(0xFFFFFFFF)
val Apricot = Color(0xFFF7E7C3)
val OnApricot = Color(0xFF4D3A12)

val UrgentRed = Color(0xFFA3262E)
val OnUrgentRed = Color(0xFFFFFFFF)
val UrgentContainer = Color(0xFFF9DEDC)
val OnUrgentContainer = Color(0xFF410E0B)

/** Plum-night palette: the same hues after dark, for 3 a.m. use. */
object BloomNight {
    val Background = Color(0xFF1E1219)
    val SurfaceLowest = Color(0xFF2A1A24)
    val SurfaceLow = Color(0xFF2C1C27)
    val Surface = Color(0xFF34222E)
    val SurfaceHigh = Color(0xFF3E2A37)
    val SurfaceHighest = Color(0xFF483140)
    val Ink = Color(0xFFF7EAF0)
    val InkVariant = Color(0xFFDCC3CF)
    val Outline = Color(0xFFB79AA6)
    val OutlineVariant = Color(0xFF4A3442)
    val Rosewood = Color(0xFFE8A0B4)
    val OnRosewood = Color(0xFF3A1220)
    val BlushContainer = Color(0xFF5C2739)
    val OnBlushContainer = Color(0xFFF6DCE2)
    val Sage = Color(0xFFA9BFA6)
    val OnSage = Color(0xFF1E2B20)
    val SageContainer = Color(0xFF33473A)
    val OnSageContainer = Color(0xFFDCE5D8)
    val Gold = Color(0xFFE3C078)
    val OnGold = Color(0xFF3A2C0E)
    val ApricotContainer = Color(0xFF54401A)
    val OnApricotContainer = Color(0xFFF7E7C3)
    val Urgent = Color(0xFFF2B8B5)
    val OnUrgent = Color(0xFF601410)
    val UrgentContainer = Color(0xFF8C1D18)
    val OnUrgentContainer = Color(0xFFF9DEDC)
}

/** Flat-illustration palette. Solid fills only; same in both themes
 *  (the arch scene is a daylight picture, framed by the surface). */
object BloomIllustration {
    val SkinDeep = Color(0xFF6B4226)
    val SkinMid = Color(0xFF9C6644)
    val SkinLight = Color(0xFFC68E5E)
    val Hair = Color(0xFF2B1B24)
    val DressPlum = Plum
    val DressRosewood = Rosewood
    val ShawlSage = Color(0xFF93A892)
    val Leaf = Color(0xFF7C9070)
    val LeafDark = Sage
    val Wall = Color(0xFFF0E2D0)
    val Arch = Color(0xFFF6EBDD)
    val Floor = Color(0xFFE9DCC8)
    val Sun = Color(0xFFF2C894)
    val Vase = Color(0xFFB08968)
}

/** Legacy aliases — V1 names, Bloom values. Prefer colorScheme roles. */
val Cream = Ivory
val Ink = PlumInk
val InkVariant = PlumVariant
val Teal = Rosewood
val OnTeal = OnRosewood
val TealContainer = Blush
val OnTealContainer = OnBlush
val MarigoldBrown = Gold
val OnMarigoldBrown = OnGold
val MarigoldContainer = Apricot
val OnMarigoldContainer = OnApricot
val MarigoldThread = Gold
val MarigoldSoft = Color(0xFFF2C894)
val Berry = Rosewood
val OnBerry = OnRosewood
val BerryContainer = Blush
val OnBerryContainer = OnBlush

object MaaIllustration {
    val SkinDeep = BloomIllustration.SkinDeep
    val SkinMid = BloomIllustration.SkinMid
    val SkinLight = BloomIllustration.SkinLight
    val Hair = BloomIllustration.Hair
    val SariTeal = Sage
    val BlouseBerry = Rosewood
    val LeafGreen = BloomIllustration.Leaf
    val Steel = Color(0xFFC9B8AE)
    val SteelDark = Color(0xFFA58B96)
    val FoodGreen = Sage
    val FoodOrange = Color(0xFFE0A458)
    val Wall = BloomIllustration.Wall
    val Floor = BloomIllustration.Floor
}

val BloomLightColorScheme = lightColorScheme(
    primary = Rosewood, onPrimary = OnRosewood,
    primaryContainer = Blush, onPrimaryContainer = OnBlush,
    secondary = Sage, onSecondary = OnSage,
    secondaryContainer = SageContainer, onSecondaryContainer = OnSageContainer,
    tertiary = Gold, onTertiary = OnGold,
    tertiaryContainer = Apricot, onTertiaryContainer = OnApricot,
    error = UrgentRed, onError = OnUrgentRed,
    errorContainer = UrgentContainer, onErrorContainer = OnUrgentContainer,
    background = Ivory, onBackground = PlumInk,
    surface = Ivory, onSurface = PlumInk,
    surfaceVariant = SurfaceContainerLow, onSurfaceVariant = PlumVariant,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
    outline = Outline, outlineVariant = OutlineVariant,
)
val MaaLightColorScheme = BloomLightColorScheme

/** Plum-night dark scheme. No dynamic colour: identity over wallpaper. */
val BloomDarkColorScheme = darkColorScheme(
    primary = BloomNight.Rosewood, onPrimary = BloomNight.OnRosewood,
    primaryContainer = BloomNight.BlushContainer,
    onPrimaryContainer = BloomNight.OnBlushContainer,
    secondary = BloomNight.Sage, onSecondary = BloomNight.OnSage,
    secondaryContainer = BloomNight.SageContainer,
    onSecondaryContainer = BloomNight.OnSageContainer,
    tertiary = BloomNight.Gold, onTertiary = BloomNight.OnGold,
    tertiaryContainer = BloomNight.ApricotContainer,
    onTertiaryContainer = BloomNight.OnApricotContainer,
    error = BloomNight.Urgent, onError = BloomNight.OnUrgent,
    errorContainer = BloomNight.UrgentContainer,
    onErrorContainer = BloomNight.OnUrgentContainer,
    background = BloomNight.Background, onBackground = BloomNight.Ink,
    surface = BloomNight.Background, onSurface = BloomNight.Ink,
    surfaceVariant = BloomNight.SurfaceLow,
    onSurfaceVariant = BloomNight.InkVariant,
    surfaceContainerLowest = BloomNight.SurfaceLowest,
    surfaceContainerLow = BloomNight.SurfaceLow,
    surfaceContainer = BloomNight.Surface,
    surfaceContainerHigh = BloomNight.SurfaceHigh,
    surfaceContainerHighest = BloomNight.SurfaceHighest,
    outline = BloomNight.Outline, outlineVariant = BloomNight.OutlineVariant,
)
