package com.maasaathi.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Bloom shape / spacing / elevation tokens.
 *
 * Radius hierarchy (not everything is a pill): hero 32, card 28,
 * row 24, inner surface / chip 16, small control 12, pill 999 only
 * for buttons, nav, and real state words. Nested radius follows
 * inner = outer - padding (a 28 card with 20 padding nests a 16
 * surface, not another pill).
 */
val BloomShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)
val MaaShapes = BloomShapes

object BloomRadii {
    val control = 12.dp
    val inner = 16.dp
    val row = 24.dp
    val card = 28.dp
    val hero = 32.dp
    val arch = 160.dp
    val pill = 999.dp
}

/**
 * 4dp spacing grid. Screen margin 22dp is the one deliberate off-grid
 * token (editorial margin from the approved design); everything else
 * snaps: 4 / 8 / 12 / 16 / 20 / 24 / 32 / 40. Section rhythm: 32dp
 * above a section header, 12dp below it, 12dp between sibling rows,
 * 20dp card padding, 24dp between unlike blocks. Grouping is shown
 * by space, not by more cards.
 */
object BloomSpacing {
    val xxs = 4.dp; val xs = 8.dp; val sm = 12.dp; val md = 16.dp
    val lg = 20.dp; val xl = 24.dp; val xxl = 32.dp; val xxxl = 40.dp
    val gutter = 16.dp; val screenMargin = 22.dp
    val sectionTop = 32.dp; val sectionHeaderGap = 12.dp
    val siblingGap = 12.dp; val cardPadding = 20.dp; val blockGap = 24.dp
}
val MaaSpacing = BloomSpacing

/** Flat cards (hairline border), one soft shadow for floating chrome. */
object BloomElevation {
    val flat = 0.dp
    val floating = 8.dp
}

/** Touch-target floors: 56dp primary, 48dp minimum, >=8dp between targets. */
object BloomTargets {
    val primary = 56.dp; val minimum = 48.dp
    val row = 64.dp; val gap = 8.dp
}
val MaaTargets = BloomTargets

/** Snap an arbitrary dp value onto the 4dp grid (22dp margin exempt). */
fun snapToGrid(value: Dp): Dp {
    // Half-up (6->8, 10->12, 14->16, 18->20), not banker's rounding.
    val steps = kotlin.math.floor(value.value / 4f + 0.5f)
    return (steps * 4f).dp
}
