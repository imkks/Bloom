package com.maasaathi.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.PathData
import androidx.compose.ui.unit.dp

/**
 * Bloom icon set — hand-drawn, one voice: 24dp grid, 1.9 stroke
 * (2.0 for check/warning emphasis), round caps and joins, outline
 * style throughout. No material-icons dependency, no emoji.
 *
 * Every route/feature has its own glyph; icons inform, they are not
 * coloured-badge decoration. Colour comes from the text role at the
 * call site, never from the icon. [MaaIcons] in Common.kt aliases
 * this object for older call sites.
 */
private fun bloomIcon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = name, defaultWidth = 24.dp, defaultHeight = 24.dp,
        viewportWidth = 24f, viewportHeight = 24f,
    ).apply(block).build()

private val ink = SolidColor(Color.Black)
private const val STROKE = 1.9f
private const val STROKE_STRONG = 2.0f

private fun ImageVector.Builder.outline(
    width: Float = STROKE,
    path: PathBuilder.() -> Unit,
) {
    addPath(
        PathData(path), stroke = ink, strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
    )
}

object BloomIcons {
    /** Sunrise over an arch — "Today" (distinct from Calendar). */
    val Today: ImageVector = bloomIcon("bloom_today") {
        outline {
            moveTo(5f, 17f); curveTo(5f, 11f, 8f, 7f, 12f, 7f)
            curveTo(16f, 7f, 19f, 11f, 19f, 17f)
            moveTo(2.5f, 20.5f); lineTo(21.5f, 20.5f)
            moveTo(12f, 2.5f); lineTo(12f, 4.5f)
            moveTo(4.8f, 5.2f); lineTo(6.2f, 6.6f)
            moveTo(19.2f, 5.2f); lineTo(17.8f, 6.6f)
        }
    }
    /** Open book — "Learn". */
    val Learn: ImageVector = bloomIcon("bloom_learn") {
        outline {
            moveTo(12f, 6f)
            curveTo(10f, 4.5f, 7f, 4f, 4f, 4f); lineTo(4f, 19f)
            curveTo(7f, 19f, 10f, 19.5f, 12f, 21f)
            curveTo(14f, 19.5f, 17f, 19f, 20f, 19f); lineTo(20f, 4f)
            curveTo(17f, 4f, 14f, 4.5f, 12f, 6f); close()
            moveTo(12f, 6f); lineTo(12f, 21f)
        }
    }
    /** Heart outline — "Care". */
    val Care: ImageVector = bloomIcon("bloom_care") {
        outline {
            moveTo(12f, 20.5f)
            curveTo(5f, 15.5f, 3f, 11.5f, 3f, 8.5f)
            curveTo(3f, 5.5f, 5.2f, 3.5f, 8f, 3.5f)
            curveTo(10f, 3.5f, 11.4f, 4.6f, 12f, 6f)
            curveTo(12.6f, 4.6f, 14f, 3.5f, 16f, 3.5f)
            curveTo(18.8f, 3.5f, 21f, 5.5f, 21f, 8.5f)
            curveTo(21f, 11.5f, 19f, 15.5f, 12f, 20.5f); close()
        }
    }
    /** Checklist — "Prepare". */
    val Prepare: ImageVector = bloomIcon("bloom_prepare") {
        outline {
            moveTo(3.5f, 7f); lineTo(5.5f, 9f); lineTo(9f, 5f)
            moveTo(3.5f, 14f); lineTo(5.5f, 16f); lineTo(9f, 12f)
            moveTo(12.5f, 7f); lineTo(20.5f, 7f)
            moveTo(12.5f, 14f); lineTo(20.5f, 14f)
            moveTo(12.5f, 20f); lineTo(17f, 20f)
        }
    }
    /** Calendar page — appointments, timeline, day by day. */
    val Calendar: ImageVector = bloomIcon("bloom_calendar") {
        outline {
            moveTo(4f, 6f); lineTo(20f, 6f); lineTo(20f, 20f); lineTo(4f, 20f); close()
            moveTo(4f, 10.5f); lineTo(20f, 10.5f)
            moveTo(8f, 3f); lineTo(8f, 7.5f); moveTo(16f, 3f); lineTo(16f, 7.5f)
            moveTo(8f, 14.5f); lineTo(8.01f, 14.5f)
            moveTo(12f, 14.5f); lineTo(12.01f, 14.5f)
            moveTo(16f, 14.5f); lineTo(16.01f, 14.5f)
        }
    }
    val Call: ImageVector = bloomIcon("bloom_call") {
        outline {
            moveTo(6.6f, 3f); lineTo(9.5f, 3f); lineTo(11f, 8f); lineTo(8.7f, 9.8f)
            curveTo(10f, 12.6f, 11.4f, 14f, 14.2f, 15.3f)
            lineTo(16f, 13f); lineTo(21f, 14.5f); lineTo(21f, 17.4f)
            curveTo(21f, 18.6f, 20f, 19.6f, 18.8f, 19.4f)
            curveTo(10.5f, 18.2f, 5.8f, 13.5f, 4.6f, 5.2f)
            curveTo(4.4f, 4f, 5.4f, 3f, 6.6f, 3f); close()
        }
    }
    val Listen: ImageVector = bloomIcon("bloom_listen") {
        outline {
            moveTo(4f, 9f); lineTo(8f, 9f); lineTo(14f, 4f); lineTo(14f, 20f)
            lineTo(8f, 15f); lineTo(4f, 15f); close()
            moveTo(16.5f, 8.5f); curveTo(18.5f, 10.5f, 18.5f, 13.5f, 16.5f, 15.5f)
            moveTo(18.8f, 6f); curveTo(22f, 9.5f, 22f, 14.5f, 18.8f, 18f)
        }
    }
    val Check: ImageVector = bloomIcon("bloom_check") {
        outline(STROKE_STRONG) {
            moveTo(4f, 12.5f); lineTo(9.5f, 18f); lineTo(20f, 6f)
        }
    }
    val ChevronRight: ImageVector = bloomIcon("bloom_chevron_right") {
        outline { moveTo(9f, 4f); lineTo(17f, 12f); lineTo(9f, 20f) }
    }
    val ChevronDown: ImageVector = bloomIcon("bloom_chevron_down") {
        outline { moveTo(4f, 9f); lineTo(12f, 17f); lineTo(20f, 9f) }
    }
    val ArrowBack: ImageVector = bloomIcon("bloom_back") {
        outline {
            moveTo(20f, 12f); lineTo(4f, 12f)
            moveTo(10f, 5f); lineTo(3.5f, 12f); lineTo(10f, 19f)
        }
    }
    /** Asterisk — urgent help (refined, not an alarm triangle). */
    val Warning: ImageVector = bloomIcon("bloom_help") {
        outline(STROKE_STRONG) {
            moveTo(12f, 3f); lineTo(12f, 21f)
            moveTo(4.2f, 7.5f); lineTo(19.8f, 16.5f)
            moveTo(19.8f, 7.5f); lineTo(4.2f, 16.5f)
        }
    }
    val Lock: ImageVector = bloomIcon("bloom_lock") {
        outline {
            moveTo(5f, 11f); lineTo(19f, 11f); lineTo(19f, 21f); lineTo(5f, 21f); close()
            moveTo(8f, 11f); lineTo(8f, 7.5f)
            curveTo(8f, 4.8f, 16f, 4.8f, 16f, 7.5f); lineTo(16f, 11f)
        }
    }
    val Settings: ImageVector = bloomIcon("bloom_settings") {
        outline {
            moveTo(12f, 8.5f); arcTo(3.5f, 3.5f, 0f, false, true, 12f, 15.5f)
            arcTo(3.5f, 3.5f, 0f, false, true, 12f, 8.5f); close()
            moveTo(12f, 2.5f); lineTo(12f, 5.5f); moveTo(12f, 18.5f); lineTo(12f, 21.5f)
            moveTo(2.5f, 12f); lineTo(5.5f, 12f); moveTo(18.5f, 12f); lineTo(21.5f, 12f)
            moveTo(5.3f, 5.3f); lineTo(7.4f, 7.4f); moveTo(16.6f, 16.6f); lineTo(18.7f, 18.7f)
            moveTo(18.7f, 5.3f); lineTo(16.6f, 7.4f); moveTo(7.4f, 16.6f); lineTo(5.3f, 18.7f)
        }
    }
    /** Leaf — body / nature only (not a generic row filler). */
    val Leaf: ImageVector = bloomIcon("bloom_leaf") {
        outline {
            moveTo(5f, 19f)
            curveTo(5f, 10f, 10f, 5f, 20f, 4f)
            curveTo(19f, 14f, 14f, 19f, 5f, 19f); close()
            moveTo(5f, 19f); curveTo(9f, 14f, 13f, 10f, 18f, 6f)
        }
    }
    val Bookmark: ImageVector = bloomIcon("bloom_bookmark") {
        outline {
            moveTo(6f, 3.5f); lineTo(18f, 3.5f); lineTo(18f, 21f)
            lineTo(12f, 16.5f); lineTo(6f, 21f); close()
        }
    }
    val BookmarkFilled: ImageVector = bloomIcon("bloom_bookmark_filled") {
        addPath(PathData {
            moveTo(6f, 3.5f); lineTo(18f, 3.5f); lineTo(18f, 21f)
            lineTo(12f, 16.5f); lineTo(6f, 21f); close()
        }, fill = ink)
    }
    val Bag: ImageVector = bloomIcon("bloom_bag") {
        outline {
            moveTo(5f, 8f); lineTo(19f, 8f); lineTo(20f, 21f); lineTo(4f, 21f); close()
            moveTo(9f, 8f); curveTo(9f, 4f, 15f, 4f, 15f, 8f)
        }
    }
    /** Ripple rings around a point — baby movements / kicks. */
    val Kick: ImageVector = bloomIcon("bloom_kick") {
        outline {
            moveTo(12f, 11.5f); lineTo(12.01f, 11.5f)
            moveTo(8.2f, 8.2f); curveTo(6.6f, 10.4f, 6.6f, 13.6f, 8.2f, 15.8f)
            moveTo(15.8f, 8.2f); curveTo(17.4f, 10.4f, 17.4f, 13.6f, 15.8f, 15.8f)
            moveTo(5.4f, 5.4f); curveTo(2.8f, 9.2f, 2.8f, 14.8f, 5.4f, 18.6f)
            moveTo(18.6f, 5.4f); curveTo(21.2f, 9.2f, 21.2f, 14.8f, 18.6f, 18.6f)
        }
    }
    /** Rising and falling wave — contractions. */
    val Contraction: ImageVector = bloomIcon("bloom_contraction") {
        outline {
            moveTo(2.5f, 15f)
            curveTo(6f, 15f, 6.5f, 5f, 10f, 5f)
            curveTo(13.5f, 5f, 14f, 19f, 17.5f, 19f)
            curveTo(19.5f, 19f, 20.5f, 16f, 21.5f, 13f)
        }
    }
    /** Bathroom scale — weight. */
    val Weight: ImageVector = bloomIcon("bloom_weight") {
        outline {
            moveTo(5f, 3.5f); lineTo(19f, 3.5f); lineTo(19f, 20.5f)
            lineTo(5f, 20.5f); close()
            moveTo(9f, 8f); curveTo(9.8f, 6.4f, 14.2f, 6.4f, 15f, 8f)
            moveTo(12f, 8f); lineTo(13.6f, 6.8f)
            moveTo(9f, 16.5f); lineTo(15f, 16.5f)
        }
    }
    /** Heart with pulse line — blood pressure. */
    val HeartPulse: ImageVector = bloomIcon("bloom_heart_pulse") {
        outline {
            moveTo(12f, 20.5f)
            curveTo(5f, 15.5f, 3f, 11.5f, 3f, 8.5f)
            curveTo(3f, 5.5f, 5.2f, 3.5f, 8f, 3.5f)
            curveTo(10f, 3.5f, 11.4f, 4.6f, 12f, 6f)
            curveTo(12.6f, 4.6f, 14f, 3.5f, 16f, 3.5f)
            curveTo(18.8f, 3.5f, 21f, 5.5f, 21f, 8.5f)
            curveTo(21f, 11.5f, 19f, 15.5f, 12f, 20.5f); close()
            moveTo(6f, 12f); lineTo(9.5f, 12f); lineTo(11f, 9.5f)
            lineTo(13f, 14.5f); lineTo(14.5f, 12f); lineTo(18f, 12f)
        }
    }
    /** Droplet — blood sugar, hydration. */
    val Drop: ImageVector = bloomIcon("bloom_drop") {
        outline {
            moveTo(12f, 3f)
            curveTo(12f, 3f, 5.5f, 10.5f, 5.5f, 14.5f)
            curveTo(5.5f, 18.1f, 8.4f, 21f, 12f, 21f)
            curveTo(15.6f, 21f, 18.5f, 18.1f, 18.5f, 14.5f)
            curveTo(18.5f, 10.5f, 12f, 3f, 12f, 3f); close()
        }
    }
    /** Clipboard with pulse — symptom log. */
    val Symptom: ImageVector = bloomIcon("bloom_symptom") {
        outline {
            moveTo(6f, 4f); lineTo(18f, 4f); lineTo(18f, 21f); lineTo(6f, 21f); close()
            moveTo(9.5f, 4f); curveTo(9.5f, 2.6f, 14.5f, 2.6f, 14.5f, 4f)
            moveTo(8.5f, 13f); lineTo(11f, 13f); lineTo(12.2f, 10.5f)
            lineTo(13.8f, 15.5f); lineTo(15f, 13f); lineTo(15.6f, 13f)
        }
    }
    /** Scan arc over a dot — ultrasound. */
    val Ultrasound: ImageVector = bloomIcon("bloom_ultrasound") {
        outline {
            moveTo(4f, 20f); curveTo(4f, 11f, 7.5f, 4f, 12f, 4f)
            curveTo(16.5f, 4f, 20f, 11f, 20f, 20f)
            moveTo(8f, 20f); curveTo(8f, 14.5f, 9.8f, 10.5f, 12f, 10.5f)
            curveTo(14.2f, 10.5f, 16f, 14.5f, 16f, 20f)
            moveTo(12f, 16.5f); lineTo(12.01f, 16.5f)
        }
    }
    /** Bowl with steam — meals. */
    val Meal: ImageVector = bloomIcon("bloom_meal") {
        outline {
            moveTo(3f, 12f); lineTo(21f, 12f)
            curveTo(20.5f, 17f, 16.8f, 20.5f, 12f, 20.5f)
            curveTo(7.2f, 20.5f, 3.5f, 17f, 3f, 12f); close()
            moveTo(8.5f, 8.5f); curveTo(7.5f, 6.8f, 9.5f, 5.8f, 8.5f, 3.8f)
            moveTo(13.5f, 8.5f); curveTo(12.5f, 6.8f, 14.5f, 5.8f, 13.5f, 3.8f)
        }
    }
    /** Name tag — baby names. */
    val Names: ImageVector = bloomIcon("bloom_names") {
        outline {
            moveTo(3.5f, 3.5f); lineTo(12f, 3.5f); lineTo(20.5f, 12f)
            lineTo(12f, 20.5f); lineTo(3.5f, 12f); close()
            moveTo(7.5f, 7.5f); lineTo(7.51f, 7.5f)
        }
    }
    /** Car — transport plan. */
    val Transport: ImageVector = bloomIcon("bloom_transport") {
        outline {
            moveTo(4f, 16f); lineTo(5.5f, 9f)
            curveTo(5.8f, 7.6f, 7f, 6.5f, 8.5f, 6.5f); lineTo(15.5f, 6.5f)
            curveTo(17f, 6.5f, 18.2f, 7.6f, 18.5f, 9f); lineTo(20f, 16f)
            moveTo(3f, 16f); lineTo(21f, 16f); lineTo(21f, 19f); lineTo(3f, 19f); close()
            moveTo(7f, 19f); lineTo(7f, 20.5f); moveTo(17f, 19f); lineTo(17f, 20.5f)
            moveTo(7.5f, 13f); lineTo(7.51f, 13f); moveTo(16.5f, 13f); lineTo(16.51f, 13f)
        }
    }
    /** Two figures — birth partner / family. */
    val Partner: ImageVector = bloomIcon("bloom_partner") {
        outline {
            moveTo(9f, 5.5f); arcTo(2.8f, 2.8f, 0f, false, true, 9f, 11.1f)
            arcTo(2.8f, 2.8f, 0f, false, true, 9f, 5.5f); close()
            moveTo(3.5f, 20.5f); curveTo(3.5f, 16.5f, 6f, 14.5f, 9f, 14.5f)
            curveTo(12f, 14.5f, 14.5f, 16.5f, 14.5f, 20.5f)
            moveTo(16.5f, 6f); curveTo(18.6f, 6.6f, 19.5f, 9.2f, 17.8f, 10.8f)
            moveTo(16.8f, 14.8f); curveTo(19.2f, 15.4f, 20.5f, 17.6f, 20.5f, 20.5f)
        }
    }
    /** Person — contacts, profile. */
    val Person: ImageVector = bloomIcon("bloom_person") {
        outline {
            moveTo(12f, 4.5f); arcTo(3.5f, 3.5f, 0f, false, true, 12f, 11.5f)
            arcTo(3.5f, 3.5f, 0f, false, true, 12f, 4.5f); close()
            moveTo(5f, 20.5f); curveTo(5f, 16.5f, 8.2f, 14.5f, 12f, 14.5f)
            curveTo(15.8f, 14.5f, 19f, 16.5f, 19f, 20.5f)
        }
    }
    val Share: ImageVector = bloomIcon("bloom_share") {
        outline {
            moveTo(12f, 15f); lineTo(12f, 3.5f)
            moveTo(7.5f, 7.5f); lineTo(12f, 3f); lineTo(16.5f, 7.5f)
            moveTo(5f, 12f); lineTo(5f, 20.5f); lineTo(19f, 20.5f); lineTo(19f, 12f)
        }
    }
    /** Crescent — dark theme / sleep. */
    val Moon: ImageVector = bloomIcon("bloom_moon") {
        outline {
            moveTo(20f, 14.5f)
            curveTo(18.6f, 18.4f, 14.8f, 21f, 10.8f, 20.4f)
            curveTo(6.4f, 19.7f, 3.4f, 15.8f, 4f, 11.4f)
            curveTo(4.6f, 6.9f, 8.4f, 3.6f, 13f, 3.2f)
            curveTo(10.6f, 5.4f, 9.6f, 8.8f, 10.6f, 11.8f)
            curveTo(11.8f, 15.2f, 15.6f, 16.4f, 20f, 14.5f); close()
        }
    }
    val Sun: ImageVector = bloomIcon("bloom_sun") {
        outline {
            moveTo(12f, 8f); arcTo(4f, 4f, 0f, false, true, 12f, 16f)
            arcTo(4f, 4f, 0f, false, true, 12f, 8f); close()
            moveTo(12f, 2.5f); lineTo(12f, 5f); moveTo(12f, 19f); lineTo(12f, 21.5f)
            moveTo(2.5f, 12f); lineTo(5f, 12f); moveTo(19f, 12f); lineTo(21.5f, 12f)
            moveTo(5.3f, 5.3f); lineTo(7f, 7f); moveTo(17f, 17f); lineTo(18.7f, 18.7f)
            moveTo(18.7f, 5.3f); lineTo(17f, 7f); moveTo(7f, 17f); lineTo(5.3f, 18.7f)
        }
    }
    val Search: ImageVector = bloomIcon("bloom_search") {
        outline {
            moveTo(10.5f, 4f); arcTo(6.5f, 6.5f, 0f, false, true, 10.5f, 17f)
            arcTo(6.5f, 6.5f, 0f, false, true, 10.5f, 4f); close()
            moveTo(15.5f, 15.5f); lineTo(21f, 21f)
        }
    }
    val Plus: ImageVector = bloomIcon("bloom_plus") {
        outline {
            moveTo(12f, 4f); lineTo(12f, 20f)
            moveTo(4f, 12f); lineTo(20f, 12f)
        }
    }
    val Minus: ImageVector = bloomIcon("bloom_minus") {
        outline { moveTo(4f, 12f); lineTo(20f, 12f) }
    }
    val Trash: ImageVector = bloomIcon("bloom_trash") {
        outline {
            moveTo(4f, 6.5f); lineTo(20f, 6.5f)
            moveTo(9.5f, 6.5f); lineTo(9.5f, 4f); lineTo(14.5f, 4f); lineTo(14.5f, 6.5f)
            moveTo(6f, 6.5f); lineTo(7f, 20.5f); lineTo(17f, 20.5f); lineTo(18f, 6.5f)
            moveTo(10f, 10.5f); lineTo(10.4f, 17f); moveTo(14f, 10.5f); lineTo(13.6f, 17f)
        }
    }
    /** Box with arrow out — export / backup. */
    val Export: ImageVector = bloomIcon("bloom_export") {
        outline {
            moveTo(12f, 3.5f); lineTo(12f, 14f)
            moveTo(7.5f, 8f); lineTo(12f, 3.5f); lineTo(16.5f, 8f)
            moveTo(4.5f, 14f); lineTo(4.5f, 20.5f); lineTo(19.5f, 20.5f); lineTo(19.5f, 14f)
        }
    }
    /** Camera — bump photos. */
    val Camera: ImageVector = bloomIcon("bloom_camera") {
        outline {
            moveTo(3.5f, 8f); lineTo(20.5f, 8f); lineTo(20.5f, 20f)
            lineTo(3.5f, 20f); close()
            moveTo(8.5f, 8f); lineTo(10f, 4.5f); lineTo(14f, 4.5f); lineTo(15.5f, 8f)
            moveTo(12f, 10.5f); arcTo(3.5f, 3.5f, 0f, false, true, 12f, 17.5f)
            arcTo(3.5f, 3.5f, 0f, false, true, 12f, 10.5f); close()
        }
    }
    /** Lotus petals — kegel / pelvic floor. */
    val Kegel: ImageVector = bloomIcon("bloom_kegel") {
        outline {
            moveTo(12f, 4f); curveTo(14.5f, 7.5f, 14.5f, 11.5f, 12f, 14.5f)
            curveTo(9.5f, 11.5f, 9.5f, 7.5f, 12f, 4f); close()
            moveTo(4.5f, 8f); curveTo(8f, 9f, 10.5f, 11.5f, 11f, 15f)
            curveTo(7.5f, 14.5f, 5f, 11.5f, 4.5f, 8f); close()
            moveTo(19.5f, 8f); curveTo(19f, 11.5f, 16.5f, 14.5f, 13f, 15f)
            curveTo(13.5f, 11.5f, 16f, 9f, 19.5f, 8f); close()
            moveTo(4f, 19.5f); curveTo(8f, 21.5f, 16f, 21.5f, 20f, 19.5f)
        }
    }
    /** Capsule — supplements / medicines. */
    val Pill: ImageVector = bloomIcon("bloom_pill") {
        outline {
            moveTo(10.5f, 3.8f); lineTo(20.2f, 13.5f)
            curveTo(22f, 15.3f, 22f, 18.2f, 20.2f, 20f)
            curveTo(18.4f, 21.8f, 15.5f, 21.8f, 13.7f, 20f)
            lineTo(4f, 10.3f)
            curveTo(2.2f, 8.5f, 2.2f, 5.6f, 4f, 3.8f)
            curveTo(5.8f, 2f, 8.7f, 2f, 10.5f, 3.8f); close()
            moveTo(8.8f, 8.8f); lineTo(15.2f, 15.2f)
        }
    }
    /** Notebook with lines — journal. */
    val Journal: ImageVector = bloomIcon("bloom_journal") {
        outline {
            moveTo(6f, 3.5f); lineTo(19f, 3.5f); lineTo(19f, 20.5f)
            lineTo(6f, 20.5f); close()
            moveTo(6f, 3.5f); curveTo(4.8f, 3.5f, 4f, 4.4f, 4f, 5.5f)
            lineTo(4f, 18.5f); curveTo(4f, 19.6f, 4.8f, 20.5f, 6f, 20.5f)
            moveTo(9.5f, 8.5f); lineTo(15.5f, 8.5f)
            moveTo(9.5f, 12.5f); lineTo(15.5f, 12.5f)
            moveTo(9.5f, 16.5f); lineTo(13f, 16.5f)
        }
    }
    /** Four tiles — home-screen widget. */
    val Widget: ImageVector = bloomIcon("bloom_widget") {
        outline {
            moveTo(4f, 4f); lineTo(11f, 4f); lineTo(11f, 11f); lineTo(4f, 11f); close()
            moveTo(13f, 4f); lineTo(20f, 4f); lineTo(20f, 11f); lineTo(13f, 11f); close()
            moveTo(4f, 13f); lineTo(11f, 13f); lineTo(11f, 20f); lineTo(4f, 20f); close()
            moveTo(13f, 13f); lineTo(20f, 13f); lineTo(20f, 20f); lineTo(13f, 20f); close()
        }
    }
    /** Clock — timers, reminders. */
    val Clock: ImageVector = bloomIcon("bloom_clock") {
        outline {
            moveTo(12f, 3.5f); arcTo(8.5f, 8.5f, 0f, false, true, 12f, 20.5f)
            arcTo(8.5f, 8.5f, 0f, false, true, 12f, 3.5f); close()
            moveTo(12f, 7.5f); lineTo(12f, 12f); lineTo(15.5f, 14f)
        }
    }
    /** Water glass — hydration. */
    val Water: ImageVector = bloomIcon("bloom_water") {
        outline {
            moveTo(6f, 3.5f); lineTo(18f, 3.5f); lineTo(16.8f, 20.5f)
            lineTo(7.2f, 20.5f); close()
            moveTo(6.7f, 10f); curveTo(9f, 8.8f, 11f, 11.2f, 13.2f, 10f)
            curveTo(15f, 9f, 16.4f, 9.6f, 17.3f, 10f)
        }
    }
}
