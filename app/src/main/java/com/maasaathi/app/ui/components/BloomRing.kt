package com.maasaathi.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maasaathi.app.ui.theme.BloomSerifFamily
import kotlin.math.cos
import kotlin.math.sin

/**
 * The Bloom ring — Bloom's signature. Petal ticks open around the
 * current week numeral; it encodes real progress and is always paired
 * with words ("Week 24 of 40") nearby, never decoration only.
 *
 * Colour semantics: elapsed = rosewood, every 4th elapsed petal sage
 * (a quiet month rhythm), trimester turns and the current week gold
 * (milestone/current only), upcoming = open outline petals.
 * In [RingStyle.Readiness] elapsed petals are sage (done), the next
 * petal gold (current), the rest open.
 *
 * Opening animation: petals fill in sequence on first composition
 * (hero duration, staggered by petal), then rest. Reduced motion
 * renders the final state immediately. The numeral's font-scale
 * effect is clamped so 200% text cannot burst the ring.
 */
enum class RingStyle { Weeks, Readiness }

@Composable
fun BloomRing(
    currentWeek: Int,
    modifier: Modifier = Modifier,
    totalWeeks: Int = 40,
    size: Dp = 168.dp,
    showWeekLabel: Boolean = true,
    weeksWord: String = "weeks",
    subLabel: String = "",
    contentDescription: String = "Week $currentWeek of $totalWeeks",
    animate: Boolean = true,
    style: RingStyle = RingStyle.Weeks,
) {
    val scheme = MaterialTheme.colorScheme
    val reduced = rememberReducedMotion()
    val safeTotal = totalWeeks.coerceAtLeast(1)
    val safeWeek = currentWeek.coerceIn(0, safeTotal)

    var opened by remember { mutableStateOf(!animate || reduced) }
    LaunchedEffect(Unit) { opened = true }
    val progress by animateFloatAsState(
        targetValue = if (opened) 1f else 0f,
        animationSpec = BloomMotion.spec(BloomMotion.heroMs + 120),
        label = "bloomRingOpen",
    )
    val openProgress = if (reduced || !animate) 1f else progress

    Box(
        modifier = modifier.size(size)
            .clearAndSetSemantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(size)) {
            val centre = Offset(this.size.width / 2f, this.size.height / 2f)
            val radius = this.size.minDimension / 2f * 0.86f
            val petalLen = this.size.minDimension * 0.075f
            val petalWidth = (this.size.minDimension * 0.028f).coerceAtLeast(3f)
            for (week in 1..safeTotal) {
                // Start at top, sweep clockwise like the Stitch reference.
                val angle = Math.toRadians(-90.0 + 360.0 * (week - 1) / safeTotal)
                val dir = Offset(cos(angle).toFloat(), sin(angle).toFloat())
                // Stagger: each petal blooms in its own slice of progress.
                val petalT = ((openProgress * (safeTotal + 6)) - week)
                    .coerceIn(0f, 1f)
                val len = petalLen * (0.35f + 0.65f * petalT)
                val inner = centre + dir * (radius - len / 2f)
                val outer = centre + dir * (radius + len / 2f)
                val elapsed = week <= safeWeek
                val isCurrent = week == safeWeek ||
                    (style == RingStyle.Readiness && week == safeWeek + 1)
                val colour = when (style) {
                    RingStyle.Weeks -> when {
                        isCurrent -> scheme.tertiary
                        !elapsed -> scheme.outlineVariant
                        week % 13 == 0 -> scheme.tertiary
                        week % 4 == 0 -> scheme.secondary
                        else -> scheme.primary
                    }
                    RingStyle.Readiness -> when {
                        elapsed -> scheme.secondary
                        isCurrent -> scheme.tertiary
                        else -> scheme.outlineVariant
                    }
                }
                val alpha = 0.25f + 0.75f * petalT
                if (elapsed || (style == RingStyle.Readiness && isCurrent)) {
                    drawLine(
                        color = colour.copy(alpha = alpha),
                        start = inner, end = outer,
                        strokeWidth = if (isCurrent) petalWidth * 1.5f else petalWidth,
                        cap = StrokeCap.Round,
                    )
                } else {
                    // Open petal: a slim outlined oval tick.
                    drawLine(
                        color = colour.copy(alpha = alpha),
                        start = inner, end = outer,
                        strokeWidth = petalWidth * 0.55f, cap = StrokeCap.Round,
                    )
                }
            }
        }
        if (showWeekLabel) {
            // Clamp font-scale growth so the numeral stays inside the ring.
            val fontScale = LocalDensity.current.fontScale.coerceIn(1f, 1.35f)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$safeWeek",
                    fontFamily = BloomSerifFamily,
                    fontSize = (size.value * 0.30f / fontScale).sp,
                    lineHeight = (size.value * 0.32f / fontScale).sp,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.primary,
                )
                Text(
                    text = weeksWord,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Normal,
                    color = scheme.onSurfaceVariant,
                )
                if (subLabel.isNotEmpty()) {
                    Text(
                        text = subLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/**
 * Semi-circular 210° readiness petal arc (Stitch Prepare Elevated).
 * Done petals in sage, next petal in gold, remaining petals as open hairlines.
 * Always paired with explicit words ("7 of 12 ready") right underneath.
 */
@Composable
fun BloomReadinessArc(
    done: Int,
    total: Int,
    modifier: Modifier = Modifier,
    width: Dp = 224.dp,
    height: Dp = 120.dp,
    contentDescription: String = "$done of $total ready",
    animate: Boolean = true,
    centerContent: (@Composable () -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val reduced = rememberReducedMotion()
    val safeTotal = total.coerceIn(1, 24)
    val safeDone = done.coerceIn(0, safeTotal)

    var opened by remember { mutableStateOf(!animate || reduced) }
    LaunchedEffect(Unit) { opened = true }
    val progress by animateFloatAsState(
        targetValue = if (opened) 1f else 0f,
        animationSpec = BloomMotion.spec(BloomMotion.heroMs + 100),
        label = "bloomReadinessArc",
    )
    val openProgress = if (reduced || !animate) 1f else progress

    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clearAndSetSemantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Canvas(Modifier.size(width = width, height = height)) {
            val radius = (this.size.width * 0.43f).coerceAtMost(this.size.height * 0.88f)
            val centre = Offset(this.size.width / 2f, this.size.height * 0.90f)
            val petalLen = (radius * 0.22f).coerceAtLeast(11f)
            val petalWidth = (radius * 0.088f).coerceIn(5f, 10f)
            val startDeg = -195.0
            val sweepDeg = 210.0

            for (i in 0 until safeTotal) {
                val frac = if (safeTotal == 1) 0.5 else i.toDouble() / (safeTotal - 1)
                val angle = Math.toRadians(startDeg + sweepDeg * frac)
                val dir = Offset(cos(angle).toFloat(), sin(angle).toFloat())
                val petalT = ((openProgress * (safeTotal + 3)) - i).coerceIn(0f, 1f)
                val len = petalLen * (0.4f + 0.6f * petalT)
                val inner = centre + dir * (radius - len / 2f)
                val outer = centre + dir * (radius + len / 2f)
                val isDone = i < safeDone
                val isNext = i == safeDone
                val colour = when {
                    isDone -> scheme.secondary
                    isNext -> scheme.tertiary
                    else -> scheme.outlineVariant
                }
                val alpha = 0.25f + 0.75f * petalT
                drawLine(
                    color = colour.copy(alpha = alpha),
                    start = inner,
                    end = outer,
                    strokeWidth = when {
                        isNext -> petalWidth * 1.15f
                        isDone -> petalWidth
                        else -> petalWidth * 0.58f
                    },
                    cap = StrokeCap.Round,
                )
            }
        }
        if (centerContent != null) {
            Box(Modifier.align(Alignment.BottomCenter)) {
                centerContent()
            }
        }
    }
}

/** Small ring for headers/cards (Care, Prepare) with the week inside. */
@Composable
fun BloomRingMini(
    currentWeek: Int,
    modifier: Modifier = Modifier,
    totalWeeks: Int = 40,
    contentDescription: String = "Week $currentWeek of $totalWeeks",
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        BloomRing(
            currentWeek = currentWeek, totalWeeks = totalWeeks,
            size = 64.dp, showWeekLabel = false,
            contentDescription = contentDescription,
        )
        Text(
            text = "$currentWeek",
            fontFamily = BloomSerifFamily, fontSize = 24.sp, lineHeight = 26.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

/**
 * Readiness bloom: the ring reused for preparation — one petal per
 * preparation item, sage when done, gold for the next one. Real data,
 * same signature. Centre shows "done of total" in words beside it.
 */
@Composable
fun BloomReadinessRing(
    done: Int,
    total: Int,
    modifier: Modifier = Modifier,
    size: Dp = 132.dp,
    readyWord: String = "ready",
    contentDescription: String = "$done of $total ready",
) {
    BloomRing(
        currentWeek = done, totalWeeks = total.coerceAtLeast(1),
        size = size, showWeekLabel = true, weeksWord = readyWord,
        contentDescription = contentDescription,
        style = RingStyle.Readiness, modifier = modifier,
    )
}

/** Readiness dots: filled sage = ready, gold = next, outline = not yet. */
@Composable
fun BloomProgressDots(
    done: Int,
    total: Int,
    modifier: Modifier = Modifier,
    contentDescription: String = "$done of $total ready",
) {
    val scheme = MaterialTheme.colorScheme
    val safeTotal = total.coerceAtLeast(1)
    val safeDone = done.coerceIn(0, safeTotal)
    Canvas(
        modifier = modifier
            .clearAndSetSemantics { this.contentDescription = contentDescription }
    ) {
        val slot = size.width / safeTotal
        val r = (slot * 0.34f).coerceAtMost(11.dp.toPx())
        for (i in 0 until safeTotal) {
            val centre = Offset(slot * i + slot / 2f, size.height / 2f)
            when {
                i < safeDone -> {
                    drawCircle(color = scheme.secondary, radius = r, center = centre)
                    drawCircle(
                        color = scheme.onSecondary, radius = r * 0.32f, center = centre,
                    )
                }
                i == safeDone -> drawCircle(
                    color = scheme.tertiary, radius = r, center = centre,
                )
                else -> drawCircle(
                    color = scheme.outlineVariant, radius = r, center = centre,
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }
        }
    }
}
