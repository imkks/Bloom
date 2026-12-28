package com.maasaathi.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.maasaathi.app.ui.theme.BloomElevation
import com.maasaathi.app.ui.theme.BloomRadii
import kotlin.math.cos
import kotlin.math.sin

/**
 * Danger-sign pictograms: large filled silhouettes in plum with a small
 * rosewood/red accent, each visually distinct and deliberately
 * non-graphic. Always shown with a plain label in the chosen language
 * plus a speaker — never icon-only, never a diagnosis or safety claim.
 */
enum class DangerSign(val labelHindi: String, val labelEnglish: String) {
    Bleeding("योनि से ख़ून", "Bleeding"),
    LeakingFluid("पानी जैसा स्राव", "Leaking fluid"),
    HeadacheVision("तेज़ सिरदर्द या धुंधला दिखना", "Severe headache or blurred vision"),
    Fits("दौरे पड़ना", "Fits"),
    SeverePain("पेट में तेज़ दर्द", "Severe stomach pain"),
    HighFever("तेज़ बुख़ार", "High fever"),
    BreathingTrouble("साँस लेने में तकलीफ़", "Trouble breathing"),
    SuddenSwelling("अचानक सूजन", "Sudden swelling"),
    ReducedMovement("बच्चे की हलचल कम", "Baby moving less"),
}

// Drawing helpers work in a 0..100 box; [u] = px per unit, [o] = box origin.
private fun DrawScope.pt(o: Offset, u: Float, x: Float, y: Float) =
    Offset(o.x + x * u, o.y + y * u)

private fun DrawScope.head(o: Offset, u: Float, cx: Float, cy: Float, r: Float, color: Color) {
    drawCircle(color = color, radius = r * u, center = pt(o, u, cx, cy))
    // Hair bun keeps every figure recognisably the same woman.
    drawCircle(color = color, radius = r * 0.42f * u, center = pt(o, u, cx + r * 0.85f, cy - r * 0.55f))
}

/** Standing figure: head, dress trapezoid, two legs. Centre x = [cx]. */
private fun DrawScope.standingWoman(o: Offset, u: Float, cx: Float, color: Color) {
    head(o, u, cx, 18f, 10f, color)
    val dress = Path().apply {
        moveTo(o.x + (cx - 7f) * u, o.y + 30f * u)
        lineTo(o.x + (cx + 7f) * u, o.y + 30f * u)
        lineTo(o.x + (cx + 15f) * u, o.y + 68f * u)
        lineTo(o.x + (cx - 15f) * u, o.y + 68f * u)
        close()
    }
    drawPath(dress, color = color)
    drawLine(color, pt(o, u, cx - 6f, 68f), pt(o, u, cx - 6f, 90f),
        strokeWidth = 6f * u, cap = StrokeCap.Round)
    drawLine(color, pt(o, u, cx + 6f, 68f), pt(o, u, cx + 6f, 90f),
        strokeWidth = 6f * u, cap = StrokeCap.Round)
    // Arms at her sides.
    drawLine(color, pt(o, u, cx - 8f, 34f), pt(o, u, cx - 15f, 54f),
        strokeWidth = 5.5f * u, cap = StrokeCap.Round)
    drawLine(color, pt(o, u, cx + 8f, 34f), pt(o, u, cx + 15f, 54f),
        strokeWidth = 5.5f * u, cap = StrokeCap.Round)
}

private fun DrawScope.drop(o: Offset, u: Float, cx: Float, cy: Float, s: Float, color: Color) {
    val path = Path().apply {
        moveTo(o.x + cx * u, o.y + (cy - s) * u)
        quadraticTo(
            o.x + (cx + s * 0.85f) * u, o.y + (cy + s * 0.25f) * u,
            o.x + cx * u, o.y + (cy + s) * u,
        )
        quadraticTo(
            o.x + (cx - s * 0.85f) * u, o.y + (cy + s * 0.25f) * u,
            o.x + cx * u, o.y + (cy - s) * u,
        )
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.starburst(o: Offset, u: Float, cx: Float, cy: Float, r: Float, color: Color) {
    for (i in 0 until 8) {
        val angle = (i * 45f) * Math.PI.toFloat() / 180f
        drawLine(
            color = color,
            start = pt(o, u, cx + cos(angle) * r * 0.45f, cy + sin(angle) * r * 0.45f),
            end = pt(o, u, cx + cos(angle) * r, cy + sin(angle) * r),
            strokeWidth = 3.2f * u, cap = StrokeCap.Round,
        )
    }
    drawCircle(color = color, radius = r * 0.28f * u, center = pt(o, u, cx, cy))
}

private fun DrawScope.wavyLine(
    o: Offset, u: Float, x: Float, yTop: Float, yBottom: Float, color: Color,
) {
    val path = Path().apply {
        moveTo(o.x + x * u, o.y + yBottom * u)
        val steps = 3
        val stepH = (yBottom - yTop) / steps
        for (i in 0 until steps) {
            val dir = if (i % 2 == 0) 3.5f else -3.5f
            quadraticTo(
                o.x + (x + dir) * u, o.y + (yBottom - stepH * (i + 0.5f)) * u,
                o.x + x * u, o.y + (yBottom - stepH * (i + 1)) * u,
            )
        }
    }
    drawPath(path, color = color, style = Stroke(width = 3f * u, cap = StrokeCap.Round))
}

@Composable
fun DangerPictogram(
    sign: DangerSign,
    modifier: Modifier = Modifier,
) {
    // Scheme roles, not light hexes: the plum silhouette and accents
    // must stay visible on the plum-night card at 3 a.m.
    val scheme = MaterialTheme.colorScheme
    val silhouette = scheme.onSurface
    val urgent = scheme.error
    val rosewood = scheme.primary
    val gold = scheme.tertiary
    val cutout = scheme.surfaceContainerLowest
    Canvas(
        modifier = modifier.size(72.dp)
            // The cell's visible label (chosen language) names the sign;
            // the pictogram itself stays silent so Hindi users do not
            // hear the English label read over it.
            .clearAndSetSemantics { },
    ) {
        val u = size.minDimension / 100f
        val o = Offset((size.width - 100f * u) / 2f, (size.height - 100f * u) / 2f)
        when (sign) {
            DangerSign.Bleeding -> {
                standingWoman(o, u, cx = 38f, color = silhouette)
                drop(o, u, cx = 74f, cy = 62f, s = 15f, color = urgent)
                drop(o, u, cx = 88f, cy = 82f, s = 7f, color = urgent)
            }
            DangerSign.LeakingFluid -> {
                standingWoman(o, u, cx = 42f, color = silhouette)
                drop(o, u, cx = 72f, cy = 48f, s = 9f, color = rosewood)
                drop(o, u, cx = 84f, cy = 66f, s = 7f, color = rosewood)
                drawOval(
                    color = rosewood,
                    topLeft = pt(o, u, 58f, 88f), size = Size(38f * u, 7f * u),
                )
            }
            DangerSign.HeadacheVision -> {
                head(o, u, cx = 40f, cy = 42f, r = 24f, color = silhouette)
                // Shoulders.
                drawRoundRect(
                    color = silhouette,
                    topLeft = pt(o, u, 14f, 72f), size = Size(52f * u, 20f * u),
                    cornerRadius = CornerRadius(10f * u, 10f * u),
                )
                starburst(o, u, cx = 78f, cy = 26f, r = 15f, color = urgent)
                // Blurred vision: two overlapping eye outlines.
                drawCircle(
                    color = cutout, radius = 6f * u, center = pt(o, u, 33f, 42f),
                    style = Stroke(width = 2.6f * u),
                )
                drawCircle(
                    color = cutout, radius = 6f * u, center = pt(o, u, 42f, 42f),
                    style = Stroke(width = 2.6f * u),
                )
                // Hand pressed to forehead.
                drawLine(silhouette, pt(o, u, 62f, 78f), pt(o, u, 52f, 34f),
                    strokeWidth = 7f * u, cap = StrokeCap.Round)
            }
            DangerSign.Fits -> {
                // Reclined figure, shaking lines above.
                head(o, u, cx = 18f, cy = 62f, r = 11f, color = silhouette)
                drawRoundRect(
                    color = silhouette,
                    topLeft = pt(o, u, 28f, 56f), size = Size(44f * u, 15f * u),
                    cornerRadius = CornerRadius(7f * u, 7f * u),
                )
                drawLine(silhouette, pt(o, u, 70f, 64f), pt(o, u, 86f, 50f),
                    strokeWidth = 7f * u, cap = StrokeCap.Round)
                drawLine(silhouette, pt(o, u, 86f, 50f), pt(o, u, 92f, 68f),
                    strokeWidth = 7f * u, cap = StrokeCap.Round)
                drawLine(silhouette, pt(o, u, 40f, 60f), pt(o, u, 52f, 44f),
                    strokeWidth = 6f * u, cap = StrokeCap.Round)
                // Zigzag motion marks.
                val zig = Path().apply {
                    moveTo(o.x + 14f * u, o.y + 30f * u)
                    lineTo(o.x + 26f * u, o.y + 18f * u)
                    lineTo(o.x + 38f * u, o.y + 30f * u)
                    lineTo(o.x + 50f * u, o.y + 18f * u)
                    lineTo(o.x + 62f * u, o.y + 30f * u)
                    lineTo(o.x + 74f * u, o.y + 18f * u)
                    lineTo(o.x + 86f * u, o.y + 30f * u)
                }
                drawPath(zig, color = gold,
                    style = Stroke(width = 3.4f * u, cap = StrokeCap.Round))
            }
            DangerSign.SeverePain -> {
                // Bent forward, both hands clutching the belly.
                head(o, u, cx = 30f, cy = 24f, r = 11f, color = silhouette)
                val torso = Path().apply {
                    moveTo(o.x + 24f * u, o.y + 36f * u)
                    quadraticTo(
                        o.x + 52f * u, o.y + 38f * u,
                        o.x + 56f * u, o.y + 62f * u,
                    )
                    lineTo(o.x + 34f * u, o.y + 66f * u)
                    quadraticTo(
                        o.x + 24f * u, o.y + 52f * u,
                        o.x + 24f * u, o.y + 36f * u,
                    )
                    close()
                }
                drawPath(torso, color = silhouette)
                drawCircle(color = silhouette, radius = 13f * u, center = pt(o, u, 52f, 62f))
                drawLine(silhouette, pt(o, u, 38f, 44f), pt(o, u, 54f, 60f),
                    strokeWidth = 6.5f * u, cap = StrokeCap.Round)
                drawLine(silhouette, pt(o, u, 34f, 66f), pt(o, u, 30f, 92f),
                    strokeWidth = 7f * u, cap = StrokeCap.Round)
                drawLine(silhouette, pt(o, u, 52f, 72f), pt(o, u, 58f, 92f),
                    strokeWidth = 7f * u, cap = StrokeCap.Round)
                starburst(o, u, cx = 80f, cy = 52f, r = 14f, color = urgent)
            }
            DangerSign.HighFever -> {
                head(o, u, cx = 38f, cy = 46f, r = 22f, color = silhouette)
                drawRoundRect(
                    color = silhouette,
                    topLeft = pt(o, u, 14f, 74f), size = Size(48f * u, 18f * u),
                    cornerRadius = CornerRadius(9f * u, 9f * u),
                )
                // Heat waves rising.
                wavyLine(o, u, x = 24f, yTop = 4f, yBottom = 20f, color = urgent)
                wavyLine(o, u, x = 40f, yTop = 2f, yBottom = 18f, color = urgent)
                wavyLine(o, u, x = 56f, yTop = 4f, yBottom = 20f, color = urgent)
                // Thermometer at the mouth, red bulb.
                drawLine(silhouette, pt(o, u, 56f, 56f), pt(o, u, 82f, 76f),
                    strokeWidth = 6f * u, cap = StrokeCap.Round)
                drawCircle(color = urgent, radius = 7f * u, center = pt(o, u, 86f, 80f))
            }
            DangerSign.BreathingTrouble -> {
                head(o, u, cx = 36f, cy = 20f, r = 11f, color = silhouette)
                val chest = Path().apply {
                    moveTo(o.x + 16f * u, o.y + 36f * u)
                    lineTo(o.x + 56f * u, o.y + 36f * u)
                    lineTo(o.x + 62f * u, o.y + 92f * u)
                    lineTo(o.x + 10f * u, o.y + 92f * u)
                    close()
                }
                drawPath(chest, color = silhouette)
                // Two lungs in teal on the chest.
                drawOval(color = rosewood, topLeft = pt(o, u, 18f, 46f),
                    size = Size(15f * u, 30f * u))
                drawOval(color = rosewood, topLeft = pt(o, u, 39f, 46f),
                    size = Size(15f * u, 30f * u))
                // Short, effortful breath lines from the mouth.
                drawLine(rosewood, pt(o, u, 50f, 18f), pt(o, u, 72f, 12f),
                    strokeWidth = 3.4f * u, cap = StrokeCap.Round)
                drawLine(rosewood, pt(o, u, 52f, 26f), pt(o, u, 80f, 26f),
                    strokeWidth = 3.4f * u, cap = StrokeCap.Round)
                drawLine(rosewood, pt(o, u, 50f, 34f), pt(o, u, 70f, 40f),
                    strokeWidth = 3.4f * u, cap = StrokeCap.Round)
            }
            DangerSign.SuddenSwelling -> {
                // Puffy-cheeked face.
                drawCircle(color = silhouette, radius = 20f * u, center = pt(o, u, 34f, 36f))
                drawCircle(color = silhouette, radius = 11f * u, center = pt(o, u, 18f, 48f))
                drawCircle(color = silhouette, radius = 11f * u, center = pt(o, u, 50f, 48f))
                drawCircle(color = silhouette, radius = 8f * u, center = pt(o, u, 52f, 22f))
                // Swollen hand: round palm, short thick fingers.
                drawCircle(color = silhouette, radius = 13f * u, center = pt(o, u, 76f, 70f))
                listOf(64f, 72f, 80f, 88f).forEach { fx ->
                    drawLine(silhouette, pt(o, u, fx, 62f), pt(o, u, fx, 48f),
                        strokeWidth = 6f * u, cap = StrokeCap.Round)
                }
                // Swollen foot.
                drawOval(color = silhouette, topLeft = pt(o, u, 12f, 80f),
                    size = Size(34f * u, 13f * u))
            }
            DangerSign.ReducedMovement -> {
                // Side profile: head, curved back, big quiet belly.
                head(o, u, cx = 34f, cy = 18f, r = 11f, color = silhouette)
                val body = Path().apply {
                    moveTo(o.x + 28f * u, o.y + 30f * u)
                    quadraticTo(
                        o.x + 20f * u, o.y + 58f * u,
                        o.x + 24f * u, o.y + 92f * u,
                    )
                    lineTo(o.x + 44f * u, o.y + 92f * u)
                    quadraticTo(
                        o.x + 46f * u, o.y + 74f * u,
                        o.x + 44f * u, o.y + 62f * u,
                    )
                    quadraticTo(
                        o.x + 48f * u, o.y + 40f * u,
                        o.x + 40f * u, o.y + 30f * u,
                    )
                    close()
                }
                drawPath(body, color = silhouette)
                drawCircle(color = silhouette, radius = 19f * u, center = pt(o, u, 52f, 58f))
                // Hand resting still on the belly.
                drawLine(silhouette, pt(o, u, 38f, 40f), pt(o, u, 56f, 56f),
                    strokeWidth = 6.5f * u, cap = StrokeCap.Round)
                // Crescent moon + two quiet dots: the baby is still.
                drawCircle(color = rosewood, radius = 11f * u, center = pt(o, u, 82f, 26f))
                drawCircle(color = cutout, radius = 9.5f * u, center = pt(o, u, 87f, 22f))
                drawCircle(color = rosewood, radius = 2.6f * u, center = pt(o, u, 80f, 52f))
                drawCircle(color = rosewood, radius = 2.6f * u, center = pt(o, u, 90f, 62f))
            }
        }
    }
}

/**
 * One warning-sign card (Stitch 07): scheme surface (plum-night safe),
 * pictogram top-left,
 * speaker top-right, plain label below in the chosen language only.
 * The whole card is one target; the speaker is its own 48dp target.
 */
@Composable
fun DangerSignCell(
    sign: DangerSign,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onListen: (() -> Unit)? = null,
    hindi: Boolean = false,
) {
    val label = if (hindi) sign.labelHindi else sign.labelEnglish
    Surface(
        modifier = modifier.clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(BloomRadii.row),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = BloomElevation.flat,
    ) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                DangerPictogram(sign, modifier = Modifier.size(56.dp))
                Spacer(Modifier.weight(1f))
                if (onListen != null) {
                    RowListenButton(onListen, contentDescription = "Listen: $label")
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(end = 8.dp),
            )
        }
    }
}

/**
 * All nine signs: two columns, the last (baby moving less) full width.
 * Calls come first on the screen; no questionnaire, no risk score.
 */
@Composable
fun DangerSignGrid(
    onSignClick: (DangerSign) -> Unit,
    modifier: Modifier = Modifier,
    onListen: ((DangerSign) -> Unit)? = null,
    hindi: Boolean = false,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DangerSign.entries.chunked(2).forEach { row ->
            if (row.size == 1) {
                DangerSignCell(
                    sign = row[0],
                    onClick = { onSignClick(row[0]) },
                    onListen = onListen?.let { listen -> { listen(row[0]) } },
                    modifier = Modifier.fillMaxWidth(), hindi = hindi,
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { sign ->
                        DangerSignCell(
                            sign = sign,
                            onClick = { onSignClick(sign) },
                            onListen = onListen?.let { listen -> { listen(sign) } },
                            modifier = Modifier.weight(1f), hindi = hindi,
                        )
                    }
                }
            }
        }
    }
}
