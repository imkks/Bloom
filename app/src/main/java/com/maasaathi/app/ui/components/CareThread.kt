package com.maasaathi.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Bloom timelines (formerly the V1 "care thread"). State is never colour
 * alone: done = sage circle + tick + word, next = rosewood bloom + word,
 * upcoming = open circle + word. Callers pass already-localised labels;
 * [labelEnglish] is a secondary line and is suppressed when empty or a
 * duplicate of the primary.
 */
enum class KnotState { Done, Current, Upcoming }

data class CareThreadStep(
    val labelHindi: String,
    val labelEnglish: String = "",
    val state: KnotState,
    val detail: String = "",
)

/** Step dashes for onboarding (Stitch 02): filled rosewood up to current. */
@Composable
fun HorizontalCareThread(
    steps: List<CareThreadStep>,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    doneWord: String = "Done",
    nextWord: String = "Next",
    upcomingWord: String = "Upcoming",
) {
    if (steps.isEmpty()) return
    fun word(s: KnotState) = when (s) {
        KnotState.Done -> doneWord; KnotState.Current -> nextWord
        KnotState.Upcoming -> upcomingWord
    }
    val description = contentDescription ?: steps.joinToString(", ") {
        "${it.labelHindi} ${word(it.state)}"
    }
    Column(modifier.clearAndSetSemantics { this.contentDescription = description }) {
        BloomMark(Modifier.size(28.dp).align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
            steps.forEach { step ->
                Box(
                    Modifier.width(34.dp).height(6.dp)
                        .background(
                            color = if (step.state == KnotState.Upcoming)
                                MaterialTheme.colorScheme.outlineVariant
                                else MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(999.dp),
                        )
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth()) {
            steps.forEach { step ->
                Column(
                    Modifier.weight(1f).padding(horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        step.labelHindi,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (step.state == KnotState.Current)
                            FontWeight.Bold else FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (step.labelEnglish.isNotEmpty() &&
                        step.labelEnglish != step.labelHindi
                    ) {
                        Text(
                            step.labelEnglish,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawStateMark(
    centre: Offset, radius: Float, state: KnotState,
    doneContainer: Color, done: Color, current: Color, onCurrent: Color,
    upcoming: Color,
) {
    when (state) {
        KnotState.Done -> {
            drawCircle(color = doneContainer, radius = radius, center = centre)
            val tick = Path().apply {
                moveTo(centre.x - radius * 0.42f, centre.y)
                lineTo(centre.x - radius * 0.12f, centre.y + radius * 0.36f)
                lineTo(centre.x + radius * 0.46f, centre.y - radius * 0.38f)
            }
            drawPath(tick, color = done, style = Stroke(radius * 0.24f, cap = StrokeCap.Round))
        }
        KnotState.Current -> {
            drawCircle(color = current, radius = radius, center = centre)
            // Tiny lotus: three petal arcs in ivory.
            for (dx in listOf(-0.34f, 0f, 0.34f)) {
                drawCircle(
                    color = onCurrent, radius = radius * 0.20f,
                    center = Offset(centre.x + dx * radius, centre.y - radius * 0.08f),
                )
            }
            drawLine(
                color = onCurrent,
                start = Offset(centre.x - radius * 0.42f, centre.y + radius * 0.34f),
                end = Offset(centre.x + radius * 0.42f, centre.y + radius * 0.34f),
                strokeWidth = radius * 0.16f, cap = StrokeCap.Round,
            )
        }
        KnotState.Upcoming -> {
            drawCircle(
                color = upcoming, radius = radius * 0.82f, center = centre,
                style = Stroke(width = radius * 0.16f),
            )
            drawCircle(color = done, radius = radius * 0.16f, center = centre)
        }
    }
}

/** Vertical appointment timeline (Stitch 05). Current step is emphasised. */
@Composable
fun VerticalCareThread(
    steps: List<CareThreadStep>,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    doneWord: String = "Done",
    nextWord: String = "Next",
    upcomingWord: String = "Upcoming",
) {
    if (steps.isEmpty()) return
    fun word(s: KnotState) = when (s) {
        KnotState.Done -> doneWord; KnotState.Current -> nextWord
        KnotState.Upcoming -> upcomingWord
    }
    val description = contentDescription ?: steps.joinToString(", ") {
        "${it.labelHindi} ${word(it.state)}"
    }
    val scheme = MaterialTheme.colorScheme
    Column(modifier.clearAndSetSemantics { this.contentDescription = description }) {
        steps.forEachIndexed { index, step ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Canvas(Modifier.width(40.dp).height(48.dp)) {
                    val cx = size.width / 2f; val cy = size.height / 2f
                    val top = if (index == 0) cy else 0f
                    val bottom = if (index == steps.lastIndex) cy else size.height
                    drawLine(
                        color = scheme.outlineVariant, start = Offset(cx, top),
                        end = Offset(cx, bottom), strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawStateMark(
                        Offset(cx, cy), 14.dp.toPx(), step.state,
                        doneContainer = scheme.secondaryContainer,
                        done = scheme.secondary, current = scheme.primary,
                        onCurrent = scheme.onPrimary,
                        upcoming = scheme.outlineVariant,
                    )
                }
                val rowModifier = Modifier.weight(1f).padding(vertical = 2.dp)
                if (step.state == KnotState.Current) {
                    Surface(
                        modifier = rowModifier,
                        shape = RoundedCornerShape(16.dp),
                        color = scheme.surfaceContainerLowest,
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, scheme.primary),
                    ) { TimelineStepText(step, word(step.state), Modifier.padding(10.dp)) }
                } else {
                    TimelineStepText(step, word(step.state), rowModifier.padding(start = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun TimelineStepText(step: CareThreadStep, stateWord: String, modifier: Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                step.labelHindi, style = MaterialTheme.typography.titleMedium,
                color = if (step.state == KnotState.Current)
                    MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface,
            )
            val sub = listOf(step.detail, step.labelEnglish)
                .filter { it.isNotEmpty() && it != step.labelHindi }
                .joinToString(" · ")
            if (sub.isNotEmpty()) {
                Text(
                    sub, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        val scheme = MaterialTheme.colorScheme
        val (bg, fg) = when (step.state) {
            KnotState.Done -> scheme.secondaryContainer to scheme.onSecondaryContainer
            KnotState.Current -> scheme.tertiaryContainer to scheme.onTertiaryContainer
            KnotState.Upcoming -> scheme.surfaceContainerLow to
                scheme.onSurfaceVariant
        }
        Surface(shape = RoundedCornerShape(999.dp), color = bg) {
            Text(
                stateWord, style = MaterialTheme.typography.labelMedium, color = fg,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}

/** Legacy progress entry point — now the Bloom ring. */
@Composable
fun CareThreadProgress(
    currentWeek: Int,
    totalWeeks: Int = 40,
    modifier: Modifier = Modifier,
    contentDescription: String = "Week $currentWeek of $totalWeeks",
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        BloomRing(
            currentWeek = currentWeek, totalWeeks = totalWeeks,
            size = 150.dp, contentDescription = contentDescription,
        )
    }
}

/** Small lotus bead marking a selected row. Decorative. */
@Composable
fun CareThreadBead(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Canvas(modifier.size(26.dp).clearAndSetSemantics { }) {
        drawStateMark(
            center, size.minDimension / 2f, KnotState.Current,
            doneContainer = scheme.secondaryContainer, done = scheme.secondary,
            current = scheme.primary, onCurrent = scheme.onPrimary,
            upcoming = scheme.outlineVariant,
        )
    }
}

/** Bloom lotus mark — wordmark companion and launcher motif. Decorative. */
@Composable
fun BloomMark(modifier: Modifier = Modifier, colour: Color = Color.Unspecified) {
    val markColour = if (colour == Color.Unspecified) {
        MaterialTheme.colorScheme.primary
    } else colour
    Canvas(modifier.size(28.dp).clearAndSetSemantics { }) {
        val cx = size.width / 2f; val cy = size.height * 0.62f
        val r = size.minDimension * 0.30f
        // Centre petal + two side petals, open at the base.
        for ((dx, dy, rad) in listOf(
            Triple(0f, -0.34f, 1f), Triple(-0.52f, -0.05f, 0.8f),
            Triple(0.52f, -0.05f, 0.8f),
        )) {
            drawCircle(
                color = markColour, radius = r * rad,
                center = Offset(cx + dx * size.width * 0.5f, cy + dy * size.height),
                style = Stroke(width = size.minDimension * 0.09f),
            )
        }
        drawArc(
            color = markColour, startAngle = 15f, sweepAngle = 150f, useCenter = false,
            topLeft = Offset(cx - r * 1.5f, cy - r * 0.4f),
            size = androidx.compose.ui.geometry.Size(r * 3f, r * 2f),
            style = Stroke(width = size.minDimension * 0.09f, cap = StrokeCap.Round),
        )
    }
}

/**
 * Horizontal 4-node prenatal journey stepper (Stitch Care Elevated).
 * Done = sage circle + check, Current = concentric gold/rosewood ring,
 * Upcoming = open hairline circle. Labels stay concise under each node.
 */
@Composable
fun HorizontalCareStepper(
    steps: List<CareThreadStep>,
    modifier: Modifier = Modifier,
    doneWord: String = "Done",
    nextWord: String = "Next",
    upcomingWord: String = "Upcoming",
) {
    if (steps.isEmpty()) return
    val scheme = MaterialTheme.colorScheme
    fun word(s: KnotState) = when (s) {
        KnotState.Done -> doneWord; KnotState.Current -> nextWord
        KnotState.Upcoming -> upcomingWord
    }
    val description = steps.joinToString(", ") { "${it.labelHindi} ${word(it.state)}" }
    Column(modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description }) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            steps.forEachIndexed { index, step ->
                val leftDone = index > 0 && steps[index - 1].state == KnotState.Done
                val rightDone = step.state == KnotState.Done
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.weight(1f).height(2.dp)
                            .background(
                                when {
                                    index == 0 -> Color.Transparent
                                    leftDone -> scheme.secondary.copy(alpha = 0.65f)
                                    else -> scheme.outlineVariant
                                }
                            )
                    )
                    Canvas(Modifier.size(28.dp)) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = 11.dp.toPx()
                        when (step.state) {
                            KnotState.Done -> {
                                drawCircle(color = scheme.secondaryContainer, radius = r, center = c)
                                val tick = Path().apply {
                                    moveTo(c.x - r * 0.42f, c.y)
                                    lineTo(c.x - r * 0.12f, c.y + r * 0.34f)
                                    lineTo(c.x + r * 0.44f, c.y - r * 0.34f)
                                }
                                drawPath(
                                    tick, color = scheme.secondary,
                                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                                )
                            }
                            KnotState.Current -> {
                                drawCircle(color = scheme.tertiaryContainer, radius = r + 2.dp.toPx(), center = c)
                                drawCircle(
                                    color = scheme.tertiary, radius = r + 2.dp.toPx(), center = c,
                                    style = Stroke(width = 1.8.dp.toPx()),
                                )
                                drawCircle(color = scheme.tertiary, radius = r * 0.46f, center = c)
                            }
                            KnotState.Upcoming -> {
                                drawCircle(color = scheme.surfaceContainerLowest, radius = r, center = c)
                                drawCircle(
                                    color = scheme.outlineVariant, radius = r, center = c,
                                    style = Stroke(width = 1.6.dp.toPx()),
                                )
                            }
                        }
                    }
                    Box(
                        Modifier.weight(1f).height(2.dp)
                            .background(
                                when {
                                    index == steps.lastIndex -> Color.Transparent
                                    rightDone -> scheme.secondary.copy(alpha = 0.65f)
                                    else -> scheme.outlineVariant
                                }
                            )
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth()) {
            steps.forEach { step ->
                Column(
                    Modifier.weight(1f).padding(horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        step.labelHindi,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (step.state == KnotState.Current) FontWeight.Bold else FontWeight.Medium,
                        color = if (step.state == KnotState.Current) scheme.tertiary else scheme.onSurface,
                        maxLines = 1,
                    )
                    if (step.detail.isNotEmpty()) {
                        Text(
                            step.detail,
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Quiet sparkline curve for compact trend tiles (e.g. Care Weight tile).
 * Renders nothing when fewer than 2 points exist so no fake line is drawn.
 */
@Composable
fun BloomMiniSparkline(
    values: List<Double>,
    modifier: Modifier = Modifier,
    lineColor: Color = Color.Unspecified,
) {
    if (values.size < 2) return
    val scheme = MaterialTheme.colorScheme
    val strokeColor = if (lineColor == Color.Unspecified) scheme.secondary else lineColor
    Canvas(modifier) {
        val minVal = values.minOrNull() ?: return@Canvas
        val maxVal = values.maxOrNull() ?: return@Canvas
        val span = (maxVal - minVal).coerceAtLeast(0.5)
        val pad = 4.dp.toPx()
        val w = (size.width - pad * 2f).coerceAtLeast(1f)
        val h = (size.height - pad * 2f).coerceAtLeast(1f)
        val path = Path()
        var lastPoint = Offset.Zero
        values.forEachIndexed { idx, v ->
            val x = pad + w * idx / (values.size - 1).coerceAtLeast(1)
            val norm = ((v - minVal) / span).toFloat()
            val y = pad + h * (1f - norm)
            val pt = Offset(x, y)
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            lastPoint = pt
        }
        drawPath(
            path = path,
            color = strokeColor,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
        )
        drawCircle(color = strokeColor, radius = 3.dp.toPx(), center = lastPoint)
    }
}
