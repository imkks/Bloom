package com.maasaathi.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maasaathi.app.ui.theme.BloomSerifFamily
import com.maasaathi.app.ui.theme.Gold
import com.maasaathi.app.ui.theme.OutlineVariant
import com.maasaathi.app.ui.theme.Rosewood
import com.maasaathi.app.ui.theme.Sage
import kotlin.math.cos
import kotlin.math.sin

/**
 * The Bloom ring: 40 petal ticks, one per week, opening around the current
 * week numeral. Elapsed petals are filled (rosewood, sage every fourth as a
 * quiet milestone rhythm, gold at trimester turns); upcoming petals are
 * open blush outlines. It encodes real progress — always paired with words
 * ("Week 24 of 40") nearby, never decoration only. No animation.
 */
@Composable
fun BloomRing(
    currentWeek: Int,
    modifier: Modifier = Modifier,
    totalWeeks: Int = 40,
    size: Dp = 168.dp,
    showWeekLabel: Boolean = true,
    weeksWord: String = "weeks",
    contentDescription: String = "Week $currentWeek of $totalWeeks",
) {
    val safeTotal = totalWeeks.coerceAtLeast(1)
    val safeWeek = currentWeek.coerceIn(0, safeTotal)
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
                val inner = centre + dir * (radius - petalLen / 2f)
                val outer = centre + dir * (radius + petalLen / 2f)
                val elapsed = week <= safeWeek
                val isCurrent = week == safeWeek
                val colour = when {
                    isCurrent -> Gold
                    !elapsed -> OutlineVariant
                    week % 13 == 0 -> Gold
                    week % 4 == 0 -> Sage
                    else -> Rosewood
                }
                if (elapsed) {
                    drawLine(
                        color = colour, start = inner, end = outer,
                        strokeWidth = if (isCurrent) petalWidth * 1.5f else petalWidth,
                        cap = StrokeCap.Round,
                    )
                } else {
                    // Open petal: a slim outlined oval tick.
                    drawLine(
                        color = colour, start = inner, end = outer,
                        strokeWidth = petalWidth * 0.55f, cap = StrokeCap.Round,
                    )
                }
            }
        }
        if (showWeekLabel) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$safeWeek",
                    fontFamily = BloomSerifFamily,
                    fontSize = (size.value * 0.30f).sp,
                    lineHeight = (size.value * 0.32f).sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Rosewood,
                )
                Text(
                    text = weeksWord,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
            size = 76.dp, showWeekLabel = false,
            contentDescription = contentDescription,
        )
        Text(
            text = "$currentWeek",
            fontFamily = BloomSerifFamily, fontSize = 24.sp, lineHeight = 26.sp,
            fontWeight = FontWeight.SemiBold, color = Rosewood,
        )
    }
}

/** Readiness dots: filled sage = ready, apricot = next, outline = not yet. */
@Composable
fun BloomProgressDots(
    done: Int,
    total: Int,
    modifier: Modifier = Modifier,
    contentDescription: String = "$done of $total ready",
) {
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
                    drawCircle(color = Sage, radius = r, center = centre)
                    drawCircle(color = Color.White, radius = r * 0.32f, center = centre)
                }
                i == safeDone -> drawCircle(
                    color = Color(0xFFF2C894), radius = r, center = centre,
                )
                else -> drawCircle(
                    color = OutlineVariant, radius = r, center = centre,
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }
        }
    }
}
