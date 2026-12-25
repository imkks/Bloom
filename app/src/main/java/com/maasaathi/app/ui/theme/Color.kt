package com.maasaathi.app.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Bloom colour tokens — from files/bloom-v2/DESIGN.md.
 * Ivory canvas, deep plum ink, rosewood primary actions, blush/apricot
 * tints, sage for calm completion, muted gold for milestones. Red is
 * reserved for urgent help only. No gradients, glass, or glow.
 * Legacy V1 names are aliases pointing at Bloom values so files outside
 * the UI layer keep compiling; new code should use the Bloom names.
 */
val Ivory = Color(0xFFFBF6EF)
val SurfaceWhite = Color(0xFFFFFDF9)
val SurfaceContainerLow = Color(0xFFF7EEE6)
val SurfaceContainer = Color(0xFFF3E7DC)
val SurfaceContainerHigh = Color(0xFFECDCCF)
val PlumInk = Color(0xFF35202E)
val PlumVariant = Color(0xFF6E5A66)
val Outline = Color(0xFFA58B96)
val OutlineVariant = Color(0xFFE3D2D8)

val Rosewood = Color(0xFF8E3B52)
val OnRosewood = Color(0xFFFFFFFF)
val Blush = Color(0xFFF6DCE2)
val OnBlush = Color(0xFF4A1F2D)

val Sage = Color(0xFF5F7161)
val OnSage = Color(0xFFFFFFFF)
val SageContainer = Color(0xFFDCE5D8)
val OnSageContainer = Color(0xFF2E3D30)

val Gold = Color(0xFF8A6A2F)
val OnGold = Color(0xFFFFFFFF)
val Apricot = Color(0xFFF7E7C3)
val OnApricot = Color(0xFF4D3A12)

val UrgentRed = Color(0xFFA3262E)
val OnUrgentRed = Color(0xFFFFFFFF)
val UrgentContainer = Color(0xFFF9DEDC)
val OnUrgentContainer = Color(0xFF410E0B)

/** Flat-illustration palette. Solid fills only. */
object BloomIllustration {
    val SkinDeep = Color(0xFF6B4226)
    val SkinMid = Color(0xFF9C6644)
    val SkinLight = Color(0xFFC68E5E)
    val Hair = Color(0xFF2B1B24)
    val DressPlum = Color(0xFF5B3049)
    val DressRosewood = Rosewood
    val ShawlSage = Color(0xFF93A892)
    val Leaf = Color(0xFF7C9070)
    val LeafDark = Sage
    val Wall = Color(0xFFF3E7DC)
    val Arch = Color(0xFFF7EEE6)
    val Floor = Color(0xFFE3D2C0)
    val Sun = Color(0xFFF2C894)
    val Vase = Color(0xFFB08968)
}

/** Legacy aliases — V1 names, Bloom values. */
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

/** Light-only: ivory canvas is the identity; no dark scheme/dynamic colour. */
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
    surfaceContainerHighest = SurfaceContainerHigh,
    outline = Outline, outlineVariant = OutlineVariant,
)
val MaaLightColorScheme = BloomLightColorScheme
