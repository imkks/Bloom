package com.maasaathi.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.maasaathi.app.ui.theme.BloomIllustration
import com.maasaathi.app.ui.theme.Blush
import com.maasaathi.app.ui.theme.GoldBright
import com.maasaathi.app.ui.theme.Plum
import com.maasaathi.app.ui.theme.SurfaceWhite
import kotlin.math.cos
import kotlin.math.sin

/**
 * Original Bloom hero artwork, drawn entirely with Compose Canvas shapes
 * (no copied assets, no stock imagery, no gradients/glass).
 *
 * Scene: a pregnant woman standing in soft daylight inside an editorial
 * arch, hands resting on her belly, botanical leaves and a vase beside
 * her, a small moon above. Solid flat shapes only. [variant] rotates skin
 * tone / dress / hair so screens feel like one diverse, international
 * world rather than one repeated figure.
 */
@Composable
fun BloomHeroVisual(
    modifier: Modifier = Modifier,
    variant: Int = 0,
    contentDescription: String = "Illustration of a pregnant woman standing " +
        "by a window with plants, hands resting on her belly",
) {
    val skins = listOf(
        BloomIllustration.SkinDeep, BloomIllustration.SkinLight,
        BloomIllustration.SkinMid,
    )
    val dresses = listOf(
        BloomIllustration.DressPlum, BloomIllustration.ShawlSage,
        BloomIllustration.DressRosewood,
    )
    val skin = skins[variant.mod(skins.size)]
    val dress = dresses[variant.mod(dresses.size)]
    val hair = BloomIllustration.Hair

    Canvas(
        modifier = modifier.fillMaxWidth().aspectRatio(0.92f)
            .clearAndSetSemantics { this.contentDescription = contentDescription },
    ) {
        val w = size.width; val h = size.height
        fun x(f: Float) = w * f
        fun y(f: Float) = h * f

        // --- arch backdrop + floor ---
        drawRoundRect(
            color = BloomIllustration.Arch,
            topLeft = Offset(x(0.06f), y(0.03f)),
            size = Size(x(0.88f), y(0.94f)),
            cornerRadius = CornerRadius(x(0.44f), x(0.44f)),
        )
        drawRect(
            color = BloomIllustration.Floor,
            topLeft = Offset(x(0.06f), y(0.86f)), size = Size(x(0.88f), y(0.11f)),
        )
        // Window light panel, left.
        drawRoundRect(
            color = SurfaceWhite,
            topLeft = Offset(x(0.14f), y(0.14f)),
            size = Size(x(0.26f), y(0.58f)),
            cornerRadius = CornerRadius(x(0.13f), x(0.13f)),
        )
        drawLine(
            color = BloomIllustration.Wall,
            start = Offset(x(0.27f), y(0.16f)), end = Offset(x(0.27f), y(0.70f)),
            strokeWidth = 3.dp.toPx(),
        )
        // Moon + sun disc, upper right.
        drawCircle(color = BloomIllustration.Sun, radius = x(0.055f),
            center = Offset(x(0.80f), y(0.17f)))
        drawCircle(color = BloomIllustration.Arch, radius = x(0.045f),
            center = Offset(x(0.825f), y(0.155f)))

        // --- botanical sprig behind her, right ---
        fun leaf(cx: Float, cy: Float, len: Float, angleDeg: Float, colour: Color) {
            val a = Math.toRadians(angleDeg.toDouble())
            val tip = Offset(cx + (cos(a) * len).toFloat(), cy + (sin(a) * len).toFloat())
            val mid = Offset((cx + tip.x) / 2f, (cy + tip.y) / 2f)
            val perp = Offset(-(tip.y - cy) * 0.22f, (tip.x - cx) * 0.22f)
            val p = Path().apply {
                moveTo(cx, cy)
                quadraticTo(mid.x + perp.x, mid.y + perp.y, tip.x, tip.y)
                quadraticTo(mid.x - perp.x, mid.y - perp.y, cx, cy)
                close()
            }
            drawPath(p, color = colour)
        }
        val stemBase = Offset(x(0.82f), y(0.84f))
        drawLine(
            color = BloomIllustration.LeafDark, start = stemBase,
            end = Offset(x(0.78f), y(0.34f)), strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round,
        )
        listOf(
            Triple(0.79f, 0.40f, -55f), Triple(0.80f, 0.50f, -20f),
            Triple(0.805f, 0.60f, -70f), Triple(0.81f, 0.70f, -15f),
        ).forEachIndexed { i, (lx, ly, ang) ->
            leaf(x(lx), y(ly), x(0.16f), ang,
                if (i % 2 == 0) BloomIllustration.Leaf else BloomIllustration.LeafDark)
        }
        // Vase at the stem base.
        val vase = Path().apply {
            moveTo(x(0.775f), y(0.84f)); lineTo(x(0.865f), y(0.84f))
            quadraticTo(x(0.855f), y(0.96f), x(0.82f), y(0.96f))
            quadraticTo(x(0.785f), y(0.96f), x(0.775f), y(0.84f)); close()
        }
        drawPath(vase, color = BloomIllustration.Vase)

        // --- the woman, centre ---
        val cx = x(0.52f)
        // Long dress: gentle A-line with a belly curve on the right.
        val dressPath = Path().apply {
            moveTo(cx - x(0.10f), y(0.34f))
            quadraticTo(cx, y(0.30f), cx + x(0.10f), y(0.34f))
            quadraticTo(cx + x(0.16f), y(0.52f), cx + x(0.13f), y(0.66f))
            quadraticTo(cx + x(0.16f), y(0.82f), cx + x(0.17f), y(0.94f))
            lineTo(cx - x(0.17f), y(0.94f))
            quadraticTo(cx - x(0.13f), y(0.66f), cx - x(0.11f), y(0.50f))
            close()
        }
        drawPath(dressPath, color = dress)
        // Sage shawl drape over one shoulder (not on the sage dress variant).
        if (variant.mod(3) != 1) {
            val shawl = Path().apply {
                moveTo(cx - x(0.10f), y(0.34f))
                quadraticTo(cx - x(0.02f), y(0.55f), cx - x(0.13f), y(0.80f))
                lineTo(cx - x(0.17f), y(0.94f)); lineTo(cx - x(0.10f), y(0.94f))
                quadraticTo(cx - x(0.05f), y(0.60f), cx - x(0.045f), y(0.36f))
                close()
            }
            drawPath(shawl, color = BloomIllustration.ShawlSage)
        }
        // Belly highlight oval where her hands rest.
        drawOval(
            color = Color.White.copy(alpha = 0.14f),
            topLeft = Offset(cx - x(0.015f), y(0.47f)),
            size = Size(x(0.17f), y(0.22f)),
        )
        // Arms: sleeves then forearms curving to the belly.
        drawLine(color = dress, start = Offset(cx - x(0.10f), y(0.38f)),
            end = Offset(cx - x(0.14f), y(0.52f)),
            strokeWidth = x(0.055f), cap = StrokeCap.Round)
        drawLine(color = dress, start = Offset(cx + x(0.10f), y(0.38f)),
            end = Offset(cx + x(0.145f), y(0.52f)),
            strokeWidth = x(0.055f), cap = StrokeCap.Round)
        drawLine(color = skin, start = Offset(cx - x(0.14f), y(0.52f)),
            end = Offset(cx + x(0.015f), y(0.63f)),
            strokeWidth = x(0.038f), cap = StrokeCap.Round)
        drawLine(color = skin, start = Offset(cx + x(0.145f), y(0.52f)),
            end = Offset(cx + x(0.075f), y(0.665f)),
            strokeWidth = x(0.038f), cap = StrokeCap.Round)
        drawCircle(color = skin, radius = x(0.028f),
            center = Offset(cx + x(0.02f), y(0.635f)))
        drawCircle(color = skin, radius = x(0.028f),
            center = Offset(cx + x(0.07f), y(0.67f)))
        // Feet.
        drawOval(color = skin, topLeft = Offset(cx - x(0.13f), y(0.945f)),
            size = Size(x(0.09f), y(0.028f)))
        drawOval(color = skin, topLeft = Offset(cx + x(0.05f), y(0.945f)),
            size = Size(x(0.09f), y(0.028f)))

        // --- head + hair (variant: curls / waves / bun) ---
        drawRect(color = skin, topLeft = Offset(cx - x(0.022f), y(0.27f)),
            size = Size(x(0.044f), y(0.07f)))
        when (variant.mod(3)) {
            0 -> { // curls: cluster of circles
                listOf(
                    0.455f to 0.20f, 0.52f to 0.155f, 0.585f to 0.20f,
                    0.44f to 0.27f, 0.60f to 0.27f, 0.47f to 0.14f, 0.57f to 0.14f,
                ).forEach { (hx, hy) ->
                    drawCircle(color = hair, radius = x(0.052f),
                        center = Offset(x(hx), y(hy)))
                }
            }
            1 -> { // long waves down one side
                val waves = Path().apply {
                    moveTo(cx - x(0.085f), y(0.30f))
                    quadraticTo(cx - x(0.10f), y(0.12f), cx, y(0.115f))
                    quadraticTo(cx + x(0.10f), y(0.12f), cx + x(0.09f), y(0.30f))
                    quadraticTo(cx + x(0.13f), y(0.45f), cx + x(0.10f), y(0.55f))
                    quadraticTo(cx + x(0.05f), y(0.48f), cx + x(0.06f), y(0.34f))
                    lineTo(cx - x(0.06f), y(0.34f))
                    quadraticTo(cx - x(0.05f), y(0.48f), cx - x(0.09f), y(0.50f))
                    quadraticTo(cx - x(0.12f), y(0.42f), cx - x(0.085f), y(0.30f))
                    close()
                }
                drawPath(waves, color = hair)
            }
            else -> { // bun
                drawCircle(color = hair, radius = x(0.045f),
                    center = Offset(cx + x(0.07f), y(0.14f)))
                drawArc(color = hair, startAngle = 180f, sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - x(0.082f), y(0.215f) - x(0.082f)),
                    size = Size(x(0.164f), x(0.164f)))
            }
        }
        drawCircle(color = skin, radius = x(0.072f), center = Offset(cx, y(0.225f)))
        if (variant.mod(3) == 0) { // fringe over forehead for curls
            drawArc(color = hair, startAngle = 190f, sweepAngle = 160f,
                useCenter = true,
                topLeft = Offset(cx - x(0.074f), y(0.225f) - x(0.074f)),
                size = Size(x(0.148f), x(0.148f)))
        }
        // Calm closed-eye profile-ish face: two eyes, soft smile, blush.
        drawArc(color = hair, startAngle = 15f, sweepAngle = 130f, useCenter = false,
            topLeft = Offset(cx - x(0.045f), y(0.215f)), size = Size(x(0.032f), y(0.028f)),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        drawArc(color = hair, startAngle = 15f, sweepAngle = 130f, useCenter = false,
            topLeft = Offset(cx + x(0.018f), y(0.215f)), size = Size(x(0.032f), y(0.028f)),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        drawArc(color = hair, startAngle = 25f, sweepAngle = 110f, useCenter = false,
            topLeft = Offset(cx - x(0.024f), y(0.248f)), size = Size(x(0.048f), y(0.036f)),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        drawCircle(color = Blush, radius = x(0.020f),
            center = Offset(cx - x(0.048f), y(0.252f)))
        drawCircle(color = Blush, radius = x(0.020f),
            center = Offset(cx + x(0.048f), y(0.252f)))

        // Small fruit bowl on the floor, left — nourishment cue.
        drawArc(color = BloomIllustration.Vase, startAngle = 0f, sweepAngle = 180f,
            useCenter = true, topLeft = Offset(x(0.15f), y(0.86f)),
            size = Size(x(0.16f), y(0.10f)))
        drawCircle(color = GoldBright, radius = x(0.032f),
            center = Offset(x(0.20f), y(0.865f)))
        drawCircle(color = BloomIllustration.Leaf, radius = x(0.028f),
            center = Offset(x(0.255f), y(0.86f)))
        drawCircle(color = Plum, radius = x(0.024f),
            center = Offset(x(0.228f), y(0.845f)))
    }
}

/** Legacy name kept for existing call sites; renders the Bloom hero. */
@Composable
fun MotherBabyVisual(
    modifier: Modifier = Modifier,
    skinColor: Color = BloomIllustration.SkinMid,
    contentDescription: String = "Illustration of a pregnant woman standing " +
        "by a window with plants, hands resting on her belly",
) {
    BloomHeroVisual(modifier = modifier, variant = 0,
        contentDescription = contentDescription)
}
