package com.maasaathi.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.FruitShape
import com.maasaathi.app.content.FruitSize
import com.maasaathi.app.content.RichResourceCatalogs
import com.maasaathi.app.ui.theme.Blush
import com.maasaathi.app.ui.theme.OutlineVariant
import com.maasaathi.app.ui.theme.Plum
import com.maasaathi.app.ui.theme.Sage
import com.maasaathi.app.ui.theme.SurfaceWhite
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Lane D signature visual: the week's fruit photo (CDN, cached) inside
 * a soft "bloom ring" of petals, with a Canvas-drawn fruit as the
 * offline-before-first-download fallback. The drawn
 * size grows with the week's real length on a gentle sqrt scale — a
 * poppy seed is a dot, a watermelon fills the ring — while the text
 * beside it carries the data-true numbers. Flat fills only, house style.
 */
@Composable
fun FruitVisual(
    size: FruitSize,
    contentDescription: String,
    modifier: Modifier = Modifier,
    diameter: Dp = 132.dp,
) {
    val photoPath = RichResourceCatalogs.fruitPhotoAssetForWeek(size.week).orEmpty()
    Box(
        modifier.size(diameter).semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(diameter)) {
            val w = this.size.width
            val h = this.size.height
            val centre = Offset(w / 2f, h / 2f)
            val ringR = min(w, h) / 2f

            // Petal ring: 12 soft petals, filled up to the week's progress.
            val petals = 12
            val filled = ((size.week - 3).coerceIn(0, 39) * petals / 39f)
            for (i in 0 until petals) {
                val angle = (i * 360f / petals - 90f) * Math.PI.toFloat() / 180f
                val px = centre.x + kotlin.math.cos(angle) * ringR * 0.88f
                val py = centre.y + kotlin.math.sin(angle) * ringR * 0.88f
                val isFilled = i < filled
                drawCircle(
                    color = if (isFilled) Plum else Blush,
                    radius = ringR * 0.085f,
                    center = Offset(px, py),
                )
            }
            // Inner disc the fruit sits on.
            drawCircle(SurfaceWhite, radius = ringR * 0.76f, center = centre)
            drawCircle(
                OutlineVariant, radius = ringR * 0.76f, center = centre,
                style = Stroke(width = ringR * 0.02f),
            )
        }
        val innerSize = diameter * 0.64f
        BloomMediaImage(
            relativePath = photoPath,
            tier = MediaTier.Cdn,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            maxDimensionPx = 360,
            modifier = Modifier.size(innerSize).clip(CircleShape).padding(4.dp),
            fallback = {
                Canvas(Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    val centre = Offset(w / 2f, h / 2f)
                    val ringR = min(w, h) / 2f
                    val cm = size.lengthCm ?: 0.2
                    val scale = (sqrt(cm / 52.6)).toFloat().coerceIn(0.10f, 1f)
                    val fruitR = ringR * 0.62f * scale
                    drawFruit(size, centre, fruitR)
                }
            },
        )
    }
}

private fun DrawScope.drawFruit(size: FruitSize, c: Offset, r: Float) {
    val body = Color(size.colorArgb)
    val leaf = Sage
    val stem = Color(0xFF6B4226)
    when (size.shape) {
        FruitShape.Seed -> {
            drawOval(body, topLeft = Offset(c.x - r * 0.7f, c.y - r), size = Size(r * 1.4f, r * 2f))
            drawOval(
                Color.White.copy(alpha = 0.35f),
                topLeft = Offset(c.x - r * 0.35f, c.y - r * 0.7f),
                size = Size(r * 0.4f, r * 0.7f),
            )
        }
        FruitShape.Berry -> {
            drawCircle(body, radius = r, center = c)
            // Berry drupelets: ring of lighter dots.
            for (i in 0 until 8) {
                val a = i * Math.PI.toFloat() / 4f
                drawCircle(
                    Color.White.copy(alpha = 0.28f), radius = r * 0.22f,
                    center = Offset(c.x + kotlin.math.cos(a) * r * 0.55f, c.y + kotlin.math.sin(a) * r * 0.55f),
                )
            }
            drawLeaf(c, r, leaf)
        }
        FruitShape.Round -> {
            drawCircle(body, radius = r, center = c)
            drawOval(
                Color.White.copy(alpha = 0.30f),
                topLeft = Offset(c.x - r * 0.55f, c.y - r * 0.7f),
                size = Size(r * 0.55f, r * 0.8f),
            )
            drawStemAndLeaf(c, r, stem, leaf)
        }
        FruitShape.Oval -> {
            drawOval(body, topLeft = Offset(c.x - r * 0.78f, c.y - r), size = Size(r * 1.56f, r * 2f))
            drawOval(
                Color.White.copy(alpha = 0.28f),
                topLeft = Offset(c.x - r * 0.45f, c.y - r * 0.65f),
                size = Size(r * 0.45f, r * 0.8f),
            )
            drawStemAndLeaf(c, r, stem, leaf)
        }
        FruitShape.Long -> {
            drawOval(body, topLeft = Offset(c.x - r * 0.45f, c.y - r), size = Size(r * 0.9f, r * 2f))
            // Gentle ribs.
            for (dx in listOf(-0.22f, 0f, 0.22f)) {
                drawLine(
                    Color.Black.copy(alpha = 0.12f),
                    Offset(c.x + r * dx, c.y - r * 0.85f),
                    Offset(c.x + r * dx, c.y + r * 0.85f),
                    strokeWidth = r * 0.07f,
                )
            }
            drawLeaf(c, r, leaf)
        }
        FruitShape.Bunch -> {
            // Cluster of circles tapering down (grapes / bananas abstracted).
            val rows = listOf(3, 4, 3, 2, 1)
            rows.forEachIndexed { row, count ->
                val y = c.y - r * 0.75f + row * r * 0.38f
                for (i in 0 until count) {
                    val x = c.x + (i - (count - 1) / 2f) * r * 0.42f
                    drawCircle(body, radius = r * 0.26f, center = Offset(x, y))
                    drawCircle(
                        Color.White.copy(alpha = 0.30f), radius = r * 0.09f,
                        center = Offset(x - r * 0.08f, y - r * 0.08f),
                    )
                }
            }
            drawStemAndLeaf(c, r, stem, leaf)
        }
        FruitShape.Melon -> {
            drawOval(body, topLeft = Offset(c.x - r, c.y - r * 0.82f), size = Size(r * 2f, r * 1.64f))
            // Melon stripes.
            for (dx in listOf(-0.55f, -0.2f, 0.2f, 0.55f)) {
                drawArc(
                    Color.Black.copy(alpha = 0.14f),
                    startAngle = -70f, sweepAngle = 140f, useCenter = false,
                    topLeft = Offset(c.x + r * dx - r * 0.3f, c.y - r * 0.78f),
                    size = Size(r * 0.6f, r * 1.56f),
                    style = Stroke(width = r * 0.09f),
                )
            }
            drawOval(
                Color.White.copy(alpha = 0.25f),
                topLeft = Offset(c.x - r * 0.6f, c.y - r * 0.55f),
                size = Size(r * 0.6f, r * 0.5f),
            )
        }
        FruitShape.Leafy -> {
            // Layered leaf arcs (cabbage / cauliflower).
            for (i in 3 downTo 0) {
                val rr = r * (0.45f + i * 0.19f)
                val shade = if (i % 2 == 0) body else body.copy(alpha = 0.72f)
                drawCircle(shade, radius = rr, center = c)
            }
            drawArc(
                Color.Black.copy(alpha = 0.10f), startAngle = 200f, sweepAngle = 220f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.55f, c.y - r * 0.55f),
                size = Size(r * 1.1f, r * 1.1f), style = Stroke(width = r * 0.07f),
            )
            drawArc(
                Color.Black.copy(alpha = 0.10f), startAngle = 20f, sweepAngle = 200f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.3f, c.y - r * 0.3f),
                size = Size(r * 0.6f, r * 0.6f), style = Stroke(width = r * 0.07f),
            )
        }
    }
}

private fun DrawScope.drawLeaf(c: Offset, r: Float, leaf: Color) {
    val path = Path().apply {
        moveTo(c.x, c.y - r * 0.95f)
        quadraticTo(c.x + r * 0.55f, c.y - r * 1.25f, c.x + r * 0.7f, c.y - r * 0.8f)
        quadraticTo(c.x + r * 0.3f, c.y - r * 0.7f, c.x, c.y - r * 0.95f)
        close()
    }
    drawPath(path, leaf)
}

private fun DrawScope.drawStemAndLeaf(c: Offset, r: Float, stem: Color, leaf: Color) {
    drawLine(
        stem, Offset(c.x, c.y - r * 0.9f), Offset(c.x + r * 0.12f, c.y - r * 1.18f),
        strokeWidth = r * 0.11f,
    )
    drawLeaf(Offset(c.x + r * 0.1f, c.y - r * 0.15f), r, leaf)
}
