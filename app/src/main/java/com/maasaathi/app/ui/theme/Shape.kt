package com.maasaathi.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Bloom radii: generous, editorial. Pills use RoundedCornerShape(999.dp). */
val BloomShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)
val MaaShapes = BloomShapes

object BloomSpacing {
    val xs = 4.dp; val sm = 8.dp; val md = 16.dp
    val lg = 24.dp; val xl = 32.dp
    val gutter = 16.dp; val screenMargin = 22.dp
}
val MaaSpacing = BloomSpacing

/** Touch-target floors: 56dp primary, 48dp minimum, >=8dp between targets. */
object BloomTargets {
    val primary = 56.dp; val minimum = 48.dp
    val row = 64.dp; val gap = 8.dp
}
val MaaTargets = BloomTargets
